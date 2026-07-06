<script>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showSuccess, showError } from '../../utils/message'
import { getAllCategoriesService } from '../../api/category'
import { getProductListService, searchProductsByPostService } from '../../api/productManager'
import { toggleFavoriteService, getFavoriteStatusService } from '../../api/mall/favorite'
import { useUserStore } from '../../stores/user'
import TopNavBar from '../../layout/TopNavBar.vue'
import SearchBar from '../../components/SearchBar.vue'

export default {
  components: {
    TopNavBar,
    SearchBar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()
    const categories = ref([])
    const products = ref([])
    const loading = ref(false)
    const selectedCategory = ref('')
    const favoriteStatus = ref({}) // 存储商品收藏状态
    const searchKeyword = ref(route.query.keyword || '')
    
    // 加载用户名并检查登录状态
    const loadUsername = () => {
      if (!userStore.isAuthenticated) {
        // 如果未登录，直接跳转到登录页
        router.push('/login')
      }
    }
    
    // 获取所有分类
    const fetchCategories = async () => {
      try {
        const res = await getAllCategoriesService()
        if (res.code === 1) {
          categories.value = res.data
        } else {
          showError(res.msg || '获取分类失败')
        }
      } catch (error) {
        console.error('获取分类失败:', error)
        showError('获取分类列表失败')
      }
    }
    
    // 获取商品列表
    const fetchProducts = async (categoryId = '', keyword = '') => {
      loading.value = true
      try {
        // 基础参数
        const params = {
          page: 1,
          pageSize: 50,
          status: 1 // 只获取上架商品
        }
        
        // 添加分类ID和关键词（如果有）
        if (categoryId) params.categoryId = categoryId
        if (keyword) params.keyword = keyword
        
        // 使用POST搜索方法
        const res = await searchProductsByPostService(params)
        
        if (res.code === 1) {
          products.value = res.data.list
          
          // 获取商品收藏状态
          fetchProductsFavoriteStatus()
        } else {
          showError(res.msg || '获取商品列表失败')
        }
      } catch (error) {
        console.error('获取商品列表失败:', error)
        showError('获取商品列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取商品收藏状态
    const fetchProductsFavoriteStatus = async () => {
      try {
        // 为每个商品获取收藏状态
        for (const product of products.value) {
          const res = await getFavoriteStatusService(product.id)
          if (res.code === 1) {
            // 使用Vue的响应式API设置状态
            favoriteStatus.value[product.id] = res.data.isFavorite
          }
        }
      } catch (error) {
        console.error('获取商品收藏状态失败:', error)
      }
    }
    
    // 选择分类
    const selectCategory = (categoryId) => {
      selectedCategory.value = categoryId
      
      // 更新URL参数，加入categoryId
      router.push({
        query: { ...route.query, categoryId }
      })
      
      fetchProducts(categoryId, searchKeyword.value)
    }
    
    // 查看商品详情
    const viewProductDetail = (productId) => {
      router.push(`/mall/product/${productId}`)
    }
    
    // 收藏商品
    const toggleFavorite = async (productId, event) => {
      // 阻止事件冒泡，避免跳转到商品详情
      event.stopPropagation()
      
      // 确定当前状态和要设置的新状态
      const currentStatus = favoriteStatus.value[productId] || false
      const newStatus = !currentStatus ? 1 : 0
      
      try {
        const res = await toggleFavoriteService(productId, newStatus)
        if (res.code === 1) {
          // 更新本地状态
          favoriteStatus.value[productId] = newStatus === 1
          
          showSuccess(res.msg || (newStatus === 1 ? '收藏成功' : '取消收藏成功'))
        } else {
          showError(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        showError('收藏操作失败')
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

    // 处理搜索
    const handleSearch = (searchParams) => {
      // 从搜索参数中提取关键词
      const { keyword, categoryId } = searchParams
      
      // 更新状态
      searchKeyword.value = keyword
      if (categoryId) selectedCategory.value = categoryId
      
      // 更新URL参数
      router.push({
        query: { ...route.query, keyword }
      })
      
      // 执行搜索
      fetchProducts(selectedCategory.value, keyword)
    }

    // 重置搜索和分类
    const resetSearch = () => {
      searchKeyword.value = ''
      selectedCategory.value = ''
      
      // 更新URL参数，移除分类ID和关键词
      router.push({
        query: {}
      })
      
      fetchProducts('', '')
    }
    
    // 监听路由变化，处理URL参数变化（例如通过导航栏链接或浏览器返回按钮）
    watch(() => route.query, (newQuery) => {
      if (newQuery.keyword) {
        // 有关键词参数，更新搜索关键词
        searchKeyword.value = newQuery.keyword
      }
      
      if (newQuery.categoryId) {
        // 有分类ID参数，更新选中的分类，转换为数字类型
        selectedCategory.value = Number(newQuery.categoryId)
      }
      
      // 如果有任何查询参数，则执行搜索
      if (Object.keys(newQuery).length > 0) {
        fetchProducts(selectedCategory.value, searchKeyword.value)
      } else if (route.path === '/mall' && !Object.keys(newQuery).length) {
        // 导航到/mall且没有查询参数，重置搜索结果
        resetSearch()
      }
    }, { deep: true })

    onMounted(() => {
      loadUsername()
      fetchCategories()
      
      // 检查URL中是否有分类ID或搜索关键词
      if (route.query.categoryId) {
        // 转换为数字类型保持一致性
        selectedCategory.value = Number(route.query.categoryId)
      }
      
      if (route.query.keyword) {
        searchKeyword.value = route.query.keyword
      }
      
      // 根据URL参数执行搜索
      fetchProducts(selectedCategory.value, searchKeyword.value)
    })

    return {
      categories,
      products,
      loading,
      selectedCategory,
      searchKeyword,
      selectCategory,
      viewProductDetail,
      toggleFavorite,
      getImageUrl,
      favoriteStatus,
      handleSearch,
      resetSearch
    }
  }
}
</script>

<template>
  <div class="mall-container">
    <!-- 使用通用导航栏 -->
    <TopNavBar />

    <!-- 子路由视图 -->
    <router-view v-if="$route.name === 'ProductDetail' || $route.name === 'Checkout'" />

    <!-- 主商城内容 -->
    <div v-else class="content-container">
      <!-- 搜索栏 -->
      <div class="search-section">
        <SearchBar 
          :initial-keyword="searchKeyword" 
          :category-id="selectedCategory"
          @search="handleSearch" 
        />
      </div>

      <!-- 分类导航 -->
      <div class="categories-section">
        <div class="category-wrapper">
          <div 
            class="category-item" 
            :class="{ active: selectedCategory === '' }"
            @click="resetSearch"
          >
            全部商品
          </div>
          <div 
            v-for="category in categories" 
            :key="category.id" 
            class="category-item"
            :class="{ active: selectedCategory === category.id || selectedCategory === String(category.id) }"
            @click="selectCategory(category.id)"
          >
            {{ category.name }}
          </div>
        </div>
      </div>
      
      <!-- 分隔线 -->
      <div class="divider"></div>
      
      <!-- 商品列表区域 -->
      <div class="products-section">
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <div class="loading-text">加载中...</div>
        </div>
        
        <div v-else-if="products.length === 0" class="empty-container">
          <div class="empty-text">暂无商品</div>
        </div>
        
        <div v-else class="products-grid">
          <div v-for="product in products" :key="product.id" class="product-card">
            <div class="product-image-container" @click="viewProductDetail(product.id)">
              <img :src="getImageUrl(product.imageUrl)" :alt="product.name" class="product-image">
            </div>
            <div class="product-info">
              <div class="product-name" @click="viewProductDetail(product.id)">{{ product.name }}</div>
              <div class="product-price">¥ {{ product.price }}</div>
              <div class="product-sales">已售 {{ product.salesCount || 0 }}</div>
              <div class="product-actions">
                <button 
                  class="favorite-btn" 
                  :class="{ 'favorited': favoriteStatus[product.id] }" 
                  @click="toggleFavorite(product.id, $event)"
                >
                  <i class="icon-heart" :class="{ 'active': favoriteStatus[product.id] }"></i> 
                  {{ favoriteStatus[product.id] ? '已收藏' : '收藏' }}
                </button>
                <button class="buy-now-btn" @click="viewProductDetail(product.id)">立即购买</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.mall-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.content-container {
  flex: 1;
  background-color: #f6f8fa;
  padding: 1rem 2rem;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

/* 搜索栏样式 */
.search-section {
  margin-bottom: 16px;
  display: flex;
  justify-content: center;
}

/* 分类导航样式 */
.categories-section {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.category-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.category-item {
  padding: 8px 16px;
  border-radius: 20px;
  background-color: #f1f5f9;
  color: #4a5568;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.category-item:hover {
  background-color: #e2e8f0;
  transform: translateY(-2px);
}

.category-item.active {
  background-color: #3182ce;
  color: white;
}

/* 分隔线 */
.divider {
  height: 1px;
  background-color: #e2e8f0;
  margin: 20px 0;
}

/* 商品列表区域 */
.products-section {
  flex: 1;
}

.loading-container, .empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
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
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.product-card {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image-container {
  height: 200px;
  overflow: hidden;
  cursor: pointer;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-image:hover {
  transform: scale(1.05);
}

.product-info {
  padding: 15px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.product-name {
  font-weight: 500;
  font-size: 16px;
  margin-bottom: 8px;
  color: #2d3748;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  cursor: pointer;
}

.product-name:hover {
  color: #3182ce;
}

.product-price {
  font-weight: 600;
  font-size: 18px;
  color: #e53e3e;
  margin-bottom: 8px;
}

.product-sales {
  font-size: 12px;
  color: #718096;
  margin-bottom: 12px;
}

.product-actions {
  display: flex;
  gap: 8px;
  margin-top: auto;
}

.buy-now-btn, .favorite-btn {
  color: white;
  border: none;
  border-radius: 6px;
  padding: 10px 0;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
  flex: 1;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.buy-now-btn {
  background: linear-gradient(45deg, #FF416C, #FF4B2B);
}

.buy-now-btn:hover {
  background: linear-gradient(45deg, #FF4B2B, #FF416C);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(255, 65, 108, 0.3);
}

.favorite-btn {
  background: linear-gradient(45deg, #6a11cb, #2575fc);
  display: flex;
  align-items: center;
  justify-content: center;
}

.favorite-btn:hover {
  background: linear-gradient(45deg, #2575fc, #6a11cb);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(37, 117, 252, 0.3);
}

.favorite-btn.favorited {
  background: linear-gradient(45deg, #FF8C42, #FF512F);
}

.favorite-btn.favorited:hover {
  background: linear-gradient(45deg, #FF512F, #FF8C42);
  box-shadow: 0 4px 8px rgba(255, 81, 47, 0.3);
}

.icon-heart:before { 
  content: "❤️"; 
  margin-right: 4px; 
  transition: transform 0.3s ease;
}

.favorite-btn:hover .icon-heart:before {
  transform: scale(1.2);
}

.icon-heart.active {
  color: #fff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .categories-section, .products-section {
    padding: 10px;
  }
  
  .products-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 10px;
  }
  
  .product-image-container {
    height: 160px;
  }
  
  .product-info {
    padding: 10px;
  }
}
</style> 