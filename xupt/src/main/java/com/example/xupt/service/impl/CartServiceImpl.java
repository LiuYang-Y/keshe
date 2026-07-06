package com.example.xupt.service.impl;

import com.example.xupt.mapper.CartMapper;
import com.example.xupt.mapper.ProductMapper;
import com.example.xupt.mapper.UserMapper;
import com.example.xupt.pojo.Cart;
import com.example.xupt.pojo.Product;
import com.example.xupt.pojo.Result;
import com.example.xupt.pojo.User;
import com.example.xupt.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 添加或更新购物车
     * @param userId 用户ID
     * @param productId 商品ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result addOrUpdateCart(Long userId, Long productId, Integer quantity) {
        // 校验用户和商品是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Product product = productMapper.selectProductById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        // 检查商品是否已下架
        if (product.getStatus() == 0) {
            return Result.error("该商品已下架");
        }
        
        // 校验商品库存
        if (product.getStock() < quantity) {
            return Result.error("商品库存不足");
        }

        // 查询是否已存在该商品的购物车记录
        Cart existingCart = cartMapper.findByUserIdAndProductId(userId, productId);

        if (existingCart != null) {
            // 已存在，更新数量
            existingCart.setQuantity(quantity);
            int rows = cartMapper.updateQuantity(existingCart);
            if (rows > 0) {
                return Result.success(null, "更新购物车成功");
            } else {
                return Result.error("更新购物车失败");
            }
        } else {
            // 不存在，新增记录
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            
            int rows = cartMapper.insert(cart);
            if (rows > 0) {
                return Result.success(null, "添加到购物车成功");
            } else {
                return Result.error("添加到购物车失败");
            }
        }
    }

    /**
     * 获取购物车列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 购物车列表及分页信息
     */
    @Override
    public Result getCartList(Long userId, Integer page, Integer pageSize) {
        // 默认分页参数
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        // 查询购物车列表
        List<Cart> cartList = cartMapper.findByUserId(userId, offset, pageSize);
        
        // 查询总数
        int total = cartMapper.countByUserId(userId);
        
        // 计算总金额
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            if (cart.getProduct() != null && cart.getProduct().getPrice() != null) {
                // 使用BigDecimal的multiply方法，将单价乘以数量
                BigDecimal itemPrice = cart.getProduct().getPrice().multiply(
                    new BigDecimal(cart.getQuantity())
                );
                totalPrice = totalPrice.add(itemPrice);
            }
        }
        
        // 构建返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", cartList);
        resultMap.put("total", total);
        resultMap.put("page", page);
        resultMap.put("pageSize", pageSize);
        resultMap.put("totalPrice", totalPrice);
        
        return Result.success(resultMap);
    }

    /**
     * 删除购物车商品
     * @param id 购物车ID
     * @param userId 用户ID，用于权限验证
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result deleteCartItem(Long id, Long userId) {
        // 查询购物车记录
        Cart cart = cartMapper.findById(id);
        
        if (cart == null) {
            return Result.error("购物车记录不存在");
        }
        
        // 校验权限
        if (!cart.getUserId().equals(userId)) {
            return Result.error("无权操作此购物车记录");
        }
        
        // 执行删除
        int rows = cartMapper.deleteById(id);
        if (rows > 0) {
            return Result.success(null, "删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 更新购物车商品数量
     * @param id 购物车ID
     * @param userId 用户ID，用于权限验证
     * @param quantity 新的商品数量
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result updateCartItemQuantity(Long id, Long userId, Integer quantity) {
        // 检查数量是否有效
        if (quantity == null || quantity < 1) {
            return Result.error("商品数量必须大于0");
        }
        
        // 查询购物车记录
        Cart cart = cartMapper.findById(id);
        
        if (cart == null) {
            return Result.error("购物车记录不存在");
        }
        
        // 校验权限
        if (!cart.getUserId().equals(userId)) {
            return Result.error("无权操作此购物车记录");
        }
        
        // 校验商品库存
        Product product = productMapper.selectProductById(cart.getProductId());
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        if (product.getStock() < quantity) {
            return Result.error("商品库存不足");
        }
        
        // 更新数量
        cart.setQuantity(quantity);
        int rows = cartMapper.updateQuantity(cart);
        
        if (rows > 0) {
            return Result.success(null, "更新数量成功");
        } else {
            return Result.error("更新数量失败");
        }
    }

    /**
     * 清空购物车
     * @param userId 用户ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result clearCart(Long userId) {
        int rows = cartMapper.clearCart(userId);
        return Result.success(null, "清空购物车成功，共删除" + rows + "项");
    }

    /**
     * 检查商品是否已在购物车中
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 操作结果，包含是否在购物车中的标志
     */
    @Override
    public Result checkInCart(Long userId, Long productId) {
        // 查询是否存在该商品的购物车记录
        Cart cart = cartMapper.findByUserIdAndProductId(userId, productId);
        
        // 构建返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("inCart", cart != null);
        if (cart != null) {
            resultMap.put("cartId", cart.getId());
            resultMap.put("quantity", cart.getQuantity());
        }
        
        return Result.success(resultMap);
    }

    /**
     * 获取购物车商品数量
     * @param userId 用户ID
     * @return 操作结果，包含购物车商品数量
     */
    @Override
    public Result getCartCount(Long userId) {
        int count = cartMapper.countByUserId(userId);
        
        // 构建返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", count);
        
        return Result.success(resultMap);
    }

    /**
     * 根据ID列表获取购物车商品
     * @param userId 用户ID
     * @param cartIds 购物车ID列表
     * @return 操作结果，包含购物车商品列表
     */
    @Override
    public Result getCartListByIds(Long userId, List<Long> cartIds) {
        if (cartIds == null || cartIds.isEmpty()) {
            return Result.error("购物车ID列表不能为空");
        }
        
        // 查询指定ID的购物车商品
        List<Cart> cartList = cartMapper.findByIds(userId, cartIds);
        
        if (cartList.isEmpty()) {
            return Result.error("未找到指定的购物车商品");
        }
        
        // 计算总金额
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            if (cart.getProduct() != null && cart.getProduct().getPrice() != null) {
                BigDecimal itemPrice = cart.getProduct().getPrice().multiply(
                    new BigDecimal(cart.getQuantity())
                );
                totalPrice = totalPrice.add(itemPrice);
            }
        }
        
        // 构建返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", cartList);
        resultMap.put("total", cartList.size());
        resultMap.put("totalPrice", totalPrice);
        
        return Result.success(resultMap);
    }
} 