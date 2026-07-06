package com.example.xupt.mapper;

import com.example.xupt.pojo.Cart;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface CartMapper {

    /**
     * 添加商品到购物车
     * @param cart 购物车信息
     * @return 影响行数
     */
    @Insert("INSERT INTO cart(user_id, product_id, quantity) VALUES(#{userId}, #{productId}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Cart cart);

    /**
     * 更新购物车商品数量
     * @param cart 购物车信息
     * @return 影响行数
     */
    @Update("UPDATE cart SET quantity = #{quantity}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateQuantity(Cart cart);

    /**
     * 删除购物车商品
     * @param id 购物车ID
     * @return 影响行数
     */
    @Delete("DELETE FROM cart WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据用户ID和商品ID查询购物车信息
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 购物车信息
     */
    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    Cart findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 根据用户ID查询购物车列表（带分页）
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 购物车列表
     */
    @Select("SELECT c.*, p.name, p.description, p.price, p.stock, p.image_url, p.category_id, p.status as product_status " +
            "FROM cart c " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} " +
            "ORDER BY c.created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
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
    List<Cart> findByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计用户购物车商品总数
     * @param userId 用户ID
     * @return 购物车商品总数
     */
    @Select("SELECT COUNT(*) FROM cart WHERE user_id = #{userId}")
    int countByUserId(Long userId);
    
    /**
     * 查询购物车商品详情
     * @param id 购物车ID
     * @return 购物车商品详情
     */
    @Select("SELECT c.*, p.name, p.description, p.price, p.stock, p.image_url, p.category_id, p.status as product_status " +
            "FROM cart c " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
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
    Cart findById(Long id);
    
    /**
     * 清空用户购物车
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM cart WHERE user_id = #{userId}")
    int clearCart(Long userId);
    
    /**
     * 根据ID列表查询购物车商品
     * @param userId 用户ID
     * @param cartIds 购物车ID列表
     * @return 购物车商品列表
     */
    @Select("<script>" +
            "SELECT c.*, p.name, p.description, p.price, p.stock, p.image_url, p.category_id, p.status as product_status " +
            "FROM cart c " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} " +
            "AND c.id IN " +
            "<foreach item='item' collection='cartIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            "ORDER BY c.created_at DESC" +
            "</script>")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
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
    List<Cart> findByIds(@Param("userId") Long userId, @Param("cartIds") List<Long> cartIds);
} 