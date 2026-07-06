package com.example.xupt.service;

import com.example.xupt.pojo.Order;
import com.example.xupt.pojo.OrderDTO;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     * @param order 订单信息
     * @return 订单ID
     */
    Long createOrder(Order order);
    
    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getOrderByOrderNo(String orderNo);
    
    /**
     * 根据订单ID查询订单
     * @param id 订单ID
     * @return 订单信息
     */
    Order getOrderById(Long id);
    
    /**
     * 根据订单ID查询订单，并包含商品信息
     * @param id 订单ID
     * @return 订单信息（含商品信息）
     */
    OrderDTO getOrderDTOById(Long id);
    
    /**
     * 查询用户订单列表
     * @param userId 用户ID
     * @param status 订单状态，如果为null则查询所有状态
     * @return 订单列表
     */
    List<Order> listOrdersByUserIdAndStatus(Long userId, Integer status);
    
    /**
     * 查询用户订单列表，并包含商品信息
     * @param userId 用户ID
     * @param status 订单状态，如果为null则查询所有状态
     * @return 带有商品信息的订单列表
     */
    List<OrderDTO> listOrderDTOsByUserIdAndStatus(Long userId, Integer status);
    
    /**
     * 分页查询用户订单列表，并包含商品信息
     * @param userId 用户ID
     * @param status 订单状态，如果为null则查询所有状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 带有商品信息的订单列表
     */
    List<OrderDTO> pageOrderDTOsByUserIdAndStatus(Long userId, Integer status, int offset, int limit);
    
    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 新状态
     * @return 更新是否成功
     */
    boolean updateOrderStatus(Long id, Integer status);
    
    /**
     * 取消订单
     * @param id 订单ID
     * @return 取消是否成功
     */
    boolean cancelOrder(Long id);
    
    /**
     * 删除订单（逻辑删除）
     * @param id 订单ID
     * @return 删除是否成功
     */
    boolean deleteOrder(Long id);
    
    /**
     * 统计用户各状态订单数量
     * @param userId 用户ID
     * @param status 订单状态，如果为null则统计所有状态
     * @return 订单数量
     */
    int countOrdersByUserIdAndStatus(Long userId, Integer status);
    
    /**
     * 调试用：获取所有订单
     * @return 所有订单列表
     */
    List<Map<String, Object>> getAllOrdersForDebug();
    
    /**
     * 取消超时未支付的订单
     * @param timeoutMinutes 超时时间（分钟）
     * @return 取消的订单数量
     */
    int cancelTimeoutOrders(int timeoutMinutes);
    
    /**
     * 统计指定状态的订单数量
     * @param status 订单状态
     * @return 订单数量
     */
    int countOrdersByStatus(Integer status);
    
    /**
     * 统计所有订单数量
     * @return 订单总数
     */
    int countAllOrders();
    
    /**
     * 根据各种参数查询订单列表
     * @param params 查询参数
     * @param offset 分页偏移量
     * @param limit 每页大小
     * @return 订单列表
     */
    List<OrderDTO> getOrdersByParams(Map<String, Object> params, int offset, int limit);
    
    /**
     * 统计符合条件的订单数量
     * @param params 查询参数
     * @return 订单数量
     */
    int countOrdersByParams(Map<String, Object> params);
    
    /**
     * 更新订单的评价状态
     * @param orderId 订单ID
     * @param reviewed 是否已评价
     * @return 更新是否成功
     */
    boolean updateOrderReviewStatus(Long orderId, boolean reviewed);
} 