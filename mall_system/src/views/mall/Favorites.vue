<template>
  <div class="favorites-container">
    <TopNavBar />
    
    <div class="favorites-content">
      <!-- 简洁天蓝色标题栏 -->
      <div class="favorites-header">
        <div class="header-left">
          <span class="heart-icon">❤</span>
          <h2 class="page-title">我的收藏</h2>
        </div>
        <div class="header-right">
          <span class="sort-text">{{ getSortLabel(sortBy) }}</span>
          <el-select 
            v-model="sortBy" 
            placeholder="排序方式" 
            size="small"
            @change="handleSortChange"
            class="sort-select"
          >
            <el-option label="最新收藏" value="newest" />
            <el-option label="价格从高到低" value="priceDesc" />
            <el-option label="价格从低到高" value="priceAsc" />
          </el-select>
        </div>
      </div>
      
      <!-- 收藏列表 -->
      <div class="favorites-list" v-loading="loading">
        <!-- 空状态展示 -->
        <div v-if="!loading && favorites.length === 0" class="empty-favorites">
          <el-empty description="您还没有收藏任何商品" :image-size="150">
            <template #description>
              <p class="empty-text">您还没有收藏任何商品</p>
            </template>
            <el-button type="primary" @click="goToMall" class="go-shopping-btn">
              去购物
            </el-button>
          </el-empty>
        </div>
        
        <!-- 收藏商品列表 -->
        <div v-else>
          <div class="favorites-items">
            <div v-for="item in sortedFavorites" :key="item.id" class="favorite-item">
              <div class="item-image-container" @click="viewProductDetail(item.productId)">
                <img class="item-image" :src="getImageUrl(item.product.imageUrl)" :alt="item.product.name">
                <div v-if="item.product.stock <= 0" class="sold-out-label">已售罄</div>
              </div>
              <div class="item-info">
                <div class="item-name" @click="viewProductDetail(item.productId)">{{ item.product.name }}</div>
                <div class="item-price">¥{{ formatPrice(item.product.price) }}</div>
                <div class="item-collect-date">收藏于 {{ formatDate(item.createdAt) }}</div>
              </div>
              <div class="item-actions">
                <el-button 
                  circle 
                  size="small" 
                  :type="cartStatus[item.productId] ? 'success' : 'primary'"
                  class="cart-btn"
                  :disabled="item.product.stock <= 0"
                  @click="toggleCart(item.productId, item.product.stock)"
                  :loading="loadingCart[item.productId]"
                >
                  <i class="action-icon">{{ cartStatus[item.productId] ? '✓' : '🛒' }}</i>
                </el-button>
                <el-button 
                  circle 
                  size="small" 
                  type="info"
                  @click="viewProductDetail(item.productId)"
                >
                  <i class="action-icon">👁️</i>
                </el-button>
                <el-button 
                  circle 
                  size="small" 
                  type="danger"
                  @click="confirmRemoveFavorite(item.id, item.product.name)"
                >
                  <i class="action-icon">✖</i>
                </el-button>
              </div>
            </div>
          </div>
          
          <!-- 分页器 -->
          <div class="pagination-container" v-if="total > pageSize">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              :current-page="currentPage"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteConfirmVisible"
      title="确认取消收藏"
      width="300px"
      :close-on-click-modal="false"
      center
    >
      <p class="confirm-text">确定要取消收藏该商品吗？</p>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteConfirmVisible = false">取消</el-button>
          <el-button type="danger" @click="removeFavorite" :loading="deleting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import TopNavBar from '../../layout/TopNavBar.vue';
import { getFavoriteListService, deleteFavoriteService } from '../../api/mall/favorite';
import { addToCartService, checkInCartService, deleteCartItemService } from '../../api/mall/cart';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const userStore = useUserStore();

