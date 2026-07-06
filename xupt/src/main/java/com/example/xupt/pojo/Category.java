package com.example.xupt.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 商品分类实体类
 */
@Data
public class Category {
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 分类描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
} 