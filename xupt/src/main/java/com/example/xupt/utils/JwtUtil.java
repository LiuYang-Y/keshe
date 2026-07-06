package com.example.xupt.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static final String KEY = "xupt";
	
	//接收业务数据,生成token并返回
    public static String genToken(Map<String, Object> claims) {
        return JWT.create()
                .withClaim("claims", claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 12))
                .sign(Algorithm.HMAC256(KEY));
    }

	//接收token,验证token,并返回业务数据
    public static Map<String, Object> parseToken(String token) {
        return JWT.require(Algorithm.HMAC256(KEY))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }
    
    /**
     * 获取当前线程中的JWT令牌
     * @return 当前用户的JWT令牌，如果未登录则返回null
     */
    public static String getCurrentToken() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        if (claims == null) {
            return null;
        }
        
        // 从ThreadLocal中获取存储的token
        Object token = claims.get("token");
        if (token == null) {
            return null;
        }
        
        return token.toString();
    }
    
    /**
     * 从令牌中获取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public static Long getUserId(String token) {
        Map<String, Object> claims = parseToken(token);
        if (claims == null) {
            throw new RuntimeException("无效的令牌");
        }
        
        // 访问嵌套的claims中的id属性
        @SuppressWarnings("unchecked")
        Map<String, Object> nestedClaims = (Map<String, Object>) claims.get("claims");
        if (nestedClaims == null) {
            throw new RuntimeException("令牌中未包含用户信息");
        }
        
        Object id = nestedClaims.get("id");
        if (id == null) {
            throw new RuntimeException("令牌中未包含用户ID");
        }
        
        // 处理不同类型的ID
        if (id instanceof Integer) {
            return ((Integer) id).longValue();
        } else if (id instanceof Long) {
            return (Long) id;
        } else if (id instanceof String) {
            return Long.parseLong((String) id);
        }
        
        throw new RuntimeException("无法获取用户ID");
    }
}
