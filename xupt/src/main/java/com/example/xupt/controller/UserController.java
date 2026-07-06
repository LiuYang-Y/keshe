package com.example.xupt.controller;

import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.example.xupt.service.UserService;
import com.example.xupt.utils.JwtUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/auth")
public class UserController {
    @Autowired
    private UserService userService;
    
    // 配置头像保存路径
    @Value("${user.avatar.upload.path:D:/Code/ShoppingMall/avatar}")
    private String avatarUploadPath;

    // 普通用户注册
    @PostMapping("/register")
    public Result userRegister(@RequestBody User user) {
        userService.register(user, "user");
        return Result.success("用户注册成功");
    }
    
    // 普通用户注册（带头像上传）
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public Result userRegisterWithAvatar(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile) {
        
        try {
            // 创建用户对象
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setName(name);
            user.setEmail(email);
            
            // 先注册用户，获取用户ID
            userService.register(user, "user");
            
            // 如果提供了头像文件，再上传头像
            if (avatarFile != null && !avatarFile.isEmpty()) {
                // 使用已注册的用户ID进行头像上传
                Result avatarResult = userService.uploadAvatar(avatarFile, user.getId());
                if (avatarResult.getCode() != 1) {
                    System.out.println("头像上传失败: " + avatarResult.getMsg());
                    // 即使头像上传失败，注册仍然成功
                }
            }
            
            return Result.success("用户注册成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("注册失败: " + e.getMessage());
        }
    }

    // 管理员注册
    @PostMapping("/admin/register")
    public Result adminRegister(@RequestBody User user) {
        userService.register(user, "admin");
        return Result.success("管理员注册成功");
    }

    // 统一登录接口
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginForm) {
        String token = userService.login(
                loginForm.get("username"),
                loginForm.get("password")
        );
        return Result.success(token);
    }

    // AuthController.java新增接口
    @PostMapping("/sendCode")
    public Result sendCode(@RequestBody Map<String, String> params) {
        userService.sendCode(params.get("email"));
        return Result.success("验证码已发送");
    }

    @PostMapping("/login/code")
    public Result loginWithCode(@RequestBody Map<String, String> params) {
        String token = userService.loginWithCode(
                params.get("email"),
                params.get("code")
        );
        return Result.success(token);
    }
    // UserController.java
    @PostMapping("/forget/sendCode")
    public Result sendForgetCode(@RequestBody Map<String, String> params) {
        userService.sendForgetCode(params.get("email"));
        return Result.success("验证码已发送");
    }

    @PostMapping("/forget/reset")
    public Result resetPassword(@RequestBody Map<String, String> params) {
        userService.resetPassword(
                params.get("email"),
                params.get("code"),
                params.get("newPassword")
        );
        return Result.success("密码重置成功");
    }

