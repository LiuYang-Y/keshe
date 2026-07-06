package com.example.xupt.pojo;

import lombok.Data;

import java.sql.Timestamp;

/**
 * 商品收藏实体类
 */
@Data
public class Favorite {
    /**
     * 收藏ID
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
     * 收藏状态:0取消,1收藏
     */
    private Integer status;
    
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