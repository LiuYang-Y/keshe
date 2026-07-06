package com.example.xupt.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.xupt.pojo.SparkMessage;
import com.example.xupt.service.SparkService;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 星火大模型对话控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/spark")
public class SparkController {
    
    @Autowired
    private SparkService sparkService;
    
    private static final String HISTORY_SESSION_KEY = "spark_history";
    
    /**
     * 单轮对话接口
     * @param request 请求体
     * @return 响应结果
     */
    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody ChatRequest request) {
        log.info("接收到单轮对话请求: {}", request.getMessage());
        
        String reply = sparkService.chat(request.getMessage());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "请求成功");
        result.put("data", reply);
        
        return result;
    }
    
    /**
     * 多轮对话接口，将对话历史保存在Session中
     * @param request 请求体
     * @param session HTTP会话
     * @return 响应结果
     */
    @PostMapping("/chat/session")
    public Map<String, Object> chatWithSession(@RequestBody ChatRequest request, HttpSession session) {
        log.info("接收到多轮对话请求: {}", request.getMessage());
        
        // 获取历史记录，如果没有则创建新的
        @SuppressWarnings("unchecked")
        List<SparkMessage> historyMessages = (List<SparkMessage>) session.getAttribute(HISTORY_SESSION_KEY);
        if (historyMessages == null) {
            historyMessages = new ArrayList<>();
        }
        
        // 调用服务处理对话
        String reply = sparkService.chatWithHistory(historyMessages, request.getMessage());
        
        // 更新历史记录
        // 添加用户消息
        SparkMessage userMessage = new SparkMessage();
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        historyMessages.add(userMessage);
        
        // 添加助手回复
        SparkMessage assistantMessage = new SparkMessage();
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(reply);
        historyMessages.add(assistantMessage);
        
        // 如果历史记录过长，清理旧记录
        if (getHistorySize(historyMessages) > 12000) {
            // 每次清理最早的两轮对话(4条消息)
            if (historyMessages.size() >= 4) {
                historyMessages = historyMessages.subList(4, historyMessages.size());
            }
        }
        
        // 保存更新后的历史记录
        session.setAttribute(HISTORY_SESSION_KEY, historyMessages);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "请求成功");
        result.put("data", reply);
        
        return result;
    }
    
    /**
     * 清空会话历史
     * @param session HTTP会话
     * @return 响应结果
     */
    @PostMapping("/clear")
    public Map<String, Object> clearHistory(HttpSession session) {
        session.removeAttribute(HISTORY_SESSION_KEY);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "会话历史已清空");
        
        return result;
    }
    
    /**
     * 计算历史记录总长度
     * @param historyMessages 历史消息列表
     * @return 总字符数
     */
    private int getHistorySize(List<SparkMessage> historyMessages) {
        int size = 0;
        for (SparkMessage message : historyMessages) {
            size += message.getContent() != null ? message.getContent().length() : 0;
        }
        return size;
    }
    
    /**
     * 对话请求类
     */
    @Data
    public static class ChatRequest {
        private String message;
    }
} 