    /**
     * 用户管理 - 获取用户列表（分页）
     */
    @GetMapping("/admin/users")
    public Result getUserList(@RequestParam(required = false) Integer pageNum,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) String username,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String role) {
        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        params.put("username", username);
        params.put("status", status);
        params.put("role", role);
        
        PageInfo<User> pageInfo = userService.getUserList(params);
        return Result.success(pageInfo);
    }
    
    /**
     * 用户管理 - 获取用户统计数据
     */
    @GetMapping("/admin/users/stats")
    public Result getUserStats() {
        Map<String, Integer> stats = userService.getUserStats();
        return Result.success(stats);
    }
    
    /**
     * 用户管理 - 获取用户月度注册统计数据
     */
    @GetMapping("/admin/users/monthly-stats")
    public Result getUserMonthlyStats() {
        Map<String, Object> stats = userService.getUserMonthlyStats();
        return Result.success(stats);
    }
    
    /**
     * 用户管理 - 获取普通用户月度注册统计数据
     */
    @GetMapping("/admin/users/normal-monthly-stats")
    public Result getNormalUserMonthlyStats() {
        Map<String, Object> stats = userService.getNormalUserMonthlyStats();
        return Result.success(stats);
    }
    
    /**
     * 用户管理 - 添加用户
     */
    @PostMapping("/admin/users")
    public Result addUser(@RequestBody User user) {
        userService.addUser(user);
        return Result.success("用户添加成功");
    }
    
    /**
     * 用户管理 - 更新用户
     */
    @PutMapping("/admin/users/{id}")
    public Result updateUser(@PathVariable Long id, @RequestBody User user) {
        userService.updateUser(id, user);
        return Result.success("用户更新成功");
    }
    
    /**
     * 用户管理 - 删除用户
     */
    @DeleteMapping("/admin/users/{id}")
    public Result deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }
    
    /**
     * 用户管理 - 重置用户密码
     */
    @PostMapping("/admin/users/{id}/reset-password")
    public Result resetUserPassword(@PathVariable Long id) {
        userService.resetUserPassword(id);
        return Result.success("密码重置成功");
    }
    
    /**
     * 用户管理 - 更新用户状态
     */
    @PutMapping("/admin/users/{id}/status")
    public Result updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        userService.updateUserStatus(id, status);
        return Result.success("用户状态更新成功");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/user/info")
    public Result getCurrentUserInfo() {
        User user = userService.getCurrentUserInfo();
        return Result.success(user);
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/user/info")
    public Result updateCurrentUserInfo(
            @RequestBody User user,
            @RequestHeader(value = "Authorization", required = false) String token) {
        System.out.println("收到更新用户信息请求, 用户名: " + user.getUsername() + ", ID: " + user.getId());
        System.out.println("请求头中的Authorization: " + (token != null ? (token.length() > 20 ? token.substring(0, 20) + "..." : token) : "null"));
        
        try {
            // 如果传入的token不为空且用户ID为空，尝试从token解析用户ID
            if (token != null && !token.isEmpty() && user.getId() == null) {
                try {
                    Long userId = JwtUtil.getUserId(token);
                    if (userId != null) {
                        user.setId(userId);
                        System.out.println("已从token解析用户ID: " + userId);
                    }
                } catch (Exception e) {
                    System.out.println("从token解析用户ID失败: " + e.getMessage());
                }
            }
            
            userService.updateCurrentUserInfo(user);
            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            System.out.println("更新用户信息失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改当前用户密码
     */
    @PutMapping("/user/password")
    public Result updateCurrentUserPassword(
            @RequestBody Map<String, String> params,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Long userId = null;
            
            // 从请求参数中获取用户ID
            if (params.containsKey("userId") && params.get("userId") != null) {
                try {
                    userId = Long.parseLong(params.get("userId"));
                    System.out.println("从请求参数获取到用户ID: " + userId);
                } catch (NumberFormatException e) {
                    System.out.println("请求参数中的userId格式不正确: " + e.getMessage());
                }
            }
            
            // 如果请求参数中没有用户ID，尝试从token解析
            if (userId == null && token != null && !token.isEmpty()) {
                try {
                    userId = JwtUtil.getUserId(token);
                    System.out.println("从token解析用户ID: " + userId);
                } catch (Exception e) {
                    System.out.println("从token解析用户ID失败: " + e.getMessage());
                }
            }
            
            // 如果仍然无法获取用户ID，使用getCurrentUserId方法
            if (userId == null) {
                // 调用原方法不传userId，使用getCurrentUserId
                userService.updateCurrentUserPassword(
                    params.get("oldPassword"),
                    params.get("newPassword")
                );
            } else {
                // 调用修改后的方法，传递userId
                userService.updateCurrentUserPasswordWithId(
                    params.get("oldPassword"),
                    params.get("newPassword"),
                    userId
                );
            }
            
            return Result.success("密码修改成功");
        } catch (Exception e) {
            System.out.println("修改密码失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传用户头像
     */
    @PostMapping("/upload/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            // 获取当前用户ID
            Long userId = null;
            try {
                User currentUser = userService.getCurrentUserInfo();
                if (currentUser != null) {
                    userId = currentUser.getId();
                }
            } catch (Exception e) {
                // 如果获取当前用户信息失败，不影响上传，但记录日志
                System.out.println("Warning: 未能获取当前用户信息: " + e.getMessage());
            }
            
            // 调用服务层方法处理上传
            return userService.uploadAvatar(file, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户姓名
     */
    @GetMapping("/user/name")
    public Result getCurrentUserName() {
        try {
            User currentUser = userService.getCurrentUserInfo();
            Map<String, String> data = new HashMap<>();
            if (currentUser != null) {
                String name = currentUser.getName();
                if (name == null || name.isEmpty()) {
                    name = currentUser.getUsername();
                }
                data.put("name", name);
            } else {
                // 当用户未登录或找不到用户信息时返回默认名称
                data.put("name", "游客");
            }
            return Result.success(data);
        } catch (Exception e) {
            // 捕获所有异常，仍然返回成功状态，但使用默认名称
            Map<String, String> data = new HashMap<>();
            data.put("name", "游客");
            System.out.println("获取用户名出错: " + e.getMessage());
            return Result.success(data);
        }
    }
    
    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/user/{id}")
    public Result getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            if (user != null) {
                // 清除敏感信息
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error("用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }
}