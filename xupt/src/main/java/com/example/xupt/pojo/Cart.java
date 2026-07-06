package com.example.xupt.pojo;

import lombok.Data;

import java.sql.Timestamp;

/**
 * 购物车实体类
 */
@Data
public class Cart {
    /**
     * 购物车ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品数量
     */
    private Integer quantity;
    
    /**
     * 创建时间
     */
    private Timestamp createdAt;
    
    /**
     * 更新时间
     */
    private Timestamp updatedAt;
    
    /**
     * 商品信息（非数据库字段，用于前端展示）
     */
    private Product product;
} 