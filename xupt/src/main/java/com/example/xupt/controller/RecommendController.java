package com.example.xupt.controller;

import com.example.xupt.pojo.Result;
import com.example.xupt.service.RecommendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 推荐系统控制器
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecommendController.class);

    @Autowired
    private RecommendService recommendService;

    /**
     * 获取用户个性化推荐
     * @param userId 用户ID
     * @return 推荐结果
     */
    @GetMapping("/user/{userId}")
    public Result<?> getRecommendations(@PathVariable Long userId) {
        LOGGER.info("获取用户{}的推荐商品", userId);
        return recommendService.generateRecommendations(userId);
    }

    /**
     * 更新所有用户的推荐
     * 这个接口通常用于定时任务或管理员手动触发更新
     * @return 更新结果
     */
    @PostMapping("/update")
    public Result<?> updateRecommendations() {
        LOGGER.info("开始更新所有用户的推荐");
        recommendService.updateRecommendations();
        return Result.success();
    }
} 