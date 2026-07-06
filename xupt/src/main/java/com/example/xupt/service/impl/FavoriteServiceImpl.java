package com.example.xupt.service.impl;

import com.example.xupt.mapper.FavoriteMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.mapper.UserMapper;
import com.example.xupt.pojo.Favorite;
import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.example.xupt.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 收藏功能服务实现类
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 添加或更新收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @param status 收藏状态：0取消，1收藏
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result addOrUpdateFavorite(Long userId, Long productId, Integer status) {
        // 校验用户和商品是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Product product = productMapper.selectProductById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }

        // 查询是否已存在该收藏记录
        Favorite existingFavorite = favoriteMapper.findByUserIdAndProductId(userId, productId);

        if (existingFavorite != null) {
            // 已存在，更新状态
            existingFavorite.setStatus(status);
            int rows = favoriteMapper.updateStatus(existingFavorite);
            if (rows > 0) {
                return Result.success(null, status == 1 ? "收藏成功" : "取消收藏成功");
            } else {
                return Result.error("操作失败");
            }
        } else {
            // 不存在，新增记录
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setProductId(productId);
            favorite.setStatus(status);
            
            int rows = favoriteMapper.insert(favorite);
            if (rows > 0) {
                return Result.success(null, "收藏成功");
            } else {
                return Result.error("收藏失败");
            }
        }
    }

    /**
     * 查询收藏状态
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 收藏状态
     */
    @Override
    public Result getFavoriteStatus(Long userId, Long productId) {
        Favorite favorite = favoriteMapper.findByUserIdAndProductId(userId, productId);
        
        Map<String, Object> result = new HashMap<>();
        if (favorite != null && favorite.getStatus() == 1) {
            result.put("isFavorite", true);
            result.put("favoriteId", favorite.getId());
        } else {
            result.put("isFavorite", false);
            result.put("favoriteId", null);
        }
        
        return Result.success(result);
    }

    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 收藏列表及分页信息
     */
    @Override
    public Result getFavoriteList(Long userId, Integer page, Integer pageSize) {
        // 默认分页参数
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        // 查询收藏列表
        List<Favorite> favoriteList = favoriteMapper.findByUserId(userId, offset, pageSize);
        
        // 查询总数
        int total = favoriteMapper.countByUserId(userId);
        
        // 构建返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", favoriteList);
        resultMap.put("total", total);
        resultMap.put("page", page);
        resultMap.put("pageSize", pageSize);
        
        return Result.success(resultMap);
    }

    /**
     * 删除收藏
     * @param id 收藏ID
     * @param userId 用户ID，用于权限验证
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result deleteFavorite(Long id, Long userId) {
        // 查询收藏记录
        Favorite favorite = null;
        for (Favorite f : favoriteMapper.findByUserId(userId, 0, Integer.MAX_VALUE)) {
            if (f.getId().equals(id)) {
                favorite = f;
                break;
            }
        }
        
        if (favorite == null) {
            return Result.error("收藏记录不存在");
        }
        
        // 校验权限
        if (!favorite.getUserId().equals(userId)) {
            return Result.error("无权操作此收藏记录");
        }
        
        // 执行删除
        int rows = favoriteMapper.deleteById(id);
        if (rows > 0) {
            return Result.success(null, "删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
} 