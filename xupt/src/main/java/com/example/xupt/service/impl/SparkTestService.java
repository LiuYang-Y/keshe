package com.example.xupt.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.example.xupt.service.SparkService;

import lombok.extern.slf4j.Slf4j;

/**
 * 星火大模型测试服务
 * 在应用启动时测试大模型是否正常工作
 * 注意：此服务仅用于测试，生产环境可以注释掉或移除
 */
@Slf4j
@Service
public class SparkTestService implements CommandLineRunner {

    @Autowired
    private SparkService sparkService;
    
    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("开始测试星火大模型服务...");
            String testQuestion = "你好，请简单介绍一下自己";
            log.info("测试问题: {}", testQuestion);
            
            // 调用星火大模型服务
            String response = sparkService.chat(testQuestion);
            
            log.info("星火大模型响应: {}", response);
            log.info("星火大模型测试完成！");
        } catch (Exception e) {
            log.error("星火大模型测试失败", e);
        }
    }
} 