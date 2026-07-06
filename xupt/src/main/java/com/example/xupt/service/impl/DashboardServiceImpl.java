package com.example.xupt.service.impl;

import com.example.xupt.mapper.UserMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取用户统计
        stats.put("userCount", userMapper.countNormalUsers());
        
        // 获取商品统计
        Map<String, Object> productStats = productMapper.selectProductStats();
        stats.put("productCount", productStats.get("total"));
        
        return stats;
    }
} 