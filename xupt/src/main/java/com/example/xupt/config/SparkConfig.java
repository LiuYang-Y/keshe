package com.example.xupt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * 星火大模型配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "spark")
public class SparkConfig {
    /**
     * 接口地址
     */
    private String hostUrl = "https://spark-api.xf-yun.com/v1.1/chat";
    
    /**
     * 版本配置，如lite、generalv3等
     */
    private String domain = "lite";
    
    /**
     * 应用ID
     */
    private String appId = "6d92307e";
    
    /**
     * 密钥
     */
    private String apiSecret = "NDNhZmJkYTNlZmJjN2VjYmNhOTU0NjY4";
    
    /**
     * API密钥
     */
    private String apiKey = "e99dc8033a40155e4622ecb7cce15921";
    
    /**
     * 温度参数，控制结果的随机性
     */
    private double temperature = 0.5;
    
    /**
     * 最大生成的token数
     */
    private int maxTokens = 4096;
} 