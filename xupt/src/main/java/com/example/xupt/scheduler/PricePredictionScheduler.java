package com.example.xupt.scheduler;

import com.example.xupt.controller.PricePredictionController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 价格预测定时任务
 * 用于每天自动更新商品的预测价格
 */
@Component
@Slf4j
public class PricePredictionScheduler {

    @Autowired
    private PricePredictionController pricePredictionController;

    /**
     * 每天凌晨2点执行价格预测更新
     * cron表达式：秒 分 时 日 月 星期
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updatePredictedPrices() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        log.info("开始执行商品价格预测更新定时任务: {}", now);
        
        try {
            // 调用控制器方法批量更新所有商品的预测价格
            var result = pricePredictionController.batchPredictPrices();
            
            if (result.getCode() == 1 && result.getData() != null) {
                // 提取成功和失败的商品数量
                var data = (java.util.Map<String, Object>) result.getData();
                int totalProducts = (int) data.getOrDefault("totalProducts", 0);
                int successCount = (int) data.getOrDefault("successCount", 0);
                int failureCount = (int) data.getOrDefault("failureCount", 0);
                
                log.info("商品价格预测更新完成! 共 {} 个商品, 成功: {}, 失败: {}", 
                        totalProducts, successCount, failureCount);
            } else {
                log.error("商品价格预测更新失败: {}", result.getMsg());
            }
        } catch (Exception e) {
            log.error("商品价格预测更新异常", e);
        }
    }
} 