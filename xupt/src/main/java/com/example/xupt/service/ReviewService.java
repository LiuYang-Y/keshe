package com.example.xupt.service;

import com.example.xupt.pojo.Review;
import com.example.xupt.pojo.ReviewStatsDTO;
import com.example.xupt.pojo.Result;

import java.util.List;
import java.util.Map;

/**
 * 评价服务接口
 */
public interface ReviewService {
    
    /**
     * 获取评价列表
     * @param params 查询参数
     * @return 结果
     */
    Result<Map<String, Object>> getAllReviews(Map<String, Object> params);
    
    /**
     * 获取评价详情
     * @param id 评价ID
     * @return 结果
     */
    Result<Review> getReviewById(Long id);
    
    /**
     * 更新评价状态
     * @param id 评价ID
     * @param status 状态
     * @return 结果
     */
    Result<Boolean> updateReviewStatus(Long id, Integer status);
    
    /**
     * 删除评价
     * @param id 评价ID
     * @return 结果
     */
    Result<Boolean> deleteReview(Long id);
    
    /**
     * 批量更新评价状态
     * @param ids ID列表
     * @param status 状态
     * @return 结果
     */
    Result<Boolean> batchUpdateStatus(List<Long> ids, Integer status);
    
    /**
     * 批量删除评价
     * @param ids ID列表
     * @return 结果
     */
    Result<Boolean> batchDeleteReviews(List<Long> ids);
    
    /**
     * 获取评价统计数据
     * @return 结果
     */
    Result<ReviewStatsDTO> getReviewStats();
    
    /**
     * 保存评价
     * @param review 评价信息
     * @return 结果
     */
    Result<Boolean> saveReview(Review review);
    
    /**
     * 更新评价信息
     * @param review 评价信息
     * @return 结果
     */
    Result<Boolean> updateReview(Review review);
    
    /**
     * 获取订单商品的评价状态
     * @param orderId 订单ID
     * @return 结果
     */
    Result<List<Map<String, Object>>> getOrderItemReviewStatus(Long orderId);
    
    /**
     * 检查订单是否全部已评价完成
     * @param orderId 订单ID
     * @return 如果全部评价完成返回true，否则返回false
     */
    Result<Boolean> isOrderFullyReviewed(Long orderId);
    
    /**
     * 检查用户是否已评价某订单中的商品
     * @param userId 用户ID
     * @param productId 商品ID
     * @param orderId 订单ID
     * @return 如果已评价返回true，否则返回false
     */
    Result<Boolean> checkUserProductOrderReview(Long userId, Long productId, Long orderId);
} 