// 状态变量
const loading = ref(false);
const deleting = ref(false);
const favorites = ref([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(12); // 每页12个商品
const sortBy = ref('newest');
const deleteConfirmVisible = ref(false);
const itemToDelete = ref(null);
const itemToDeleteName = ref('');

// 购物车相关状态
const cartStatus = reactive({}); // 商品是否已加入购物车
const cartIds = reactive({}); // 购物车项ID映射
const loadingCart = reactive({}); // 正在处理中的购物车操作

// 获取排序方式的显示文本
const getSortLabel = (sort) => {
  const labels = {
    newest: '最新收藏',
    priceDesc: '价格从高到低',
    priceAsc: '价格从低到高'
  };
  return labels[sort] || '排序方式';
};

// 检查并恢复用户会话
const checkAndRestoreSession = async () => {
  if (!userStore.isAuthenticated) {
    const restored = await userStore.restoreSession();
    
    if (!restored) {
      ElMessage.warning('您需要登录才能查看收藏');
      
      // 获取当前页面路径，用于登录后跳回
      const currentPath = window.location.pathname;
      router.push(`/login?redirect=${encodeURIComponent(currentPath)}`);
      return false;
    }
  }
  
  return true;
};

// 根据排序方式计算排序后的收藏列表
const sortedFavorites = computed(() => {
  if (!favorites.value || favorites.value.length === 0) return [];
  
  // 创建副本以避免修改原数组
  const sortedList = [...favorites.value];
  
  switch (sortBy.value) {
    case 'priceDesc':
      return sortedList.sort((a, b) => b.product.price - a.product.price);
    case 'priceAsc':
      return sortedList.sort((a, b) => a.product.price - b.product.price);
    case 'newest':
    default:
      // 按收藏时间排序（默认应该是从后端返回的顺序）
      return sortedList;
  }
});

// 获取收藏列表
const fetchFavorites = async () => {
  // 先检查用户是否已登录
  if (!await checkAndRestoreSession()) return;
  
  loading.value = true;
  try {
    const res = await getFavoriteListService(currentPage.value, pageSize.value);
    
    if (res.code === 1) {
      favorites.value = res.data.list || [];
      total.value = res.data.total || 0;
      
      // 更新收藏商品的购物车状态
      checkAllProductsCartStatus();
    } else {
      ElMessage.error(res.msg || '获取收藏列表失败');
    }
  } catch (error) {
    ElMessage.error('获取收藏列表失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 检查所有收藏商品是否已加入购物车
const checkAllProductsCartStatus = async () => {
  if (!favorites.value || favorites.value.length === 0) return;
  
  try {
    const productIds = favorites.value.map(item => item.productId);
    
    // 逐个检查商品的购物车状态
    for (const productId of productIds) {
      try {
        const res = await checkInCartService(productId);
        if (res.code === 1) {
          // 更新购物车状态
          cartStatus[productId] = res.data.inCart;
          if (res.data.inCart && res.data.cartId) {
            cartIds[productId] = res.data.cartId;
          }
        }
      } catch (error) {
        // 错误处理
      }
    }
  } catch (error) {
    // 错误处理
  }
};

// 切换购物车状态（添加/删除）
const toggleCart = async (productId, stock) => {
  if (stock <= 0) {
    ElMessage.warning('该商品已售罄');
    return;
  }
  
  // 设置加载状态
  loadingCart[productId] = true;
  
  try {
    if (cartStatus[productId]) {
      // 如果已在购物车中，则删除
      const cartId = cartIds[productId];
      if (!cartId) {
        ElMessage.error('操作失败，请刷新页面后重试');
        loadingCart[productId] = false;
        return;
      }
      
      const res = await deleteCartItemService(cartId);
      if (res.code === 1) {
        cartStatus[productId] = false;
        delete cartIds[productId];
        ElMessage.success('已从购物车移除');
      } else {
        ElMessage.error(res.msg || '从购物车移除失败');
      }
    } else {
      // 如果不在购物车中，则添加
      const res = await addToCartService(productId, 1);
      if (res.code === 1) {
        cartStatus[productId] = true;
        
        // 获取最新的购物车ID
        const checkRes = await checkInCartService(productId);
        if (checkRes.code === 1 && checkRes.data.cartId) {
          cartIds[productId] = checkRes.data.cartId;
        }
        
        ElMessage.success('已加入购物车');
      } else {
        ElMessage.error(res.msg || '加入购物车失败');
      }
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后再试');
  } finally {
    loadingCart[productId] = false;
  }
};

// 确认删除收藏
const confirmRemoveFavorite = (id, name) => {
  itemToDelete.value = id;
  itemToDeleteName.value = name;
  deleteConfirmVisible.value = true;
};

// 删除收藏
const removeFavorite = async () => {
  if (!itemToDelete.value) return;
  
  deleting.value = true;
  try {
    const res = await deleteFavoriteService(itemToDelete.value);
    if (res.code === 1) {
      ElMessage.success('取消收藏成功');
      
      // 更新本地数据而不是完全重新加载
      favorites.value = favorites.value.filter(item => item.id !== itemToDelete.value);
      total.value = Math.max(0, total.value - 1);
      
      // 如果当前页已经没有数据且不是第一页，则跳转到上一页
      if (favorites.value.length === 0 && currentPage.value > 1) {
        currentPage.value--;
        fetchFavorites();
      }
    } else {
      ElMessage.error(res.msg || '取消收藏失败');
    }
  } catch (error) {
    ElMessage.error('取消收藏失败，请稍后再试');
  } finally {
    deleting.value = false;
    deleteConfirmVisible.value = false;
    itemToDelete.value = null;
    itemToDeleteName.value = '';
  }
};

// 加入购物车
const addToCart = async (productId, stock) => {
  if (stock <= 0) {
    ElMessage.warning('该商品已售罄');
    return;
  }
  
  try {
    const res = await addToCartService(productId, 1);
    if (res.code === 1) {
      ElMessage.success('已加入购物车');
    } else {
      ElMessage.error(res.msg || '加入购物车失败');
    }
  } catch (error) {
    console.error('[收藏] 加入购物车失败:', error);
    ElMessage.error('加入购物车失败，请稍后再试');
  }
};

// 查看商品详情
const viewProductDetail = (productId) => {
  router.push(`/mall/product/${productId}`);
};

// 前往商城
const goToMall = () => {
  router.push('/mall');
};

// 页码变化
const handlePageChange = (page) => {
  currentPage.value = page;
  fetchFavorites();
};

// 排序方式变化
const handleSortChange = () => {
  console.log('[收藏] 排序方式变更为:', sortBy.value);
  // 本地排序，无需重新请求
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  
  const date = new Date(dateString);
  if (isNaN(date.getTime())) return dateString;
  
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

// 格式化价格显示
const formatPrice = (price) => {
  if (!price && price !== 0) return '';
  return parseFloat(price).toFixed(2);
};

// 获取图片URL
const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  
  const baseUrl = 'http://localhost:8080';
  return `${baseUrl}${url}`;
};

// 在路由离开时取消正在进行的请求
const abortController = new AbortController();

onMounted(async () => {
  // 在获取收藏列表前先检查用户是否已登录
  if (await checkAndRestoreSession()) {
    fetchFavorites();
  }
});

onBeforeUnmount(() => {
  // 取消正在进行的请求
  abortController.abort();
});
</script>

<style scoped>
.favorites-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
}

.favorites-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 15px;
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: linear-gradient(to right, #30c3e0, #32d3cd);
  border-radius: 5px;
  margin-bottom: 20px;
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
}

.heart-icon {
  font-size: 22px;
  margin-right: 8px;
  color: #fff;
}

.page-title {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.sort-text {
  font-size: 14px;
  margin-right: 8px;
}

.sort-select {
  width: 120px;
}

.favorites-list {
  min-height: 400px;
}

.favorites-items {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.favorite-item {
  background-color: #fff;
  border-radius: 5px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  position: relative;
}

.favorite-item:hover {
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.15);
  transform: translateY(-3px);
}

.item-image-container {
  position: relative;
  height: 200px;
  overflow: hidden;
  cursor: pointer;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.item-image:hover {
  transform: scale(1.05);
}

.sold-out-label {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 18px;
  font-weight: bold;
}

.item-info {
  padding: 12px;
}

.item-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  height: 40px;
  line-height: 1.4;
  cursor: pointer;
}

.item-name:hover {
  color: #32d3cd;
}

.item-price {
  font-size: 18px;
  color: #ff5000;
  font-weight: bold;
  margin-bottom: 4px;
}

.item-collect-date {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
}

.item-actions {
  display: flex;
  justify-content: space-around;
  padding: 0 12px 12px;
}

.action-icon {
  font-size: 14px;
}

.cart-btn.el-button--success {
  background-color: #67c23a;
  border-color: #67c23a;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  margin-bottom: 30px;
}

.empty-favorites {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
}

.empty-text {
  color: #666;
  margin: 15px 0;
}

.go-shopping-btn {
  padding: 10px 25px;
}

.confirm-text {
  text-align: center;
  padding: 10px 0;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 15px;
}

@media (max-width: 768px) {
  .favorites-items {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 15px;
  }
  
  .item-image-container {
    height: 160px;
  }
}
</style> 