package com.example.xupt.service.impl;

import com.example.xupt.mapper.FavoriteMapper;
import com.example.xupt.mapper.OrderMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.pojo.Favorite;
import com.example.xupt.pojo.Order;
import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.RecommendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 * 基于协同过滤算法的个性化推荐系统
 */
@Service
public class RecommendServiceImpl implements RecommendService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecommendServiceImpl.class);

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Autowired
    private ProductMapper productMapper;

    /**
     * 计算用户相似度矩阵
     * @return 用户相似度矩阵
     */
    private Map<Long, Map<Long, Double>> calculateUserSimilarity() {
        // 构建用户-商品行为矩阵
        Map<Long, Set<Long>> userProductMap = new HashMap<>();
        
        // 获取所有已完成订单(状态为3表示已完成)
        List<Order> orders = orderMapper.selectByUserIdAndStatus(null, 3);
        
        // 获取所有有效收藏（状态为1表示收藏）
        List<Favorite> favorites = favoriteMapper.findAllActive();
        
        // 构建用户-商品映射，购买行为权重为2，收藏行为权重为1
        for (Order order : orders) {
            Set<Long> products = userProductMap.computeIfAbsent(order.getUserId(), k -> new HashSet<>());
            products.add(order.getProductId());
            products.add(order.getProductId()); // 添加两次表示更高权重
        }
        
        for (Favorite favorite : favorites) {
            userProductMap.computeIfAbsent(favorite.getUserId(), k -> new HashSet<>())
                        .add(favorite.getProductId());
        }

        // 计算用户相似度
        Map<Long, Map<Long, Double>> similarityMatrix = new HashMap<>();
        List<Long> userIds = new ArrayList<>(userProductMap.keySet());

        for (int i = 0; i < userIds.size(); i++) {
            Long user1 = userIds.get(i);
            Map<Long, Double> userSimilarities = new HashMap<>();
            similarityMatrix.put(user1, userSimilarities);

            for (int j = i + 1; j < userIds.size(); j++) {
                Long user2 = userIds.get(j);
                double similarity = calculateCosineSimilarity(
                    userProductMap.get(user1), 
                    userProductMap.get(user2)
                );
                userSimilarities.put(user2, similarity);
                similarityMatrix.computeIfAbsent(user2, k -> new HashMap<>())
                              .put(user1, similarity);
            }
        }

        return similarityMatrix;
    }

    /**
     * 计算两个集合的余弦相似度
     * @param set1 集合1
     * @param set2 集合2
     * @return 余弦相似度
     */
    private double calculateCosineSimilarity(Set<Long> set1, Set<Long> set2) {
        if (set1 == null || set2 == null || set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }

        // 计算交集
        Set<Long> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        // 添加最小阈值
        if (intersection.isEmpty()) {
            return 0.0;
        }

        // 计算余弦相似度
        double similarity = intersection.size() / Math.sqrt(set1.size() * set2.size());
        LOGGER.debug("计算相似度: set1={}, set2={}, similarity={}", set1, set2, similarity);
        return similarity;
    }

    @Override
    public Result<?> generateRecommendations(Long userId) {
        try {
            // 获取用户的订单和收藏数据
            List<Order> userOrders = orderMapper.selectByUserIdAndStatus(userId, 3); // 已完成的订单
            
            // 由于接口限制，需要分页获取收藏
            int offset = 0;
            int limit = 100; // 假设每页100条
            List<Favorite> userFavorites = favoriteMapper.findByUserId(userId, offset, limit);

            // 获取用户的商品集合
            Set<Long> userProducts = new HashSet<>();
            userOrders.forEach(order -> userProducts.add(order.getProductId()));
            userFavorites.forEach(favorite -> userProducts.add(favorite.getProductId()));

            if (userProducts.isEmpty()) {
                LOGGER.warn("用户 {} 没有任何订单或收藏记录", userId);
            }

            // 获取用户相似度矩阵
            Map<Long, Map<Long, Double>> similarityMatrix = calculateUserSimilarity();

            // 获取相似用户
            Map<Long, Double> similarUsers = new HashMap<>();
            if (similarityMatrix.containsKey(userId)) {
                similarUsers.putAll(similarityMatrix.get(userId));
            }
            
            // 遍历所有用户，检查是否有与当前用户的相似度记录
            for (Map.Entry<Long, Map<Long, Double>> entry : similarityMatrix.entrySet()) {
                if (entry.getValue().containsKey(userId)) {
                    similarUsers.put(entry.getKey(), entry.getValue().get(userId));
                }
            }

            // 动态调整相似度阈值
            double similarityThreshold;
            if (userProducts.size() < 3) { // 新用户
                similarityThreshold = 0.2;
            } else if (userProducts.size() > 10) { // 活跃用户
                similarityThreshold = 0.4;
            } else {
                similarityThreshold = 0.3;
            }

            // 过滤和排序相似用户
            similarUsers = similarUsers.entrySet()
                .stream()
                .filter(entry -> entry.getValue() >= similarityThreshold)
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            // 收集推荐商品及其得分
            Map<Long, Double> productScores = new HashMap<>();
            for (Map.Entry<Long, Double> entry : similarUsers.entrySet()) {
                Long similarUserId = entry.getKey();
                double similarity = entry.getValue();

                // 获取相似用户的订单和收藏
                List<Order> similarUserOrders = orderMapper.selectByUserIdAndStatus(similarUserId, 3);
                List<Favorite> similarUserFavorites = favoriteMapper.findByUserId(similarUserId, 0, 100);

                // 计算推荐分数（订单权重2，收藏权重1）
                for (Order order : similarUserOrders) {
                    if (!userProducts.contains(order.getProductId())) {
                        // 添加一些随机因素，让每次刷新结果不同
                        double randomFactor = 0.7 + Math.random() * 0.6; // 随机因子 0.7 ~ 1.3
                        productScores.merge(order.getProductId(), similarity * 2 * randomFactor, Double::sum);
                    }
                }
                
                for (Favorite favorite : similarUserFavorites) {
                    if (!userProducts.contains(favorite.getProductId())) {
                        // 添加一些随机因素，让每次刷新结果不同
                        double randomFactor = 0.7 + Math.random() * 0.6; // 随机因子 0.7 ~ 1.3
                        productScores.merge(favorite.getProductId(), similarity * randomFactor, Double::sum);
                    }
                }
            }

            List<Product> recommendations;
            if (productScores.isEmpty()) {
                LOGGER.info("没有找到相似用户，使用基于销量的推荐");
                Map<String, Object> params = new HashMap<>();
                params.put("status", 1); // 只推荐上架商品
                recommendations = productMapper.selectTopSellingProducts(20); // 获取更多商品，以便随机选择
                
                // 随机选择12个商品
                if (recommendations.size() > 12) {
                    Collections.shuffle(recommendations);
                    recommendations = recommendations.subList(0, 12);
                }
            } else {
                List<Map.Entry<Long, Double>> sortedProducts = new ArrayList<>(productScores.entrySet());
                // 随机排序具有相似分数的商品
                sortedProducts.sort((e1, e2) -> {
                    int mainCompare = e2.getValue().compareTo(e1.getValue());
                    // 如果分数非常接近(差值小于0.1)，则添加随机性
                    if (Math.abs(e2.getValue() - e1.getValue()) < 0.1) {
                        return (int) Math.signum(Math.random() - 0.5);
                    }
                    return mainCompare;
                });

                // 获取更多推荐，以便随机选择
                int recommendLimit = Math.min(sortedProducts.size(), 30);
                List<Long> recommendedIds = sortedProducts.stream()
                    .limit(recommendLimit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

                // 获取推荐商品详情
                List<Product> candidateProducts = new ArrayList<>();
                for (Long productId : recommendedIds) {
                    Product product = productMapper.selectProductById(productId);
                    if (product != null && product.getStatus() == 1) { // 只推荐上架商品
                        candidateProducts.add(product);
                    }
                }
                
                // 随机选择12个商品
                if (candidateProducts.size() > 12) {
                    Collections.shuffle(candidateProducts);
                    recommendations = candidateProducts.subList(0, 12);
                } else {
                    recommendations = candidateProducts;
                }

                // 如果推荐商品不足12个，用热门商品补齐
                if (recommendations.size() < 12) {
                    int remaining = 12 - recommendations.size();
                    Set<Long> existingIds = recommendations.stream()
                        .map(Product::getId)
                        .collect(Collectors.toSet());
                    
                    List<Product> popularProducts = productMapper.selectTopSellingProducts(remaining * 3);
                    Collections.shuffle(popularProducts);
                    
                    for (Product product : popularProducts) {
                        if (!existingIds.contains(product.getId()) && recommendations.size() < 12) {
                            recommendations.add(product);
                        }
                    }
                }
            }

            return Result.success(recommendations);
        } catch (Exception e) {
            LOGGER.error("生成推荐失败: {}", e.getMessage(), e);
            return Result.error("生成推荐失败: " + e.getMessage());
        }
    }

    @Override
    public void updateRecommendations() {
        try {
            // 获取所有用户ID
            Set<Long> userIds = new HashSet<>();
            
            // 从订单中获取用户ID
            List<Order> orders = orderMapper.selectByUserIdAndStatus(null, null);
            orders.forEach(order -> userIds.add(order.getUserId()));
            
            // 也可以从其他表获取更多用户ID
            
            // 为每个用户生成推荐
            for (Long userId : userIds) {
                generateRecommendations(userId);
            }

            LOGGER.info("成功更新所有用户推荐");
        } catch (Exception e) {
            LOGGER.error("更新推荐失败: {}", e.getMessage(), e);
        }
    }
} 