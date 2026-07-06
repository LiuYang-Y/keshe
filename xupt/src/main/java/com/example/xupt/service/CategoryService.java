package com.example.xupt.service;

import com.example.xupt.pojo.Category;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * 分类服务接口
 */
public interface CategoryService {
    
    /**
     * 获取所有分类列表（用于选择）
     * @return 分类列表
     */
    List<Category> getAllCategories();
    
    /**
     * 分页查询分类列表
     * @param params 查询参数 (page, pageSize, keyword)
     * @return 分页分类信息
     */
    PageInfo<Category> getCategoryList(Map<String, Object> params);
    
    /**
     * 获取分类统计数据
     * @return 包含总数的Map
     */
    Map<String, Integer> getCategoryStats();
    
    /**
     * 添加分类
     * @param category 分类信息
     */
    void addCategory(Category category);
    
    /**
     * 更新分类信息
     * @param id 分类ID
     * @param category 分类信息
     */
    void updateCategory(Long id, Category category);
    
    /**
     * 删除分类
     * @param id 分类ID
     */
    void deleteCategory(Long id);
} 