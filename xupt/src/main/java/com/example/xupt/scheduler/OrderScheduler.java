package com.example.xupt.scheduler;

import com.example.xupt.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单定时任务处理器
 * 负责自动取消超时未支付的订单
 */
@Component
public class OrderScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderScheduler.class);
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 定时检查并取消超时未支付的订单
     * 每隔1分钟执行一次
     */
    @Scheduled(fixedRate = 60000)  // 60000毫秒 = 1分钟
    public void cancelTimeoutOrders() {
        logger.info("开始执行超时订单自动取消任务");
        try {
            int count = orderService.cancelTimeoutOrders(5);  // 设置5分钟超时
            logger.info("成功取消{}个超时未支付订单", count);
        } catch (Exception e) {
            logger.error("取消超时订单任务执行失败", e);
        }
    }
} 