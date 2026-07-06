<template>
  <div class="news-detail-container">
    <!-- 顶部导航栏 -->
    <TopNavBar />
    
    <!-- 主内容区 -->
    <div class="news-content">
      <!-- 加载中状态 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>正在加载文章内容...</p>
      </div>
      
      <!-- 文章不存在状态 -->
      <div v-else-if="!article" class="not-found-state">
        <div class="not-found-icon">🔎</div>
        <h2>文章不存在或已被删除</h2>
        <p>您查找的内容可能已被移除或暂时不可用</p>
        <button class="back-btn" @click="goBack">返回资讯列表</button>
      </div>
      
      <!-- 文章内容 -->
      <div v-else class="article-container">
        <!-- 文章头部 -->
        <div class="article-header">
          <h1 class="article-title">{{ article.title }}</h1>
          
          <div class="article-meta">
            <div class="meta-left">
              <span class="publish-date">
                <i class="iconfont icon-calendar">📅</i>
                {{ formatDate(article.createdAt) }}
              </span>
            </div>
            <div class="meta-right">
              <span class="view-count">
                <i class="iconfont icon-view">👁️</i>
                {{ article.viewCount }} 次浏览
              </span>
            </div>
          </div>
        </div>
        
        <!-- 文章摘要 -->
        <div v-if="article.summary" class="article-summary">
          <p>{{ article.summary }}</p>
        </div>
        
        <!-- 文章封面图 -->
        <div v-if="article.coverImage" class="article-cover">
          <img :src="getImageUrl(article.coverImage)" :alt="article.title">
        </div>
        
        <!-- 文章正文 -->
        <div class="article-body" v-html="article.content"></div>
        
        <!-- 文章底部 -->
        <div class="article-footer">
          <button class="back-btn" @click="goBack">返回资讯列表</button>
          
          <!-- 分享按钮 -->
          <div class="share-buttons">
            <button class="share-btn" @click="shareArticle">
              <i class="iconfont icon-share">🔗</i> 分享
            </button>
          </div>
        </div>
      </div>
      
      <!-- 相关推荐 -->
      <div v-if="article && relatedArticles.length > 0" class="related-articles">
        <h3 class="related-title">相关推荐</h3>
        <div class="related-list">
          <div 
            v-for="item in relatedArticles" 
            :key="item.id" 
            class="related-item"
            @click="navigateToArticle(item.id)"
          >
            <div class="related-image">
              <img :src="getImageUrl(item.coverImage)" :alt="item.title">
            </div>
            <div class="related-info">
              <h4 class="related-item-title">{{ item.title }}</h4>
              <span class="related-date">{{ formatDate(item.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getArticleById, getArticleList, incrementViewCount } from '../../api/article'
import TopNavBar from '../../layout/TopNavBar.vue'

export default {
  name: 'NewsDetail',
  components: {
    TopNavBar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const article = ref(null)
    const loading = ref(true)
    const relatedArticles = ref([])
    
    // 获取文章详情
    const fetchArticleDetail = async () => {
      loading.value = true
      try {
        const articleId = route.params.id
        if (!articleId) {
          console.error('缺少文章ID')
          return
        }
        
        const res = await getArticleById(articleId)
        if (res.code === 1) {
          article.value = res.data
          
          // 增加浏览量
          incrementViewCount(articleId).catch(err => {
            console.error('增加浏览量失败:', err)
          })
          
          // 获取相关文章
          fetchRelatedArticles()
        } else {
          console.error('获取文章详情失败:', res.msg)
        }
      } catch (error) {
        console.error('获取文章详情异常:', error)
      } finally {
        loading.value = false
      }
    }
    
    // 获取相关文章
    const fetchRelatedArticles = async () => {
      if (!article.value) return
      
      try {
        const params = {
          status: 1,
          pageNum: 1,
          pageSize: 4
        }
        
        const res = await getArticleList(params)
        if (res.code === 1) {
          // 排除当前文章
          const filteredArticles = (res.data.list || []).filter(
            item => item.id !== parseInt(route.params.id)
          )
          
          // 只取最多3篇相关文章
          relatedArticles.value = filteredArticles.slice(0, 3)
        }
      } catch (error) {
        console.error('获取相关文章异常:', error)
      }
    }
    
    // 返回文章列表
    const goBack = () => {
      router.push('/news')
    }
    
    // 跳转到其他文章
    const navigateToArticle = (articleId) => {
      // 如果是同一页面的不同文章，手动刷新页面数据
      if (route.name === 'NewsDetail') {
        router.replace(`/news/detail/${articleId}`)
        fetchArticleDetail()
      } else {
        router.push(`/news/detail/${articleId}`)
      }
    }
    
    // 分享文章
    const shareArticle = () => {
      if (navigator.share) {
        navigator.share({
          title: article.value.title,
          text: article.value.summary,
          url: window.location.href
        }).catch((error) => {
          console.error('分享失败:', error)
          alert('分享功能暂不可用')
        })
      } else {
        // 复制链接到剪贴板
        const dummy = document.createElement('input')
        document.body.appendChild(dummy)
        dummy.value = window.location.href
        dummy.select()
        document.execCommand('copy')
        document.body.removeChild(dummy)
        alert('链接已复制到剪贴板')
      }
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
    
    onMounted(() => {
      fetchArticleDetail()
    })
    
    return {
      article,
      loading,
      relatedArticles,
      goBack,
      navigateToArticle,
      shareArticle,
      formatDate,
      getImageUrl
    }
  }
}
</script>

<style scoped>
.news-detail-container {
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

/* 加载状态 */
.loading-state, .not-found-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
}

.spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-left-color: #4e54c8;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.not-found-icon {
  font-size: 4rem;
  margin-bottom: 20px;
  color: #4e54c8;
}

.not-found-state h2 {
  font-size: 1.5rem;
  margin: 0 0 10px;
  color: #333;
}

.not-found-state p {
  color: #666;
  margin: 0 0 20px;
}

.back-btn {
  padding: 10px 20px;
  background-color: #4e54c8;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background-color: #3c3f9e;
}

/* 文章容器 */
.article-container {
  max-width: 800px;
  width: 100%;
  margin: 30px auto 50px;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 文章头部 */
.article-header {
  padding: 30px 30px 20px;
}

.article-title {
  font-size: 2.2rem;
  font-weight: 700;
  color: #333;
  margin: 0 0 20px;
  line-height: 1.3;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
  color: #777;
  font-size: 0.9rem;
}

.meta-left, .meta-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.publish-date, .view-count {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 文章摘要 */
.article-summary {
  padding: 20px 30px;
  background-color: #f8f9fa;
  border-left: 4px solid #4e54c8;
  margin: 0 30px 20px;
  color: #555;
  font-size: 1.1rem;
  line-height: 1.6;
  font-style: italic;
}

/* 文章封面图 */
.article-cover {
  margin: 0 30px 30px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}

.article-cover img {
  width: 100%;
  height: auto;
  display: block;
}

/* 文章正文 */
.article-body {
  padding: 0 30px 30px;
  color: #444;
  font-size: 1.1rem;
  line-height: 1.8;
}

.article-body :deep(h2) {
  font-size: 1.8rem;
  margin: 30px 0 20px;
  color: #333;
}

.article-body :deep(h3) {
  font-size: 1.5rem;
  margin: 25px 0 15px;
  color: #444;
}

.article-body :deep(p) {
  margin: 0 0 20px;
}

.article-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
  margin: 20px 0;
}

.article-body :deep(ul), .article-body :deep(ol) {
  margin: 20px 0;
  padding-left: 20px;
}

.article-body :deep(li) {
  margin-bottom: 10px;
}

.article-body :deep(a) {
  color: #4e54c8;
  text-decoration: none;
}

.article-body :deep(a:hover) {
  text-decoration: underline;
}

.article-body :deep(blockquote) {
  padding: 15px 20px;
  margin: 20px 0;
  background-color: #f8f9fa;
  border-left: 5px solid #4e54c8;
  color: #555;
}

/* 文章底部 */
.article-footer {
  padding: 20px 30px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.share-buttons {
  display: flex;
  gap: 10px;
}

.share-btn {
  padding: 8px 15px;
  background-color: #eaecf1;
  color: #555;
  border: none;
  border-radius: 5px;
  font-size: 0.9rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: background-color 0.3s;
}

.share-btn:hover {
  background-color: #dde0e7;
}

/* 相关推荐 */
.related-articles {
  max-width: 800px;
  width: 100%;
  margin: 0 auto 50px;
  padding: 0 15px;
}

.related-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #4e54c8;
}

.related-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.related-item {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.related-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.1);
}

.related-image {
  height: 120px;
  overflow: hidden;
}

.related-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.related-item:hover .related-image img {
  transform: scale(1.08);
}

.related-info {
  padding: 12px 15px;
}

.related-item-title {
  font-size: 1rem;
  margin: 0 0 8px;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 2.8em;
}

.related-date {
  display: block;
  font-size: 0.8rem;
  color: #888;
}

/* 响应式调整 */
@media (max-width: 850px) {
  .article-container {
    margin: 20px 15px 40px;
    border-radius: 8px;
  }
  
  .article-header {
    padding: 25px 20px 15px;
  }
  
  .article-title {
    font-size: 1.8rem;
  }
  
  .article-summary {
    padding: 15px 20px;
    margin: 0 20px 15px;
  }
  
  .article-cover, .article-body {
    margin: 0 20px 20px;
    padding: 0;
  }
  
  .article-body {
    padding-bottom: 20px;
    font-size: 1rem;
  }
  
  .article-footer {
    padding: 15px 20px;
  }
  
  .related-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .article-title {
    font-size: 1.5rem;
  }
  
  .article-body {
    font-size: 1rem;
  }
  
  .related-list {
    grid-template-columns: 1fr;
  }
  
  .article-footer {
    flex-direction: column;
    gap: 15px;
  }
  
  .back-btn, .share-buttons {
    width: 100%;
  }
  
  .share-btn {
    flex: 1;
    justify-content: center;
  }
}
</style> 