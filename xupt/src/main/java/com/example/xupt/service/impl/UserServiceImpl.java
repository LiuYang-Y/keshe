package com.example.xupt.service.impl;

import com.example.xupt.mapper.UserMapper;
import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.example.xupt.service.UserService;
import com.example.xupt.utils.JwtUtil;
import com.example.xupt.utils.MailUtil;
import com.example.xupt.utils.Md5Util;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private MailUtil mailUtil;
    
    @Value("${user.avatar.upload.path:D:/Code/ShoppingMall/avatar}")
    private String avatarUploadPath;

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public void register(User user, String role) {
        // 检查用户名是否存在
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(Md5Util.getMD5String(user.getPassword()));
        user.setRole(role);
        user.setStatus(1); // 默认启用状态
        
        userMapper.insert(user);
    }
    @Override
    public String login(String username, String password) {
        // 查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证密码
        if (!Md5Util.checkPassword(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号违规封禁，无法登录");
        }

        // 生成JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("claims", new HashMap<String, Object>() {{
            put("id", user.getId());
            put("username", user.getUsername());
            put("role", user.getRole());
            put("status", user.getStatus());
        }});
        String token = JwtUtil.genToken(claims);

        // 存储Redis（有效期12小时）
        stringRedisTemplate.opsForValue().set(token, token, 12, TimeUnit.HOURS);

        return token;
    }
    // UserServiceImpl.java新增实现
    @Override
    public void sendCode(String email) {
        // 验证邮箱是否注册
        User user = userMapper.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("邮箱未注册");
        }

        // 生成6位随机验证码
        String code = String.format("%06d", new java.util.Random().nextInt(999999));

        // 存储到Redis（5分钟有效）
        stringRedisTemplate.opsForValue().set(
                "login:code:" + email,
                code,
                5,
                TimeUnit.MINUTES
        );

        try {
            // 发送邮件
            mailUtil.sendVerificationCode(email, code);
        } catch (Exception e) {
            throw new RuntimeException("邮件发送失败，请稍后重试");
        }
    }
    @Override
    public String loginWithCode(String email, String code) {
        // 验证验证码
        String redisKey = "login:code:" + email;
        String redisCode = stringRedisTemplate.opsForValue().get(redisKey);

        if (redisCode == null || !redisCode.equals(code)) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 删除已用验证码
        stringRedisTemplate.delete(redisKey);

        // 获取用户信息
        User user = userMapper.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号违规封禁，无法登录");
        }

        // 生成JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("claims", new HashMap<String, Object>() {{
            put("id", user.getId());
            put("username", user.getUsername());
            put("role", user.getRole());
            put("status", user.getStatus());
        }});
        String token = JwtUtil.genToken(claims);

        // 存储Redis（有效期12小时）
        stringRedisTemplate.opsForValue().set(token, token, 12, TimeUnit.HOURS);

        return token;
    }
    

    
    // UserServiceImpl.java
    @Override
    public void sendForgetCode(String email) {
        // 验证邮箱是否注册
        User user = userMapper.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("邮箱未注册");
        }

        // 生成6位随机验证码
        String code = String.format("%06d", new java.util.Random().nextInt(999999));

        // 存储到Redis（5分钟有效）
        stringRedisTemplate.opsForValue().set(
                "forget:code:" + email,
                code,
                5,
                TimeUnit.MINUTES
        );

        try {
            // 发送密码重置邮件
            mailUtil.sendPasswordResetCode(email, code);
        } catch (Exception e) {
            throw new RuntimeException("邮件发送失败，请稍后重试");
        }
    }

    @Override
    public void resetPassword(String email, String code, String newPassword) {
        // 验证验证码
        String redisKey = "forget:code:" + email;
        String redisCode = stringRedisTemplate.opsForValue().get(redisKey);

        if (redisCode == null || !redisCode.equals(code)) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 删除验证码
        stringRedisTemplate.delete(redisKey);

        // 更新密码（MD5加密）
        String encryptedPassword = Md5Util.getMD5String(newPassword);
        userMapper.updatePasswordByEmail(email, encryptedPassword);
    }

    // 实现用户管理相关接口方法
    
    @Override
    public PageInfo<User> getUserList(Map<String, Object> params) {
        // 获取分页参数
        Integer pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        
        // 设置分页
        PageHelper.startPage(pageNum, pageSize);
        
        // 执行查询
        List<User> userList = userMapper.findUserList(params);
        
        // 处理结果，将密码置空
        userList.forEach(user -> user.setPassword(null));
        
        // 返回PageInfo对象
        return new PageInfo<>(userList);
    }
    
    @Override
    public Map<String, Integer> getUserStats() {
        Map<String, Integer> stats = new HashMap<>();
        
        // 统计各类用户数量
        stats.put("total", userMapper.countUsers());
        stats.put("adminCount", userMapper.countAdmins());
        stats.put("normalCount", userMapper.countNormalUsers());
        stats.put("disabledCount", userMapper.countDisabledUsers());
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getUserMonthlyStats() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取用户总数
        result.put("total", userMapper.countUsers());
        
        // 获取用户注册日期列表（用于前端自行处理）
        List<String> registrationDates = userMapper.getRegistrationDates();
        result.put("registrationDates", registrationDates);
        
        // 获取按月统计的注册数据
        List<Map<String, Object>> monthlyStats = userMapper.getMonthlyRegistrationStats();
        
        // 将monthlyStats转换为更易于前端使用的格式
        List<Map<String, Object>> formattedStats = new ArrayList<>();
        for (Map<String, Object> stat : monthlyStats) {
            Map<String, Object> formattedStat = new HashMap<>();
            formattedStat.put("month", stat.get("month"));
            formattedStat.put("newUsers", ((Number) stat.get("count")).intValue());
            formattedStats.add(formattedStat);
        }
        
        result.put("monthlyStats", formattedStats);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getNormalUserMonthlyStats() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取普通用户总数
        result.put("total", userMapper.countNormalUsers());
        
        // 获取普通用户注册日期列表
        List<String> registrationDates = userMapper.getNormalUserRegistrationDates();
        result.put("registrationDates", registrationDates);
        
        // 获取按月统计的普通用户注册数据（包含累计总数）
        List<Map<String, Object>> monthlyStats = userMapper.getMonthlyNormalUserRegistrationStatsWithTotal();
        
        // 将monthlyStats转换为更易于前端使用的格式
        List<Map<String, Object>> formattedStats = new ArrayList<>();
        for (Map<String, Object> stat : monthlyStats) {
            Map<String, Object> formattedStat = new HashMap<>();
            formattedStat.put("month", stat.get("month"));
            formattedStat.put("newUsers", ((Number) stat.get("new_users")).intValue());
            formattedStat.put("totalUsers", ((Number) stat.get("total_users")).intValue());
            formattedStats.add(formattedStat);
        }
        
        result.put("monthlyStats", formattedStats);
        
        return result;
    }
    
    @Override
    public void addUser(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        User emailUser = userMapper.findByEmail(user.getEmail());
        if (emailUser != null) {
            throw new RuntimeException("邮箱已被使用");
        }
        
        // 加密密码
        user.setPassword(Md5Util.getMD5String(user.getPassword()));
        
        // 插入数据
        userMapper.insert(user);
    }
    
    @Override
    public void updateUser(Long id, User user) {
        // 检查用户是否存在
        User existingUser = userMapper.findById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 如果邮箱有变更，检查是否与其他用户冲突
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            User emailUser = userMapper.findByEmail(user.getEmail());
            if (emailUser != null && !emailUser.getId().equals(id)) {
                throw new RuntimeException("邮箱已被其他用户使用");
            }
        }
        
        // 设置ID
        user.setId(id);
        
        // 更新用户信息
        userMapper.updateUser(user);
        System.out.println("已更新用户 ID: " + id + " 的信息");
    }
    
    @Override
    public void deleteUser(Long id) {
        // 检查用户是否存在
        User existingUser = userMapper.findById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 删除用户
        userMapper.deleteUser(id);
    }
    
    @Override
    public void resetUserPassword(Long id) {
        // 检查用户是否存在
        User existingUser = userMapper.findById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 重置为默认密码：123456
        String defaultPassword = Md5Util.getMD5String("123456");
        userMapper.resetPassword(id, defaultPassword);
    }
    
    @Override
    public void updateUserStatus(Long id, Integer status) {
        // 检查用户是否存在
        User existingUser = userMapper.findById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查状态值是否合法
        if (status != 0 && status != 1) {
            throw new RuntimeException("状态值无效");
        }
        
        // 更新状态
        userMapper.updateStatus(id, status);
    }

    @Override
    public User getCurrentUserInfo() {
        // 从SecurityContext中获取当前用户ID
        Long userId = getCurrentUserId();
        
        // 如果未获取到用户ID，返回null
        if (userId == null) {
            return null;
        }
        
        // 查询用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }
        
        // 清除敏感信息
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateCurrentUserInfo(User user) {
        Long userId = null;
        
        // 如果传递的用户对象包含ID，优先使用该ID
        if (user.getId() != null) {
            userId = user.getId();
            System.out.println("使用传入的用户ID: " + userId);
        } else {
            // 获取当前用户ID
            userId = getCurrentUserId();
            if (userId == null) {
                throw new RuntimeException("未登录或会话已过期，无法获取当前用户信息");
            }
            System.out.println("使用getCurrentUserId获取的用户ID: " + userId);
            // 设置ID，防止修改其他用户信息
            user.setId(userId);
        }
        
        // 获取当前用户的完整信息
        User existingUser = userMapper.findById(userId);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查邮箱是否被其他用户使用（如果邮箱有变更）
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            User emailUser = userMapper.findByEmail(user.getEmail());
            if (emailUser != null && !emailUser.getId().equals(userId)) {
                throw new RuntimeException("该邮箱已被其他用户使用");
            }
        }
        
        // 更新用户信息
        userMapper.updateUser(user);
        System.out.println("已更新用户 ID: " + userId + " 的信息");
    }

    @Override
    public void updateCurrentUserPassword(String oldPassword, String newPassword) {
        // 获取当前用户信息
        Long userId = getCurrentUserId();
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证原密码
        if (!Md5Util.checkPassword(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 更新密码
        String encryptedPassword = Md5Util.getMD5String(newPassword);
        userMapper.resetPassword(userId, encryptedPassword);
    }

    @Override
    public void updateCurrentUserPasswordWithId(String oldPassword, String newPassword, Long userId) {
        // 检查用户ID是否有效
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        // 根据指定的用户ID获取用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证原密码
        if (!Md5Util.checkPassword(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 更新密码
        String encryptedPassword = Md5Util.getMD5String(newPassword);
        userMapper.resetPassword(userId, encryptedPassword);
        
        System.out.println("已成功修改用户ID " + userId + " 的密码");
    }

    @Override
    public void updateCurrentUserAvatar(String avatarUrl) {
        // 获取当前用户ID
        Long userId = getCurrentUserId();
        
        // 创建User对象并设置avatar字段
        User user = new User();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        
        // 更新用户信息
        userMapper.updateUser(user);
    }
    
    @Override
    public Result uploadAvatar(MultipartFile file, Long userId) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        
        try {
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }
            
            // 检查文件大小（限制为2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }
            
            // 确保目录存在
            File uploadDir = new File(avatarUploadPath);
            if (!uploadDir.exists()) {
                boolean mkdirSuccess = uploadDir.mkdirs();
                if (!mkdirSuccess) {
                    return Result.error("创建头像存储目录失败");
                }
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.error("无效的文件名");
            }
            
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 生成子目录（按日期分类）
            String subDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            File dateDir = new File(uploadDir, subDir);
            if (!dateDir.exists()) {
                boolean mkdirSuccess = dateDir.mkdirs();
                if (!mkdirSuccess) {
                    return Result.error("创建日期目录失败");
                }
            }
            
            // 保存文件
            Path filePath = Paths.get(dateDir.getPath(), fileName);
            Files.write(filePath, file.getBytes());
            
            // 返回可访问的URL路径
            String avatarUrl = "/avatar/" + subDir + "/" + fileName;
            
            // 如果提供了用户ID，则更新用户头像
            if (userId != null) {
                User user = new User();
                user.setId(userId);
                user.setAvatar(avatarUrl);
                userMapper.updateUser(user);
                System.out.println("已更新用户ID " + userId + " 的头像: " + avatarUrl);
            } else {
                System.out.println("头像已上传但不更新用户信息（userId为null）: " + avatarUrl);
            }
            
            Map<String, String> data = new HashMap<>();
            data.put("avatarUrl", avatarUrl);
            
            return Result.success(data);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }
    
    // 获取当前用户ID的辅助方法
    private Long getCurrentUserId() {
        // 从JWT令牌或会话中获取当前用户ID
        try {
            // 获取当前线程中的认证信息
            String token = JwtUtil.getCurrentToken();
            if (token != null) {
                // 从JWT中解析用户ID
                return JwtUtil.getUserId(token);
            }
            // 如果没有token，返回null而不是抛出异常
            return null;
        } catch (Exception e) {
            // 记录异常但不抛出，允许继续处理
            System.out.println("获取当前用户ID失败: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public User getUserById(Long id) {
        if (id == null) {
            return null;
        }
        return userMapper.findById(id);
    }
}