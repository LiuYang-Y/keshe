package com.example.xupt.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

/**
 * 轮播图实体类
 */
@Data
public class CarouselItem {
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 轮播图片URL
     */
    private String imageUrl;
    
    /**
     * 标签文本
     */
    private String tag;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 描述文本
     */
    private String description;
    
    /**
     * 关联商品ID
     */
    private Long productId;
    
    /**
     * 排序顺序
     */
    private Integer sortOrder;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 创建时间（非数据库字段，仅用于前端展示）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @JsonIgnore
    private transient Date createdAt;
    
    /**
     * 更新时间（非数据库字段，仅用于前端展示）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @JsonIgnore
    private transient Date updatedAt;
    
    /**
     * 关联的商品信息（非数据库字段）
     */
    private Product product;
} 