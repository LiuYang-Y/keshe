package com.example.xupt.controller;

import com.example.xupt.pojo.Category;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.CategoryService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类管理控制器
 */
@RestController
@RequestMapping("/category")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * 获取分类统计数据
     */
    @GetMapping("/stats")
    public Result getCategoryStats() {
        Map<String, Integer> stats = categoryService.getCategoryStats();
        return Result.success(stats);
    }
    
    /**
     * 获取所有分类
     */
    @GetMapping("/all")
    public Result getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }
    
    /**
     * 获取分类列表（分页）
     */
    @GetMapping("/list")
    public Result getCategoryList(@RequestParam(required = false) Integer page,
                                 @RequestParam(required = false) Integer pageSize,
                                 @RequestParam(required = false) String keyword) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("pageSize", pageSize);
        params.put("keyword", keyword);
        
        PageInfo<Category> pageInfo = categoryService.getCategoryList(params);
        return Result.success(pageInfo);
    }
    
    /**
     * 添加分类
     */
    @PostMapping("/add")
    public Result addCategory(@RequestBody Category category) {
        categoryService.addCategory(category);
        return Result.success("分类添加成功");
    }
    
    /**
     * 更新分类
     */
    @PostMapping("/update")
    public Result updateCategory(@RequestBody Category category) {
        categoryService.updateCategory(category.getId(), category);
        return Result.success("分类更新成功");
    }
    
    /**
     * 删除分类
     */
    @PostMapping("/delete")
    public Result deleteCategory(@RequestBody Map<String, Long> params) {
        Long id = params.get("id");
        categoryService.deleteCategory(id);
        return Result.success("分类删除成功");
    }
} 