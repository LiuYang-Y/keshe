<template>
  <div class="product-detail-container">
    <!-- 顶部导航栏 -->
    <header class="detail-header">
      <button class="back-btn" @click="goBack">
        <span class="back-icon">←</span>
        返回
      </button>
      <h1 class="page-title">商品详情</h1>
      <button class="view-cart-btn" @click="goToCart">
        <i class="cart-icon-nav"></i>
        <span>查看购物车</span>
        <div class="cart-count-wrapper">
          <span v-if="cartItemCount > 0" class="cart-count">{{ cartItemCount }}</span>
          <span v-else class="cart-count-placeholder"></span>
        </div>
      </button>
    </header>
    
    <!-- 加载中状态 -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <div class="loading-text">加载中...</div>
    </div>
    
    <!-- 商品不存在 -->
    <div v-else-if="!product.id" class="not-found-container">
      <div class="not-found-icon">😢</div>
      <div class="not-found-text">商品不存在或已下架</div>
      <button class="back-to-mall-btn" @click="goToMall">返回商城</button>
    </div>
    
    <!-- 商品详情内容 -->
    <div v-else class="product-detail-content">
      <!-- 商品图片和基本信息 -->
      <div class="product-main-info">
        <div class="product-image-section">
          <img :src="getImageUrl(product.imageUrl)" :alt="product.name" class="product-image">
        </div>
        
        <div class="product-info-section">
          <h2 class="product-name">{{ product.name }}</h2>
          
          <div class="product-category">
            分类：<span>{{ categoryName }}</span>
          </div>
          
          <div class="product-price-section">
            <div class="price-label">价格</div>
            <div class="product-price">¥ {{ product.price }}</div>
          </div>
          
          <!-- 添加预测价格显示 -->
          <div v-if="product.id" class="predicted-price-section">
            <div class="price-label">预测明日价格 
              <el-tooltip
                effect="dark"
                content="基于历史数据和市场趋势预测的明日价格，仅供参考"
                placement="top"
              >
                <i class="info-icon">ⓘ</i>
              </el-tooltip>
              <span v-if="predictionLoading" class="refresh-loading">预测中...</span>
              <span v-else class="refresh-btn" @click="refreshPrediction">刷新</span>
            </div>
            
            <div v-if="!predictionLoading && predictionResult" class="price-prediction-result">
              <div class="predicted-price">{{ predictionResult.formattedPrice }}</div>
              
              <div class="prediction-trend" v-if="predictionTrend">
                <span :class="['trend-icon', predictionTrend.type]">
                  {{ predictionTrend.icon }}
                </span>
                <span :class="['trend-text', predictionTrend.type]">{{ predictionTrend.text }}</span>
              </div>
            </div>
            
            <div v-else-if="!predictionLoading && !predictionResult" class="no-prediction">
              暂无价格预测数据
            </div>
            
            <div v-else class="prediction-loading">
              <div class="loading-spinner small"></div>
              <div class="loading-text">加载价格预测...</div>
            </div>
          </div>
          
          <div class="product-sales">
            销量: <span>{{ product.salesCount || 0 }}</span>
          </div>
          
          <div class="product-stock">
            库存: <span>{{ product.stock || 0 }}</span>
          </div>
          
          <div class="quantity-selector">
            <div class="quantity-label">数量</div>
            <div class="quantity-control">
              <button 
                class="quantity-btn decrease" 
                @click="decreaseQuantity"
                :disabled="quantity <= 1"
              >-</button>
              <input 
                type="number" 
                v-model.number="quantity" 
                min="1" 
                :max="product.stock" 
                class="quantity-input"
                @blur="validateQuantity"
              >
              <button 
                class="quantity-btn increase" 
                @click="increaseQuantity"
                :disabled="quantity >= product.stock"
              >+</button>
            </div>
          </div>
          
          <div class="action-buttons">
            <button class="add-to-cart-btn" @click="addToCart" :disabled="addingToCart" :class="{'added': isAddedToCart}">
              <i :class="[isAddedToCart ? 'cart-icon-added' : 'cart-icon']"></i>
              <span class="btn-text">{{ addingToCart ? '处理中...' : (isAddedToCart ? '从购物车移除' : '加入购物车') }}</span>
            </button>
            <button class="buy-now-btn" @click="buyNow">
              <span class="btn-text">立即购买</span>
            </button>
            <button class="favorite-btn" @click="toggleFavorite">
              <i :class="['favorite-icon', { 'active': isFavorite }]"></i>
              <span class="btn-text">{{ isFavorite ? '已收藏' : '收藏' }}</span>
            </button>
          </div>
        </div>
      </div>
      
      <!-- 商品详情描述 -->
      <div class="product-description-section">
        <div class="section-title">商品详情</div>
        <div class="product-description" v-if="product.description" v-html="product.description"></div>
        <div class="product-description empty" v-else>
          暂无商品详情
        </div>
      </div>

      <!-- 商品评价区 -->
      <div class="product-reviews-section">
        <div class="section-title">
          商品评价
          <span class="review-count" v-if="reviews.total">({{ reviews.total }})</span>
        </div>
        
        <div v-if="reviewsLoading" class="reviews-loading">
          <div class="loading-spinner"></div>
          <div class="loading-text">加载评价中...</div>
        </div>
        
        <div v-else-if="reviews.list && reviews.list.length > 0" class="reviews-list">
          <div v-for="review in reviews.list" :key="review.id" class="review-item">
            <div class="review-header">
              <div class="user-info">
                <div class="avatar">{{ review.username ? review.username.substring(0, 1).toUpperCase() : 'U' }}</div>
                <div class="username">{{ review.username || '匿名用户' }}</div>
              </div>
              <div class="review-date">{{ formatDate(review.createdAt) }}</div>
            </div>
            
            <div class="review-rating">
              <el-rate v-model="review.rating" disabled show-score></el-rate>
            </div>
            
            <div class="review-content">
              {{ review.content || '用户未填写评价内容' }}
            </div>
          </div>
          
          <!-- 分页 -->
          <div class="pagination" v-if="reviews.total > reviews.pageSize">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="reviews.total"
              :page-size="reviews.pageSize" 
              :current-page="reviews.currentPage"
              @current-change="handleReviewPageChange"
            />
          </div>
        </div>
        
        <div v-else class="no-reviews">
          <div class="no-reviews-icon">🙈</div>
          <div class="no-reviews-text">暂无评价</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showSuccess, showError } from '../../utils/message'
