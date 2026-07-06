package com.example.xupt.controller;

import com.example.xupt.pojo.Order;
import com.example.xupt.pojo.OrderParam;
import com.example.xupt.pojo.OrderPage;
import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.OrderDTO;
import com.example.xupt.service.OrderService;
import com.example.xupt.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     * @param orderParam 订单参数
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping
    public Result createOrder(@RequestBody OrderParam orderParam, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        
        // 打印调试信息
        System.out.println("===== 订单创建请求 =====");
        System.out.println("会话中用户ID: " + userId);
        System.out.println("Authorization 头: " + request.getHeader("Authorization"));
        System.out.println("X-User-ID 头: " + request.getHeader("X-User-ID"));
        System.out.println("请求参数: " + orderParam);
        System.out.println("======================");
        
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 检查地址和电话参数
        if (orderParam.getRecvAddress() == null || orderParam.getRecvAddress().isEmpty()) {
            return Result.error("收货地址不能为空");
        }
        if (orderParam.getRecvPhone() == null || orderParam.getRecvPhone().isEmpty()) {
            return Result.error("收货电话不能为空");
        }
        
        try {
            // 处理多商品订单
            if (orderParam.getItems() != null && !orderParam.getItems().isEmpty()) {
                List<Long> orderIds = new ArrayList<>();
                
                // 遍历处理每个商品项
                for (Map<String, Object> item : orderParam.getItems()) {
                    Long productId = null;
                    Integer quantity = null;
                    
                    // 获取商品ID
                    Object productIdObj = item.get("productId");
                    if (productIdObj != null) {
                        if (productIdObj instanceof Integer) {
                            productId = ((Integer) productIdObj).longValue();
                        } else if (productIdObj instanceof Long) {
                            productId = (Long) productIdObj;
                        } else if (productIdObj instanceof String) {
                            productId = Long.parseLong((String) productIdObj);
                        }
                    }
                    
                    // 获取商品数量
                    Object quantityObj = item.get("quantity");
                    if (quantityObj != null) {
                        if (quantityObj instanceof Integer) {
                            quantity = (Integer) quantityObj;
                        } else if (quantityObj instanceof String) {
                            quantity = Integer.parseInt((String) quantityObj);
                        }
                    }
                    
                    // 检查商品ID和数量
                    if (productId == null) {
                        return Result.error("商品ID不能为空");
                    }
                    if (quantity == null || quantity <= 0) {
                        return Result.error("商品数量必须大于0");
                    }
                    
                    // 创建单个商品订单
                    Order order = new Order();
                    order.setProductId(productId);
                    order.setQuantity(quantity);
                    order.setRecvAddress(orderParam.getRecvAddress());
                    order.setRecvPhone(orderParam.getRecvPhone());
                    order.setRemark(orderParam.getRemark());
                    order.setUserId(userId);
                    
                    // 创建订单并保存ID
                    Long orderId = orderService.createOrder(order);
                    orderIds.add(orderId);
                }
                
                // 返回所有创建的订单ID
                return Result.success(orderIds, "订单创建成功");
            } 
            // 处理单商品订单（兼容旧版本）
            else if (orderParam.getProductId() != null) {
                // 检查参数
                if (orderParam.getQuantity() == null || orderParam.getQuantity() <= 0) {
                    return Result.error("商品数量必须大于0");
                }
                
                // 创建订单
                Order order = new Order();
                order.setProductId(orderParam.getProductId());
                order.setQuantity(orderParam.getQuantity());
                order.setRecvAddress(orderParam.getRecvAddress());
                order.setRecvPhone(orderParam.getRecvPhone());
                order.setRemark(orderParam.getRemark());
                order.setUserId(userId);
                
                Long orderId = orderService.createOrder(order);
                return Result.success(orderId, "订单创建成功");
            }
            else {
                return Result.error("商品信息不能为空");
            }
        } catch (Exception e) {
            return Result.error("订单创建失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单详情
     * @param id 订单ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @GetMapping("/{id}")
    public Result getOrderDetail(@PathVariable Long id, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 使用包含商品信息的DTO方法获取订单详情
            OrderDTO orderDTO = orderService.getOrderDTOById(id);
            
            // 验证订单所有权
            if (orderDTO == null || !orderDTO.getUserId().equals(userId)) {
                return Result.error("订单不存在或无权查看");
            }
            
            return Result.success(orderDTO);
        } catch (Exception e) {
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户订单列表
     * @param status 订单状态（可选）
     * @param page 页码
     * @param pageSize 每页数量
     * @param request HTTP请求
     * @return 操作结果
     */
    @GetMapping
    public Result getOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request
    ) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            List<Order> orders = orderService.listOrdersByUserIdAndStatus(userId, status);
            int total = orderService.countOrdersByUserIdAndStatus(userId, status);
            
            // 创建包含列表和总数的Map
            Map<String, Object> result = new HashMap<>();
            result.put("list", orders);
            result.put("total", total);
            
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }

    /**
     * 取消订单
     * @param id 订单ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/{id}/cancel")
    public Result cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 先检查订单是否存在及归属
            Order order = orderService.getOrderById(id);
            if (order == null || !order.getUserId().equals(userId)) {
                return Result.error("订单不存在或无权操作");
            }
            
            // 检查订单状态是否可取消
            if (order.getStatus() != 0) {
                return Result.error("只有待支付订单才能取消");
            }
            
            boolean success = orderService.cancelOrder(id);
            if (success) {
                return Result.success(null, "订单取消成功");
            } else {
                return Result.error("订单取消失败");
            }
        } catch (Exception e) {
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }

    /**
     * 删除订单
     * @param id 订单ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteOrder(@PathVariable Long id, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 先检查订单是否存在及归属
            Order order = orderService.getOrderById(id);
            if (order == null || !order.getUserId().equals(userId)) {
                return Result.error("订单不存在或无权操作");
            }
            
            boolean success = orderService.deleteOrder(id);
            if (success) {
                return Result.success(null, "订单删除成功");
            } else {
                return Result.error("订单删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }

    /**
     * 支付后更新订单状态
     * @param id 订单ID
     * @return 操作结果
     */
    @PostMapping("/{id}/pay")
    public Result payOrder(@PathVariable Long id, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 获取订单信息
        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在或无权操作");
        }
        
        // 只有待支付的订单才能修改状态
        if (order.getStatus() != 0) {
            return Result.error("只有待支付的订单可以更新状态");
        }
        
        // 更新订单状态为已支付(状态码1)
        boolean success = orderService.updateOrderStatus(id, 1);
        if (success) {
            Order updatedOrder = orderService.getOrderById(id);
            return Result.success(updatedOrder, "订单状态更新成功");
        } else {
            return Result.error("订单状态更新失败");
        }
    }

    /**
     * 根据用户ID获取订单列表（包含商品信息）
     * @param userId 用户ID（从路径中获取）
     * @param status 订单状态（可选）
     * @param page 页码
     * @param pageSize 每页数量
     * @return 操作结果
     */
    @GetMapping("/user/{userId}/with-product")
    public Result getOrdersWithProductInfo(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        
        try {
            System.out.println("查询用户ID: " + userId + " 的订单列表（包含商品信息）");
            // 获取带商品信息的订单列表
            List<OrderDTO> orders = orderService.listOrderDTOsByUserIdAndStatus(userId, status);
            System.out.println("查询结果: " + orders.size() + " 条订单");
            
            int total = orderService.countOrdersByUserIdAndStatus(userId, status);
            
            // 创建包含列表和总数的Map
            Map<String, Object> result = new HashMap<>();
            result.put("list", orders);
            result.put("total", total);
            
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            System.out.println("获取订单列表异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据用户ID和订单ID获取订单详情（包含商品信息）
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 操作结果
     */
    @GetMapping("/user/{userId}/detail/{orderId}/with-product")
    public Result getOrderDetailWithProduct(@PathVariable Long userId, @PathVariable Long orderId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        if (orderId == null) {
            return Result.error("订单ID不能为空");
        }
        
        try {
            System.out.println("查询用户ID: " + userId + " 的订单详情（包含商品信息）, 订单ID: " + orderId);
            OrderDTO orderDTO = orderService.getOrderDTOById(orderId);
            
            // 验证订单所有权
            if (orderDTO == null || !orderDTO.getUserId().equals(userId)) {
                return Result.error("订单不存在或无权查看");
            }
            
            return Result.success(orderDTO);
        } catch (Exception e) {
            System.out.println("获取订单详情异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    /**
     * 确认收货
     * @param id 订单ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/{id}/receive")
    public Result confirmReceiveOrder(@PathVariable Long id, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 获取订单信息
        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在或无权操作");
        }
        
        // 只有待收货的订单才能确认收货
        if (order.getStatus() != 2) {
            return Result.error("只有待收货的订单可以确认收货");
        }
        
        // 更新订单状态为已完成(状态码3)
        boolean success = orderService.updateOrderStatus(id, 3);
        if (success) {
            Order updatedOrder = orderService.getOrderById(id);
            return Result.success(updatedOrder, "确认收货成功");
        } else {
            return Result.error("确认收货失败");
        }
    }

    /**
     * 调试接口：查询所有订单（仅用于调试）
     * @return 所有订单数据
     */
    @GetMapping("/debug/all")
    public Result getAllOrdersForDebug() {
        try {
            // 直接从数据库执行SQL查询
            List<Map<String, Object>> orders = orderService.getAllOrdersForDebug();
            return Result.success(orders, "调试查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 通过订单号获取订单信息
     * @param orderNo 订单号
     * @param request HTTP请求
     * @return 操作结果
     */
    @GetMapping("/no/{orderNo}")
    public Result getOrderByOrderNo(@PathVariable String orderNo, HttpServletRequest request) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 获取订单信息
            Order order = orderService.getOrderByOrderNo(orderNo);
            
            // 验证订单所有权
            if (order == null || !order.getUserId().equals(userId)) {
                return Result.error("订单不存在或无权查看");
            }
            
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("获取订单信息失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询订单数据（前端页面使用）
     * @param status 订单状态（可选）
     * @param page 页码
     * @param pageSize 每页数量
     * @param request HTTP请求
     * @return 操作结果
     */
    @GetMapping("/page")
    public Result getOrdersByPage(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request
    ) {
        // 从session中获取用户ID
        Long userId = (Long) request.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 获取分页数据
            int offset = (page - 1) * pageSize;
            List<OrderDTO> orders = orderService.pageOrderDTOsByUserIdAndStatus(userId, status, offset, pageSize);
            int total = orderService.countOrdersByUserIdAndStatus(userId, status);
            
            // 创建分页结果对象，使用泛型指定OrderDTO类型
            OrderPage<OrderDTO> orderPage = new OrderPage<>();
            orderPage.setList(orders);
            orderPage.setTotal((long) total);
            
            return Result.success(orderPage, "查询成功");
        } catch (Exception e) {
            return Result.error("分页查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有订单的统计信息
     * @return 操作结果
     */
    @GetMapping("/stats")
    public Result getOrderStatistics() {
        try {
            // 获取所有订单状态的统计信息
            Map<String, Object> stats = new HashMap<>();
            stats.put("pendingPayment", orderService.countOrdersByStatus(0));
            stats.put("pendingShipment", orderService.countOrdersByStatus(1));
            stats.put("shipped", orderService.countOrdersByStatus(2));
            stats.put("completed", orderService.countOrdersByStatus(3));
            stats.put("cancelled", orderService.countOrdersByStatus(4));
            stats.put("total", orderService.countAllOrders());
            
            return Result.success(stats, "获取订单统计成功");
        } catch (Exception e) {
            return Result.error("获取订单统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员获取所有订单
     * @param page 页码
     * @param pageSize 每页大小
     * @param orderNo 订单号（可选）
     * @param status 订单状态（可选）
     * @param userId 用户ID（可选）
     * @return 操作结果
     */
    @GetMapping("/admin/list")
    public Result getOrdersForAdmin(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId
    ) {
        try {
            // 计算偏移量
            int offset = (page - 1) * pageSize;
            
            // 构建查询条件
            Map<String, Object> params = new HashMap<>();
            if (orderNo != null && !orderNo.isEmpty()) {
                params.put("orderNo", orderNo);
            }
            if (status != null) {
                params.put("status", status);
            }
            if (userId != null) {
                params.put("userId", userId);
            }
            
            // 查询订单
            List<OrderDTO> orders = orderService.getOrdersByParams(params, offset, pageSize);
            int total = orderService.countOrdersByParams(params);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", orders);
            result.put("total", total);
            
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            return Result.error("查询订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员更新订单状态
     * @param id 订单ID
     * @param statusMap 状态参数
     * @return 操作结果
     */
    @PostMapping("/admin/{id}/status")
    public Result updateOrderStatusByAdmin(
            @PathVariable Long id, 
            @RequestBody Map<String, Integer> statusMap
    ) {
        try {
            Integer status = statusMap.get("status");
            if (status == null) {
                return Result.error("状态参数不能为空");
            }
            
            // 验证状态值是否有效
            if (status < 0 || status > 4) {
                return Result.error("无效的订单状态值");
            }
            
            // 获取当前订单信息
            Order order = orderService.getOrderById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 更新订单状态
            boolean success = orderService.updateOrderStatus(id, status);
            
            if (success) {
                // 获取更新后的订单
                Order updatedOrder = orderService.getOrderById(id);
                return Result.success(updatedOrder, "订单状态更新成功");
            } else {
                return Result.error("订单状态更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新订单状态失败: " + e.getMessage());
        }
    }
} 