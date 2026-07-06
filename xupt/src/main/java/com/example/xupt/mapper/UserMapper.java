// UserMapper.java
package com.example.xupt.mapper;

import com.example.xupt.pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username, password, name, role, email, status, avatar) " +
            "VALUES(#{username}, #{password}, #{name}, #{role}, #{email}, #{status}, #{avatar})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);
    @Select("SELECT * FROM user WHERE username = #{username} AND role = #{role}")
    User findByUsernameAndRole(@Param("username") String username, @Param("role") String role);
    // UserMapper.java新增方法
    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(String email);
    // UserMapper.java
    @Update("UPDATE user SET password = #{password} WHERE email = #{email}")
    void updatePasswordByEmail(@Param("email") String email, @Param("password") String password);

    // 用户管理接口新增方法
    // 分页查询用户列表（支持条件过滤）
    @Select("<script>" +
            "SELECT * FROM user " +
            "<where>" +
            "   <if test='username != null and username != \"\"'>" +
            "       username LIKE CONCAT('%', #{username}, '%') " +
            "   </if>" +
            "   <if test='status != null and status != \"\"'>" +
            "       AND status = #{status} " +
            "   </if>" +
            "   <if test='role != null and role != \"\"'>" +
            "       AND role = #{role} " +
            "   </if>" +
            "</where>" +
            "ORDER BY id DESC" +
            "</script>")
    List<User> findUserList(Map<String, Object> params);

    // 根据ID查找用户
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    // 更新用户信息
    @Update("<script>" +
            "UPDATE user " +
            "<set>" +
            "   <if test='name != null'>name = #{name},</if>" +
            "   <if test='email != null'>email = #{email},</if>" +
            "   <if test='role != null'>role = #{role},</if>" +
            "   <if test='status != null'>status = #{status},</if>" +
            "   <if test='avatar != null'>avatar = #{avatar},</if>" +
            "   updated_at = NOW()" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    void updateUser(User user);

    // 删除用户
    @Delete("DELETE FROM user WHERE id = #{id}")
    void deleteUser(Long id);

    // 重置用户密码
    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    void resetPassword(@Param("id") Long id, @Param("password") String password);

    // 修改用户状态
    @Update("UPDATE user SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    // 统计用户数量
    @Select("SELECT COUNT(*) FROM user")
    int countUsers();

    // 统计管理员数量
    @Select("SELECT COUNT(*) FROM user WHERE role = 'admin'")
    int countAdmins();

    // 统计普通用户数量
    @Select("SELECT COUNT(*) FROM user WHERE role = 'user'")
    int countNormalUsers();

    // 统计禁用用户数量
    @Select("SELECT COUNT(*) FROM user WHERE status = 0")
    int countDisabledUsers();

    // 获取用户注册日期列表
    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS registration_date FROM user ORDER BY created_at")
    List<String> getRegistrationDates();
    
    // 按月统计用户注册数量
    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, COUNT(*) AS count " +
            "FROM user " +
            "GROUP BY DATE_FORMAT(created_at, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> getMonthlyRegistrationStats();

    // 获取普通用户注册日期列表
    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS registration_date FROM user WHERE role = 'user' ORDER BY created_at")
    List<String> getNormalUserRegistrationDates();
    
    // 按月统计普通用户注册数量
    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, COUNT(*) AS count " +
            "FROM user " +
            "WHERE role = 'user' " +
            "GROUP BY DATE_FORMAT(created_at, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> getMonthlyNormalUserRegistrationStats();
    
    // 按月统计普通用户注册数量，同时返回每月的累计总数
    @Select("WITH months AS (" +
            "  SELECT DISTINCT DATE_FORMAT(created_at, '%Y-%m') AS month " +
            "  FROM user " +
            "  WHERE role = 'user' " +
            "  ORDER BY month" +
            "), " +
            "monthly_counts AS (" +
            "  SELECT " +
            "    DATE_FORMAT(created_at, '%Y-%m') AS month, " +
            "    COUNT(*) AS new_users " +
            "  FROM user " +
            "  WHERE role = 'user' " +
            "  GROUP BY DATE_FORMAT(created_at, '%Y-%m')" +
            ") " +
            "SELECT " +
            "  m.month, " +
            "  COALESCE(mc.new_users, 0) AS new_users, " +
            "  (SELECT COUNT(*) FROM user WHERE role = 'user' AND DATE_FORMAT(created_at, '%Y-%m') <= m.month) AS total_users " +
            "FROM months m " +
            "LEFT JOIN monthly_counts mc ON m.month = mc.month " +
            "ORDER BY m.month")
    List<Map<String, Object>> getMonthlyNormalUserRegistrationStatsWithTotal();
}