package com.example.xupt.mapper;

import com.example.xupt.pojo.Product;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProductMapper {
    
    @Select({
        "<script>",
        "SELECT * FROM product",
        "WHERE 1=1",
        "<if test='name != null and name != \"\"'>",
        "  AND name LIKE CONCAT('%', #{name}, '%')",
        "</if>",
        "<if test='categoryId != null'>",
        "  AND category_id = #{categoryId}",
        "</if>",
        "<if test='status != null'>",
        "  AND status = #{status}",
        "</if>",
        "ORDER BY id ASC",
        "</script>"
    })
    List<Product> selectProductList(Map<String, Object> params);

    @Select("SELECT * FROM product WHERE id = #{id}")
    Product selectProductById(Long id);
    
    @Insert("INSERT INTO product(name, description, price, stock, category_id, image_url, sales_count, status, created_at, updated_at, predicted_price) " +
           "VALUES(#{name}, #{description}, #{price}, #{stock}, #{categoryId}, #{imageUrl}, #{salesCount}, #{status}, NOW(), NOW(), #{predictedPrice})")
    int insertProduct(Product product);
    
    @Update("UPDATE product SET name=#{name}, description=#{description}, price=#{price}, " +
            "stock=#{stock}, category_id=#{categoryId}, image_url=#{imageUrl}, " +
            "status=#{status}, updated_at=NOW(), predicted_price=#{predictedPrice} " +
            "WHERE id=#{id}")
    int updateProduct(Product product);
    
    @Delete("DELETE FROM product WHERE id = #{id}")
    int deleteProduct(Long id);
    
    @Update("UPDATE product SET status = #{status}, updated_at=NOW() WHERE id = #{id}")
    int updateProductStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Select("SELECT " +
            "COUNT(*) as total, " +
            "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as activeCount, " +
            "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as inactiveCount, " +
            "SUM(sales_count) as totalSales " +
            "FROM product")
    Map<String, Object> selectProductStats();
    
    @Select("SELECT * FROM product WHERE status = 1 ORDER BY sales_count DESC LIMIT #{limit}")
    List<Product> selectTopSellingProducts(@Param("limit") Integer limit);
    
    @Update("UPDATE product SET stock = #{stock}, updated_at=NOW() WHERE id = #{id}")
    int updateProductStock(@Param("id") Long id, @Param("stock") Integer stock);
    
    @Update("UPDATE product SET sales_count = #{salesCount}, updated_at=NOW() WHERE id = #{id}")
    int updateProductSalesCount(@Param("id") Long id, @Param("salesCount") Integer salesCount);
    
    @Select("SELECT * FROM product WHERE category_id = #{categoryId}")
    List<Product> selectProductsByCategory(Long categoryId);
    
    @Select("SELECT * FROM product WHERE name LIKE CONCAT('%', #{name}, '%')")
    List<Product> selectProductsByName(String name);
    
    @Insert("INSERT INTO `order`(user_id, total_price, status, last_status, product_id, quantity, price, created_at, updated_at, recv_address, recv_phone) " +
           "VALUES(#{userId}, #{totalPrice}, #{status}, #{lastStatus}, #{productId}, #{quantity}, #{price}, NOW(), NOW(), #{recvAddress}, #{recvPhone})")
    int insertOrder(Map<String, Object> orderParams);
    
    @Select("SELECT * FROM product WHERE id = #{id} FOR UPDATE")
    Product selectByIdForUpdate(Long id);

    /**
     * 减少商品库存
     * @param id 商品ID
     * @param quantity 减少数量
     * @return 影响行数
     */
    @Update("UPDATE product SET stock = stock - #{quantity}, sales_count = sales_count + #{quantity}, updated_at = NOW() WHERE id = #{id} AND stock >= #{quantity}")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 增加商品库存
     * @param id 商品ID
     * @param quantity 增加数量
     * @return 影响行数
     */
    @Update("UPDATE product SET stock = stock + #{quantity}, updated_at = NOW() WHERE id = #{id}")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 增加商品销量
     * @param id 商品ID
     * @param quantity 增加数量
     * @return 影响行数
     */
    @Update("UPDATE product SET sales_count = sales_count + #{quantity}, updated_at = NOW() WHERE id = #{id}")
    int increaseSales(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 减少商品销量
     * @param id 商品ID
     * @param quantity 减少数量
     * @return 影响行数
     */
    @Update("UPDATE product SET sales_count = sales_count - #{quantity}, updated_at = NOW() WHERE id = #{id} AND sales_count >= #{quantity}")
    int decreaseSales(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Select("SELECT * FROM product WHERE status = 1 ORDER BY id DESC LIMIT #{offset}, #{limit}")
    List<Product> selectList(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    @Select("SELECT COUNT(*) FROM product WHERE status = 1")
    Long countProducts();
    
    @Select("SELECT * FROM product WHERE category_id = #{categoryId} AND status = 1 ORDER BY id DESC LIMIT #{offset}, #{limit}")
    List<Product> selectByCategoryId(@Param("categoryId") Long categoryId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    @Select("SELECT COUNT(*) FROM product WHERE category_id = #{categoryId} AND status = 1")
    Long countByCategoryId(Long categoryId);
}
