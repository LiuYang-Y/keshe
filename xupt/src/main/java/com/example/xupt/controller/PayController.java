package com.example.xupt.controller;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.example.xupt.pojo.Order;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.OrderService;
import com.example.xupt.utils.PayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * 支付控制器
 */
@RestController
@RequestMapping("/api/pay")
public class PayController {

    @Autowired
    private PayUtil payUtil;

    @Autowired
    private OrderService orderService;

    /**
     * 使用支付宝沙箱支付订单 (POST方式)
     * @param params 包含订单ID的请求参数
     * @param request HTTP请求
     * @return 支付表单HTML
     * @throws AlipayApiException 支付宝API异常
     */
    @PostMapping("/alipay")
    public String aliPayPost(@RequestBody Map<String, Object> params, HttpServletRequest request) 
            throws AlipayApiException {
        // 从请求体中获取订单ID
        Long orderId = Long.valueOf(params.get("id").toString());
        
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return "请先登录";
        }
        
        // 获取订单信息
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return "订单不存在或无权操作";
        }
        
        // 检查订单状态是否为待支付
        if (order.getStatus() != 0) {
            return "只有待支付订单才能支付";
        }
        
        // 发送支付请求，获取支付页面
        String result = payUtil.sendRequestToAlipay(
                order.getOrderNo(),
                order.getTotalPrice().floatValue(), 
                "商城订单-" + order.getOrderNo()
        );
        
        return result;
    }

    /**
     * 使用支付宝沙箱支付订单 (GET方式)
     * @param orderId 订单ID
     * @param request HTTP请求
     * @param response HTTP响应
     * @throws IOException IO异常
     * @throws AlipayApiException 支付宝API异常
     */
    @GetMapping("/alipay/{orderId}")
    public void aliPay(@PathVariable Long orderId, HttpServletRequest request, HttpServletResponse response) 
            throws IOException, AlipayApiException {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.write("请先登录");
            out.flush();
            out.close();
            return;
        }
        
        // 获取订单信息
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.write("订单不存在或无权操作");
            out.flush();
            out.close();
            return;
        }
        
        // 检查订单状态是否为待支付
        if (order.getStatus() != 0) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.write("只有待支付订单才能支付");
            out.flush();
            out.close();
            return;
        }
        
        // 发送支付请求，获取支付页面
        String result = payUtil.sendRequestToAlipay(
                order.getOrderNo(),
                order.getTotalPrice().floatValue(), 
                "商城订单-" + order.getOrderNo()
        );
        
        // 设置响应内容类型为HTML
        response.setContentType("text/html;charset=utf-8");
        // 输出支付宝返回的HTML表单
        PrintWriter out = response.getWriter();
        out.write(result);
        out.flush();
        out.close();
    }
    
    /**
     * 支付宝同步回调，支付成功后跳转到此接口
     * @param request HTTP请求
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    @GetMapping("/toSuccess")
    public void toSuccess(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 获取订单号
        String outTradeNo = request.getParameter("out_trade_no");
        System.out.println("===> 支付宝同步回调 toSuccess，订单号: " + outTradeNo);
        
        if (outTradeNo != null && !outTradeNo.isEmpty()) {
            try {
                // 直接更新订单状态为已支付
                Order order = orderService.getOrderByOrderNo(outTradeNo);
                if (order != null && order.getStatus() == 0) {
                    // 更新订单状态为已支付(状态码1)
                    boolean updated = orderService.updateOrderStatus(order.getId(), 1);
                    System.out.println("同步回调直接更新订单状态结果: " + (updated ? "成功" : "失败"));
                }
                
                // 查询支付宝订单状态
                String queryResult = payUtil.query(outTradeNo);
                System.out.println("===> 支付宝订单查询结果: " + queryResult);
                
                try {
                    // 解析JSON结果
                    JSONObject jsonObject = JSONObject.parseObject(queryResult);
                    Object responseObj = jsonObject.get("alipay_trade_query_response");
                    Map<String, Object> responseMap = (Map<String, Object>) responseObj;
                    
                    // 获取交易状态
                    String tradeStatus = (String) responseMap.get("trade_status");
                    System.out.println("===> 支付宝交易状态: " + tradeStatus);
                    
                    if ("TRADE_SUCCESS".equals(tradeStatus)) {
                        // 支付成功，更新订单状态
                        if (order != null && order.getStatus() == 0) {
                            orderService.updateOrderStatus(order.getId(), 1);
                            System.out.println("===> 订单支付成功：" + outTradeNo);
                        } else {
                            System.out.println("===> 订单已处理或不存在: " + outTradeNo);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("===> 解析支付宝查询结果异常: " + e.getMessage());
                }
                
                // 重定向到前端支付成功页面
                response.sendRedirect("http://localhost:5173/#/paysuccess?orderNo=" + outTradeNo);
                return;
            } catch (Exception e) {
                System.out.println("===> 支付回调处理异常: " + e.getMessage());
                e.printStackTrace();
                response.sendRedirect("http://localhost:5173/#/payfail?orderNo=" + outTradeNo);
                return;
            }
        }
        
        // 默认重定向到订单列表
        response.sendRedirect("http://localhost:5173/#/orders");
    }
    
    /**
     * 查询订单支付状态
     * @param orderNo 订单号
     * @param request HTTP请求
     * @return 操作结果
     */
    @GetMapping("/query/{orderNo}")
    public Result queryPayStatus(@PathVariable String orderNo, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 获取订单信息
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在或无权操作");
        }
        
        try {
            // 查询支付宝订单状态
            String result = payUtil.query(orderNo);
            
            // 解析JSON结果
            JSONObject jsonObject = JSONObject.parseObject(result);
            Object responseObj = jsonObject.get("alipay_trade_query_response");
            Map<String, Object> responseMap = (Map<String, Object>) responseObj;
            
            // 获取交易状态
            String tradeStatus = (String) responseMap.get("trade_status");
            
            if ("TRADE_SUCCESS".equals(tradeStatus) && order.getStatus() == 0) {
                // 支付成功，更新订单状态
                orderService.updateOrderStatus(order.getId(), 1);
                System.out.println("API查询更新订单状态成功：" + orderNo);
            }
            
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询支付状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 支付宝异步通知处理
     * 实际项目中需要验证签名和业务逻辑
     * @param request HTTP请求
     * @return 处理结果
     */
    @PostMapping("/notify/alipay")
    @ResponseBody
    public String alipayNotify(HttpServletRequest request) {
        // 获取支付宝POST过来的信息
        String orderNo = request.getParameter("out_trade_no");
        String tradeStatus = request.getParameter("trade_status");
        
        System.out.println("===> 收到支付宝异步通知，订单号：" + orderNo + "，交易状态：" + tradeStatus);
        
        // 商户订单号
        if (orderNo != null && "TRADE_SUCCESS".equals(tradeStatus)) {
            // 支付成功，更新订单状态
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order != null && order.getStatus() == 0) {
                // 更新订单状态为已支付(状态码1)
                boolean result = orderService.updateOrderStatus(order.getId(), 1);
                if (result) {
                    System.out.println("===> 异步通知更新订单状态成功：" + orderNo);
                    return "success";
                }
            } else {
                System.out.println("===> 订单已处理或不存在: " + orderNo);
                return "success"; // 返回成功避免支付宝重复通知
            }
        }
        
        System.out.println("===> 异步通知处理失败，订单号：" + orderNo);
        return "failure";
    }
    
    /**
     * 支付成功后的前端同步回调
     * @param request HTTP请求
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    @GetMapping("/return")
    public void alipayReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 获取订单号
        String orderNo = request.getParameter("out_trade_no");
        System.out.println("支付宝同步回调，订单号：" + orderNo);
        
        // 重定向到订单详情页面
        if (orderNo != null && !orderNo.isEmpty()) {
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order != null) {
                response.sendRedirect("http://localhost:5173/#/orders/detail/" + order.getId());
                return;
            }
        }
        
        response.sendRedirect("http://localhost:5173/#/orders");
    }
} 