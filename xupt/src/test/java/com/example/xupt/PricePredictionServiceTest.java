package com.example.xupt;

import com.example.xupt.controller.PricePredictionController.FlaskApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 价格预测服务连接性测试
 */
@SpringBootTest
public class PricePredictionServiceTest {

    @Autowired
    private RestTemplate restTemplate;

    // 通过配置的硬编码URL，确保格式正确
    private final String predictionApiUrl = "http://localhost:5000";

    /**
     * 测试与Python服务的连接
     */
    @Test
    public void testConnection() {
        try {
            // 测试获取可用商品列表
            ResponseEntity<FlaskApiResponse> response = restTemplate.getForEntity(
                    predictionApiUrl + "/products",
                    FlaskApiResponse.class
            );

            System.out.println("连接状态: " + (response.getStatusCode() == HttpStatus.OK ? "成功" : "失败"));
            System.out.println("服务地址: " + predictionApiUrl);
            System.out.println("状态码: " + response.getStatusCodeValue());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                System.out.println("请求结果: " + (response.getBody().isSuccess() ? "成功" : "失败"));
                System.out.println("返回消息: " + response.getBody().getMessage());

                if (response.getBody().getData() != null && response.getBody().getData().getAvailableProductIds() != null) {
                    System.out.println("可用商品ID列表: " + response.getBody().getData().getAvailableProductIds());
                }
            }

            // 断言连接成功
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().isSuccess());
            assertNotNull(response.getBody().getData());
            assertNotNull(response.getBody().getData().getAvailableProductIds());
            assertFalse(response.getBody().getData().getAvailableProductIds().isEmpty());

        } catch (Exception e) {
            System.err.println("连接测试失败: " + e.getMessage());
            e.printStackTrace();
            fail("连接测试异常: " + e.getMessage());
        }
    }

    /**
     * 测试价格预测功能
     */
    @Test
    public void testPricePredict() {
        try {
            // 准备API请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 获取明天的日期
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            String formattedDate = tomorrow.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            
            // 使用与控制器相同的内部ID和映射逻辑
            Long internalProductId = 5L;  // 假设ID为5的iPhone 15 Pro
            int externalProductId = (int)((internalProductId % 36) + 2);  // 与控制器相同的映射逻辑
            
            System.out.println("内部商品ID: " + internalProductId + ", 映射后的外部ID: " + externalProductId);
            
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("product_id", externalProductId);  // 使用映射后的外部ID
            requestMap.put("date", formattedDate);
            
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestMap, headers);
            
            System.out.println("测试预测价格");
            System.out.println("请求地址: " + predictionApiUrl + "/predict");
            System.out.println("请求参数: " + requestMap);
            
            // 调用预测API
            ResponseEntity<FlaskApiResponse> response = restTemplate.postForEntity(
                    predictionApiUrl + "/predict",
                    requestEntity,
                    FlaskApiResponse.class
            );
            
            System.out.println("状态码: " + response.getStatusCodeValue());
            
            if (response.getBody() != null) {
                System.out.println("请求结果: " + (response.getBody().isSuccess() ? "成功" : "失败"));
                System.out.println("返回消息: " + response.getBody().getMessage());
                
                if (response.getBody().isSuccess() && response.getBody().getData() != null 
                    && response.getBody().getData().getPredictionData() != null) {
                    System.out.println("预测价格: " + response.getBody().getData().getPredictionData().getPredictedPrice());
                    System.out.println("格式化价格: " + response.getBody().getData().getPredictionData().getFormattedPrice());
                }
            }
            
            // 断言预测成功
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().isSuccess());
            assertNotNull(response.getBody().getData());
            assertNotNull(response.getBody().getData().getPredictionData());
            assertNotNull(response.getBody().getData().getPredictionData().getPredictedPrice());
            assertNotNull(response.getBody().getData().getPredictionData().getFormattedPrice());
            
        } catch (Exception e) {
            System.err.println("价格预测测试失败: " + e.getMessage());
            e.printStackTrace();
            fail("价格预测测试异常: " + e.getMessage());
        }
    }
} 