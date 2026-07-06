package com.example.xupt.service;

import com.example.xupt.pojo.Favorite;
import com.example.xupt.pojo.Result;

import java.util.Map;

/**
 * 收藏功能服务接口
 */
public interface FavoriteService {

    /**
     * 添加或更新收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @param status 收藏状态：0取消，1收藏
     * @return 操作结果
     */
    Result addOrUpdateFavorite(Long userId, Long productId, Integer status);

    /**
     * 查询收藏状态
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 收藏状态
     */
    Result getFavoriteStatus(Long userId, Long productId);

    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 收藏列表及分页信息
     */
    Result getFavoriteList(Long userId, Integer page, Integer pageSize);

    /**
     * 删除收藏
     * @param id 收藏ID
     * @param userId 用户ID，用于权限验证
     * @return 操作结果
     */
    Result deleteFavorite(Long id, Long userId);
} 