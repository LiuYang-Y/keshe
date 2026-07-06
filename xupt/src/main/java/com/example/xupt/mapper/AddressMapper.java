package com.example.xupt.mapper;

import com.example.xupt.pojo.Address;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 地址Mapper接口
 */
@Mapper
public interface AddressMapper {
    
    /**
     * 新增地址
     * @param address 地址信息
     * @return 影响行数
     */
    @Insert("INSERT INTO address(user_id, receiver, phone, address, created_at, updated_at) " +
            "VALUES(#{userId}, #{receiver}, #{phone}, #{address}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Address address);
    
    /**
     * 根据ID查询地址
     * @param id 地址ID
     * @return 地址信息
     */
    @Select("SELECT * FROM address WHERE id = #{id}")
    Address selectById(Long id);
    
    /**
     * 查询用户的地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    @Select("SELECT * FROM address WHERE user_id = #{userId} ORDER BY id DESC")
    List<Address> selectListByUserId(Long userId);
    
    /**
     * 更新地址信息
     * @param address 地址信息
     * @return 影响行数
     */
    @Update("UPDATE address SET receiver = #{receiver}, phone = #{phone}, address = #{address}, " +
            "updated_at = NOW() WHERE id = #{id} AND user_id = #{userId}")
    int update(Address address);
    
    /**
     * 删除地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM address WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 统计用户的地址数量
     * @param userId 用户ID
     * @return 地址数量
     */
    @Select("SELECT COUNT(*) FROM address WHERE user_id = #{userId}")
    int countByUserId(Long userId);
} 