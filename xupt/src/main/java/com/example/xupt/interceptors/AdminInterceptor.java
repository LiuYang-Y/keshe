package com.example.xupt.interceptors;

import com.example.xupt.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * 管理员权限拦截器
 * 用于拦截非管理员用户访问管理员接口
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        
        // 检查用户角色
        String role = (String) claims.get("role");
        
        // 如果不是管理员，拒绝访问
        if (!"admin".equals(role)) {
            // 返回403 Forbidden状态码
            response.setStatus(403);
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"权限不足，仅管理员可访问\"}");
            return false;
        }
        
        // 是管理员，放行
        return true;
    }
} 