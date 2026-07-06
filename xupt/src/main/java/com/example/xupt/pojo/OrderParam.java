package com.example.xupt.pojo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 订单参数实体类
 */
@Data
public class OrderParam {
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 购买数量
     */
    private Integer quantity;
    
    /**
     * 收货地址
     */
    private String recvAddress;
    
    /**
     * 收货电话
     */
    private String recvPhone;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 是否来自购物车
     */
    private Boolean fromCart;
    
    /**
     * 多商品订单项
     * 每个item包含productId和quantity
     */
    private List<Map<String, Object>> items;
} 