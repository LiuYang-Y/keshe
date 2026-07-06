package com.example.xupt.service;

import java.util.Map;

public interface DashboardService {
    /**
     * 获取控制台统计数据
     * @return 统计数据
     */
    Map<String, Object> getDashboardStats();
} 