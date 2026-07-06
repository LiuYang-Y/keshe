package com.example.xupt.service;

import com.example.xupt.pojo.Product;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Map;

public interface ProductService {
    // 获取商品列表（分页）
    PageInfo<Product> getProductList(Map<String, Object> params);
    
    // 获取商品详情
    Product getProductById(Long id);
    
    // 添加商品
    void addProduct(Product product);
    
    // 更新商品
    void updateProduct(Product product);
    
    // 删除商品
    void deleteProduct(Long id);
    
    // 更新商品状态
    void updateProductStatus(Long id, Integer status);
    
    // 获取商品统计数据
    Map<String, Object> getProductStats();
    
    // 获取热销商品
    List<Product> getTopSellingProducts(Integer limit);
    
    // 更新商品库存
    void updateProductStock(Long id, Integer stock);
    
    // 根据分类获取商品
    List<Product> getProductsByCategory(Long categoryId);
    
    // 根据名称搜索商品
    List<Product> searchProductsByName(String name);

    // 验证分类是否存在
    boolean validateCategory(Long categoryId);
} 