import { getProductDetailService } from '../../api/productManager'
import { getAllCategoriesService } from '../../api/category'
import { toggleFavoriteService, getFavoriteStatusService } from '../../api/mall/favorite'
import { addToCartService, checkInCartService, deleteCartItemService, getCartCountService } from '../../api/mall/cart'
import { getProductReviews } from '../../api/mall/review'
import { getPredictedPrice, forceRefreshPrediction } from '../../api/pricePrediction'

export default {
  setup() {
    const route = useRoute()
    const router = useRouter()
    const productId = route.params.id
    
    const product = ref({})
    const categories = ref([])
    const loading = ref(true)
    const quantity = ref(1)
    const isFavorite = ref(false)
    const favoriteId = ref(null)
    const addingToCart = ref(false)
    const isAddedToCart = ref(false)
    const cartItemCount = ref(0)
    
    // 添加评价相关的状态
    const reviews = ref({
      list: [],
      total: 0,
      currentPage: 1,
      pageSize: 5
    });
    const reviewsLoading = ref(false);
    
    // 添加预测价格相关的状态
    const predictionLoading = ref(false);
    const predictionResult = ref(null);
    const predictionTrend = ref(null);
    
    // 获取商品详情
    const fetchProductDetail = async () => {
      loading.value = true
      try {
        const res = await getProductDetailService(productId)
        if (res.code === 1) {
          product.value = res.data
          // 获取收藏状态
          fetchFavoriteStatus()
          // 获取预测价格
          fetchPredictedPrice()
        } else {
          showError(res.msg || '获取商品详情失败')
        }
      } catch (error) {
        console.error('获取商品详情失败:', error)
        showError('获取商品详情失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取收藏状态
    const fetchFavoriteStatus = async () => {
      try {
        const res = await getFavoriteStatusService(productId)
        if (res.code === 1) {
          isFavorite.value = res.data.isFavorite
          favoriteId.value = res.data.favoriteId
        }
      } catch (error) {
        console.error('获取收藏状态失败:', error)
      }
    }
    
    // 切换收藏状态
    const toggleFavorite = async () => {
      // 检查用户是否登录
      const tabId = sessionStorage.getItem('tab_id') || 'default';
      const userStore = window.$pinia ? window.$pinia._s.get(`user-${tabId}`) : null;
      const isAuthenticated = userStore ? userStore.isAuthenticated : false;
      
      // 如果用户未登录，提示并跳转到登录页面
      if (!isAuthenticated) {
        showError('请先登录后再收藏');
        const redirectPath = `/mall/product/${productId}`;
        router.push({
          path: '/login',
          query: { redirect: redirectPath }
        });
        return;
      }
      
      try {
        const status = isFavorite.value ? 0 : 1
        const res = await toggleFavoriteService(productId, status)
        if (res.code === 1) {
          isFavorite.value = status === 1
          showSuccess(res.msg || (status === 1 ? '收藏成功' : '取消收藏成功'))
          // 重新获取收藏状态
          fetchFavoriteStatus()
        } else {
          showError(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        showError('收藏操作失败')
      }
    }
    
    // 获取购物车商品数量
    const fetchCartCount = async () => {
      try {
        const res = await getCartCountService()
        if (res.code === 1) {
          cartItemCount.value = res.data.count
        }
      } catch (error) {
        console.error('获取购物车数量失败:', error)
      }
    }
    
    // 添加到购物车
    const addToCart = async () => {
      // 检查用户是否登录
      const tabId = sessionStorage.getItem('tab_id') || 'default';
      const userStore = window.$pinia ? window.$pinia._s.get(`user-${tabId}`) : null;
      const isAuthenticated = userStore ? userStore.isAuthenticated : false;
      
      // 如果用户未登录，提示并跳转到登录页面
      if (!isAuthenticated) {
        showError('请先登录后再操作购物车');
        const redirectPath = `/mall/product/${productId}`;
        router.push({
          path: '/login',
          query: { redirect: redirectPath }
        });
        return;
      }
      
      // 如果已经在购物车中，执行取消操作
      if (isAddedToCart.value) {
        // 查找购物车中的商品ID
        try {
          const checkRes = await checkInCartService(productId)
          if (checkRes.code === 1 && checkRes.data.inCart && checkRes.data.cartId) {
            const cartId = checkRes.data.cartId
            // 调用删除购物车商品API
            addingToCart.value = true
            try {
              const deleteRes = await deleteCartItemService(cartId)
              if (deleteRes.code === 1) {
                // 获取最新的购物车数量
                const countRes = await getCartCountService()
                
                // 一次性批量更新所有状态，避免多次重新渲染
                setTimeout(() => {
                  isAddedToCart.value = false
                  if (countRes.code === 1) {
                    cartItemCount.value = countRes.data.count
                  }
                  showSuccess(deleteRes.msg || '已从购物车移除')
                  addingToCart.value = false
                }, 100)
              } else {
                showError(deleteRes.msg || '移除购物车失败')
                addingToCart.value = false
              }
            } catch (error) {
              console.error('移除购物车失败:', error)
              showError('移除购物车失败')
              addingToCart.value = false
            }
          }
        } catch (error) {
          console.error('获取购物车信息失败:', error)
          showError('获取购物车信息失败')
        }
        return
      }

      // 原有的添加购物车逻辑
      // 检查库存
      if (product.value.stock < quantity.value) {
        showError('商品库存不足')
        return
      }
      
      addingToCart.value = true
      try {
        const res = await addToCartService(productId, quantity.value)
        if (res.code === 1) {
          // 获取最新的购物车数量
          const countRes = await getCartCountService()
          
          // 一次性批量更新所有状态，避免多次重新渲染
          setTimeout(() => {
            isAddedToCart.value = true
            if (countRes.code === 1) {
              cartItemCount.value = countRes.data.count
            }
          showSuccess(res.msg || '添加到购物车成功')
            addingToCart.value = false
          }, 100)
        } else {
          showError(res.msg || '添加到购物车失败')
          addingToCart.value = false
        }
      } catch (error) {
        console.error('添加到购物车失败:', error)
        showError('添加到购物车失败')
        addingToCart.value = false
      }
    }
    
    // 获取所有分类
    const fetchCategories = async () => {
      try {
        const res = await getAllCategoriesService()
        if (res.code === 1) {
          categories.value = res.data
        } else {
          console.error('获取分类失败:', res.msg)
        }
      } catch (error) {
        console.error('获取分类失败:', error)
      }
    }
    
    // 计算分类名称
    const categoryName = computed(() => {
      if (!product.value || !product.value.categoryId) return '未分类'
      const category = categories.value.find(c => c.id === product.value.categoryId)
      return category ? category.name : '未分类'
    })
    
    // 返回上一页
    const goBack = () => {
      router.back()
    }
    
    // 返回商城首页
    const goToMall = () => {
      router.push('/mall')
    }
    
    // 增加数量
    const increaseQuantity = () => {
      if (quantity.value < product.value.stock) {
        quantity.value++
      }
    }
    
    // 减少数量
    const decreaseQuantity = () => {
      if (quantity.value > 1) {
        quantity.value--
      }
    }
    
    // 验证输入的数量
    const validateQuantity = () => {
      if (isNaN(quantity.value) || quantity.value < 1) {
        quantity.value = 1
      } else if (quantity.value > product.value.stock) {
        quantity.value = product.value.stock
      }
    }
    
    // 立即购买
    const buyNow = () => {
      try {
        // 检查用户是否登录
        const tabId = sessionStorage.getItem('tab_id') || 'default';
        const userStore = window.$pinia ? window.$pinia._s.get(`user-${tabId}`) : null;
        const isAuthenticated = userStore ? userStore.isAuthenticated : false;
        
        // 如果用户未登录，跳转到登录页面
        if (!isAuthenticated) {
          const redirectPath = `/mall/checkout?productId=${product.value.id}&quantity=${quantity.value}`;
          router.push({
            path: '/login',
            query: { redirect: redirectPath }
          });
          showError('请先登录后再购买');
          return;
        }
        
        // 检查库存
        if (product.value.stock < quantity.value) {
          showError('商品库存不足')
          return
        }
        
        console.log('立即购买', product.value.id, quantity.value)
        
        // 跳转到结账页面 - 使用完整路径而不是路由名称
        router.push({
          path: '/mall/checkout',
          query: {
            productId: product.value.id,
            quantity: quantity.value
          }
        })
      } catch (error) {
        console.error('导航到结账页面出错:', error)
        showError('导航到结账页面失败')
      }
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return '';
      if (url.startsWith('http')) return url;
      const baseUrl = 'http://localhost:8080';
      if (url.includes('/temp/')) {
        return `${baseUrl}${url}`;
      }
      return `${baseUrl}${url}`;
    }
    
    // 检查商品是否已在购物车中
    const checkInCart = async () => {
      try {
        const res = await checkInCartService(productId)
        if (res.code === 1) {
          isAddedToCart.value = res.data.inCart
        }
      } catch (error) {
        console.error('检查购物车状态失败:', error)
      }
    }
    
    // 返回购物车页面
    const goToCart = () => {
      router.push('/mall/cart')
    }
    
    // 获取商品评价
    const fetchProductReviews = async (page = 1) => {
      if (!productId) return;
      
      reviewsLoading.value = true;
      try {
        const params = {
          page: page,
          limit: reviews.value.pageSize
        };
        
        const res = await getProductReviews(productId, params);
        if (res.code === 1 && res.data) {
          reviews.value.list = res.data.list || [];
          reviews.value.total = res.data.total || 0;
          reviews.value.currentPage = page;
        } else {
          console.error('获取商品评价失败:', res.msg);
        }
      } catch (error) {
        console.error('获取商品评价失败:', error);
      } finally {
        reviewsLoading.value = false;
      }
    };
    
    // 处理评价分页变化
    const handleReviewPageChange = (page) => {
      fetchProductReviews(page);
    };
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '';
      
      try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return dateString;
        
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        });
      } catch (error) {
        return dateString;
      }
    };
    
    // 获取预测价格
    const fetchPredictedPrice = async () => {
      // 只有当有商品ID时才请求
      if (!product.value.id) return;
      
      predictionLoading.value = true;
      
      try {
        const res = await getPredictedPrice(product.value.id);
        
        if (res.code === 1 && res.data) {
          predictionResult.value = res.data;
          
          // 计算价格趋势
          calcPriceTrend();
        } else {
          console.warn('获取预测价格失败:', res.msg);          predictionResult.value = null;
        }
      } catch (error) {
        console.error('获取预测价格失败:', error);
        predictionResult.value = null;
      } finally {
        predictionLoading.value = false;
      }
    };
    
    // 强制刷新预测价格
    const refreshPrediction = async () => {
      if (!product.value.id || predictionLoading.value) return;
      
      predictionLoading.value = true;
      
      try {
        const res = await forceRefreshPrediction(product.value.id);
        
        if (res.code === 1 && res.data) {
          predictionResult.value = res.data;
          
          // 计算价格趋势
          calcPriceTrend();
          showSuccess('预测价格已更新');
        } else {
          showError(res.msg || '刷新预测价格失败');
        }
      } catch (error) {
        console.error('刷新预测价格失败:', error);
        showError('刷新预测价格失败');
      } finally {
        predictionLoading.value = false;
      }
    };
    
    // 计算价格趋势
    const calcPriceTrend = () => {
      if (!product.value.price || !predictionResult.value?.predictedPrice) return;
      
      const currentPrice = parseFloat(product.value.price);
      const predictedPrice = parseFloat(predictionResult.value.predictedPrice);
      const difference = predictedPrice - currentPrice;
      const percentChange = (difference / currentPrice) * 100;
      
      // 确定趋势类型
      if (Math.abs(percentChange) < 1) {
        // 基本稳定（变化小于1%）
        predictionTrend.value = {
          type: 'stable',
          icon: '→',
          text: '预计价格稳定'
        };
      } else if (percentChange > 0) {
        // 上涨
        predictionTrend.value = {
          type: 'up',
          icon: '↑',
          text: `预计上涨 ${percentChange.toFixed(1)}%`
        };
      } else {
        // 下跌
        predictionTrend.value = {
          type: 'down',
          icon: '↓',
          text: `预计下跌 ${Math.abs(percentChange).toFixed(1)}%`
        };
      }
    };
    
    onMounted(() => {
      fetchProductDetail()
      fetchCategories()
      checkInCart() // 检查商品是否已在购物车中
      fetchCartCount() // 获取购物车商品数量
      fetchProductReviews() // 获取商品评价
    })
    
    return {
      product,
      loading,
      categoryName,
      quantity,
      isFavorite,
      addingToCart,
      isAddedToCart,
      cartItemCount,
      getImageUrl,
      goBack,
      goToMall,
      goToCart,
      toggleFavorite,
      addToCart,
      buyNow,
      increaseQuantity,
      decreaseQuantity,
      validateQuantity,
      reviews,
      reviewsLoading,
      handleReviewPageChange,
      formatDate,
      predictionLoading,
      predictionResult,
      predictionTrend,
      refreshPrediction
    }
  }
}
</script>

<style scoped>
.product-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f6f8fa;
}

