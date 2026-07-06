package com.example.xupt.interceptors;

import com.example.xupt.utils.JwtUtil;
import com.example.xupt.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //令牌验证
        String token = request.getHeader("Authorization"); //获取请求头中的令牌
        
        // 检查是否有Bearer前缀，如果有则去除
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去除"Bearer "前缀
        }
        
        try {
            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
            String redisToken = operations.get(token);
            if (redisToken == null) {
                //令牌失效
                throw new RuntimeException("令牌失效");
            }
            //解析令牌
            Map<String, Object> claims = (Map<String, Object>) JwtUtil.parseToken(token).get("claims");
            
            // 检查用户ID是否存在
            Object nestedClaims = claims.get("claims");
            if (nestedClaims instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> userClaims = (Map<String, Object>) nestedClaims;
                Object userId = userClaims.get("id");
                if (userId != null) {
                    // 将用户ID存入会话
                    request.getSession().setAttribute("userId", Long.valueOf(userId.toString()));
                }
            }
            
            // 也可以从请求头中获取用户ID
            String headerUserId = request.getHeader("X-User-ID");
            if (headerUserId != null && !headerUserId.isEmpty()) {
                request.getSession().setAttribute("userId", Long.valueOf(headerUserId));
            }

            //放行
            ThreadLocalUtil.set(claims);  // 存储嵌套后的用户信息
            return true;
        } catch (Exception e) {
            //令牌无效
            //响应401状态码
            response.setStatus(401);
            //不放行
            return false;
        }
    }
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //清理ThreadLocal
        ThreadLocalUtil.remove();
    }
}
