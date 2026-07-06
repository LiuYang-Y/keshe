package com.example.xupt.mapper;

import com.example.xupt.pojo.Review;
import com.example.xupt.pojo.ReviewStatsDTO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 评价数据访问接口
 */
@Mapper
public interface ReviewMapper {
    
    /**
     * 获取所有评价(带分页和筛选)
     * @param content 评价内容
     * @param productName 商品名称
     * @param rating 评分
     * @param status 状态
     * @param offset 偏移量
     * @param limit 条数
     * @return 评价列表
     */
    @Select({
        "<script>",
        "SELECT r.*, u.username, p.name as product_name",
        "FROM review r",
        "LEFT JOIN user u ON r.user_id = u.id",
        "LEFT JOIN product p ON r.product_id = p.id",
        "WHERE 1=1",
        "<if test='content != null and content != \"\"'>",
        "  AND r.content LIKE CONCAT('%', #{content}, '%')",
        "</if>",
        "<if test='productName != null and productName != \"\"'>",
        "  AND p.name LIKE CONCAT('%', #{productName}, '%')",
        "</if>",
        "<if test='rating != null'>",
        "  AND r.rating = #{rating}",
        "</if>",
        "<if test='status != null'>",
        "  AND r.status = #{status}",
        "</if>",
        "<if test='productId != null'>",
        "  AND r.product_id = #{productId}",
        "</if>",
        "<if test='userId != null'>",
        "  AND r.user_id = #{userId}",
        "</if>",
        "<if test='orderId != null'>",
        "  AND r.order_id = #{orderId}",
        "</if>",
        "ORDER BY r.created_at DESC",
        "LIMIT #{offset}, #{limit}",
        "</script>"
    })
    List<Review> findReviews(String content, String productName, Integer rating, Integer status, Long productId, Long userId, Long orderId, int offset, int limit);
    
    /**
     * 获取符合条件的评价总数
     * @param content 评价内容
     * @param productName 商品名称
     * @param rating 评分
     * @param status 状态
     * @return 评价总数
     */
    @Select({
        "<script>",
        "SELECT COUNT(*)",
        "FROM review r",
        "LEFT JOIN user u ON r.user_id = u.id",
        "LEFT JOIN product p ON r.product_id = p.id",
        "WHERE 1=1",
        "<if test='content != null and content != \"\"'>",
        "  AND r.content LIKE CONCAT('%', #{content}, '%')",
        "</if>",
        "<if test='productName != null and productName != \"\"'>",
        "  AND p.name LIKE CONCAT('%', #{productName}, '%')",
        "</if>",
        "<if test='rating != null'>",
        "  AND r.rating = #{rating}",
        "</if>",
        "<if test='status != null'>",
        "  AND r.status = #{status}",
        "</if>",
        "<if test='productId != null'>",
        "  AND r.product_id = #{productId}",
        "</if>",
        "<if test='userId != null'>",
        "  AND r.user_id = #{userId}",
        "</if>",
        "<if test='orderId != null'>",
        "  AND r.order_id = #{orderId}",
        "</if>",
        "</script>"
    })
    int countReviews(String content, String productName, Integer rating, Integer status, Long productId, Long userId, Long orderId);
    
    /**
     * 根据ID获取评价
     * @param id 评价ID
     * @return 评价信息
     */
    @Select("SELECT r.*, u.username, p.name as product_name " + 
            "FROM review r " + 
            "LEFT JOIN user u ON r.user_id = u.id " + 
            "LEFT JOIN product p ON r.product_id = p.id " + 
            "WHERE r.id = #{id}")
    Review findById(Long id);
    
    /**
     * 更新评价状态
     * @param id 评价ID
     * @param status 状态
     * @return 影响的行数
     */
    @Update("UPDATE review SET status = #{status} WHERE id = #{id}")
    int updateStatus(Long id, Integer status);
    
    /**
     * 删除评价
     * @param id 评价ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM review WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * 批量更新评价状态
     * @param ids ID列表
     * @param status 状态
     * @return 影响的行数
     */
    @Update({
        "<script>",
        "UPDATE review SET status = #{status} WHERE id IN",
        "<foreach collection='ids' item='id' open='(' separator=',' close=')'>",
        "#{id}",
        "</foreach>",
        "</script>"
    })
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
    
    /**
     * 批量删除评价
     * @param ids ID列表
     * @return 影响的行数
     */
    @Delete({
        "<script>",
        "DELETE FROM review WHERE id IN",
        "<foreach collection='ids' item='id' open='(' separator=',' close=')'>",
        "#{id}",
        "</foreach>",
        "</script>"
    })
    int batchDelete(@Param("ids") List<Long> ids);
    
    /**
     * 获取评价统计数据
     * @return 评价统计数据
     */
    @Select({
        "SELECT",
        "  COUNT(*) AS totalReviews,",
        "  SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS pendingReviews,",
        "  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS approvedReviews,",
        "  SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) AS rejectedReviews,",
        "  IFNULL(AVG(rating), 0) AS avgRating",
        "FROM review"
    })
    ReviewStatsDTO getReviewStats();
    
    /**
     * 插入评价
     * @param review
     * @return 影响的行数
     */
    @Insert("INSERT INTO review (user_id, product_id, order_id, rating, content, status, created_at) " +
            "VALUES (#{userId}, #{productId}, #{orderId}, #{rating}, #{content}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertReview(Review review);
    
    /**
     * 更新评价
     * @param review 评价信息
     * @return 影响的行数
     */
    @Update("UPDATE review SET rating = #{rating}, content = #{content}, status = #{status} " +
            "WHERE id = #{id}")
    int updateReview(Review review);
    
    /**
     * 检查用户是否已评价过某个订单中的商品
     * @param userId 用户ID
     * @param productId 商品ID
     * @param orderId 订单ID
     * @return 评价ID，如果不存在则为null
     */
    @Select("SELECT id FROM review " +
            "WHERE user_id = #{userId} AND product_id = #{productId} AND order_id = #{orderId}")
    Long checkUserProductOrderReview(Long userId, Long productId, Long orderId);
    
    /**
     * 获取订单中商品的评价状态
     * @param orderId 订单ID
     * @return 评价状态列表
     */
    @Select("SELECT p.id as product_id, p.name as product_name, " +
            "CASE WHEN r.id IS NULL THEN false ELSE true END AS reviewed, " +
            "IFNULL(r.rating, 0) AS rating, r.id AS review_id " +
            "FROM `order` o " +
            "JOIN product p ON o.product_id = p.id " +
            "LEFT JOIN review r ON p.id = r.product_id AND r.user_id = o.user_id AND r.order_id = o.id " +
            "WHERE o.id = #{orderId}")
    List<Map<String, Object>> getOrderItemReviewStatus(Long orderId);
} 