/* 顶部导航栏 */
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  height: 56px;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.back-btn {
  display: flex;
  align-items: center;
  background: none;
  border: none;
  color: #3182ce;
  cursor: pointer;
  font-size: 16px;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.2s;
}

.back-btn:hover {
  background-color: rgba(49, 130, 206, 0.1);
}

.back-icon {
  margin-right: 8px;
  font-size: 18px;
}

.view-cart-btn {
  display: flex;
  align-items: center;
  background: none;
  border: none;
  color: #3182ce;
  cursor: pointer;
  font-size: 16px;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.2s;
  min-width: 120px;
  justify-content: center;
}

.view-cart-btn:hover {
  background-color: rgba(49, 130, 206, 0.1);
}

.cart-icon-nav {
  width: 18px;
  height: 18px;
  margin-right: 5px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="21" r="1"></circle><circle cx="20" cy="21" r="1"></circle><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path></svg>');
  background-repeat: no-repeat;
  background-position: center;
}

.cart-count-wrapper {
  width: 24px;
  height: 20px;
  position: relative;
  margin-left: 5px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cart-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  background-color: #f44336;
  color: white;
  border-radius: 50%;
  font-size: 12px;
  font-weight: bold;
  position: absolute;
}

.cart-count-placeholder {
  width: 20px;
  height: 20px;
  visibility: hidden;
}

