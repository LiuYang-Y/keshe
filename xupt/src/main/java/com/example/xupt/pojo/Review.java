package com.example.xupt.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 商品评价实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    /**
     * 评价ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名（非数据库字段，用于前端展示）
     */
    private String username;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 商品名称（非数据库字段，用于前端展示）
     */
    private String productName;
    
    /**
     * 评分(1-5星)
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 评价状态:0待审核,1已通过,2已拒绝
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
} 