package com.example.xupt.controller;

import com.alibaba.fastjson.JSONObject;
import com.example.xupt.pojo.Order;
import com.example.xupt.service.OrderService;
import com.example.xupt.utils.PayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Map;

/**
 * 专门用于处理重定向的控制器
 */
@Controller
public class RedirectController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private PayUtil payUtil;

    /**
     * 支付成功重定向
     * @param request HTTP请求
     * @return HTML页面
     */
    @GetMapping("/pay-success")
    @ResponseBody
    public String redirectToPaySuccess(HttpServletRequest request) {
        // 获取所有请求参数
        Enumeration<String> paramNames = request.getParameterNames();
        StringBuilder params = new StringBuilder();
        String orderNo = null;
        
        while(paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            
            if ("out_trade_no".equals(paramName)) {
                orderNo = paramValue;
            }
            
            params.append(paramName).append("=").append(paramValue).append("&");
        }
        
        System.out.println("-------- 支付宝同步回调 --------");
        System.out.println("收到支付成功回调，参数：" + params.toString());
        System.out.println("订单号: " + orderNo);
        
        // 如果有订单号，尝试更新订单状态
        if (orderNo != null && !orderNo.isEmpty()) {
            try {
                // 1. 直接更新订单状态
                Order order = orderService.getOrderByOrderNo(orderNo);
                if (order != null && order.getStatus() == 0) {
                    boolean updated = orderService.updateOrderStatus(order.getId(), 1);
                    System.out.println("RedirectController直接更新订单状态: " + (updated ? "成功" : "失败"));
                }
                
                // 2. 查询支付宝订单状态并再次尝试更新
                if (payUtil != null) {
                    try {
                        String queryResult = payUtil.query(orderNo);
                        JSONObject jsonObject = JSONObject.parseObject(queryResult);
                        Object responseObj = jsonObject.get("alipay_trade_query_response");
                        
                        if (responseObj != null) {
                            Map<String, Object> responseMap = (Map<String, Object>) responseObj;
                            String tradeStatus = (String) responseMap.get("trade_status");
                            
                            if ("TRADE_SUCCESS".equals(tradeStatus) && order != null && order.getStatus() == 0) {
                                boolean updated = orderService.updateOrderStatus(order.getId(), 1);
                                System.out.println("通过查询支付宝状态更新订单: " + (updated ? "成功" : "失败"));
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("查询支付宝订单状态出错: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.out.println("处理订单状态更新出错: " + e.getMessage());
            }
        }
        System.out.println("--------------------------------");
        
        // 返回HTML内容，自动跳转到前端页面
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<title>支付成功</title>");
        
        if (orderNo != null && !orderNo.isEmpty()) {
            html.append("<meta http-equiv=\"refresh\" content=\"0; url=http://localhost:5173/#/paysuccess?orderNo=").append(orderNo).append("\">");
        } else {
            html.append("<meta http-equiv=\"refresh\" content=\"0; url=http://localhost:5173/#/paysuccess\">");
        }
        
        html.append("<script>");
        html.append("console.log('支付成功回调，即将跳转...');");
        html.append("setTimeout(function() {");
        if (orderNo != null && !orderNo.isEmpty()) {
            html.append("  window.location.href = 'http://localhost:5173/#/paysuccess?orderNo=").append(orderNo).append("';");
        } else {
            html.append("  window.location.href = 'http://localhost:5173/#/paysuccess';");
        }
        html.append("}, 100);");
        html.append("</script>");
        html.append("</head>");
        html.append("<body>");
        html.append("<h1>支付成功，正在跳转...</h1>");
        html.append("<p>如果没有自动跳转，请<a href=\"http://localhost:5173/#/paysuccess");
        if (orderNo != null && !orderNo.isEmpty()) {
            html.append("?orderNo=").append(orderNo);
        }
        html.append("\">点击这里</a></p>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * 支付失败重定向
     * @param request HTTP请求
     * @return HTML页面
     */
    @GetMapping("/pay-fail")
    @ResponseBody
    public String redirectToPayFail(HttpServletRequest request) {
        // 获取所有请求参数
        Enumeration<String> paramNames = request.getParameterNames();
        StringBuilder params = new StringBuilder();
        String orderNo = null;
        
        while(paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            
            if ("out_trade_no".equals(paramName)) {
                orderNo = paramValue;
            }
            
            params.append(paramName).append("=").append(paramValue).append("&");
        }
        
        System.out.println("-------- 支付宝失败回调 --------");
        System.out.println("收到支付失败回调，参数：" + params.toString());
        System.out.println("订单号: " + orderNo);
        System.out.println("--------------------------------");
        
        // 返回HTML内容，自动跳转到前端页面
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<title>支付失败</title>");
        
        if (orderNo != null && !orderNo.isEmpty()) {
            html.append("<meta http-equiv=\"refresh\" content=\"0; url=http://localhost:5173/#/payfail?orderNo=").append(orderNo).append("\">");
        } else {
            html.append("<meta http-equiv=\"refresh\" content=\"0; url=http://localhost:5173/#/payfail\">");
        }
        
        html.append("<script>");
        html.append("console.log('支付失败回调，即将跳转...');");
        html.append("setTimeout(function() {");
        if (orderNo != null && !orderNo.isEmpty()) {
            html.append("  window.location.href = 'http://localhost:5173/#/payfail?orderNo=").append(orderNo).append("';");
        } else {
            html.append("  window.location.href = 'http://localhost:5173/#/payfail';");
        }
        html.append("}, 100);");
        html.append("</script>");
        html.append("</head>");
        html.append("<body>");
        html.append("<h1>支付失败，正在跳转...</h1>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * 订单列表重定向
     * @return HTML页面
     */
    @GetMapping("/orders-list")
    @ResponseBody
    public String redirectToOrders() {
        // 返回HTML内容，自动跳转到前端页面
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<title>订单列表</title>");
        html.append("<meta http-equiv=\"refresh\" content=\"0; url=http://localhost:5173/#/orders\">");
        html.append("<script>");
        html.append("console.log('订单列表跳转...');");
        html.append("setTimeout(function() {");
        html.append("  window.location.href = 'http://localhost:5173/#/orders';");
        html.append("}, 100);");
        html.append("</script>");
        html.append("</head>");
        html.append("<body>");
        html.append("<h1>正在跳转到订单列表...</h1>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }
} 