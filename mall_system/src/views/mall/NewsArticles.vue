<template>
  <div class="news-container">
    <!-- 顶部导航栏 -->
    <TopNavBar />
    
    <div class="news-content">
      <!-- 头部横幅 -->
      <div class="news-banner">
        <div class="banner-content">
          <h1 class="banner-title">商城资讯中心</h1>
          <p class="banner-subtitle">了解最新的商品、促销和活动信息</p>
        </div>
      </div>
      
      <!-- 搜索和筛选 -->
      <div class="filter-container">
        <div class="search-box">
          <input 
            v-model="searchKeyword" 
            type="text" 
            placeholder="搜索文章标题..." 
            @keyup.enter="searchArticles"
          />
          <button @click="searchArticles">
            <i class="iconfont icon-search">🔍</i>
          </button>
        </div>
      </div>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
      
      <!-- 无数据状态 -->
      <div v-else-if="articles.length === 0" class="empty-state">
        <div class="empty-icon">📭</div>
        <p>暂无资讯内容</p>
        <p class="empty-desc">我们正在努力为您准备更多精彩内容</p>
      </div>
      
      <!-- 文章列表 -->
      <div v-else class="articles-grid">
        <div 
          v-for="article in articles" 
          :key="article.id" 
          class="article-card"
          @click="navigateToDetail(article.id)"
        >
          <div class="article-image">
            <img :src="getImageUrl(article.coverImage)" :alt="article.title">
            <span class="article-date">{{ formatDate(article.createdAt) }}</span>
          </div>
          <div class="article-info">
            <h3 class="article-title">{{ article.title }}</h3>
            <p class="article-summary">{{ article.summary }}</p>
            <div class="article-footer">
              <span class="view-count">
                <i class="iconfont icon-view">👁️</i> {{ article.viewCount }}
              </span>
              <span class="read-more">阅读更多 →</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页控件 -->
      <div class="pagination" v-if="total > 0">
        <div class="pagination-info">共 {{ total }} 条记录</div>
        <div class="pagination-controls">
          <button 
            class="pagination-btn prev" 
            :disabled="page <= 1"
            @click="changePage(page - 1)"
          >
            上一页
          </button>
          <span class="page-indicator">{{ page }} / {{ totalPages }}</span>
          <button 
            class="pagination-btn next" 
            :disabled="page >= totalPages"
            @click="changePage(page + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArticleList } from '../../api/article'
import TopNavBar from '../../layout/TopNavBar.vue'

export default {
  name: 'NewsArticles',
  components: {
    TopNavBar
  },
  setup() {
    const router = useRouter()
    const articles = ref([])
    const loading = ref(false)
    const searchKeyword = ref('')
    const page = ref(1)
    const pageSize = ref(8) // 每页显示8条记录
    const total = ref(0)
    
    // 计算总页数
    const totalPages = computed(() => Math.ceil(total.value / pageSize.value))
    
    // 获取文章列表数据
    const fetchArticles = async () => {
      loading.value = true
      try {
        const params = {
          title: searchKeyword.value,
          status: 1, // 只获取已上架的文章
          pageNum: page.value,
          pageSize: pageSize.value
        }
        
        const res = await getArticleList(params)
        if (res.code === 1) {
          articles.value = res.data.list || []
          total.value = res.data.total || 0
        } else {
          console.error('获取资讯列表失败:', res.msg)
        }
      } catch (error) {
        console.error('获取资讯列表异常:', error)
      } finally {
        loading.value = false
      }
    }
    
    // 搜索文章
    const searchArticles = () => {
      page.value = 1 // 重置页码
      fetchArticles()
    }
    
    // 切换页码
    const changePage = (newPage) => {
      if (newPage < 1 || newPage > totalPages.value) return
      page.value = newPage
      fetchArticles()
    }
    
    // 跳转到文章详情页
    const navigateToDetail = (articleId) => {
      router.push(`/news/detail/${articleId}`)
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return '/placeholder-image.jpg' // 默认占位图
      if (url.startsWith('http')) return url
      
      // 使用后端配置的图片存储路径
      const baseUrl = 'http://localhost:8080'
      
      if (url.startsWith('/')) {
        return `${baseUrl}${url}`
      }
      
      return `${baseUrl}/${url}`
    }
    
    // 生命周期钩子 - 页面加载时获取文章数据
    onMounted(() => {
      fetchArticles()
    })
    
    return {
      articles,
      loading,
      searchKeyword,
      page,
      total,
      totalPages,
      searchArticles,
      changePage,
      navigateToDetail,
      formatDate,
      getImageUrl
    }
  }
}
</script>

<style scoped>
.news-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f9f9f9;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.news-content {
  padding-top: 64px; /* 顶部导航栏高度 */
  display: flex;
  flex-direction: column;
}

/* 头部横幅 */
.news-banner {
  background: linear-gradient(135deg, #4e54c8, #8f94fb);
  color: white;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 0 20px;
  margin-bottom: 30px;
}

.banner-content {
  max-width: 800px;
}

.banner-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 0 0 15px;
}

.banner-subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  margin: 0;
}

/* 搜索和筛选 */
.filter-container {
  max-width: 1200px;
  margin: 0 auto 30px;
  padding: 0 20px;
  width: 100%;
}

.search-box {
  position: relative;
  width: 100%;
  max-width: 500px;
  margin: 0 auto;
}

.search-box input {
  width: 100%;
  padding: 12px 50px 12px 20px;
  border: 1px solid #e0e0e0;
  border-radius: 50px;
  background-color: white;
  font-size: 1rem;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-box input:focus {
  outline: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #4e54c8;
}

.search-box button {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 1.2rem;
  color: #4e54c8;
  cursor: pointer;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
}

.spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-left-color: #4e54c8;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 无数据状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 20px;
}

.empty-state p {
  margin: 5px 0;
  font-size: 1.2rem;
}

.empty-desc {
  font-size: 1rem !important;
  color: #999;
}

/* 文章网格 */
.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 30px;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
}

.article-card {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.article-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.article-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.article-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.article-card:hover .article-image img {
  transform: scale(1.1);
}

.article-date {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.8rem;
}

.article-info {
  padding: 20px;
}

.article-title {
  font-size: 1.2rem;
  margin: 0 0 10px;
  color: #333;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 2.8em;
}

.article-summary {
  color: #666;
  font-size: 0.9rem;
  margin: 0 0 15px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 4em;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #888;
  font-size: 0.85rem;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 5px;
}

.read-more {
  color: #4e54c8;
  font-weight: 500;
  transition: color 0.3s;
}

.article-card:hover .read-more {
  color: #8f94fb;
}

/* 分页控件 */
.pagination {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.pagination-info {
  margin-bottom: 15px;
  color: #666;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 15px;
}

.pagination-btn {
  padding: 8px 20px;
  border: none;
  background-color: #4e54c8;
  color: white;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #3c3f9e;
}

.pagination-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.page-indicator {
  font-size: 0.9rem;
  color: #666;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .banner-title {
    font-size: 2rem;
  }
  
  .banner-subtitle {
    font-size: 1rem;
  }
  
  .articles-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 480px) {
  .news-banner {
    height: 160px;
  }
  
  .banner-title {
    font-size: 1.8rem;
  }
  
  .articles-grid {
    grid-template-columns: 1fr;
  }
}
</style> 