package com.example.xupt.service.impl;

import com.example.xupt.mapper.CarouselMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.pojo.CarouselItem;
import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 轮播图服务实现类
 */
@Service
public class CarouselServiceImpl implements CarouselService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CarouselServiceImpl.class);
    
    @Autowired
    private CarouselMapper carouselMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    public Result<List<CarouselItem>> getAllCarousels() {
        try {
            List<CarouselItem> carousels = carouselMapper.selectAll();
            
            // 加载关联的商品信息
            loadProductInfo(carousels);
            
            return Result.success(carousels);
        } catch (Exception e) {
            LOGGER.error("获取所有轮播图失败", e);
            return Result.error("获取轮播图列表失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<CarouselItem>> getAllEnabledCarousels() {
        try {
            List<CarouselItem> carousels = carouselMapper.selectAllEnabled();
            
            // 加载关联的商品信息
            loadProductInfo(carousels);
            
            return Result.success(carousels);
        } catch (Exception e) {
            LOGGER.error("获取所有启用的轮播图失败", e);
            return Result.error("获取启用的轮播图列表失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<CarouselItem> getCarouselById(Long id) {
        try {
            CarouselItem carousel = carouselMapper.selectById(id);
            if (carousel == null) {
                return Result.error("未找到ID为" + id + "的轮播图");
            }
            
            // 加载关联的商品信息
            if (carousel.getProductId() != null) {
                Product product = productMapper.selectProductById(carousel.getProductId());
                carousel.setProduct(product);
            }
            
            return Result.success(carousel);
        } catch (Exception e) {
            LOGGER.error("获取轮播图失败，id={}", id, e);
            return Result.error("获取轮播图详情失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addCarousel(CarouselItem carouselItem) {
        try {
            // 设置默认值
            if (carouselItem.getStatus() == null) {
                carouselItem.setStatus(1); // 默认启用
            }
            if (carouselItem.getSortOrder() == null) {
                carouselItem.setSortOrder(0); // 默认排序为0
            }
            
            int rows = carouselMapper.insert(carouselItem);
            if (rows > 0) {
                return Result.success("添加轮播图成功");
            } else {
                return Result.error("添加轮播图失败");
            }
        } catch (Exception e) {
            LOGGER.error("添加轮播图失败", e);
            return Result.error("添加轮播图失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateCarousel(CarouselItem carouselItem) {
        try {
            if (carouselItem.getId() == null) {
                return Result.error("轮播图ID不能为空");
            }
            
            int rows = carouselMapper.update(carouselItem);
            if (rows > 0) {
                return Result.success("更新轮播图成功");
            } else {
                return Result.error("更新轮播图失败，可能该轮播图不存在");
            }
        } catch (Exception e) {
            LOGGER.error("更新轮播图失败，id={}", carouselItem.getId(), e);
            return Result.error("更新轮播图失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteCarousel(Long id) {
        try {
            int rows = carouselMapper.deleteById(id);
            if (rows > 0) {
                return Result.success("删除轮播图成功");
            } else {
                return Result.error("删除轮播图失败，可能该轮播图不存在");
            }
        } catch (Exception e) {
            LOGGER.error("删除轮播图失败，id={}", id, e);
            return Result.error("删除轮播图失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateCarouselStatus(Long id, Integer status) {
        try {
            int rows = carouselMapper.updateStatus(id, status);
            if (rows > 0) {
                return Result.success("更新轮播图状态成功");
            } else {
                return Result.error("更新轮播图状态失败，可能该轮播图不存在");
            }
        } catch (Exception e) {
            LOGGER.error("更新轮播图状态失败，id={}，status={}", id, status, e);
            return Result.error("更新轮播图状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 加载轮播图关联的商品信息
     * @param carousels 轮播图列表
     */
    private void loadProductInfo(List<CarouselItem> carousels) {
        if (carousels == null || carousels.isEmpty()) {
            return;
        }
        
        for (CarouselItem carousel : carousels) {
            if (carousel.getProductId() != null) {
                try {
                    Product product = productMapper.selectProductById(carousel.getProductId());
                    carousel.setProduct(product);
                } catch (Exception e) {
                    LOGGER.warn("加载轮播图关联商品信息失败，轮播图ID={}，商品ID={}", 
                            carousel.getId(), carousel.getProductId(), e);
                }
            }
        }
    }
} 