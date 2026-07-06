<template>
  <div class="cart-container">
    <!-- 使用通用导航栏 -->
    <TopNavBar />
    
    <!-- 加载中状态 -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <div class="loading-text">加载中...</div>
    </div>
    
    <!-- 购物车为空 -->
    <div v-else-if="cartItems.length === 0" class="empty-container">
      <div class="empty-cart-icon">🛒</div>
      <div class="empty-text">购物车还是空的</div>
      <button class="go-shopping-btn" @click="goToMall">去逛逛</button>
    </div>
    
    <!-- 购物车内容 -->
    <div v-else class="cart-content">
      <div class="cart-header-row">
        <div class="cart-column product-info">商品信息</div>
        <div class="cart-column product-price">单价</div>
        <div class="cart-column product-quantity">数量</div>
        <div class="cart-column product-subtotal">小计</div>
        <div class="cart-column product-action">操作</div>
      </div>
      
      <div class="cart-items">
        <div v-for="item in cartItems" :key="item.id" class="cart-item">
          <div class="cart-column product-info">
            <div class="product-image-container">
              <img :src="getImageUrl(item.product.imageUrl)" :alt="item.product.name" class="product-image">
            </div>
            <div class="product-details">
              <div class="product-name" @click="goToProduct(item.productId)">{{ item.product.name }}</div>
              <div v-if="item.product.stock < 10" class="stock-warning">
                {{ item.product.stock === 0 ? '已售罄' : `仅剩${item.product.stock}件` }}
              </div>
            </div>
          </div>
          
          <div class="cart-column product-price">
            ¥ {{ item.product.price }}
          </div>
          
          <div class="cart-column product-quantity">
            <div class="quantity-control">
              <button 
                class="quantity-btn decrease" 
                @click="decreaseQuantity(item)"
                :disabled="item.quantity <= 1 || updatingQuantity[item.id]"
              >-</button>
              <input 
                type="number" 
                v-model.number="item.quantity" 
                min="1" 
                :max="item.product.stock" 
                class="quantity-input"
                @blur="updateQuantity(item)"
                :disabled="updatingQuantity[item.id]"
              >
              <button 
                class="quantity-btn increase" 
                @click="increaseQuantity(item)"
                :disabled="item.quantity >= item.product.stock || updatingQuantity[item.id]"
              >+</button>
            </div>
            <div v-if="updatingQuantity[item.id]" class="updating-text">更新中...</div>
          </div>
          
          <div class="cart-column product-subtotal">
            ¥ {{ calculateSubtotal(item) }}
          </div>
          
          <div class="cart-column product-action">
            <button 
              class="delete-btn" 
              @click="confirmDelete(item)"
              :disabled="deletingItem[item.id]"
            >
              {{ deletingItem[item.id] ? '删除中...' : '删除' }}
            </button>
          </div>
        </div>
      </div>
      
      <!-- 结算区域 -->
      <div class="cart-footer">
        <div class="cart-summary">
          <div class="cart-total">
            <span class="total-label">合计:</span>
            <span class="total-price">¥ {{ totalPrice }}</span>
          </div>
          <div class="total-quantity">共 {{ totalQuantity }} 件商品</div>
        </div>
        
        <div class="cart-actions">
          <button class="clear-cart-btn" @click="confirmClearCart" :disabled="clearingCart">
            {{ clearingCart ? '清空中...' : '清空购物车' }}
          </button>
          <button class="checkout-btn" @click="checkout">
            结算
          </button>
        </div>
      </div>
    </div>
    
    <!-- 确认删除对话框 -->
    <div v-if="deleteConfirmVisible" class="confirm-dialog-overlay" @click="cancelDelete">
      <div class="confirm-dialog" @click.stop>
        <div class="confirm-title">确认删除</div>
        <div class="confirm-content">
          是否确认从购物车中删除该商品？
        </div>
        <div class="confirm-buttons">
          <button class="cancel-btn" @click="cancelDelete">取消</button>
          <button class="confirm-btn" @click="deleteCartItem">确认</button>
        </div>
      </div>
    </div>
    
    <!-- 确认清空购物车对话框 -->
    <div v-if="clearConfirmVisible" class="confirm-dialog-overlay" @click="cancelClearCart">
      <div class="confirm-dialog" @click.stop>
        <div class="confirm-title">确认清空购物车</div>
        <div class="confirm-content">
          是否确认清空购物车中的所有商品？
        </div>
        <div class="confirm-buttons">
          <button class="cancel-btn" @click="cancelClearCart">取消</button>
          <button class="confirm-btn" @click="clearCart">确认</button>
        </div>
      </div>
    </div>
    
    <!-- 分页控制 -->
    <div v-if="!loading && cartItems.length > 0" class="pagination-container">
      <div class="pagination-text">
        第 {{ currentPage }} 页 / 共 {{ totalPages }} 页 ({{ total }} 件商品)
      </div>
      <div class="pagination-controls">
        <button 
          class="pagination-btn prev" 
          @click="changePage(currentPage - 1)"
          :disabled="currentPage <= 1"
        >
          上一页
        </button>
        <button 
          class="pagination-btn next" 
          @click="changePage(currentPage + 1)"
          :disabled="currentPage >= totalPages"
        >
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccess, showError, showConfirm } from '../../utils/message'
import { getCartListService, deleteCartItemService, updateCartItemQuantityService, clearCartService } from '../../api/mall/cart'
import TopNavBar from '../../layout/TopNavBar.vue'
import { useUserStore } from '../../stores/user'

