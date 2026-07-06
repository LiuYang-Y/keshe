package com.example.xupt.service.impl;

import com.example.xupt.mapper.CategoryMapper;
import com.example.xupt.pojo.Category;
import com.example.xupt.service.CategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {
    
    @Resource
    private CategoryMapper categoryMapper;
    
    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.findAllCategories();
    }
    
    @Override
    public PageInfo<Category> getCategoryList(Map<String, Object> params) {
        // 获取分页参数
        Integer page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        
        // 设置分页
        PageHelper.startPage(page, pageSize);
        
        // 执行查询
        List<Category> categoryList = categoryMapper.findCategoryList(params);
        
        // 返回PageInfo对象
        return new PageInfo<>(categoryList);
    }
    
    @Override
    public Map<String, Integer> getCategoryStats() {
        Map<String, Integer> stats = new HashMap<>();
        
        // 统计总数
        stats.put("total", categoryMapper.countCategories());
        
        // 获取所有分类
        List<Category> categories = categoryMapper.findAllCategories();
        
        // 为每个分类统计商品数量
        for (Category category : categories) {
            // 查询每个分类的商品数量
            int productCount = categoryMapper.countProductsByCategory(category.getId());
            // 使用分类名称作为key
            stats.put(category.getName(), productCount);
        }
        
        return stats;
    }
    
    @Override
    public void addCategory(Category category) {
        // 检查名称是否已存在
        Category existingCategory = categoryMapper.findByName(category.getName());
        if (existingCategory != null) {
            throw new RuntimeException("分类名称已存在");
        }
        
        // 插入数据
        categoryMapper.insert(category);
    }
    
    @Override
    public void updateCategory(Long id, Category category) {
        // 检查分类是否存在
        Category existingCategory = categoryMapper.findById(id);
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 如果名称有变更，检查是否已存在
        if (category.getName() != null && !category.getName().equals(existingCategory.getName())) {
            Category nameCategory = categoryMapper.findByName(category.getName());
            if (nameCategory != null && !nameCategory.getId().equals(id)) {
                throw new RuntimeException("分类名称已被使用");
            }
        }
        
        // 设置ID
        category.setId(id);
        
        // 更新分类信息
        categoryMapper.updateCategory(category);
    }
    
    @Override
    public void deleteCategory(Long id) {
        // 检查分类是否存在
        Category existingCategory = categoryMapper.findById(id);
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 删除分类
        categoryMapper.deleteCategory(id);
    }
} 