package com.example.xupt.service.impl;

import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.mapper.CategoryMapper;
import com.example.xupt.pojo.Product;
import com.example.xupt.service.ProductService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Override
    public PageInfo<Product> getProductList(Map<String, Object> params) {
        Integer pageNum = (Integer) params.get("page");
        Integer pageSize = (Integer) params.get("pageSize");
        if (pageNum != null && pageSize != null) {
            PageHelper.startPage(pageNum, pageSize);
        }
        List<Product> products = productMapper.selectProductList(params);
        return new PageInfo<>(products);
    }
    
    @Override
    public Product getProductById(Long id) {
        return productMapper.selectProductById(id);
    }
    
    @Override
    @Transactional
    public void addProduct(Product product) {
        // 验证分类是否存在
        if (!validateCategory(product.getCategoryId())) {
            throw new RuntimeException("商品分类不存在");
        }
        // 设置默认值
        if (product.getSalesCount() == null) {
            product.setSalesCount(0);
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        productMapper.insertProduct(product);
    }
    
    @Override
    @Transactional
    public void updateProduct(Product product) {
        // 验证分类是否存在
        if (!validateCategory(product.getCategoryId())) {
            throw new RuntimeException("商品分类不存在");
        }
        productMapper.updateProduct(product);
    }
    
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        productMapper.deleteProduct(id);
    }
    
    @Override
    @Transactional
    public void updateProductStatus(Long id, Integer status) {
        productMapper.updateProductStatus(id, status);
    }
    
    @Override
    public Map<String, Object> getProductStats() {
        return productMapper.selectProductStats();
    }
    
    @Override
    public List<Product> getTopSellingProducts(Integer limit) {
        return productMapper.selectTopSellingProducts(limit);
    }
    
    @Override
    @Transactional
    public void updateProductStock(Long id, Integer stock) {
        productMapper.updateProductStock(id, stock);
    }
    
    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        return productMapper.selectProductsByCategory(categoryId);
    }
    
    @Override
    public List<Product> searchProductsByName(String name) {
        return productMapper.selectProductsByName(name);
    }

    @Override
    public boolean validateCategory(Long categoryId) {
        if (categoryId == null) {
            return false;
        }
        return categoryMapper.existsById(categoryId);
    }
} 