/* 加载中和未找到状态 */
.loading-container, .not-found-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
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

.loading-text, .not-found-text {
  color: #718096;
  font-size: 16px;
}

.not-found-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.back-to-mall-btn {
  margin-top: 24px;
  padding: 10px 20px;
  background-color: #3182ce;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-to-mall-btn:hover {
  background-color: #2c5282;
}

/* 商品详情内容 */
.product-detail-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.product-main-info {
  display: flex;
  gap: 30px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.product-image-section {
  flex: 0 0 400px;
  height: 400px;
  overflow: hidden;
  border-radius: 4px;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.product-info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 24px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 16px 0;
}

.product-category {
  font-size: 14px;
  color: #718096;
  margin-bottom: 20px;
}

.product-category span {
  color: #4a5568;
  font-weight: 500;
}

.product-price-section {
  margin-bottom: 16px;
}

.price-label {
  font-size: 14px;
  color: #718096;
  margin-bottom: 4px;
}

.product-price {
  font-size: 28px;
  font-weight: 700;
  color: #e53e3e;
}

.product-sales, .product-stock {
  margin-bottom: 16px;
  color: #718096;
  font-size: 14px;
}

.product-sales span, .product-stock span {
  color: #4a5568;
  font-weight: 500;
}

.quantity-selector {
  margin-bottom: 24px;
}

.quantity-label {
  font-size: 14px;
  color: #718096;
  margin-bottom: 8px;
}

.quantity-control {
  display: flex;
  align-items: center;
  width: 140px;
}

.quantity-btn {
  width: 36px;
  height: 36px;
  border: 1px solid #e2e8f0;
  background-color: #f8fafc;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  cursor: pointer;
  user-select: none;
}

.quantity-btn.decrease {
  border-radius: 4px 0 0 4px;
}

.quantity-btn.increase {
  border-radius: 0 4px 4px 0;
}

.quantity-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.quantity-input {
  flex: 1;
  height: 36px;
  border: 1px solid #e2e8f0;
  border-width: 1px 0;
  text-align: center;
  font-size: 16px;
  -moz-appearance: textfield;
}

.quantity-input::-webkit-outer-spin-button,
.quantity-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  height: 45px;
}

