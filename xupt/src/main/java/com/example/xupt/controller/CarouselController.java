package com.example.xupt.controller;

import com.example.xupt.pojo.CarouselItem;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 轮播图管理控制器
 */
@RestController
@RequestMapping("/carousel")
public class CarouselController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CarouselController.class);
    
    @Value("${upload.path.carousel:D:/Code/ShoppingMall/lunbopic}")
    private String uploadDir;
    
    // 注释掉固定尺寸设置
    // private static final int TARGET_WIDTH = 1200;
    // private static final int TARGET_HEIGHT = 600;

    @Autowired
    private CarouselService carouselService;

    /**
     * 上传轮播图图片
     * @param file 上传的图片文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 检查目录是否存在，不存在则创建
            File uploadDirFile = new File(uploadDir);
            if (!uploadDirFile.exists()) {
                if (!uploadDirFile.mkdirs()) {
                    LOGGER.error("创建上传目录失败：{}", uploadDir);
                    return Result.error("创建上传目录失败");
                }
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            // 检查文件类型
            if (!".jpg".equalsIgnoreCase(fileExtension) && !".jpeg".equalsIgnoreCase(fileExtension) && !".png".equalsIgnoreCase(fileExtension)) {
                return Result.error("只支持JPG、JPEG和PNG格式图片");
            }
            
            // 使用日期和UUID生成文件名
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String datePath = sdf.format(new Date());
            String fileName = UUID.randomUUID().toString().replace("-", "") + fileExtension;
            
            // 创建日期子目录
            Path dateDirPath = Paths.get(uploadDir, datePath);
            if (!Files.exists(dateDirPath)) {
                Files.createDirectories(dateDirPath);
            }
            
            // 直接保存原始文件，不进行尺寸调整
            Path filePath = Paths.get(uploadDir, datePath, fileName);
            Files.copy(file.getInputStream(), filePath);
            
            LOGGER.info("保存原始图片到: {}", filePath);
            
            // 构建相对路径用于返回
            String relativePath = "/lunbopic/" + datePath + "/" + fileName;
            
            LOGGER.info("轮播图图片上传成功: {}", relativePath);
            return Result.success(relativePath, "上传成功");
        } catch (IOException e) {
            LOGGER.error("轮播图图片上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传轮播图图片（新路径）
     * @param file 上传的图片文件
     * @return 上传结果
     */
    @PostMapping("/uploadImage")
    public Result<String> uploadCarouselImage(@RequestParam("file") MultipartFile file) {
        // 复用现有的上传方法
        return uploadImage(file);
    }

    /**
     * 获取所有轮播图
     * @return 轮播图列表
     */
    @GetMapping("/list")
    public Result<List<CarouselItem>> getAllCarousels() {
        LOGGER.info("获取所有轮播图列表");
        return carouselService.getAllCarousels();
    }

    /**
     * 获取所有启用的轮播图
     * @return 轮播图列表
     */
    @GetMapping("/enabled")
    public Result<List<CarouselItem>> getAllEnabledCarousels() {
        LOGGER.info("获取所有启用的轮播图列表");
        return carouselService.getAllEnabledCarousels();
    }

    /**
     * 根据ID获取轮播图
     * @param id 轮播图ID
     * @return 轮播图信息
     */
    @GetMapping("/{id}")
    public Result<CarouselItem> getCarouselById(@PathVariable Long id) {
        LOGGER.info("获取轮播图，id={}", id);
        return carouselService.getCarouselById(id);
    }

    /**
     * 添加轮播图
     * @param carouselItem 轮播图信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addCarousel(@RequestBody CarouselItem carouselItem) {
        LOGGER.info("添加轮播图: {}", carouselItem);
        return carouselService.addCarousel(carouselItem);
    }

    /**
     * 更新轮播图
     * @param carouselItem 轮播图信息
     * @return 更新结果
     */
    @PostMapping("/update")
    public Result<?> updateCarousel(@RequestBody CarouselItem carouselItem) {
        LOGGER.info("更新轮播图: {}", carouselItem);
        return carouselService.updateCarousel(carouselItem);
    }

    /**
     * 删除轮播图
     * @param params 参数，包含id
     * @return 删除结果
     */
    @PostMapping("/delete")
    public Result<?> deleteCarousel(@RequestBody Map<String, Long> params) {
        Long id = params.get("id");
        LOGGER.info("删除轮播图，id={}", id);
        return carouselService.deleteCarousel(id);
    }

    /**
     * 删除轮播图（路径参数版本）
     * @param id 轮播图ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteCarouselById(@PathVariable Long id) {
        LOGGER.info("通过路径参数删除轮播图，id={}", id);
        return carouselService.deleteCarousel(id);
    }

    /**
     * 更新轮播图状态
     * @param params 参数，包含id和status
     * @return 更新结果
     */
    @PostMapping("/status")
    public Result<?> updateCarouselStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        LOGGER.info("更新轮播图状态，id={}，status={}", id, status);
        return carouselService.updateCarouselStatus(id, status);
    }
} 