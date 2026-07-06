package com.example.xupt.utils;

import java.util.Map;

/**
 * ThreadLocal 工具类
 */
@SuppressWarnings("all")
public class ThreadLocalUtil {
    //提供ThreadLocal对象,
    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    //根据键获取值
    public static Map<String, Object> get(){
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            System.out.println("ThreadLocalUtil.get() - ThreadLocal中没有数据");
        } else {
            System.out.println("ThreadLocalUtil.get() - 获取ThreadLocal数据: " + map);
        }
        return map;
    }
	
    //存储键值对
    public static void set(Map<String, Object> map){
        if (map == null) {
            System.out.println("ThreadLocalUtil.set() - 警告：尝试存储null值到ThreadLocal");
            return;
        }
        System.out.println("ThreadLocalUtil.set() - 存储ThreadLocal数据: " + map);
        // 记录是否包含token和id等关键数据
        if (map.containsKey("token")) {
            String token = map.get("token").toString();
            System.out.println("ThreadLocalUtil.set() - 包含token: " + (token.length() > 20 ? token.substring(0, 20) + "..." : token));
        }
        if (map.containsKey("id")) {
            System.out.println("ThreadLocalUtil.set() - 包含用户ID: " + map.get("id"));
        }
        if (map.containsKey("claims")) {
            System.out.println("ThreadLocalUtil.set() - 包含claims数据");
        }
        THREAD_LOCAL.set(map);
    }


    //清除ThreadLocal 防止内存泄漏
    public static void remove(){
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map != null) {
            System.out.println("ThreadLocalUtil.remove() - 清除ThreadLocal数据: " + map);
        } else {
            System.out.println("ThreadLocalUtil.remove() - 清除ThreadLocal数据 (ThreadLocal为空)");
        }
        THREAD_LOCAL.remove();
    }
    
    /**
     * 获取当前登录用户的ID
     * @return 当前用户ID
     */
    public static Long getCurrentUserId() {
        System.out.println("ThreadLocalUtil.getCurrentUserId() - 开始获取当前用户ID");
        Map<String, Object> map = get();
        if (map == null) {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - ThreadLocal为空，用户未登录");
            throw new RuntimeException("用户未登录");
        }
        
        System.out.println("ThreadLocalUtil.getCurrentUserId() - ThreadLocal数据: " + map);
        
        // 尝试直接从map获取id
        Object id = map.get("id");
        if (id != null) {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - 从ThreadLocal直接获取到ID: " + id + " (类型: " + id.getClass().getName() + ")");
            try {
                return convertToLong(id);
            } catch (Exception e) {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 转换ID失败: " + e.getMessage());
            }
        } else {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - ThreadLocal中不存在直接的id字段");
        }
        
        // 尝试从claims获取id
        Object claimsObj = map.get("claims");
        if (claimsObj instanceof Map) {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - 尝试从claims中获取ID");
            @SuppressWarnings("unchecked")
            Map<String, Object> claims = (Map<String, Object>) claimsObj;
            System.out.println("ThreadLocalUtil.getCurrentUserId() - claims内容: " + claims);
            
            id = claims.get("id");
            if (id != null) {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 从claims中获取到ID: " + id + " (类型: " + id.getClass().getName() + ")");
                try {
                    return convertToLong(id);
                } catch (Exception e) {
                    System.out.println("ThreadLocalUtil.getCurrentUserId() - 转换claims中的ID失败: " + e.getMessage());
                }
            } else {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - claims中不存在id字段");
            }
            
            // 检查是否有嵌套的claims
            Object nestedClaimsObj = claims.get("claims");
            if (nestedClaimsObj instanceof Map) {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 尝试从嵌套的claims.claims中获取ID");
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedClaims = (Map<String, Object>) nestedClaimsObj;
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 嵌套claims内容: " + nestedClaims);
                
                id = nestedClaims.get("id");
                if (id != null) {
                    System.out.println("ThreadLocalUtil.getCurrentUserId() - 从嵌套的claims.claims中获取到ID: " + id + " (类型: " + id.getClass().getName() + ")");
                    try {
                        return convertToLong(id);
                    } catch (Exception e) {
                        System.out.println("ThreadLocalUtil.getCurrentUserId() - 转换嵌套claims中的ID失败: " + e.getMessage());
                    }
                } else {
                    System.out.println("ThreadLocalUtil.getCurrentUserId() - 嵌套claims中不存在id字段");
                }
            } else {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - claims中不存在嵌套的claims字段或者类型不是Map");
            }
        } else {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - ThreadLocal中不存在claims字段或者类型不是Map");
        }
        
        // 尝试从token获取id
        Object tokenObj = map.get("token");
        if (tokenObj != null) {
            try {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 尝试从token解析获取ID, token: " + tokenObj.toString().substring(0, Math.min(tokenObj.toString().length(), 20)) + "...");
                String token = tokenObj.toString();
                Long userId = JwtUtil.getUserId(token);
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 从token成功解析到用户ID: " + userId);
                return userId;
            } catch (Exception e) {
                System.out.println("ThreadLocalUtil.getCurrentUserId() - 从token解析ID失败: " + e.getMessage());
                e.printStackTrace(); // 打印堆栈以便调试
            }
        } else {
            System.out.println("ThreadLocalUtil.getCurrentUserId() - ThreadLocal中不存在token字段");
        }
        
        System.out.println("ThreadLocalUtil.getCurrentUserId() - 无法从ThreadLocal获取用户ID，所有尝试都失败了");
        throw new RuntimeException("无法获取用户ID");
    }
    
    /**
     * 将不同类型的ID转换为Long
     */
    private static Long convertToLong(Object id) {
        try {
            if (id == null) {
                System.out.println("convertToLong - 传入的ID为null");
                throw new RuntimeException("ID不能为null");
            }
            
            System.out.println("convertToLong - 尝试将 " + id + " (类型: " + id.getClass().getName() + ") 转换为Long");
            
            if (id instanceof Integer) {
                return ((Integer) id).longValue();
            } else if (id instanceof Long) {
                return (Long) id;
            } else if (id instanceof String) {
                return Long.parseLong((String) id);
            } else if (id instanceof Double) {
                return ((Double) id).longValue();
            } else if (id instanceof Float) {
                return ((Float) id).longValue();
            } else if (id instanceof Number) {
                return ((Number) id).longValue();
            }
            
            System.out.println("convertToLong - 不支持的ID类型: " + id.getClass().getName());
            throw new RuntimeException("无法转换ID类型: " + id.getClass().getName());
        } catch (Exception e) {
            System.out.println("convertToLong - 转换异常: " + e.getMessage());
            throw new RuntimeException("ID转换异常: " + e.getMessage(), e);
        }
    }
}