.add-to-cart-btn, .buy-now-btn, .favorite-btn {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
  padding: 12px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 120px;
  white-space: nowrap;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.add-to-cart-btn {
  background: linear-gradient(45deg, #36D1DC, #5B86E5);
  color: white;
}

.add-to-cart-btn:hover {
  background: linear-gradient(45deg, #5B86E5, #36D1DC);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(91, 134, 229, 0.3);
}

.add-to-cart-btn.added {
  background: linear-gradient(45deg, #FF416C, #FF4B2B);
  color: white;
}

.add-to-cart-btn.added:hover {
  background: linear-gradient(45deg, #FF4B2B, #FF416C);
  box-shadow: 0 4px 8px rgba(255, 65, 108, 0.3);
}

.buy-now-btn {
  background: linear-gradient(45deg, #FF416C, #FF4B2B);
  color: white;
}

.buy-now-btn:hover {
  background: linear-gradient(45deg, #FF4B2B, #FF416C);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(255, 65, 108, 0.3);
}

.favorite-btn {
  background: linear-gradient(45deg, #6a11cb, #2575fc);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}

.favorite-btn:hover {
  background: linear-gradient(45deg, #2575fc, #6a11cb);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(37, 117, 252, 0.3);
}

.favorite-icon {
  width: 18px;
  height: 18px;
  display: inline-block;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>');
  background-repeat: no-repeat;
  background-position: center;
  transition: transform 0.3s ease;
}

.favorite-btn:hover .favorite-icon {
  transform: scale(1.2);
}

.favorite-icon.active {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="white" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>');
}

.cart-icon {
  width: 18px;
  height: 18px;
  display: inline-block;
  margin-right: 5px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="21" r="1"></circle><circle cx="20" cy="21" r="1"></circle><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path></svg>');
  background-repeat: no-repeat;
  background-position: center;
  transition: transform 0.3s ease;
}

.add-to-cart-btn:hover .cart-icon {
  transform: scale(1.2);
}

.cart-icon-added {
  width: 18px;
  height: 18px;
  display: inline-block;
  margin-right: 5px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="21" r="1"></circle><circle cx="20" cy="21" r="1"></circle><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path><path d="M6 9l4 4 8-8" /></svg>');
  background-repeat: no-repeat;
  background-position: center;
  transition: transform 0.3s ease;
}

.product-description-section {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e2e8f0;
}

.product-description {
  font-size: 15px;
  line-height: 1.6;
  color: #4a5568;
  white-space: pre-line;
}

.product-description.empty {
  color: #a0aec0;
  font-style: italic;
}

/* 商品评价区样式 */
.product-reviews-section {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e2e8f0;
}

.review-count {
  font-size: 14px;
  color: #718096;
  font-weight: normal;
}

.reviews-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
}

.loading-spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3182ce;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.reviews-list {
  margin-top: 10px;
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid #e2e8f0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #3182ce;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 10px;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #4a5568;
}

.review-date {
  font-size: 12px;
  color: #a0aec0;
}

.review-rating {
  margin-bottom: 10px;
}

.review-content {
  font-size: 14px;
  color: #4a5568;
  line-height: 1.6;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.no-reviews {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
}

.no-reviews-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.no-reviews-text {
  color: #a0aec0;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-detail-container {
    padding: 10px;
  }
  
  .product-main-info {
    flex-direction: column;
  }
  
  .product-image-section {
    flex: 0 0 auto;
    height: 300px;
  }
  
  .action-buttons {
    margin-top: 20px;
  }
}

.btn-text {
  display: inline-block;
  min-width: 80px; /* 设置最小宽度 */
  text-align: center;
}

.refresh-btn {
  font-size: 12px;
  color: #3182ce;
  margin-left: 8px;
  cursor: pointer;
}

.refresh-btn:hover {
  text-decoration: underline;
}

.refresh-loading {
  font-size: 12px;
  color: #718096;
  margin-left: 8px;
}

.no-prediction {
  color: #718096;
  font-size: 14px;
  font-style: italic;
}

.prediction-loading {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #718096;
  font-size: 14px;
  margin-top: 5px;
}

.loading-spinner.small {
  width: 20px;
  height: 20px;
  border: 2px solid #f3f3f3;
  border-top: 2px solid #3182ce;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}
</style>

