package com.example.xupt.mapper;

import com.example.xupt.pojo.Favorite;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 收藏功能Mapper接口
 */
@Mapper
public interface FavoriteMapper {

    /**
     * 添加收藏
     * @param favorite 收藏信息
     * @return 影响行数
     */
    @Insert("INSERT INTO favorite(user_id, product_id, status) VALUES(#{userId}, #{productId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Favorite favorite);

    /**
     * 更新收藏状态
     * @param favorite 收藏信息
     * @return 影响行数
     */
    @Update("UPDATE favorite SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE user_id = #{userId} AND product_id = #{productId}")
    int updateStatus(Favorite favorite);

    /**
     * 删除收藏
     * @param id 收藏ID
     * @return 影响行数
     */
    @Delete("DELETE FROM favorite WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据用户ID和商品ID查询收藏信息
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 收藏信息
     */
    @Select("SELECT * FROM favorite WHERE user_id = #{userId} AND product_id = #{productId}")
    Favorite findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 根据用户ID查询收藏列表（带分页）
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 收藏列表
     */
    @Select("SELECT f.*, p.name, p.description, p.price, p.stock, p.image_url, p.category_id, p.status as product_status " +
            "FROM favorite f " +
            "LEFT JOIN product p ON f.product_id = p.id " +
            "WHERE f.user_id = #{userId} AND f.status = 1 " +
            "ORDER BY f.created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at"),
            @Result(property = "product.id", column = "product_id"),
            @Result(property = "product.name", column = "name"),
            @Result(property = "product.description", column = "description"),
            @Result(property = "product.price", column = "price"),
            @Result(property = "product.stock", column = "stock"),
            @Result(property = "product.imageUrl", column = "image_url"),
            @Result(property = "product.categoryId", column = "category_id"),
            @Result(property = "product.status", column = "product_status")
    })
    List<Favorite> findByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计用户收藏总数
     * @param userId 用户ID
     * @return 收藏总数
     */
    @Select("SELECT COUNT(*) FROM favorite WHERE user_id = #{userId} AND status = 1")
    int countByUserId(Long userId);
    
    /**
     * 获取所有有效的收藏记录
     * @return 收藏列表
     */
    @Select("SELECT * FROM favorite WHERE status = 1")
    List<Favorite> findAllActive();
} 