package com.example.xupt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.xupt.service.SparkService;

/**
 * 星火大模型服务测试类
 */
@SpringBootTest
public class SparkServiceTest {

    @Autowired
    private SparkService sparkService;
    
    /**
     * 测试单轮对话
     */
    @Test
    public void testSingleChat() {
        String question = "请简单介绍一下中国";
        System.out.println("问题: " + question);
        
        String response = sparkService.chat(question);
        
        System.out.println("回答: " + response);
    }
    
    /**
     * 测试多轮对话
     */
    @Test
    public void testMultipleChat() {
        // 第一轮对话
        String question1 = "你好，请介绍一下自己";
        System.out.println("问题1: " + question1);
        
        String response1 = sparkService.chat(question1);
        System.out.println("回答1: " + response1);
        
        // 创建历史消息列表（手动模拟会话过程）
        java.util.List<com.example.xupt.pojo.SparkMessage> history = new java.util.ArrayList<>();
        
        // 添加第一轮对话记录
        com.example.xupt.pojo.SparkMessage userMsg1 = new com.example.xupt.pojo.SparkMessage();
        userMsg1.setRole("user");
        userMsg1.setContent(question1);
        history.add(userMsg1);
        
        com.example.xupt.pojo.SparkMessage assistantMsg1 = new com.example.xupt.pojo.SparkMessage();
        assistantMsg1.setRole("assistant");
        assistantMsg1.setContent(response1);
        history.add(assistantMsg1);
        
        // 第二轮对话
        String question2 = "我想了解更多关于你的信息";
        System.out.println("问题2: " + question2);
        
        String response2 = sparkService.chatWithHistory(history, question2);
        System.out.println("回答2: " + response2);
    }
} 