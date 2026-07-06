package com.example.xupt.service;

import com.example.xupt.pojo.Result;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 添加或更新购物车
     * @param userId 用户ID
     * @param productId 商品ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    Result addOrUpdateCart(Long userId, Long productId, Integer quantity);

    /**
     * 获取购物车列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 购物车列表及分页信息
     */
    Result getCartList(Long userId, Integer page, Integer pageSize);

    /**
     * 删除购物车商品
     * @param id 购物车ID
     * @param userId 用户ID，用于权限验证
     * @return 操作结果
     */
    Result deleteCartItem(Long id, Long userId);
    
    /**
     * 更新购物车商品数量
     * @param id 购物车ID
     * @param userId 用户ID，用于权限验证
     * @param quantity 新的商品数量
     * @return 操作结果
     */
    Result updateCartItemQuantity(Long id, Long userId, Integer quantity);
    
    /**
     * 清空购物车
     * @param userId 用户ID
     * @return 操作结果
     */
    Result clearCart(Long userId);
    
    /**
     * 检查商品是否已在购物车中
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 操作结果，包含是否在购物车中的标志
     */
    Result checkInCart(Long userId, Long productId);
    
    /**
     * 获取购物车商品数量
     * @param userId 用户ID
     * @return 操作结果，包含购物车商品数量
     */
    Result getCartCount(Long userId);
    
    /**
     * 根据ID列表获取购物车商品
     * @param userId 用户ID
     * @param cartIds 购物车ID列表
     * @return 操作结果，包含购物车商品列表
     */
    Result getCartListByIds(Long userId, List<Long> cartIds);
} 