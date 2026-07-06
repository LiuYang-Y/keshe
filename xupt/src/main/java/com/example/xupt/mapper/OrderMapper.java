package com.example.xupt.mapper;

import com.example.xupt.pojo.Order;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 订单数据库操作接口
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单
     * @param order 订单信息
     * @return 影响行数
     */
    @Insert("INSERT INTO `order`(order_no, user_id, product_id, quantity, price, total_price, " +
            "status, remark, recv_address, recv_phone, created_at, updated_at, reviewed) " +
            "VALUES(#{orderNo}, #{userId}, #{productId}, #{quantity}, #{price}, #{totalPrice}, " +
            "#{status}, #{remark}, #{recvAddress}, #{recvPhone}, NOW(), NOW(), false)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);
    
    /**
     * 根据ID查询订单
     * @param id 订单ID
     * @return 订单信息
     */
    @Select("SELECT * FROM `order` WHERE id = #{id}")
    Order selectById(Long id);
    
    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    @Select("SELECT * FROM `order` WHERE order_no = #{orderNo}")
    Order selectByOrderNo(String orderNo);
    
    /**
     * 根据用户ID和状态查询订单
     * @param userId 用户ID
     * @param status 订单状态
     * @return 订单列表
     */
    @Select("<script>" +
            "SELECT * FROM `order` WHERE user_id = #{userId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "ORDER BY created_at DESC" +
            "</script>")
    List<Order> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE `order` SET status = #{status}, last_status = status, updated_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据主键选择性更新
     * @param order 订单信息
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE `order` " +
            "<set>" +
            "<if test='orderNo != null'>order_no = #{orderNo},</if>" +
            "<if test='userId != null'>user_id = #{userId},</if>" +
            "<if test='productId != null'>product_id = #{productId},</if>" +
            "<if test='quantity != null'>quantity = #{quantity},</if>" +
            "<if test='price != null'>price = #{price},</if>" +
            "<if test='totalPrice != null'>total_price = #{totalPrice},</if>" +
            "<if test='status != null'>status = #{status},</if>" +
            "<if test='lastStatus != null'>last_status = #{lastStatus},</if>" +
            "<if test='remark != null'>remark = #{remark},</if>" +
            "<if test='recvAddress != null'>recv_address = #{recvAddress},</if>" +
            "<if test='recvPhone != null'>recv_phone = #{recvPhone},</if>" +
            "updated_at = NOW()" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    int updateByPrimaryKeySelective(Order order);
    
    /**
     * 统计用户订单数量
     * @param userId 用户ID
     * @param status 订单状态
     * @return 订单数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM `order` WHERE user_id = #{userId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "</script>")
    int countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 查询超时未支付的订单
     * @param timeoutMinutes 超时时间（分钟）
     * @return 订单列表
     */
    @Select("SELECT * FROM `order` WHERE status = 0 AND created_at < DATE_SUB(NOW(), INTERVAL #{timeoutMinutes} MINUTE)")
    List<Order> selectTimeoutUnpaidOrders(@Param("timeoutMinutes") int timeoutMinutes);
    
    /**
     * 取消超时订单并返回影响行数
     * @param timeoutMinutes 超时时间（分钟）
     * @return 影响行数
     */
    @Update("UPDATE `order` SET status = 4, last_status = status, updated_at = NOW() WHERE status = 0 AND created_at < DATE_SUB(NOW(), INTERVAL #{timeoutMinutes} MINUTE)")
    int cancelTimeoutOrders(@Param("timeoutMinutes") int timeoutMinutes);
    
    /**
     * 统计指定状态的订单数量
     * @param status 订单状态
     * @return 订单数量
     */
    @Select("SELECT COUNT(*) FROM `order` WHERE status = #{status}")
    int countByStatus(Integer status);
    
    /**
     * 统计所有订单数量
     * @return 订单总数
     */
    @Select("SELECT COUNT(*) FROM `order`")
    int countAll();
    
    /**
     * 根据参数查询订单
     * @param params 查询参数
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 订单列表
     */
    @Select("<script>" +
            "SELECT * FROM `order` " +
            "<where>" +
            "<if test='params.userId != null'>user_id = #{params.userId}</if>" +
            "<if test='params.status != null'>AND status = #{params.status}</if>" +
            "</where>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Order> selectByParams(@Param("params") Map<String, Object> params, @Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计符合条件的订单数量
     * @param params 查询参数
     * @return 订单数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM `order` " +
            "<where>" +
            "<if test='params.userId != null'>user_id = #{params.userId}</if>" +
            "<if test='params.status != null'>AND status = #{params.status}</if>" +
            "</where>" +
            "</script>")
    int countByParams(@Param("params") Map<String, Object> params);
    
    /**
     * 分页查询用户订单
     * @param userId 用户ID
     * @param status 订单状态，如果为null则查询所有状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 订单列表
     */
    @Select("<script>" +
            "SELECT * FROM `order` WHERE user_id = #{userId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Order> selectPageByUserIdAndStatus(@Param("userId") Long userId, 
                                           @Param("status") Integer status, 
                                           @Param("offset") int offset, 
                                           @Param("limit") int limit);
    
    /**
     * 根据用户ID查询用户名称
     * @param userId 用户ID
     * @return 用户名称，优先返回name，若无则返回username
     */
    @Select("SELECT COALESCE(name, username) AS userName FROM user WHERE id = #{userId}")
    String getUserNameById(Long userId);
    
    /**
     * 根据地址ID查询完整地址信息
     * @param addressId 地址ID
     * @return 完整地址字符串
     */
    @Select("SELECT address FROM address WHERE id = #{addressId}")
    String getAddressById(Long addressId);
    
    /**
     * 更新订单评价状态
     * @param orderId 订单ID
     * @param reviewed 是否已评价 (true表示已评价，false表示未评价)
     * @return 影响行数
     */
    @Update("UPDATE `order` SET reviewed = #{reviewed}, updated_at = NOW() WHERE id = #{orderId}")
    int updateOrderReviewStatus(@Param("orderId") Long orderId, @Param("reviewed") boolean reviewed);
} 