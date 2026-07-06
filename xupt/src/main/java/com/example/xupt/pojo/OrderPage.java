package com.example.xupt.pojo;

import lombok.Data;

import java.util.List;

/**
 * 订单分页实体类
 * @param <T> 列表项的类型
 */
@Data
public class OrderPage<T> {
    /**
     * 订单列表
     */
    private List<T> list;
    
    /**
     * 总数
     */
    private Long total;
} 