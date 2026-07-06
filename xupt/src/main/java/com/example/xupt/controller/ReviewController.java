package com.example.xupt.controller;

import com.example.xupt.pojo.Review;
import com.example.xupt.pojo.ReviewStatsDTO;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 评价控制器 - 整合管理员和用户的评价相关功能
 */
@RestController
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * -------------------- 管理员相关API --------------------
     */

    /**
     * 获取所有评价（管理员）
     * @param params 查询参数
     * @return 评价列表和总数
     */
    @GetMapping("/api/admin/reviews")
    public Result<Map<String, Object>> getAllReviewsAdmin(@RequestParam Map<String, Object> params) {
        return reviewService.getAllReviews(params);
    }

    /**
     * 获取评价详情（管理员）
     * @param id 评价ID
     * @return 评价信息
     */
    @GetMapping("/api/admin/reviews/{id}")
    public Result<Review> getReviewByIdAdmin(@PathVariable Long id) {
        return reviewService.getReviewById(id);
    }

    /**
     * 更新评价状态（管理员）
     * @param id 评价ID
     * @param statusMap 状态map，包含status字段
     * @return 更新结果
     */
    @PutMapping("/api/admin/reviews/{id}/status")
    public Result<Boolean> updateReviewStatusAdmin(@PathVariable Long id, @RequestBody Map<String, Integer> statusMap) {
        Integer status = statusMap.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }
        return reviewService.updateReviewStatus(id, status);
    }

    /**
     * 删除评价（管理员）
     * @param id 评价ID
     * @return 删除结果
     */
    @DeleteMapping("/api/admin/reviews/{id}")
    public Result<Boolean> deleteReviewAdmin(@PathVariable Long id) {
        return reviewService.deleteReview(id);
    }

    /**
     * 批量更新评价状态（管理员）
     * @param request 请求体，包含ids和status
     * @return 更新结果
     */
    @PutMapping("/api/admin/reviews/batch/status")
    public Result<Boolean> batchUpdateStatusAdmin(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) request.get("ids");
        Integer status = (Integer) request.get("status");
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        if (status == null) {
            return Result.error("状态不能为空");
        }
        
        return reviewService.batchUpdateStatus(ids, status);
    }

    /**
     * 批量删除评价（管理员）
     * @param request 请求体，包含ids
     * @return 删除结果
     */
    @DeleteMapping("/api/admin/reviews/batch")
    public Result<Boolean> batchDeleteReviewsAdmin(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) request.get("ids");
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        
        return reviewService.batchDeleteReviews(ids);
    }

    /**
     * 获取评价统计数据（管理员）
     * @return 统计数据
     */
    @GetMapping("/api/admin/reviews/stats")
    public Result<ReviewStatsDTO> getReviewStatsAdmin() {
        return reviewService.getReviewStats();
    }

    /**
     * -------------------- 用户相关API --------------------
     */

    /**
     * 提交商品评价（用户）
     * @param review 评价信息
     * @return 结果
     */
    @PostMapping("/api/mall/reviews")
    public Result<Boolean> submitReview(@RequestBody Review review) {
        // 设置初始状态为待审核
        review.setStatus(0);
        // 调用服务保存评价
        return reviewService.saveReview(review);
    }

    /**
     * 获取商品评价列表（用户）
     * @param productId 商品ID
     * @param params 查询参数
     * @return 评价列表
     */
    @GetMapping("/api/mall/reviews/product/{productId}")
    public Result<Map<String, Object>> getProductReviews(
            @PathVariable Long productId,
            @RequestParam Map<String, Object> params) {
        
        // 添加商品ID过滤
        params.put("productId", productId);
        // 只返回已通过审核的评价
        params.put("status", 1);
        
        return reviewService.getAllReviews(params);
    }

    /**
     * 获取当前用户的评价列表（用户）
     * @param params 查询参数
     * @return 评价列表
     */
    @GetMapping("/api/mall/reviews/user")
    public Result<Map<String, Object>> getUserReviews(@RequestParam Map<String, Object> params) {
        // 从当前登录用户获取用户ID，这里假设可以从参数中获取
        Long userId = Long.parseLong(params.getOrDefault("userId", "0").toString());
        
        // 检查用户ID
        if (userId <= 0) {
            return Result.error("用户未登录或ID无效");
        }
        
        // 添加用户ID过滤
        params.put("userId", userId);
        
        return reviewService.getAllReviews(params);
    }

    /**
     * 获取订单商品的评价状态（用户）
     * @param orderId 订单ID
     * @return 评价状态
     */
    @GetMapping("/api/mall/reviews/order/{orderId}/status")
    public Result<List<Map<String, Object>>> getOrderReviewStatus(@PathVariable Long orderId) {
        return reviewService.getOrderItemReviewStatus(orderId);
    }

    /**
     * 检查订单是否全部已评价完成（用户）
     * @param orderId 订单ID
     * @return 如果全部评价完成返回true，否则返回false
     */
    @GetMapping("/api/mall/reviews/order/{orderId}/is-fully-reviewed")
    public Result<Boolean> isOrderFullyReviewed(@PathVariable Long orderId) {
        return reviewService.isOrderFullyReviewed(orderId);
    }

    /**
     * 检查用户是否已评价某订单中的商品（用户）
     * @param userId 用户ID
     * @param productId 商品ID
     * @param orderId 订单ID
     * @return 如果已评价返回true，否则返回false
     */
    @GetMapping("/api/mall/reviews/check")
    public Result<Boolean> checkUserProductOrderReview(
            @RequestParam Long userId,
            @RequestParam Long productId,
            @RequestParam Long orderId) {
        return reviewService.checkUserProductOrderReview(userId, productId, orderId);
    }

    /**
     * 更新评价（用户）
     * @param reviewId 评价ID
     * @param review 评价信息
     * @return 结果
     */
    @PutMapping("/api/mall/reviews/{reviewId}")
    public Result<Boolean> updateReview(
            @PathVariable Long reviewId,
            @RequestBody Review review) {
        
        review.setId(reviewId);
        // 设置状态为待审核
        review.setStatus(0);
        
        return reviewService.updateReview(review);
    }

    /**
     * 删除评价（用户）
     * @param reviewId 评价ID
     * @return 结果
     */
    @DeleteMapping("/api/mall/reviews/{reviewId}")
    public Result<Boolean> deleteReview(@PathVariable Long reviewId) {
        return reviewService.deleteReview(reviewId);
    }

    /**
     * 调试接口 - 检查接口是否工作正常
     * @return 调试信息
     */
    @GetMapping("/api/mall/reviews/debug")
    public Result<String> debugEndpoint() {
        return Result.success("用户评价API正常工作中");
    }

    /**
     * 检查订单是否已评价（前端直接调用）
     * @param orderId 订单ID
     * @return 包含是否已评价和商品信息的数据
     */
    @GetMapping("/api/mall/reviews/order/{orderId}/check-reviewed")
    public Result<Map<String, Object>> checkOrderReviewed(@PathVariable Long orderId) {
        try {
            // 首先查询订单商品信息
            List<Map<String, Object>> orderItems = reviewService.getOrderItemReviewStatus(orderId).getData();
            
            // 检查所有商品是否都已评价
            boolean allReviewed = true;
            if (orderItems != null && !orderItems.isEmpty()) {
                for (Map<String, Object> item : orderItems) {
                    Boolean reviewed = (Boolean) item.get("reviewed");
                    if (reviewed == null || !reviewed) {
                        allReviewed = false;
                        break;
                    }
                }
            } else {
                allReviewed = false; // 如果没有商品，则视为未评价
            }
            
            // 构造返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderId);
            result.put("reviewed", allReviewed);
            result.put("items", orderItems);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("检查订单评价状态失败：" + e.getMessage());
        }
    }
}
