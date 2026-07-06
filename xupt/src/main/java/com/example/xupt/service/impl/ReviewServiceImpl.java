package com.example.xupt.service.impl;

import com.example.xupt.mapper.ReviewMapper;
import com.example.xupt.pojo.Review;
import com.example.xupt.pojo.ReviewStatsDTO;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.OrderService;
import com.example.xupt.service.ReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价服务实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewServiceImpl.class);

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OrderService orderService;

    @Override
    public Result<Map<String, Object>> getAllReviews(Map<String, Object> params) {
        try {
            // 获取分页参数
            int page = 1;
            int limit = 10;
            
            if (params.get("page") != null && !params.get("page").toString().trim().isEmpty()) {
                try {
                    page = Integer.parseInt(params.get("page").toString());
                } catch (NumberFormatException e) {
                    // 使用默认值
                }
            }
            
            if (params.get("limit") != null && !params.get("limit").toString().trim().isEmpty()) {
                try {
                    limit = Integer.parseInt(params.get("limit").toString());
                } catch (NumberFormatException e) {
                    // 使用默认值
                }
            }
            
            // 计算偏移量
            int offset = (page - 1) * limit;
            
            // 获取筛选参数
            String content = params.get("content") != null ? params.get("content").toString() : null;
            String productName = params.get("productName") != null ? params.get("productName").toString() : null;
            
            // 安全解析评分参数
            Integer rating = null;
            if (params.get("rating") != null && !params.get("rating").toString().trim().isEmpty()) {
                try {
                    rating = Integer.parseInt(params.get("rating").toString());
                } catch (NumberFormatException e) {
                    // 忽略非法值
                }
            }
            
            // 安全解析状态参数
            Integer status = null;
            if (params.get("status") != null && !params.get("status").toString().trim().isEmpty()) {
                try {
                    status = Integer.parseInt(params.get("status").toString());
                } catch (NumberFormatException e) {
                    // 忽略非法值
                }
            }
            
            // 安全解析商品ID
            Long productId = null;
            if (params.get("productId") != null && !params.get("productId").toString().trim().isEmpty()) {
                try {
                    productId = Long.parseLong(params.get("productId").toString());
                } catch (NumberFormatException e) {
                    // 忽略非法值
                }
            }
            
            // 安全解析用户ID
            Long userId = null;
            if (params.get("userId") != null && !params.get("userId").toString().trim().isEmpty()) {
                try {
                    userId = Long.parseLong(params.get("userId").toString());
                } catch (NumberFormatException e) {
                    // 忽略非法值
                }
            }
            
            // 安全解析订单ID
            Long orderId = null;
            if (params.get("orderId") != null && !params.get("orderId").toString().trim().isEmpty()) {
                try {
                    orderId = Long.parseLong(params.get("orderId").toString());
                } catch (NumberFormatException e) {
                    // 忽略非法值
                }
            }
            
            // 查询评价列表
            List<Review> reviews = reviewMapper.findReviews(content, productName, rating, status, productId, userId, orderId, offset, limit);
            
            // 查询总数
            int total = reviewMapper.countReviews(content, productName, rating, status, productId, userId, orderId);
            
            // 封装结果
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("list", reviews);
            resultMap.put("total", total);
            
            return Result.success(resultMap);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取评价列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Review> getReviewById(Long id) {
        try {
            Review review = reviewMapper.findById(id);
            if (review == null) {
                return Result.error("评价不存在");
            }
            return Result.success(review);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取评价详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> updateReviewStatus(Long id, Integer status) {
        try {
            // 检查评价是否存在
            Review review = reviewMapper.findById(id);
            if (review == null) {
                return Result.error("评价不存在");
            }
            
            // 检查状态值是否合法
            if (status < 0 || status > 2) {
                return Result.error("无效的状态值");
            }
            
            // 更新状态
            int rows = reviewMapper.updateStatus(id, status);
            
            return rows > 0 ? Result.success(true) : Result.error("更新评价状态失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新评价状态失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> deleteReview(Long id) {
        try {
            // 检查评价是否存在
            Review review = reviewMapper.findById(id);
            if (review == null) {
                return Result.error("评价不存在");
            }
            
            // 删除评价
            int rows = reviewMapper.deleteById(id);
            
            return rows > 0 ? Result.success(true) : Result.error("删除评价失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除评价失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> batchUpdateStatus(List<Long> ids, Integer status) {
        try {
            // 检查状态值是否合法
            if (status < 0 || status > 2) {
                return Result.error("无效的状态值");
            }
            
            // 检查ID列表是否为空
            if (ids == null || ids.isEmpty()) {
                return Result.error("ID列表不能为空");
            }
            
            // 批量更新状态
            int rows = reviewMapper.batchUpdateStatus(ids, status);
            
            return rows > 0 ? Result.success(true) : Result.error("批量更新评价状态失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量更新评价状态失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> batchDeleteReviews(List<Long> ids) {
        try {
            // 检查ID列表是否为空
            if (ids == null || ids.isEmpty()) {
                return Result.error("ID列表不能为空");
            }
            
            // 批量删除评价
            int rows = reviewMapper.batchDelete(ids);
            
            return rows > 0 ? Result.success(true) : Result.error("批量删除评价失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除评价失败：" + e.getMessage());
        }
    }

    @Override
    public Result<ReviewStatsDTO> getReviewStats() {
        try {
            // 获取评价统计数据
            ReviewStatsDTO stats = reviewMapper.getReviewStats();
            
            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取评价统计数据失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Boolean> saveReview(Review review) {
        try {
            // 检查参数
            if (review.getUserId() == null || review.getProductId() == null || review.getRating() == null) {
                return Result.error("用户ID、商品ID和评分不能为空");
            }
            
            // 检查orderId是否存在
            if (review.getOrderId() == null) {
                return Result.error("订单ID不能为空");
            }
            
            // 评分检查
            if (review.getRating() < 1 || review.getRating() > 5) {
                return Result.error("评分必须在1到5之间");
            }
            
            // 检查是否已评价过该订单商品
            Long existingReviewId = reviewMapper.checkUserProductOrderReview(
                    review.getUserId(), review.getProductId(), review.getOrderId());
            
            if (existingReviewId != null) {
                return Result.error("您已经评价过该商品，不能重复评价");
            }
            
            // 插入评价
            int rows = reviewMapper.insertReview(review);
            
            if (rows > 0) {
                // 尝试更新订单评价状态
                try {
                    // 注入OrderService并调用更新方法
                    orderService.updateOrderReviewStatus(review.getOrderId(), true);
                } catch (Exception e) {
                    // 记录日志但不影响评价保存结果
                    logger.error("更新订单评价状态失败", e);
                }
                
                return Result.success(true);
            } else {
                return Result.error("添加评价失败");
            }
        } catch (Exception e) {
            logger.error("保存评价时发生异常", e);
            return Result.error("保存评价失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Boolean> updateReview(Review review) {
        try {
            // 检查评价是否存在
            Review existingReview = reviewMapper.findById(review.getId());
            if (existingReview == null) {
                return Result.error("评价不存在");
            }
            
            // 检查评分范围
            if (review.getRating() != null && (review.getRating() < 1 || review.getRating() > 5)) {
                return Result.error("评分必须在1-5星之间");
            }
            
            // 更新评价
            int rows = reviewMapper.updateReview(review);
            
            return rows > 0 ? Result.success(true) : Result.error("更新评价失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新评价失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getOrderItemReviewStatus(Long orderId) {
        try {
            if (orderId == null) {
                return Result.error("订单ID不能为空");
            }
            
            // 获取订单商品评价状态
            try {
                List<Map<String, Object>> statusList = reviewMapper.getOrderItemReviewStatus(orderId);
                
                // 如果为空，返回空列表而不是null
                if (statusList == null) {
                    statusList = new ArrayList<>();
                }
                
                return Result.success(statusList);
            } catch (Exception e) {
                // 如果SQL查询出错，返回空列表
                e.printStackTrace();
                List<Map<String, Object>> emptyList = new ArrayList<>();
                return Result.success(emptyList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单商品评价状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> isOrderFullyReviewed(Long orderId) {
        try {
            if (orderId == null) {
                return Result.error("订单ID不能为空");
            }
            
            // 获取订单商品评价状态
            List<Map<String, Object>> statusList = reviewMapper.getOrderItemReviewStatus(orderId);
            
            // 如果为空，说明订单不存在或没有商品，返回true（不需要评价）
            if (statusList == null || statusList.isEmpty()) {
                return Result.success(true);
            }
            
            // 检查是否全部已评价
            boolean allReviewed = true;
            for (Map<String, Object> status : statusList) {
                Boolean reviewed = (Boolean) status.get("reviewed");
                if (reviewed == null || !reviewed) {
                    allReviewed = false;
                    break;
                }
            }
            
            return Result.success(allReviewed);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查订单评价状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Boolean> checkUserProductOrderReview(Long userId, Long productId, Long orderId) {
        try {
            // 参数验证
            if (userId == null || productId == null || orderId == null) {
                return Result.error("用户ID、商品ID和订单ID都不能为空");
            }
            
            // 查询是否存在评价
            Long reviewId = reviewMapper.checkUserProductOrderReview(userId, productId, orderId);
            
            // 返回是否已评价
            return Result.success(reviewId != null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查评价状态失败：" + e.getMessage());
        }
    }
} 