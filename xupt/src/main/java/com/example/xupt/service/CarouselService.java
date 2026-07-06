package com.example.xupt.service;

import com.example.xupt.pojo.CarouselItem;
import com.example.xupt.pojo.Result;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface CarouselService {
    
    /**
     * 获取所有轮播图
     * @return 轮播图列表
     */
    Result<List<CarouselItem>> getAllCarousels();
    
    /**
     * 获取所有启用的轮播图
     * @return 轮播图列表
     */
    Result<List<CarouselItem>> getAllEnabledCarousels();
    
    /**
     * 根据ID获取轮播图
     * @param id 轮播图ID
     * @return 轮播图信息
     */
    Result<CarouselItem> getCarouselById(Long id);
    
    /**
     * 添加轮播图
     * @param carouselItem 轮播图信息
     * @return 添加结果
     */
    Result<?> addCarousel(CarouselItem carouselItem);
    
    /**
     * 更新轮播图
     * @param carouselItem 轮播图信息
     * @return 更新结果
     */
    Result<?> updateCarousel(CarouselItem carouselItem);
    
    /**
     * 删除轮播图
     * @param id 轮播图ID
     * @return 删除结果
     */
    Result<?> deleteCarousel(Long id);
    
    /**
     * 更新轮播图状态
     * @param id 轮播图ID
     * @param status 状态值
     * @return 更新结果
     */
    Result<?> updateCarouselStatus(Long id, Integer status);
} 