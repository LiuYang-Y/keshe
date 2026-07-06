package com.example.xupt.controller;

import com.example.xupt.pojo.Result;
import com.example.xupt.service.CartService;
import com.example.xupt.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 添加商品到购物车
     * @param productId 商品ID
     * @param quantity 商品数量
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result addToCart(@RequestParam Long productId,
                           @RequestParam Integer quantity,
                           @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.addOrUpdateCart(userId, productId, quantity);
    }

    /**
     * 获取购物车列表
     * @param page 页码
     * @param pageSize 每页数量
     * @param token JWT令牌
     * @return 购物车列表及分页信息
     */
    @GetMapping("/list")
    public Result getCartList(@RequestParam(required = false) Integer page,
                            @RequestParam(required = false) Integer pageSize,
                            @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.getCartList(userId, page, pageSize);
    }

    /**
     * 删除购物车商品
     * @param id 购物车ID
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/delete")
    public Result deleteCartItem(@RequestParam Long id,
                               @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.deleteCartItem(id, userId);
    }
    
    /**
     * 更新购物车商品数量
     * @param id 购物车ID
     * @param quantity 商品数量
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result updateCartItemQuantity(@RequestParam Long id,
                                       @RequestParam Integer quantity,
                                       @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.updateCartItemQuantity(id, userId, quantity);
    }
    
    /**
     * 清空购物车
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/clear")
    public Result clearCart(@RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.clearCart(userId);
    }
    
    /**
     * 检查商品是否已在购物车中
     * @param productId 商品ID
     * @param token JWT令牌
     * @return 操作结果，包含是否在购物车中的标志
     */
    @GetMapping("/check")
    public Result checkInCart(@RequestParam Long productId,
                             @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.checkInCart(userId, productId);
    }
    
    /**
     * 获取购物车商品数量
     * @param token JWT令牌
     * @return 操作结果，包含购物车商品数量
     */
    @GetMapping("/count")
    public Result getCartCount(@RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return cartService.getCartCount(userId);
    }
    
    /**
     * 根据ID列表获取购物车商品
     * @param ids 购物车ID列表，逗号分隔
     * @param token JWT令牌
     * @return 操作结果，包含购物车商品列表
     */
    @GetMapping("/items")
    public Result getCartListByIds(@RequestParam String ids,
                                  @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        // 将逗号分隔的ID字符串转换为Long列表
        try {
            List<Long> cartIds = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
                
            if (cartIds.isEmpty()) {
                return Result.error("购物车ID列表不能为空");
            }
            
            return cartService.getCartListByIds(userId, cartIds);
        } catch (NumberFormatException e) {
            return Result.error("无效的购物车ID格式");
        }
    }
} 