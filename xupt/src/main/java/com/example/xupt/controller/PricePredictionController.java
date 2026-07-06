package com.example.xupt.controller;

import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.ProductService;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/price-prediction")
@Slf4j
public class PricePredictionController {

    @Autowired
    private ProductService productService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RestTemplate restTemplate;

    // 将配置注入改为硬编码方式，与测试类保持一致
    // @Value("${price.prediction.api.url:http://localhost:5000}")
    // private String predictionApiUrl;
    private final String predictionApiUrl = "http://localhost:5000";

    /**
     * 获取商品的预测价格（从数据库获取，若不存在则调用预测API）
     */
    @GetMapping("/product/{productId}")
    public Result<PredictionResult> getProductPredictedPrice(@PathVariable Long productId) {
        try {
            // 添加日志，记录请求的商品ID
            log.info("收到获取商品预测价格请求，商品ID: {}", productId);
            
            // 验证商品是否存在
            Product product = productService.getProductById(productId);
            if (product == null) {
                return Result.error("商品不存在");
            }
            
            // 记录商品当前价格
            log.info("商品 {} ({}) 当前价格: {}", product.getId(), product.getName(), product.getPrice());
            
            // 先从数据库获取预测价格
            if (product.getPredictedPrice() != null) {
                // 记录数据库中已有的预测价格
                log.info("商品 {} 在数据库中已有预测价格: {}", product.getId(), product.getPredictedPrice());
                
                // 直接返回数据库中的预测价格
                PredictionResult result = new PredictionResult();
                result.setProductId(product.getId());
                result.setProductName(product.getName());
                result.setCurrentPrice(product.getPrice());
                result.setPredictedPrice(product.getPredictedPrice());
                result.setPredictionDate(LocalDate.now().plusDays(1)); // 明天
                result.setFormattedPrice("¥" + product.getPredictedPrice().toString());
                
                return Result.success(result);
            }
            
            // 数据库中没有预测价格，调用预测API
            return predictAndSavePrice(product, false);
        } catch (Exception e) {
            log.error("获取商品预测价格失败", e);
            return Result.error("获取商品预测价格失败: " + e.getMessage());
        }
    }
    
    /**
     * 强制刷新商品预测价格（忽略数据库中已有的数据）
     */
    @PostMapping("/refresh/{productId}")
    public Result<PredictionResult> refreshProductPredictedPrice(@PathVariable Long productId) {
        try {
            // 验证商品是否存在
            Product product = productService.getProductById(productId);
            if (product == null) {
                return Result.error("商品不存在");
            }
            
            // 强制调用预测API刷新
            return predictAndSavePrice(product, true);
        } catch (Exception e) {
            log.error("刷新商品预测价格失败", e);
            return Result.error("刷新商品预测价格失败: " + e.getMessage());
        }
    }
    
