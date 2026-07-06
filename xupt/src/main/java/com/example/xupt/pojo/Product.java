package com.example.xupt.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 */
@Data
public class Product {
    /**
     * 商品ID
     */
    private Long id;                  // 商品ID
    
    /**
     * 商品名称
     */
    private String name;              // 商品名称
    
    /**
     * 商品描述
     */
    private String description;       // 商品描述
    
    /**
     * 商品价格
     */
    private BigDecimal price;         // 商品价格
    
    /**
     * 库存数量
     */
    private Integer stock;            // 库存数量
    
    /**
     * 分类ID
     */
    private Long categoryId;          // 分类ID
    
    /**
     * 商品图片URL
     */
    private String imageUrl;          // 商品图片URL
    
    /**
     * 销量
     */
    private Integer salesCount;       // 销量
    
    /**
     * 商品状态:0下架,1上架
     */
    private Integer status;           // 商品状态:0下架,1上架
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;          // 创建时间
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;          // 更新时间
    
    /**
     * 预测价格
     */
    private BigDecimal predictedPrice; // 预测价格
}
