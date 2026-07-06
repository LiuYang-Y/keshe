package com.example.xupt.service.impl;

import com.example.xupt.mapper.AddressMapper;
import com.example.xupt.mapper.OrderMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.pojo.Address;
import com.example.xupt.pojo.Order;
import com.example.xupt.pojo.OrderDTO;
import com.example.xupt.pojo.Product;
import com.example.xupt.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 生成唯一订单号
     * 格式：年月日时分秒+用户ID后四位+四位随机数
     * @param userId 用户ID
     * @return 订单号
     */
    private String generateOrderNo(Long userId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStr = sdf.format(new Date());
        
        // 用户ID后四位，不足四位前面补0
        String userIdStr = String.format("%04d", userId % 10000);
        
        // 四位随机数
        Random random = new Random();
        String randomStr = String.format("%04d", random.nextInt(10000));
        
        // 组合成订单号
        return "ORD" + timeStr + userIdStr + randomStr;
    }

    /**
     * 创建订单
     * 使用悲观锁确保库存一致性
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public Long createOrder(Order order) {
        // 参数校验
        if (order == null || order.getUserId() == null || order.getProductId() == null || order.getQuantity() == null) {
            logger.error("创建订单参数不完整");
            throw new IllegalArgumentException("创建订单参数不完整");
        }
        
        try {
            // 查询商品信息
            Product product = productMapper.selectProductById(order.getProductId());
            if (product == null) {
                logger.error("商品不存在，ID: {}", order.getProductId());
                throw new IllegalArgumentException("商品不存在");
            }
            
            // 设置订单信息
            order.setOrderNo(generateOrderNo(order.getUserId()));
            order.setPrice(product.getPrice()); // 使用当前商品价格
            order.setTotalPrice(product.getPrice().multiply(new BigDecimal(order.getQuantity()))); // 计算总价
            order.setStatus(0); // 0: 待支付
            order.setLastStatus(0); // 初始状态，上一个状态也是待支付
            
            // 设置评价状态为false（未评价）
            order.setReviewed(false);
            
            // 获取收货地址信息
            Long addressId = Long.valueOf(order.getRecvAddress());
            Address address = addressMapper.selectById(addressId);
            if (address == null) {
                logger.error("收货地址不存在，地址ID: {}", addressId);
                throw new RuntimeException("收货地址不存在");
            }
            
            // 扣减库存
            int stockResult = productMapper.decreaseStock(product.getId(), order.getQuantity());
            if (stockResult <= 0) {
                logger.error("扣减库存失败，商品ID: {}, 数量: {}", product.getId(), order.getQuantity());
                throw new RuntimeException("扣减库存失败");
            }
            
            // 设置退款相关默认值
            order.setRefundStatus(0); // 默认无退款
            
            // 保存订单
            logger.info("保存订单信息, 订单号: {}", order.getOrderNo());
            orderMapper.insert(order);
            
            logger.info("订单创建成功，订单ID: {}, 订单号: {}", order.getId(), order.getOrderNo());
            return order.getId();
        } catch (Exception e) {
            logger.error("创建订单时发生异常", e);
            throw new RuntimeException("创建订单失败");
        }
    }

    @Override
    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    /**
     * 根据订单号查询订单
     */
    @Override
    public Order getOrderByOrderNo(String orderNo) {
        return orderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public List<Order> listOrdersByUserIdAndStatus(Long userId, Integer status) {
        return orderMapper.selectByUserIdAndStatus(userId, status);
    }

    /**
     * 更新订单状态
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long id, Integer status) {
        logger.info("更新订单状态，订单ID: {}, 新状态: {}", id, status);
        return orderMapper.updateStatus(id, status) > 0;
    }

    /**
     * 取消订单
     * 同时恢复商品库存
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public boolean cancelOrder(Long id) {
        logger.info("开始取消订单，订单ID: {}", id);
        
        // 1. 查询订单信息
        Order order = orderMapper.selectById(id);
        if (order == null) {
            logger.error("订单不存在，订单ID: {}", id);
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 检查订单状态，只有待支付的订单可以取消
        if (order.getStatus() != 0) {
            logger.error("订单状态不允许取消，订单ID: {}, 当前状态: {}", id, order.getStatus());
            throw new RuntimeException("订单状态不允许取消");
        }
        
        // 3. 更新订单状态为已取消(4)
        boolean updateResult = updateOrderStatus(id, 4);
        if (!updateResult) {
            logger.error("更新订单状态失败，订单ID: {}", id);
            throw new RuntimeException("更新订单状态失败");
        }
        
        // 4. 恢复商品库存
        int stockResult = productMapper.increaseStock(order.getProductId(), order.getQuantity());
        if (stockResult <= 0) {
            logger.error("恢复库存失败，商品ID: {}, 数量: {}", order.getProductId(), order.getQuantity());
            throw new RuntimeException("恢复库存失败");
        }
        
        // 5. 减少商品销量（如果之前增加过）
        productMapper.decreaseSales(order.getProductId(), order.getQuantity());
        
        logger.info("订单取消成功，订单ID: {}", id);
        return true;
    }

    /**
     * 删除订单（逻辑删除）
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public boolean deleteOrder(Long id) {
        logger.info("删除订单，订单ID: {}", id);
        // 由于数据库中没有删除标志，实际可能需要硬删除或自行添加删除标志字段
        Order order = new Order();
        order.setId(id);
        order.setStatus(4); // 标记为已取消
        
        return orderMapper.updateByPrimaryKeySelective(order) > 0;
    }

    @Override
    public int countOrdersByUserIdAndStatus(Long userId, Integer status) {
        return orderMapper.countByUserIdAndStatus(userId, status);
    }

    /**
     * 调试用：获取所有订单数据
     */
    @Override
    public List<Map<String, Object>> getAllOrdersForDebug() {
        String sql = "SELECT id, order_no, user_id, status, product_id, quantity, price, total_price, " +
                    "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') as created_at, " +
                    "DATE_FORMAT(updated_at, '%Y-%m-%d %H:%i:%s') as updated_at " +
                    "FROM `order` LIMIT 100";
        logger.info("执行SQL调试查询: {}", sql);
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        logger.info("查询到 {} 条订单记录", result.size());
        return result;
    }

    @Override
    public OrderDTO getOrderDTOById(Long id) {
        logger.info("获取订单详情带商品信息，订单ID: {}", id);
        
        // 获取订单基本信息
        Order order = orderMapper.selectById(id);
        if (order == null) {
            logger.warn("订单不存在，ID: {}", id);
            return null;
        }
        
        // 转换为DTO，包含商品信息
        OrderDTO orderDTO = OrderDTO.fromOrder(order);
        
        // 确保评价状态始终有值（即使是null也设置为false）
        if (orderDTO.getReviewed() == null) {
            logger.warn("订单 {} 的reviewed字段为null，设置为false", order.getId());
            orderDTO.setReviewed(false);
        }
        
        if (order.getProductId() != null) {
            logger.info("查询商品信息，商品ID: {}", order.getProductId());
            Product product = productMapper.selectProductById(order.getProductId());
            if (product != null) {
                // 设置商品信息
                orderDTO.setProductName(product.getName());
                orderDTO.setProductDescription(product.getDescription());
                orderDTO.setProductImageUrl(product.getImageUrl());
                orderDTO.setProductCategoryId(product.getCategoryId());
                
                logger.info("成功获取商品信息: 名称={}, 图片URL={}", product.getName(), product.getImageUrl());
            } else {
                logger.warn("未找到商品信息，商品ID: {}", order.getProductId());
                // 设置默认值，避免前端出现null
                orderDTO.setProductName("商品信息已不存在");
                orderDTO.setProductDescription("");
                orderDTO.setProductImageUrl("");
            }
        } else {
            logger.warn("订单没有关联商品ID，订单ID: {}", id);
        }
        
        // 查询用户信息，获取用户名
        if (order.getUserId() != null) {
            try {
                // 使用Mapper方法获取用户名
                String userName = orderMapper.getUserNameById(order.getUserId());
                if (userName != null && !userName.isEmpty()) {
                    orderDTO.setUserName(userName);
                    logger.info("成功获取用户名: {}", userName);
                } else {
                    orderDTO.setUserName("用户" + order.getUserId());
                    logger.warn("未能获取用户名，用户ID: {}", order.getUserId());
                }
            } catch (Exception e) {
                logger.error("查询用户名失败，用户ID: {}", order.getUserId(), e);
                orderDTO.setUserName("用户" + order.getUserId());
            }
        }
        
        // 获取完整地址信息
        try {
            // 检查是否为有效地址ID
            if (order.getRecvAddress() != null && !order.getRecvAddress().isEmpty()) {
                try {
                    // 尝试解析为地址ID
                    Long addressId = Long.valueOf(order.getRecvAddress());
                    
                    // 使用Mapper方法获取完整地址
                    String address = orderMapper.getAddressById(addressId);
                    if (address != null && !address.isEmpty()) {
                        orderDTO.setFullAddress(address);
                        logger.info("成功获取地址信息: {}", address);
                    } else {
                        orderDTO.setFullAddress("地址ID: " + addressId + " (未找到详情)");
                        logger.warn("未能获取地址信息，地址ID: {}", addressId);
                    }
                } catch (NumberFormatException e) {
                    // 不是数字格式，直接使用recvAddress作为地址
                    orderDTO.setFullAddress(order.getRecvAddress());
                    logger.info("使用订单中的地址信息: {}", order.getRecvAddress());
                }
            } else {
                orderDTO.setFullAddress("未提供地址");
                logger.warn("订单没有提供地址信息，订单ID: {}", id);
            }
        } catch (Exception e) {
            logger.error("处理地址信息失败，订单ID: {}", id, e);
            orderDTO.setFullAddress(order.getRecvAddress() != null ? order.getRecvAddress() : "地址信息获取失败");
        }
        
        logger.info("订单DTO构建完成: ID={}, 用户名={}, 地址={}", 
                   id, orderDTO.getUserName(), orderDTO.getFullAddress());
        return orderDTO;
    }

    @Override
    public List<OrderDTO> listOrderDTOsByUserIdAndStatus(Long userId, Integer status) {
        logger.info("查询用户订单带商品信息，用户ID: {}, 状态: {}", userId, status);
        
        // 查询用户订单列表
        List<Order> orders = orderMapper.selectByUserIdAndStatus(userId, status);
        if (orders == null || orders.isEmpty()) {
            logger.info("未查询到订单记录");
            return new ArrayList<>();
        }
        
        logger.info("查询到{}条订单记录", orders.size());
        
        // 转换为包含商品信息的DTO列表
        List<OrderDTO> orderDTOs = new ArrayList<>();
        for (Order order : orders) {
            OrderDTO orderDTO = OrderDTO.fromOrder(order);
            
            // 确保评价状态始终有值（即使是null也设置为false）
            if (orderDTO.getReviewed() == null) {
                logger.warn("订单 {} 的reviewed字段为null，设置为false", order.getId());
                orderDTO.setReviewed(false);
            }
            
            // 获取关联的商品信息
            if (order.getProductId() != null) {
                Product product = productMapper.selectProductById(order.getProductId());
                if (product != null) {
                    orderDTO.setProductName(product.getName());
                    orderDTO.setProductDescription(product.getDescription());
                    orderDTO.setProductImageUrl(product.getImageUrl());
                    orderDTO.setProductCategoryId(product.getCategoryId());
                }
            }
            
            orderDTOs.add(orderDTO);
        }
        
        return orderDTOs;
    }

    /**
     * 分页查询用户订单列表，并包含商品信息
     */
    @Override
    public List<OrderDTO> pageOrderDTOsByUserIdAndStatus(Long userId, Integer status, int offset, int limit) {
        logger.info("分页查询用户订单，用户ID: {}, 状态: {}, 偏移量: {}, 每页数量: {}", userId, status, offset, limit);
        
        // 使用分页参数获取基本订单列表
        List<Order> orders = orderMapper.selectPageByUserIdAndStatus(userId, status, offset, limit);
        if (orders == null || orders.isEmpty()) {
            logger.info("未查询到订单记录");
            return new ArrayList<>();
        }
        
        logger.info("查询到{}条订单记录", orders.size());
        
        // 转换为DTO列表
        List<OrderDTO> orderDTOs = new ArrayList<>();
        for (Order order : orders) {
            OrderDTO orderDTO = OrderDTO.fromOrder(order);
            
            // 确保评价状态始终有值（即使是null也设置为false）
            if (orderDTO.getReviewed() == null) {
                logger.warn("订单 {} 的reviewed字段为null，设置为false", order.getId());
                orderDTO.setReviewed(false);
            }
            
            // 获取关联的商品信息
            if (order.getProductId() != null) {
                Product product = productMapper.selectProductById(order.getProductId());
                if (product != null) {
                    orderDTO.setProductName(product.getName());
                    orderDTO.setProductDescription(product.getDescription());
                    orderDTO.setProductImageUrl(product.getImageUrl());
                    orderDTO.setProductCategoryId(product.getCategoryId());
                    
                    logger.debug("订单{} 关联商品: {}", order.getId(), product.getName());
                } else {
                    // 如果商品已不存在，设置默认值
                    orderDTO.setProductName("商品信息已不存在");
                    orderDTO.setProductDescription("");
                    orderDTO.setProductImageUrl("");
                    
                    logger.warn("订单{} 关联商品ID {} 已不存在", order.getId(), order.getProductId());
                }
            }
            
            orderDTOs.add(orderDTO);
        }
        
        return orderDTOs;
    }

    /**
     * 取消超时未支付的订单
     * 整体方法不使用事务，而是为每个订单的取消单独开启事务
     */
    @Override
    public int cancelTimeoutOrders(int timeoutMinutes) {
        logger.info("检查并取消超时未支付订单，超时时间: {} 分钟", timeoutMinutes);
        return orderMapper.cancelTimeoutOrders(timeoutMinutes);
    }

    /**
     * 统计指定状态的订单数量
     */
    @Override
    public int countOrdersByStatus(Integer status) {
        logger.info("统计状态为 {} 的订单数量", status);
        return orderMapper.countByStatus(status);
    }
    
    /**
     * 统计所有订单数量
     */
    @Override
    public int countAllOrders() {
        logger.info("统计所有订单数量");
        return orderMapper.countAll();
    }
    
    /**
     * 根据各种参数查询订单列表
     */
    @Override
    public List<OrderDTO> getOrdersByParams(Map<String, Object> params, int offset, int limit) {
        logger.info("根据参数查询订单列表: params={}, offset={}, limit={}", params, offset, limit);
        
        // 获取基本订单列表
        List<Order> orders = orderMapper.selectByParams(params, offset, limit);
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 转换为DTO列表
        List<OrderDTO> orderDTOs = new ArrayList<>();
        for (Order order : orders) {
            OrderDTO orderDTO = OrderDTO.fromOrder(order);
            
            // 确保评价状态始终有值（即使是null也设置为false）
            if (orderDTO.getReviewed() == null) {
                logger.warn("订单 {} 的reviewed字段为null，设置为false", order.getId());
                orderDTO.setReviewed(false);
            }
            
            // 获取关联的商品信息
            if (order.getProductId() != null) {
                Product product = productMapper.selectProductById(order.getProductId());
                if (product != null) {
                    orderDTO.setProductName(product.getName());
                    orderDTO.setProductDescription(product.getDescription());
                    orderDTO.setProductImageUrl(product.getImageUrl());
                    orderDTO.setProductCategoryId(product.getCategoryId());
                }
            }
            
            // 查询用户信息，获取用户名
            if (order.getUserId() != null) {
                try {
                    // 使用Mapper方法获取用户名
                    String userName = orderMapper.getUserNameById(order.getUserId());
                    if (userName != null && !userName.isEmpty()) {
                        orderDTO.setUserName(userName);
                        logger.info("成功获取用户名: {}", userName);
                    } else {
                        orderDTO.setUserName("用户" + order.getUserId());
                        logger.warn("未能获取用户名，用户ID: {}", order.getUserId());
                    }
                } catch (Exception e) {
                    logger.error("查询用户名失败，用户ID: {}", order.getUserId(), e);
                    orderDTO.setUserName("用户" + order.getUserId());
                }
            }
            
            // 获取完整地址信息
            try {
                // 检查是否为有效地址ID
                if (order.getRecvAddress() != null && !order.getRecvAddress().isEmpty()) {
                    try {
                        // 尝试解析为地址ID
                        Long addressId = Long.valueOf(order.getRecvAddress());
                        
                        // 使用Mapper方法获取完整地址
                        String address = orderMapper.getAddressById(addressId);
                        if (address != null && !address.isEmpty()) {
                            orderDTO.setFullAddress(address);
                            logger.info("成功获取地址信息: {}", address);
                        } else {
                            orderDTO.setFullAddress("地址ID: " + addressId + " (未找到详情)");
                            logger.warn("未能获取地址信息，地址ID: {}", addressId);
                        }
                    } catch (NumberFormatException e) {
                        // 不是数字格式，直接使用recvAddress作为地址
                        orderDTO.setFullAddress(order.getRecvAddress());
                        logger.info("使用订单中的地址信息: {}", order.getRecvAddress());
                    }
                } else {
                    orderDTO.setFullAddress("未提供地址");
                    logger.warn("订单没有提供地址信息，订单ID: {}", order.getId());
                }
            } catch (Exception e) {
                logger.error("处理地址信息失败，订单ID: {}", order.getId(), e);
                orderDTO.setFullAddress(order.getRecvAddress() != null ? order.getRecvAddress() : "地址信息获取失败");
            }
            
            orderDTOs.add(orderDTO);
        }
        
        return orderDTOs;
    }
    
    /**
     * 统计符合条件的订单数量
     */
    @Override
    public int countOrdersByParams(Map<String, Object> params) {
        logger.info("统计符合条件的订单数量: params={}", params);
        return orderMapper.countByParams(params);
    }

    @Override
    public boolean updateOrderReviewStatus(Long orderId, boolean reviewed) {
        try {
            // 检查订单ID是否有效
            if (orderId == null || orderId <= 0) {
                logger.error("更新订单评价状态失败：无效的订单ID");
                return false;
            }
            
            // 检查该订单是否存在
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                logger.error("更新订单评价状态失败：订单不存在，ID={}", orderId);
                return false;
            }
            
            // 检查订单状态，只有已完成的订单才能评价
            if (order.getStatus() != 3) {
                logger.error("更新订单评价状态失败：订单状态不是已完成，ID={}, status={}", orderId, order.getStatus());
                return false;
            }
            
            // 更新评价状态
            int rows = orderMapper.updateOrderReviewStatus(orderId, reviewed);
            return rows > 0;
        } catch (Exception e) {
            logger.error("更新订单评价状态时发生异常", e);
            return false;
        }
    }
} 