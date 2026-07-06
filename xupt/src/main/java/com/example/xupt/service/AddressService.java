package com.example.xupt.service;

import com.example.xupt.pojo.Address;
import com.example.xupt.pojo.Result;

/**
 * 收货地址服务接口
 */
public interface AddressService {

    /**
     * 获取用户所有收货地址
     * @param userId 用户ID
     * @return 操作结果
     */
    Result getAddressList(Long userId);

    /**
     * 获取地址详情
     * @param id 地址ID
     * @param userId 用户ID（用于验证权限）
     * @return 操作结果
     */
    Result getAddressDetail(Long id, Long userId);

    /**
     * 新增收货地址
     * @param address 地址对象
     * @param userId 当前用户ID
     * @return 操作结果
     */
    Result addAddress(Address address, Long userId);

    /**
     * 更新收货地址
     * @param address 地址对象
     * @param userId 当前用户ID
     * @return 操作结果
     */
    Result updateAddress(Address address, Long userId);

    /**
     * 删除收货地址
     * @param id 地址ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    Result deleteAddress(Long id, Long userId);
} 