package com.example.xupt.mapper;

import com.example.xupt.pojo.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 分类Mapper接口
 */
@Mapper
public interface CategoryMapper {
    
    /**
     * 查询所有分类列表
     */
    @Select("SELECT * FROM category ORDER BY id DESC")
    List<Category> findAllCategories();
    
    /**
     * 根据条件查询分类列表
     */
    @Select("<script>" +
            "SELECT * FROM category " +
            "<where>" +
            "   <if test='keyword != null and keyword != \"\"'>" +
            "       name LIKE CONCAT('%', #{keyword}, '%') " +
            "   </if>" +
            "</where>" +
            "ORDER BY id DESC" +
            "</script>")
    List<Category> findCategoryList(Map<String, Object> params);
    
    /**
     * 根据ID查询分类
     */
    @Select("SELECT * FROM category WHERE id = #{id}")
    Category findById(Long id);
    
    /**
     * 根据名称查询分类
     */
    @Select("SELECT * FROM category WHERE name = #{name}")
    Category findByName(String name);
    
    /**
     * 插入分类
     */
    @Insert("INSERT INTO category(name, description, created_at, updated_at) " +
            "VALUES(#{name}, #{description}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Category category);
    
    /**
     * 更新分类
     */
    @Update("<script>" +
            "UPDATE category " +
            "<set>" +
            "   <if test='name != null'>name = #{name},</if>" +
            "   <if test='description != null'>description = #{description},</if>" +
            "   updated_at = NOW()" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    void updateCategory(Category category);
    
    /**
     * 删除分类
     */
    @Delete("DELETE FROM category WHERE id = #{id}")
    void deleteCategory(Long id);
    
    /**
     * 统计分类总数
     */
    @Select("SELECT COUNT(*) FROM category")
    int countCategories();

    @Select("SELECT EXISTS(SELECT 1 FROM category WHERE id = #{id})")
    boolean existsById(Long id);
    
    /**
     * 统计特定分类下的商品数量
     * @param categoryId 分类ID
     * @return 商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE category_id = #{categoryId}")
    int countProductsByCategory(Long categoryId);
} 