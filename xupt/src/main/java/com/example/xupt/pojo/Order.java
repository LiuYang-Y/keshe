package com.example.xupt.pojo;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 订单实体类
 */
@Data
public class Order {
    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 订单号（唯一标识）
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 购买数量
     */
    private Integer quantity;
    
    /**
     * 商品单价
     */
    private BigDecimal price;
    
    /**
     * 订单总价
     */
    private BigDecimal totalPrice;
    
    /**
     * 订单状态：0待支付,1已支付,2已发货,3已完成,4已取消,5退款中,6已退款,7退款失败
     */
    private Integer status;
    
    /**
     * 上一个订单状态
     */
    private Integer lastStatus;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 收货地址
     */
    private String recvAddress;
    
    /**
     * 收货联系电话
     */
    private String recvPhone;
    
    /**
     * 退款时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date refundTime;
    
    /**
     * 退款状态：0无退款,1申请退款,2退款中,3已退款,4退款失败
     */
    private Integer refundStatus;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;

    /**
     * 是否已评价：true已评价，false未评价
     */
    private Boolean reviewed;
} 