export default {
  components: {
    TopNavBar
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    
    const cartItems = ref([])
    const loading = ref(true)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const updatingQuantity = reactive({})
    const deletingItem = reactive({})
    const clearingCart = ref(false)
    
    // 删除确认相关状态
    const deleteConfirmVisible = ref(false)
    const itemToDelete = ref(null)
    
    // 清空购物车确认相关状态
    const clearConfirmVisible = ref(false)
    
    // 检查并恢复用户会话
    const checkAndRestoreSession = async () => {
      // 尝试恢复用户会话
      const restored = await userStore.restoreSession()
      
      if (!userStore.isAuthenticated) {
        console.warn('[购物车] 用户未登录或会话恢复失败')
        showError('您需要登录才能访问购物车')
        
        // 获取当前页面路径，用于登录后跳回
        const currentPath = window.location.pathname
        router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
        return false
      }
      
      return true
    }
    
    // 获取购物车列表
    const fetchCartList = async () => {
      loading.value = true
      try {
        const res = await getCartListService(currentPage.value, pageSize.value)
        if (res.code === 1) {
          cartItems.value = res.data.list
          total.value = res.data.total
          // 如果当前页超过总页数且不是第一页，则跳转到最后一页
          if (currentPage.value > totalPages.value && totalPages.value > 0) {
            currentPage.value = totalPages.value
            await fetchCartList()
          }
        } else {
          showError(res.msg || '获取购物车列表失败')
        }
      } catch (error) {
        console.error('获取购物车列表失败:', error)
        showError('获取购物车列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 计算总页数
    const totalPages = computed(() => {
      return Math.ceil(total.value / pageSize.value) || 1
    })
    
    // 计算商品小计
    const calculateSubtotal = (item) => {
      if (!item.product || !item.product.price) return '0.00'
      
      const price = parseFloat(item.product.price)
      const quantity = parseInt(item.quantity)
      
      if (isNaN(price) || isNaN(quantity)) return '0.00'
      
      return (price * quantity).toFixed(2)
    }
    
    // 计算总金额
    const totalPrice = computed(() => {
      return cartItems.value.reduce((sum, item) => {
        return sum + parseFloat(calculateSubtotal(item))
      }, 0).toFixed(2)
    })
    
    // 计算总数量
    const totalQuantity = computed(() => {
      return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
    })
    
    // 更改页码
    const changePage = (page) => {
      if (page < 1 || page > totalPages.value) return
      currentPage.value = page
      fetchCartList()
    }
    
    // 返回上一页
    const goBack = () => {
      router.push('/mall')
    }
    
    // 跳转到商城页面
    const goToMall = () => {
      router.push('/')
    }
    
    // 跳转到商品详情页
    const goToProduct = (productId) => {
      router.push(`/mall/product/${productId}`)
    }
    
    // 增加商品数量
    const increaseQuantity = (item) => {
      if (item.quantity < item.product.stock) {
        item.quantity++
        updateQuantity(item)
      }
    }
    
    // 减少商品数量
    const decreaseQuantity = (item) => {
      if (item.quantity > 1) {
        item.quantity--
        updateQuantity(item)
      }
    }
    
    // 更新商品数量
    const updateQuantity = async (item) => {
      // 验证输入
      if (isNaN(item.quantity) || item.quantity < 1) {
        item.quantity = 1
      } else if (item.quantity > item.product.stock) {
        item.quantity = item.product.stock
      }
      
      updatingQuantity[item.id] = true
      try {
        const res = await updateCartItemQuantityService(item.id, item.quantity)
        if (res.code === 1) {
          showSuccess(res.msg || '更新数量成功')
        } else {
          showError(res.msg || '更新数量失败')
          // 更新失败，恢复原数量
          await fetchCartList()
        }
      } catch (error) {
        console.error('更新商品数量失败:', error)
        showError('更新商品数量失败')
        // 更新失败，恢复原数量
        await fetchCartList()
      } finally {
        updatingQuantity[item.id] = false
      }
    }
    
    // 确认删除商品
    const confirmDelete = (item) => {
      itemToDelete.value = item
      deleteConfirmVisible.value = true
    }
    
    // 取消删除
    const cancelDelete = () => {
      deleteConfirmVisible.value = false
      itemToDelete.value = null
    }
    
    // 删除购物车商品
    const deleteCartItem = async () => {
      if (!itemToDelete.value) return
      
      const itemId = itemToDelete.value.id
      deletingItem[itemId] = true
      
      try {
        const res = await deleteCartItemService(itemId)
        if (res.code === 1) {
          showSuccess(res.msg || '删除成功')
          // 重新获取购物车列表
          fetchCartList()
        } else {
          showError(res.msg || '删除失败')
        }
      } catch (error) {
        console.error('删除购物车商品失败:', error)
        showError('删除购物车商品失败')
      } finally {
        deletingItem[itemId] = false
        deleteConfirmVisible.value = false
        itemToDelete.value = null
      }
    }
    
    // 确认清空购物车
    const confirmClearCart = () => {
      clearConfirmVisible.value = true
    }
    
    // 取消清空购物车
    const cancelClearCart = () => {
      clearConfirmVisible.value = false
    }
    
    // 清空购物车
    const clearCart = async () => {
      clearingCart.value = true
      
      try {
        const res = await clearCartService()
        if (res.code === 1) {
          showSuccess(res.msg || '清空购物车成功')
          // 重新获取购物车列表
          fetchCartList()
        } else {
          showError(res.msg || '清空购物车失败')
        }
      } catch (error) {
        console.error('清空购物车失败:', error)
        showError('清空购物车失败')
      } finally {
        clearingCart.value = false
        clearConfirmVisible.value = false
      }
    }
    
    // 结算
    const checkout = () => {
      if (cartItems.value.length === 0) {
        showError('购物车为空，无法结算')
        return
      }
      
      // 确保购物车商品都是有效的
      const validCartItems = cartItems.value.filter(item => 
        item && item.id && item.product && item.product.stock >= item.quantity
      )
      
      if (validCartItems.length === 0) {
        showError('没有可结算的有效商品')
        return
      }
      
      console.log('结算购物车商品:', validCartItems)
      
      // 跳转到结算页面，并携带购物车ID列表
      const cartIds = validCartItems.map(item => item.id)
      
      console.log('结算的购物车ID:', cartIds.join(','))
      
      router.push({
        path: '/mall/checkout',
        query: {
          from: 'cart',
          cartIds: cartIds.join(',')
        }
      })
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      const baseUrl = 'http://localhost:8080'
      if (url.includes('/temp/')) {
        return `${baseUrl}${url}`
      }
      return `${baseUrl}${url}`
    }
    
    // 在加载组件时检查登录状态
    onMounted(async () => {
      if (await checkAndRestoreSession()) {
        // 只有在会话恢复成功后才加载购物车数据
        fetchCartList()
      }
    })
    
    return {
      cartItems,
      loading,
      currentPage,
      pageSize,
      total,
      totalPages,
      updatingQuantity,
      deletingItem,
      clearingCart,
      deleteConfirmVisible,
      clearConfirmVisible,
      totalPrice,
      totalQuantity,
      getImageUrl,
      goBack,
      goToMall,
      goToProduct,
      increaseQuantity,
      decreaseQuantity,
      updateQuantity,
      calculateSubtotal,
      changePage,
      confirmDelete,
      cancelDelete,
      deleteCartItem,
      confirmClearCart,
      cancelClearCart,
      clearCart,
      checkout,
      checkAndRestoreSession
    }
  }
}
</script>

<style scoped>
.cart-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #f6f8fa;
  display: flex;
  flex-direction: column;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.cart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  display: flex;
  align-items: center;
  background: none;
  border: none;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
}

.back-btn:hover {
  background-color: #f5f5f5;
}

.back-icon {
  margin-right: 5px;
  font-size: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.placeholder {
  width: 20px;
}

.loading-container, .empty-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3182ce;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text, .empty-text {
  color: #718096;
  font-size: 16px;
  margin-bottom: 20px;
}

.empty-cart-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.go-shopping-btn {
  padding: 10px 20px;
  background-color: #3182ce;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.go-shopping-btn:hover {
  background-color: #2b6cb0;
}

.cart-content {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.cart-header-row {
  display: flex;
  background-color: white;
  padding: 15px;
  border-radius: 8px 8px 0 0;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 600;
  color: #4a5568;
  margin-bottom: 1px;
}

.cart-items {
  margin-bottom: 20px;
}

.cart-item {
  display: flex;
  align-items: center;
  background-color: white;
  padding: 15px;
  margin-bottom: 1px;
}

.cart-item:last-child {
  border-radius: 0 0 8px 8px;
  margin-bottom: 0;
}

.cart-column {
  display: flex;
  align-items: center;
}

.product-info {
  flex: 3;
  display: flex;
  align-items: center;
}

.product-price {
  flex: 1;
  justify-content: center;
}

.product-quantity {
  flex: 2;
  justify-content: center;
  flex-direction: column;
}

.product-subtotal {
  flex: 1;
  justify-content: center;
  color: #e53e3e;
  font-weight: 600;
}

.product-action {
  flex: 1;
  justify-content: center;
}

.product-image-container {
  width: 80px;
  height: 80px;
  margin-right: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 4px;
  background-color: #f5f5f5;
}

.product-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.product-details {
  flex: 1;
}

.product-name {
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 5px;
  cursor: pointer;
}

.product-name:hover {
  color: #3182ce;
}

.stock-warning {
  font-size: 12px;
  color: #e53e3e;
}

.quantity-control {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 5px;
}

.quantity-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  border: 1px solid #e2e8f0;
  color: #333;
  font-size: 16px;
  cursor: pointer;
}

.quantity-btn.decrease {
  border-radius: 4px 0 0 4px;
}

.quantity-btn.increase {
  border-radius: 0 4px 4px 0;
}

.quantity-btn:disabled {
  background-color: #edf2f7;
  color: #a0aec0;
  cursor: not-allowed;
}

.quantity-input {
  width: 50px;
  height: 28px;
  border: 1px solid #e2e8f0;
  text-align: center;
  font-size: 14px;
  -moz-appearance: textfield;
  border-left: none;
  border-right: none;
}

.quantity-input::-webkit-outer-spin-button,
.quantity-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.updating-text {
  font-size: 12px;
  color: #718096;
}

.delete-btn {
  padding: 6px 12px;
  background-color: #fff;
  color: #e53e3e;
  border: 1px solid #e53e3e;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.delete-btn:hover:not(:disabled) {
  background-color: #e53e3e;
  color: #fff;
}

.delete-btn:disabled {
  border-color: #cbd5e0;
  color: #a0aec0;
  cursor: not-allowed;
}

.cart-footer {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.cart-summary {
  flex: 1;
}

.cart-total {
  display: flex;
  align-items: baseline;
}

.total-label {
  font-size: 16px;
  color: #4a5568;
  margin-right: 10px;
}

.total-price {
  font-size: 24px;
  font-weight: 700;
  color: #e53e3e;
}

.total-quantity {
  font-size: 14px;
  color: #718096;
  margin-top: 5px;
}

.cart-actions {
  display: flex;
  gap: 15px;
}

.clear-cart-btn, .checkout-btn {
  padding: 10px 20px;
  font-size: 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.clear-cart-btn {
  background-color: #fff;
  color: #718096;
  border: 1px solid #e2e8f0;
}

.clear-cart-btn:hover:not(:disabled) {
  background-color: #edf2f7;
}

.clear-cart-btn:disabled {
  border-color: #cbd5e0;
  color: #a0aec0;
  cursor: not-allowed;
}

.checkout-btn {
  background-color: #e53e3e;
  color: white;
  border: none;
}

.checkout-btn:hover {
  background-color: #c53030;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: white;
  border-radius: 8px;
  margin-top: 20px;
}

.pagination-text {
  font-size: 14px;
  color: #718096;
}

.pagination-controls {
  display: flex;
  gap: 10px;
}

.pagination-btn {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #edf2f7;
}

.pagination-btn:disabled {
  background-color: #f5f5f5;
  color: #a0aec0;
  cursor: not-allowed;
}

/* 确认对话框样式 */
.confirm-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.confirm-dialog {
  background-color: white;
  border-radius: 8px;
  width: 90%;
  max-width: 400px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.confirm-title {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e2e8f0;
}

.confirm-content {
  font-size: 16px;
  color: #4a5568;
  margin-bottom: 20px;
}

.confirm-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

.cancel-btn, .confirm-btn {
  padding: 8px 16px;
  font-size: 14px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background-color: #fff;
  color: #718096;
  border: 1px solid #e2e8f0;
}

.cancel-btn:hover {
  background-color: #edf2f7;
}

.confirm-btn {
  background-color: #e53e3e;
  color: white;
  border: none;
}

.confirm-btn:hover {
  background-color: #c53030;
}

@media (max-width: 768px) {
  .cart-header-row {
    display: none;
  }
  
  .cart-item {
    flex-direction: column;
    gap: 15px;
    padding: 15px;
  }
  
  .cart-column {
    width: 100%;
  }
  
  .product-info {
    flex-direction: row;
  }
  
  .product-price, .product-quantity, .product-subtotal, .product-action {
    justify-content: flex-start;
  }
  
  .product-price:before {
    content: "单价: ";
    font-size: 14px;
    color: #718096;
    margin-right: 5px;
  }
  
  .product-subtotal:before {
    content: "小计: ";
    font-size: 14px;
    color: #718096;
    margin-right: 5px;
  }
  
  .cart-footer {
    flex-direction: column;
    gap: 15px;
  }
  
  .cart-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .pagination-container {
    flex-direction: column;
    gap: 10px;
  }
}
</style> 