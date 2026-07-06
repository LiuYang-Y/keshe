package com.example.xupt.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 订单数据传输对象，包含订单基本信息和关联的商品信息
 */
@Data
public class OrderDTO {
    // 订单基本信息
    private Long id;
    private String orderNo;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalPrice;
    private Integer status;
    private Integer lastStatus;
    private String remark;
    private String recvAddress;
    private String recvPhone;
    private String recvName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date refundTime;
    
    private Integer refundStatus;
    private String refundReason;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;
    
    // 是否已评价
    private Boolean reviewed;
    
    // 关联的商品信息
    private String productName;
    private String productDescription;
    private String productImageUrl;
    private Long productCategoryId;
    
    // 用户信息
    private String userName;  // 用户名
    
    // 完整地址信息
    private String fullAddress;  // 完整地址
    
    /**
     * 从Order对象构建DTO
     * @param order 订单对象
     * @return 订单DTO对象
     */
    public static OrderDTO fromOrder(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setUserId(order.getUserId());
        dto.setProductId(order.getProductId());
        dto.setQuantity(order.getQuantity());
        dto.setPrice(order.getPrice());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus());
        dto.setLastStatus(order.getLastStatus());
        dto.setRemark(order.getRemark());
        dto.setRecvAddress(order.getRecvAddress());
        dto.setRecvPhone(order.getRecvPhone());
        dto.setRefundTime(order.getRefundTime());
        dto.setRefundStatus(order.getRefundStatus());
        dto.setRefundReason(order.getRefundReason());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setReviewed(order.getReviewed());
        
        return dto;
    }
} 