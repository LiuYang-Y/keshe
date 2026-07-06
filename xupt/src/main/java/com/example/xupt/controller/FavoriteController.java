package com.example.xupt.controller;

import com.example.xupt.pojo.Result;
import com.example.xupt.service.FavoriteService;
import com.example.xupt.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 收藏功能控制器
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 添加或更新收藏
     * @param productId 商品ID
     * @param status 收藏状态：0取消，1收藏
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/toggle")
    public Result toggleFavorite(@RequestParam Long productId,
                                @RequestParam Integer status,
                                @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return favoriteService.addOrUpdateFavorite(userId, productId, status);
    }

    /**
     * 获取收藏状态
     * @param productId 商品ID
     * @param token JWT令牌
     * @return 收藏状态
     */
    @GetMapping("/status")
    public Result getFavoriteStatus(@RequestParam Long productId,
                                  @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return favoriteService.getFavoriteStatus(userId, productId);
    }

    /**
     * 获取用户收藏列表
     * @param page 页码
     * @param pageSize 每页数量
     * @param token JWT令牌
     * @return 收藏列表及分页信息
     */
    @GetMapping("/list")
    public Result getFavoriteList(@RequestParam(required = false) Integer page,
                                @RequestParam(required = false) Integer pageSize,
                                @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return favoriteService.getFavoriteList(userId, page, pageSize);
    }

    /**
     * 删除收藏
     * @param id 收藏ID
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/delete")
    public Result deleteFavorite(@RequestParam Long id,
                               @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return favoriteService.deleteFavorite(id, userId);
    }
} 