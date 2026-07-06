package com.example.xupt.service;

import java.util.List;
import com.example.xupt.pojo.SparkMessage;

/**
 * 星火大模型服务接口
 */
public interface SparkService {
    /**
     * 发送单条消息到星火大模型
     * @param message 用户消息
     * @return 大模型回复
     */
    String chat(String message);
    
    /**
     * 发送带有历史记录的消息到星火大模型
     * @param historyMessages 历史消息列表
     * @param message 新消息
     * @return 大模型回复
     */
    String chatWithHistory(List<SparkMessage> historyMessages, String message);
} 