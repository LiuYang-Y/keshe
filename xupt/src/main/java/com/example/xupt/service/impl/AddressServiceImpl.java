package com.example.xupt.service.impl;

import com.example.xupt.mapper.AddressMapper;
import com.example.xupt.mapper.UserMapper;
import com.example.xupt.pojo.Address;
import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.example.xupt.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收货地址服务实现类
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取用户所有收货地址
     * @param userId 用户ID
     * @return 操作结果
     */
    @Override
    public Result getAddressList(Long userId) {
        // 验证用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 查询用户的所有地址
        List<Address> addressList = addressMapper.selectListByUserId(userId);
        return Result.success(addressList);
    }

    /**
     * 获取地址详情
     * @param id 地址ID
     * @param userId 用户ID（用于验证权限）
     * @return 操作结果
     */
    @Override
    public Result getAddressDetail(Long id, Long userId) {
        // 查询地址
        Address address = addressMapper.selectById(id);
        
        // 验证地址是否存在
        if (address == null) {
            return Result.error("收货地址不存在");
        }
        
        // 验证地址所有权
        if (!address.getUserId().equals(userId)) {
            return Result.error("无权访问此收货地址");
        }
        
        return Result.success(address);
    }

    /**
     * 新增收货地址
     * @param address 地址对象
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result addAddress(Address address, Long userId) {
        // 验证用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 设置用户ID
        address.setUserId(userId);
        
        // 验证必要字段
        if (address.getPhone() == null || address.getPhone().trim().isEmpty()) {
            return Result.error("联系电话不能为空");
        }
        if (address.getAddress() == null || address.getAddress().trim().isEmpty()) {
            return Result.error("详细地址不能为空");
        }
        if (address.getReceiver() == null || address.getReceiver().trim().isEmpty()) {
            return Result.error("收货人不能为空");
        }
        
        // 新增地址
        int rows = addressMapper.insert(address);
        if (rows > 0) {
            return Result.success(address, "新增收货地址成功");
        } else {
            return Result.error("新增收货地址失败");
        }
    }

    /**
     * 更新收货地址
     * @param address 地址对象
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result updateAddress(Address address, Long userId) {
        // 验证地址是否存在
        Address existingAddress = addressMapper.selectById(address.getId());
        if (existingAddress == null) {
            return Result.error("收货地址不存在");
        }
        
        // 验证地址所有权
        if (!existingAddress.getUserId().equals(userId)) {
            return Result.error("无权修改此收货地址");
        }
        
        // 设置用户ID，确保不会修改所有权
        address.setUserId(userId);
        
        // 验证必要字段
        if (address.getPhone() == null || address.getPhone().trim().isEmpty()) {
            return Result.error("联系电话不能为空");
        }
        if (address.getAddress() == null || address.getAddress().trim().isEmpty()) {
            return Result.error("详细地址不能为空");
        }
        if (address.getReceiver() == null || address.getReceiver().trim().isEmpty()) {
            return Result.error("收货人不能为空");
        }
        
        // 更新地址
        int rows = addressMapper.update(address);
        if (rows > 0) {
            return Result.success(null, "更新收货地址成功");
        } else {
            return Result.error("更新收货地址失败");
        }
    }

    /**
     * 删除收货地址
     * @param id 地址ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result deleteAddress(Long id, Long userId) {
        // 验证地址是否存在
        Address existingAddress = addressMapper.selectById(id);
        if (existingAddress == null) {
            return Result.error("收货地址不存在");
        }
        
        // 验证地址所有权
        if (!existingAddress.getUserId().equals(userId)) {
            return Result.error("无权删除此收货地址");
        }
        
        // 删除地址
        int rows = addressMapper.delete(id, userId);
        if (rows > 0) {
            return Result.success(null, "删除收货地址成功");
        } else {
            return Result.error("删除收货地址失败");
        }
    }
} 