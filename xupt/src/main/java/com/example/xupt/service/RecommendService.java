package com.example.xupt.service;

import com.example.xupt.pojo.Result;

/**
 * 推荐服务接口
 */
public interface RecommendService {
    
    /**
     * 为指定用户生成个性化推荐
     * @param userId 用户ID
     * @return 推荐结果
     */
    Result<?> generateRecommendations(Long userId);
    
    /**
     * 更新所有用户的推荐结果
     * 通常用于定时任务
     */
    void updateRecommendations();
} 