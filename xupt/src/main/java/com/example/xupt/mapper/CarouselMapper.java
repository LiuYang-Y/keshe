package com.example.xupt.mapper;

import com.example.xupt.pojo.CarouselItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 轮播图数据访问接口
 */
@Mapper
public interface CarouselMapper {
    
    /**
     * 查询所有轮播图，按排序顺序升序排序
     * @return 轮播图列表
     */
    @Select("SELECT * FROM carousel_item ORDER BY sort_order ASC")
    List<CarouselItem> selectAll();
    
    /**
     * 查询所有启用的轮播图，按排序顺序升序排序
     * @return 轮播图列表
     */
    @Select("SELECT * FROM carousel_item WHERE status = 1 ORDER BY sort_order ASC")
    List<CarouselItem> selectAllEnabled();
    
    /**
     * 根据ID查询轮播图
     * @param id 轮播图ID
     * @return 轮播图信息
     */
    @Select("SELECT * FROM carousel_item WHERE id = #{id}")
    CarouselItem selectById(Long id);
    
    /**
     * 插入轮播图
     * @param carouselItem 轮播图信息
     * @return 影响行数
     */
    @Insert("INSERT INTO carousel_item(image_url, tag, title, description, product_id, sort_order, status) " +
            "VALUES(#{imageUrl}, #{tag}, #{title}, #{description}, #{productId}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CarouselItem carouselItem);
    
    /**
     * 更新轮播图
     * @param carouselItem 轮播图信息
     * @return 影响行数
     */
    @Update("UPDATE carousel_item SET image_url = #{imageUrl}, tag = #{tag}, title = #{title}, " +
            "description = #{description}, product_id = #{productId}, sort_order = #{sortOrder}, " +
            "status = #{status} WHERE id = #{id}")
    int update(CarouselItem carouselItem);
    
    /**
     * 删除轮播图
     * @param id 轮播图ID
     * @return 影响行数
     */
    @Delete("DELETE FROM carousel_item WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * 更新轮播图状态
     * @param id 轮播图ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE carousel_item SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 查询轮播图总数
     * @return 轮播图总数
     */
    @Select("SELECT COUNT(*) FROM carousel_item")
    int count();
    
    /**
     * 批量查询轮播图
     * @param ids ID列表
     * @return 轮播图列表
     */
    @Select("<script>" +
            "SELECT * FROM carousel_item WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<CarouselItem> selectByIds(@Param("ids") List<Long> ids);
} 