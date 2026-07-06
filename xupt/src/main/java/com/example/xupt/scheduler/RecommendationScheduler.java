package com.example.xupt.scheduler;

import com.example.xupt.service.RecommendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 推荐系统定时任务
 * 定期更新系统中所有用户的推荐结果
 */
@Component
public class RecommendationScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecommendationScheduler.class);
    
    @Autowired
    private RecommendService recommendService;
    
    /**
     * 每天凌晨2点执行一次推荐更新
     * 这个时间点通常是系统负载较低的时间，可以根据实际情况调整
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateRecommendations() {
        LOGGER.info("开始执行推荐系统定时更新任务");
        try {
            recommendService.updateRecommendations();
            LOGGER.info("推荐系统定时更新任务执行完成");
        } catch (Exception e) {
            LOGGER.error("推荐系统定时更新任务执行失败: {}", e.getMessage(), e);
        }
    }
} 