    /**
     * 调用预测API并保存结果到数据库
     * @param product 商品信息
     * @param forceRefresh 是否强制刷新
     * @return 预测结果
     */
    private Result<PredictionResult> predictAndSavePrice(Product product, boolean forceRefresh) {
        try {
            // 准备API请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 获取明天的日期
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            String formattedDate = tomorrow.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            
            // 获取映射后的外部商品ID
            Integer externalProductId = getExternalProductId(product.getId());
            
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("product_id", externalProductId);
            requestMap.put("date", formattedDate);
            
            // 添加日志，记录请求数据
            log.info("价格预测请求 - 商品ID: {}, 外部ID: {}, 日期: {}, URL: {}/predict", 
                    product.getId(), externalProductId, formattedDate, predictionApiUrl);
            
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestMap, headers);
            
            // 调用预测API
            ResponseEntity<FlaskApiResponse> response = restTemplate.postForEntity(
                    predictionApiUrl + "/predict",
                    requestEntity,
                    FlaskApiResponse.class
            );
            
            // 添加日志，记录响应状态
            log.info("价格预测响应 - 状态码: {}", response.getStatusCodeValue());
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null 
                    && response.getBody().isSuccess() && response.getBody().getData() != null) {
                
                PredictionData predictionData = response.getBody().getData().getPredictionData();
                
                // 添加日志，记录预测结果
                log.info("预测结果 - 预测价格: {}, 格式化: {}", 
                        predictionData.getPredictedPrice(), predictionData.getFormattedPrice());
                
                // 更新数据库中的预测价格
                BigDecimal predictedPrice = predictionData.getPredictedPrice();
                updatePredictedPrice(product.getId(), predictedPrice);
                
                // 构建结果
                PredictionResult result = new PredictionResult();
                result.setProductId(product.getId());
                result.setProductName(product.getName());
                result.setCurrentPrice(product.getPrice());
                result.setPredictedPrice(predictedPrice);
                result.setPredictionDate(tomorrow);
                result.setFormattedPrice(predictionData.getFormattedPrice());
                
                return Result.success(result);
            } else {
                String errorMsg = response.getBody() != null ? response.getBody().getMessage() : "未知错误";
                log.error("预测价格失败: {}", errorMsg);
                return Result.error("预测价格失败: " + errorMsg);
            }
        } catch (Exception e) {
            log.error("调用预测API时发生异常", e);
            return Result.error("调用预测API异常: " + e.getMessage());
        }
    }

    /**
     * 获取可用的商品ID列表
     */
    @GetMapping("/available-products")
    public Result<List<Integer>> getAvailableProducts() {
        try {
            ResponseEntity<FlaskApiResponse> response = restTemplate.getForEntity(
                    predictionApiUrl + "/products",
                    FlaskApiResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null 
                    && response.getBody().isSuccess() && response.getBody().getData() != null) {
                AvailableProductsData data = response.getBody().getData().getAvailableProductsData();
                return Result.success(data.getAvailableProductIds());
            } else {
                log.error("获取可用商品ID失败: {}", response.getBody());
                return Result.error("获取可用商品ID失败");
            }
        } catch (Exception e) {
            log.error("调用预测API获取可用商品ID时发生异常", e);
            return Result.error("调用预测API异常: " + e.getMessage());
        }
    }

    /**
     * 批量预测所有商品的未来价格并更新数据库
     */
    @PostMapping("/batch-predict")
    public Result<Map<String, Object>> batchPredictPrices() {
        try {
            // 获取所有在售商品
            Map<String, Object> params = new HashMap<>();
            params.put("status", 1); // 查询上架商品
            List<Product> products = productService.getProductList(params).getList();
            
            int successCount = 0;
            int failureCount = 0;
            
            // 获取明天的日期
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            String formattedDate = tomorrow.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            
            for (Product product : products) {
                try {
                    // 准备请求
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    
                    Map<String, Object> requestMap = new HashMap<>();
                    requestMap.put("product_id", getExternalProductId(product.getId()));  // 映射内部ID到外部ID
                    requestMap.put("date", formattedDate);
                    
                    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestMap, headers);
                    
                    // 调用预测API
                    ResponseEntity<FlaskApiResponse> response = restTemplate.postForEntity(
                            predictionApiUrl + "/predict",
                            requestEntity,
                            FlaskApiResponse.class
                    );
                    
                    if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null 
                            && response.getBody().isSuccess() && response.getBody().getData() != null) {
                        
                        PredictionData predictionData = response.getBody().getData().getPredictionData();
                        
                        // 更新数据库中的预测价格
                        BigDecimal predictedPrice = predictionData.getPredictedPrice();
                        updatePredictedPrice(product.getId(), predictedPrice);
                        successCount++;
                    } else {
                        failureCount++;
                        log.warn("商品 {} 预测价格失败: {}", product.getId(), 
                                response.getBody() != null ? response.getBody().getMessage() : "未知错误");
                    }
                } catch (Exception e) {
                    failureCount++;
                    log.warn("商品 {} 预测价格异常: {}", product.getId(), e.getMessage());
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalProducts", products.size());
            result.put("successCount", successCount);
            result.put("failureCount", failureCount);
            result.put("predictionDate", tomorrow);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量预测价格时发生异常", e);
            return Result.error("批量预测价格异常: " + e.getMessage());
        }
    }

    /**
     * 更新数据库中的预测价格
     */
    private void updatePredictedPrice(Long productId, BigDecimal predictedPrice) {
        String sql = "UPDATE product SET predicted_price = ? WHERE id = ?";
        jdbcTemplate.update(sql, predictedPrice, productId);
        log.info("已更新商品 {} 的预测价格为 {}", productId, predictedPrice);
    }
    
    /**
     * 将内部商品ID映射到预测API使用的外部ID
     * 直接使用内部ID作为外部ID，不进行映射转换
     */
    private Integer getExternalProductId(Long internalId) {
        // 直接使用内部ID作为外部ID
        return internalId.intValue();
    }

    // 请求和响应数据类
    @Data
    public static class PredictionRequest {
        private Long productId;       // 内部商品ID
        private Integer productExternalId; // 预测API使用的外部ID
        private LocalDate predictionDate;
    }
    
    @Data
    public static class BatchPredictionRequest {
        private LocalDate predictionDate;
    }

    @Data
    public static class PredictionResult {
        private Long productId;
        private String productName;
        private BigDecimal currentPrice;
        private BigDecimal predictedPrice;
        private LocalDate predictionDate;
        private String formattedPrice;
    }
    
    @Data
    public static class FlaskApiResponse {
        private boolean success;
        private String message;
        private ResponseData data;
        
        public static class ResponseData {
            private AvailableProductsData availableProductsData;
            private PredictionData predictionData;
            
            @JsonProperty("available_product_ids")
            public List<Integer> getAvailableProductIds() {
                return availableProductsData != null ? availableProductsData.getAvailableProductIds() : null;
            }
            
            // Jackson 会根据JSON结构自动调用正确的setter
            @JsonProperty("available_product_ids")
            public void setAvailableProductIds(List<Integer> ids) {
                if (this.availableProductsData == null) {
                    this.availableProductsData = new AvailableProductsData();
                }
                this.availableProductsData.setAvailableProductIds(ids);
            }
            
            public AvailableProductsData getAvailableProductsData() {
                return availableProductsData;
            }
            
            public PredictionData getPredictionData() {
                return predictionData;
            }
            
            @JsonProperty("product_id")
            public void setProductId(Integer productId) {
                if (this.predictionData == null) {
                    this.predictionData = new PredictionData();
                }
                this.predictionData.setProductId(productId);
            }
            
            @JsonProperty("date")
            public void setDate(String date) {
                if (this.predictionData == null) {
                    this.predictionData = new PredictionData();
                }
                this.predictionData.setDate(date);
            }
            
            @JsonProperty("predicted_price")
            public void setPredictedPrice(BigDecimal predictedPrice) {
                if (this.predictionData == null) {
                    this.predictionData = new PredictionData();
                }
                this.predictionData.setPredictedPrice(predictedPrice);
            }
            
            @JsonProperty("formatted_price")
            public void setFormattedPrice(String formattedPrice) {
                if (this.predictionData == null) {
                    this.predictionData = new PredictionData();
                }
                this.predictionData.setFormattedPrice(formattedPrice);
            }
        }
    }
    
    @Data
    public static class AvailableProductsData {
        @JsonProperty("available_product_ids")
        private List<Integer> availableProductIds;
    }
    
    @Data
    public static class PredictionData {
        @JsonProperty("product_id")
        private Integer productId;
        
        @JsonProperty("date")
        private String date;
        
        @JsonProperty("predicted_price")
        private BigDecimal predictedPrice;
        
        @JsonProperty("formatted_price")
        private String formattedPrice;
    }
} 