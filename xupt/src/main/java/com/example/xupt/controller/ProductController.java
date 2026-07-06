package com.example.xupt.controller;

import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.ProductService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/product")
@CrossOrigin // 允许跨域访问
public class ProductController {
    
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    
    @Autowired
    private ProductService productService;
    
    @Value("${upload.temp:D:/Code/ShoppingMall/temp}")
    private String tempDir;
    
    @Value("${upload.path.product:D:/Code/ShoppingMall/productpic}")
    private String productUploadPath;
    
    @Value("${upload.path.description:D:/Code/ShoppingMall/productInfopic}")
    private String descriptionUploadPath;
    
    /**
     * 获取商品列表（分页）
     */
    @GetMapping("/list")
    public Result getProductList(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("pageSize", pageSize);
        params.put("name", name);
        params.put("categoryId", categoryId);
        params.put("status", status);
        
        PageInfo<Product> pageInfo = productService.getProductList(params);
        return Result.success(pageInfo);
    }
    
    /**
     * 获取商品统计数据
     */
    @GetMapping("/stats")
    public Result getProductStats() {
        Map<String, Object> stats = productService.getProductStats();
        return Result.success(stats);
    }
    
    /**
     * 获取热销商品
     */
    @GetMapping("/top-selling")
    public Result getTopSellingProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getTopSellingProducts(limit);
        return Result.success(products);
    }
    
    /**
     * 添加商品
     */
    @PostMapping("/add")
    public Result addProduct(@RequestBody Product product) {
        try {
            productService.addProduct(product);
            return Result.success("商品添加成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新商品
     */
    @PostMapping("/update")
    public Result updateProduct(@RequestBody Product product) {
        try {
            productService.updateProduct(product);
            return Result.success("商品更新成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除商品
     */
    @PostMapping("/delete")
    public Result deleteProduct(@RequestBody Map<String, Long> params) {
        Long id = params.get("id");
        productService.deleteProduct(id);
        return Result.success("商品删除成功");
    }
    
    /**
     * 更新商品状态
     */
    @PostMapping("/status")
    public Result updateProductStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        productService.updateProductStatus(id, status);
        return Result.success("商品状态更新成功");
    }
    
    /**
     * 根据分类获取商品
     */
    @GetMapping("/category/{categoryId}")
    public Result getProductsByCategory(@PathVariable Long categoryId) {
        List<Product> products = productService.getProductsByCategory(categoryId);
        return Result.success(products);
    }
    
    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public Result searchProducts(@RequestParam String name) {
        List<Product> products = productService.searchProductsByName(name);
        return Result.success(products);
    }

    /**
     * 使用POST方法搜索商品（支持更多复杂参数）
     */
    @PostMapping("/searchByPost")
    public Result searchProductsByPost(@RequestBody Map<String, Object> params) {
        try {
            PageInfo<Product> pageInfo = productService.getProductList(params);
            return Result.success(pageInfo);
        } catch (Exception e) {
            return Result.error("搜索商品失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws Exception {
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 获取文件扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        // 验证文件类型
        if (!extension.matches("\\.(jpg|jpeg|png|gif)$")) {
            return Result.error("只支持jpg、jpeg、png、gif格式的图片");
        }
        // 生成新的文件名，防止文件覆盖
        String filename = UUID.randomUUID().toString() + extension;
        // 确保临时目录存在
        File dir = new File(tempDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 构建完整的临时文件路径
        File tempFile = new File(tempDir + File.separator + filename);
        // 保存到临时文件
        file.transferTo(tempFile);
        // 返回临时文件信息
        return Result.success(filename);
    }

    /**
     * 确认添加商品时，将临时文件移动到正式目录
     */
    @PostMapping("/confirmUpload")
    public Result confirmUpload(@RequestParam String filename, @RequestParam(required = false) String oldFilename) {
        try {
            // 如果有旧文件名，先删除旧文件
            if (oldFilename != null && !oldFilename.isEmpty()) {
                // 从完整路径中提取文件名
                String oldFile = oldFilename.substring(oldFilename.lastIndexOf("/") + 1);
                File oldImageFile = new File(tempDir + File.separator + oldFile);
                if (oldImageFile.exists()) {
                    oldImageFile.delete();
                }
            }

            File tempFile = new File(tempDir + File.separator + filename);
            if (!tempFile.exists()) {
                return Result.error("临时文件不存在");
            }

            // 确保目标目录存在
            File targetDir = new File(productUploadPath);
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }

            // 移动文件到正式目录
            File targetFile = new File(productUploadPath + File.separator + filename);
            if (tempFile.renameTo(targetFile)) {
                return Result.success("/productpic/" + filename);
            } else {
                return Result.error("文件移动失败");
            }
        } catch (Exception e) {
            return Result.error("文件处理失败：" + e.getMessage());
        }
    }

    /**
     * 取消上传，删除临时文件
     */
    @PostMapping("/cancelUpload")
    public Result cancelUpload(@RequestParam String filename) {
        try {
            File tempFile = new File(tempDir + File.separator + filename);
            if (tempFile.exists() && tempFile.delete()) {
                return Result.success("临时文件已删除");
            }
            return Result.error("临时文件删除失败");
        } catch (Exception e) {
            return Result.error("文件删除失败：" + e.getMessage());
        }
    }

    /**
     * 上传商品描述中的图片
     */
    @PostMapping("/upload/description")
    public Result uploadDescriptionImage(MultipartFile file) throws Exception {
        try {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            // 获取文件扩展名
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            // 验证文件类型
            if (!extension.matches("\\.(jpg|jpeg|png|gif)$")) {
                return Result.error("只支持jpg、jpeg、png、gif格式的图片");
            }
            
            // 生成新的文件名，防止文件覆盖
            String filename = "desc_" + UUID.randomUUID().toString() + extension;
            
            // 确保目标目录存在
            File targetDir = new File(descriptionUploadPath);
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
            
            // 直接保存到目标目录
            File targetFile = new File(descriptionUploadPath + File.separator + filename);
            file.transferTo(targetFile);
            
            // 返回文件信息，包含URL路径
            return Result.success("/productinfopic/" + filename);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public Result getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            if (product != null) {
                // 如果商品存在但预测价格字段为空，可以通过日志记录，后续在定时任务中处理
                if (product.getPredictedPrice() == null) {
                    log.info("商品 {} 没有预测价格，将在下次定时任务中生成", id);
                }
                
                return Result.success(product);
            }
            return Result.error("商品不存在");
        } catch (Exception e) {
            return Result.error("获取商品详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取商品图片（无需身份验证）
     */
    @GetMapping("/pic/{filename:.+}")
    public ResponseEntity<byte[]> getProductPic(@PathVariable String filename) throws IOException {
        // 构建图片文件路径
        File file = new File(productUploadPath + File.separator + filename);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        // 读取图片文件数据
        byte[] imageData = Files.readAllBytes(file.toPath());
        
        // 确定内容类型
        String contentType = "image/jpeg"; // 默认为JPEG
        if (filename.toLowerCase().endsWith(".png")) {
            contentType = "image/png";
        } else if (filename.toLowerCase().endsWith(".gif")) {
            contentType = "image/gif";
        }
        
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        
        return new ResponseEntity<>(imageData, headers, HttpStatus.OK);
    }
}
