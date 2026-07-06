package com.example.xupt.controller;

import com.example.xupt.pojo.Address;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.AddressService;
import com.example.xupt.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收货地址控制器
 */
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取用户收货地址列表
     * @param token JWT令牌
     * @return 操作结果
     */
    @GetMapping("/list")
    public Result getAddressList(@RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return addressService.getAddressList(userId);
    }

    /**
     * 获取收货地址详情
     * @param id 地址ID
     * @param token JWT令牌
     * @return 操作结果
     */
    @GetMapping("/detail")
    public Result getAddressDetail(@RequestParam Long id, @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return addressService.getAddressDetail(id, userId);
    }

    /**
     * 新增收货地址
     * @param address 地址对象
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result addAddress(@RequestBody Address address, @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return addressService.addAddress(address, userId);
    }

    /**
     * 更新收货地址
     * @param address 地址对象
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result updateAddress(@RequestBody Address address, @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return addressService.updateAddress(address, userId);
    }

    /**
     * 删除收货地址
     * @param id 地址ID
     * @param token JWT令牌
     * @return 操作结果
     */
    @PostMapping("/delete")
    public Result deleteAddress(@RequestParam Long id, @RequestHeader("Authorization") String token) {
        // 从令牌中获取用户ID
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        return addressService.deleteAddress(id, userId);
    }
} 