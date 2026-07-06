// UserService.java
package com.example.xupt.service;

import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.github.pagehelper.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface UserService {
    User findByUsername(String username);
    
    void register(User user, String role);
    
    String login(String username, String password);


    void sendCode(String email);
    
    String loginWithCode(String email, String code);
    
    void sendForgetCode(String email);
    
    void resetPassword(String email, String code, String newPassword);

    // 用户管理相关接口方法
    
    /**
     * 分页查询用户列表
     * @param params 查询参数 (pageNum, pageSize, username, status, role)
     * @return 分页用户信息
     */
    PageInfo<User> getUserList(Map<String, Object> params);
    
    /**
     * 获取用户统计数据
     * @return 包含各类用户数量的Map
     */
    Map<String, Integer> getUserStats();
    
    /**
     * 获取用户月度注册统计数据
     * @return 包含月度注册数据的Map
     */
    Map<String, Object> getUserMonthlyStats();
    
    /**
     * 获取普通用户月度注册统计数据
     * @return 包含普通用户月度注册数据的Map
     */
    Map<String, Object> getNormalUserMonthlyStats();
    
    /**
     * 添加用户
     * @param user 用户信息
     */
    void addUser(User user);
    
    /**
     * 更新用户信息
     * @param id 用户ID
     * @param user 用户信息
     */
    void updateUser(Long id, User user);
    
    /**
     * 删除用户
     * @param id 用户ID
     */
    void deleteUser(Long id);
    
    /**
     * 重置用户密码
     * @param id 用户ID
     */
    void resetUserPassword(Long id);
    
    /**
     * 更新用户状态（启用/禁用）
     * @param id 用户ID
     * @param status 状态码 (1-启用, 0-禁用)
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 获取当前登录用户信息
     */
    User getCurrentUserInfo();

    /**
     * 更新当前登录用户信息
     */
    void updateCurrentUserInfo(User user);

    /**
     * 修改当前登录用户密码
     */
    void updateCurrentUserPassword(String oldPassword, String newPassword);
    
    /**
     * 修改指定用户ID的密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @param userId 用户ID
     */
    void updateCurrentUserPasswordWithId(String oldPassword, String newPassword, Long userId);
    
    /**
     * 更新当前登录用户头像
     * @param avatarUrl 头像URL
     */
    void updateCurrentUserAvatar(String avatarUrl);
    
    /**
     * 上传用户头像
     * @param file 头像文件
     * @param userId 用户ID，如果为null则不更新用户信息
     * @return 包含上传结果的Result对象
     */
    Result uploadAvatar(MultipartFile file, Long userId);
    
    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 用户对象
     */
    User getUserById(Long id);
}