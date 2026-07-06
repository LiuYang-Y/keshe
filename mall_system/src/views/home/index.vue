<template>
  <div class="home-container">
    <!-- 使用通用导航栏 -->
    <TopNavBar />
    
    <div class="home-content">
      <div class="main-content-wrapper">
        <!-- 左侧通知栏 -->
        <div class="notice-section">
          <div class="notice-header">
            <h3 class="notice-title">
              <el-icon><Bell /></el-icon> 最新公告
            </h3>
          </div>
          <div class="notice-list">
            <div v-for="(notice, index) in notices" :key="index" class="notice-item">
              <div class="notice-tags">
                <span class="notice-tag" :class="notice.type">{{ notice.type }}</span>
              </div>
              <div class="notice-content">
                <div class="notice-title-content">{{ notice.title }}</div>
                <div class="notice-preview">{{ notice.content }}</div>
                <div class="notice-date">{{ notice.date }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 中间轮播图区域 -->
        <div class="main-center-content">
          <div class="banner-section">
            <el-carousel :height="isMobile ? '300px' : '520px'">
              <el-carousel-item v-for="(item, index) in banners" :key="index">
                <div class="banner-item" 
                    :style="{ backgroundImage: `url(${getImageUrl(item.imageUrl)})` }"
                    @click="item.productId ? viewProductDetail(item.productId) : goToMall()"
                    style="cursor: pointer;">
                  <div class="banner-content">
                    <h2>{{ item.title }}</h2>
                    <p>{{ item.description }}</p>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>
        </div>
        
        <!-- 右侧分类导航 -->
        <div class="category-nav-section">
          <div class="category-nav-header">
            <h3 class="category-nav-title">分类导航</h3>
          </div>
          <div class="category-nav-list">
            <div v-for="(chunk, chunkIndex) in chunkedCategories" :key="chunkIndex" class="category-nav-row">
              <div 
                v-for="(category, index) in chunk" 
                :key="category.id" 
                class="category-nav-item"
                @click="goToCategoryProducts(category.id)"
              >
                {{ category.name }}
                <span v-if="index === 0 && chunk.length > 1" class="category-separator">/</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 为你推荐 -->
      <div class="section recommended-products">
        <div class="section-header">
          <h2 class="section-title">为你推荐</h2>
          <el-button text @click="goToMall">查看更多 <i class="el-icon-arrow-right"></i></el-button>
        </div>
        
        <div v-if="recommendedProducts.length > 0" class="product-grid">
          <div v-for="product in recommendedProducts" :key="product.id" class="product-card" @click="viewProductDetail(product.id)">
            <div class="product-image">
              <img :src="getImageUrl(product.imageUrl)" :alt="product.name">
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-price">¥ {{ product.price }}</div>
              <div class="product-sales">已售 {{ product.salesCount || 0 }}</div>
            </div>
          </div>
        </div>
        <div v-else class="empty-recommend">
          <el-empty description="暂无推荐商品" :image-size="100">
            <el-button type="primary" @click="goToMall">去逛逛</el-button>
          </el-empty>
        </div>
      </div>
      
      <!-- 热销商品 -->
      <div class="section hot-products">
        <div class="section-header">
          <h2 class="section-title">热销商品</h2>
          <el-button text @click="goToMall">查看更多 <i class="el-icon-arrow-right"></i></el-button>
        </div>
        
        <div class="product-grid">
          <div v-for="product in hotProducts" :key="product.id" class="product-card" @click="viewProductDetail(product.id)">
            <div class="product-image">
              <img :src="getImageUrl(product.imageUrl)" :alt="product.name">
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-price">¥ {{ product.price }}</div>
              <div class="product-sales">已售 {{ product.salesCount || 0 }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, onBeforeMount, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAllCategoriesService } from '../../api/category'
import { getHotProductsService } from '../../api/productManager'
import { getRecommendationsForUser } from '../../api/mall/recommend'
import { useUserStore } from '../../stores/user'
import TopNavBar from '../../layout/TopNavBar.vue'
import { getEnabledCarousels } from '../../api/carousel'
import { getEnabledNotices } from '../../api/notice'
import { Bell } from '@element-plus/icons-vue'

export default {
  name: 'HomePage',
  components: {
    TopNavBar,
    Bell
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const categories = ref([])
    const hotProducts = ref([])
    const recommendedProducts = ref([])
    const notices = ref([])
    
    // 轮播图数据
    const banners = ref([])
    
    // 添加屏幕尺寸检测
    const windowWidth = ref(window.innerWidth)
    const isMobile = computed(() => windowWidth.value <= 768)
    
    // 计算分类导航数据，每行两个分类
    const chunkedCategories = computed(() => {
      const result = []
      const categoriesArray = [...categories.value]
      
      for (let i = 0; i < categoriesArray.length; i += 2) {
        result.push(categoriesArray.slice(i, i + 2))
      }
      
      return result
    })
    
    // 获取最新公告
    const fetchNotices = async () => {
      try {
        const res = await getEnabledNotices()
        if (res.code === 1 && res.data) {
          notices.value = res.data.map(notice => ({
            id: notice.id,
            title: notice.title,
            content: notice.content.length > 30 ? notice.content.substring(0, 30) + '...' : notice.content,
            date: formatDate(notice.createTime || notice.updateTime),
            type: getNoticeType(notice.type || 'notice')
          }))
        } else {
          // 使用默认数据作为备用
          notices.value = [
            {
              id: 1,
              title: '新鲜水果预售开启！',
              content: '本周新鲜水果预售活动开始啦！包括：1. 陕西洛川苹果 5斤装 价值￥39.9元 2. 四川丹棱猕猴桃 12个装 特惠价￥29.9元 3. 海南小台农芒果 3斤装 价值￥45.8元',
              date: '03-20',
              type: '预售'
            },
            {
              id: 2,
              title: '端午节放假通知',
              content: '尊敬的用户：端午节期间（6月10日至6月12日）暂停发货，期间下单将于13日恢复正常发货，感谢理解与支持！',
              date: '06-08',
              type: '通知'
            },
            {
              id: 3,
              title: '618购物节大促',
              content: '618购物节大促全场低至5折，还有满100减50、满200减100活动，快来选购吧！',
              date: '06-01',
              type: '促销'
            }
          ]
        }
      } catch (error) {
        console.error('获取通知失败:', error)
        // 使用默认数据作为备用
        notices.value = [
          {
            id: 1,
            title: '新鲜水果预售开启！',
            content: '本周新鲜水果预售活动开始啦！包括：1. 陕西洛川苹果 5斤装 价值￥39.9元 2. 四川丹棱猕猴桃 12个装 特惠价￥29.9元 3. 海南小台农芒果 3斤装 价值￥45.8元',
            date: '03-20',
            type: '预售'
          },
          {
            id: 2,
            title: '端午节放假通知',
            content: '尊敬的用户：端午节期间（6月10日至6月12日）暂停发货，期间下单将于13日恢复正常发货，感谢理解与支持！',
            date: '06-08',
            type: '通知'
          },
          {
            id: 3,
            title: '618购物节大促',
            content: '618购物节大促全场低至5折，还有满100减50、满200减100活动，快来选购吧！',
            date: '06-01',
            type: '促销'
          }
        ]
      }
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '';
      const date = new Date(dateString);
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${month}-${day}`;
    }
    
    // 获取通知类型标签
    const getNoticeType = (type) => {
      switch(type.toLowerCase()) {
        case 'promotion': 
        case 'promo': 
        case '促销': return '促销';
        case 'presale': 
        case '预售': return '预售';
        case 'notice': 
        case '通知': 
        default: return '通知';
      }
    }
    
    // 获取轮播图数据
    const fetchBanners = async () => {
      try {
        const res = await getEnabledCarousels()
        if (res.code === 1 && res.data && res.data.length > 0) {
          banners.value = res.data.map(item => ({
            title: item.title,
            description: item.description,
            imageUrl: item.imageUrl,
            productId: item.productId
          }))
        } else {
          console.warn('获取轮播图失败或轮播图为空，使用默认数据')
          // 使用默认数据作为备用
          banners.value = [
            {
              title: '品质生活',
              description: '精选优质商品，满足您的生活所需',
              imageUrl: 'https://img.alicdn.com/tps/i4/TB1ogXAtlr0gK0jSZFnSuvRRpXa.jpg_q90.jpg'
            },
            {
              title: '时尚潮流',
              description: '引领潮流，展现个性魅力',
              imageUrl: 'https://img.alicdn.com/tps/O1CN01TdMZvX1GJ0S7hm3nQ_!!6000000000606-0-tps-1600-600.jpg'
            },
            {
              title: '科技数码',
              description: '最新科技产品，改变生活方式',
              imageUrl: 'https://img.alicdn.com/tps/i4/TB1BQKMtq61gK0jSZFlSuwDKFXa.jpg_q90.jpg'
            }
          ]
        }
      } catch (error) {
        console.error('获取轮播图失败:', error)
        // 使用默认数据作为备用
        banners.value = [
          {
            title: '品质生活',
            description: '精选优质商品，满足您的生活所需',
            imageUrl: 'https://img.alicdn.com/tps/i4/TB1ogXAtlr0gK0jSZFnSuvRRpXa.jpg_q90.jpg'
          },
          {
            title: '时尚潮流',
            description: '引领潮流，展现个性魅力',
            imageUrl: 'https://img.alicdn.com/tps/O1CN01TdMZvX1GJ0S7hm3nQ_!!6000000000606-0-tps-1600-600.jpg'
          },
          {
            title: '科技数码',
            description: '最新科技产品，改变生活方式',
            imageUrl: 'https://img.alicdn.com/tps/i4/TB1BQKMtq61gK0jSZFlSuwDKFXa.jpg_q90.jpg'
          }
        ]
      }
    }
    
    // 获取所有分类
    const fetchCategories = async () => {
      try {
        const res = await getAllCategoriesService()
        if (res.code === 1) {
          categories.value = res.data
        }
      } catch (error) {
        console.error('获取分类失败:', error)
      }
    }
    
    // 获取热销商品
    const fetchHotProducts = async () => {
      try {
        const params = {
          page: 1,
          pageSize: 12, // 修改为12个商品
          sortBy: 'salesCount',
          sortOrder: 'desc',
          status: 1
        }
        const res = await getHotProductsService(params)
        if (res.code === 1) {
          hotProducts.value = res.data.list
        }
      } catch (error) {
        console.error('获取热销商品失败:', error)
      }
    }
    
    // 获取个性化推荐商品
    const fetchRecommendedProducts = async () => {
      try {
        const userId = userStore.getUserId;
        if (!userId) {
          console.warn('用户未登录，无法获取个性化推荐')
          return
        }
        
        const timestamp = Date.now();
        const randomSeed = Math.floor(Math.random() * 1000);
        
        const res = await getRecommendationsForUser(userId)
        
        if (res.code === 1) {
          // 如果有数据，随机打乱顺序并确保只有12个
          if (res.data && res.data.length > 0) {
            // 使用随机排序算法
            const shuffled = shuffleArray([...res.data]);
            recommendedProducts.value = shuffled.slice(0, 12);
          } else {
            recommendedProducts.value = []
          }
        } else {
          // 使用热销商品作为备用
          try {
            const params = {
              page: 1,
              pageSize: 16, // 增加数量，以便随机选择
              sortBy: 'salesCount',
              sortOrder: 'desc',
              status: 1,
              _t: timestamp, // 添加时间戳
              _r: randomSeed // 添加随机数
            }
            const backupRes = await getHotProductsService(params)
            if (backupRes.code === 1 && backupRes.data && backupRes.data.list) {
              // 随机打乱并确保只有12个商品
              const shuffledProducts = shuffleArray([...backupRes.data.list]);
              recommendedProducts.value = shuffledProducts.slice(0, 12);
            }
          } catch (backupErr) {
            // 处理备用推荐失败
          }
        }
      } catch (error) {
        // 使用热销商品作为备用
        try {
          const timestamp = Date.now();
          const randomSeed = Math.floor(Math.random() * 1000);
          
          const params = {
            page: 1,
            pageSize: 16,
            sortBy: 'salesCount',
            sortOrder: 'desc',
            status: 1,
            _t: timestamp,
            _r: randomSeed
          }
          const backupRes = await getHotProductsService(params)
          if (backupRes.code === 1 && backupRes.data && backupRes.data.list) {
            // 随机打乱并确保只有12个商品
            const shuffledProducts = shuffleArray([...backupRes.data.list]);
            recommendedProducts.value = shuffledProducts.slice(0, 12);
          }
        } catch (backupErr) {
          // 处理备用推荐失败
        }
      }
    }
    
    // 随机打乱数组的辅助函数（Fisher-Yates 洗牌算法）
    const shuffleArray = (array) => {
      const shuffled = [...array];
      for (let i = shuffled.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
      }
      return shuffled;
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      
      // 使用后端配置的图片存储路径
      const baseUrl = 'http://localhost:8080'
      
      // 处理不同类型的图片路径
      if (url.includes('/lunbopic/')) {
        // 轮播图图片
        return `${baseUrl}${url}`
      } else if (url.includes('/productpic/')) {
        // 商品图片
        return `${baseUrl}${url}`
      } else if (url.includes('/avatar/')) {
        // 头像图片
        return `${baseUrl}${url}`
      } else if (url.startsWith('/')) {
        // 其他以斜杠开头的路径
        return `${baseUrl}${url}`
      }
      
      // 检查路径前缀，判断图片类型
      if (url.includes('product') || url.includes('goods')) {
        // 商品相关图片
        return `${baseUrl}/productpic/${url}`
      }
      
      // 默认作为轮播图路径处理
      return `${baseUrl}/lunbopic/${url}`
    }
    
    // 跳转到商品详情页
    const viewProductDetail = (productId) => {
      router.push(`/mall/product/${productId}`)
    }
    
    // 跳转到商城页面
    const goToMall = () => {
      router.push('/mall')
    }
    
    // 跳转到分类商品页面
    const goToCategoryProducts = (categoryId) => {
      router.push({
        path: '/mall',
        query: { categoryId }
      })
    }
    
    // 监听窗口大小变化
    const handleResize = () => {
      windowWidth.value = window.innerWidth
    }
    
    // 在挂载前添加监听
    onBeforeMount(() => {
      window.addEventListener('resize', handleResize)
    })
    
    // 在卸载时移除监听
    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
    })
    
    // 初始化数据
    onMounted(() => {
      fetchBanners()
      fetchCategories()
      fetchHotProducts()
      fetchNotices()
      
      // 如果用户已登录，获取个性化推荐
      if (userStore.isAuthenticated) {
        fetchRecommendedProducts()
      }
    })
    
    return {
      categories,
      hotProducts,
      recommendedProducts,
      banners,
      notices,
      chunkedCategories,
      isMobile,
      getImageUrl,
      viewProductDetail,
      goToMall,
      goToCategoryProducts
    }
  }
}
</script>

<style scoped>
.home-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.home-content {
  flex: 1;
  /* background-color: #f6f8fa; */
  overflow-y: auto;
}

.main-content-wrapper {
  display: flex;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  box-sizing: border-box;
}

.main-center-content {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 0 10px;
}

.notice-section {
  width: 220px;
  padding: 15px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-right: 15px;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.notice-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

/* 分类导航样式 */
.category-nav-section {
  width: 200px;
  padding: 15px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-left: 15px;
}

.category-nav-header {
  margin-bottom: 20px;
}

.category-nav-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.category-nav-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.category-nav-row {
  display: flex;
  width: 100%;
}

.category-nav-item {
  cursor: pointer;
  font-size: 14px;
  color: #4a5568;
  transition: color 0.3s;
  margin-right: 5px;
}

.category-nav-item:hover {
  color: #3182ce;
  text-decoration: underline;
}

.category-separator {
  margin: 0 5px;
  color: #a0aec0;
}

.banner-section {
  flex: 1;
  width: 100%;
  max-width: 850px;
  margin: 0 auto;
}

.banner-item {
  height: 100%;
  background-size: contain;
  background-position: center;
  background-repeat: no-repeat;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

/* 添加底部渐变效果 */
.banner-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 30%;
  background: linear-gradient(to top, rgba(0,0,0,0.5), rgba(0,0,0,0));
  pointer-events: none;
}

.banner-content {
  max-width: 500px;
  color: white;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.7);
  padding: 20px;
  border-radius: 8px;
  margin: 0;
  position: absolute;
  bottom: 40px;
  left: 40px;
  background: none;
  z-index: 2;
}

.banner-content h2 {
  font-size: 36px;
  margin-bottom: 10px;
  font-weight: 700;
}

.banner-content p {
  font-size: 18px;
  margin-bottom: 20px;
  opacity: 0.9;
  font-weight: 500;
}

.section {
  padding: 20px 30px;
  margin-bottom: 30px;
  /* background-color: white; */
  /* box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); */
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
}

.product-card {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-image {
  height: 200px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-image img:hover {
  transform: scale(1.05);
}

.product-info {
  padding: 15px;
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
}

.empty-recommend {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
}

.recommended-products {
  /* background-color: white; */
  border-radius: 8px;
}

.notice-tag.促销 {
  background-color: #f56565;
}

.notice-tag.通知 {
  background-color: #4299e1;
}

.notice-tag.预售 {
  background-color: #48bb78;
}

@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .main-content-wrapper {
    flex-direction: column;
  }
  
  .notice-section, .category-nav-section {
    width: 100%;
    margin: 0 0 15px 0;
  }
  
  .main-center-content {
    order: -1; /* 让轮播图在小屏幕上显示在最上方 */
  }
  
  .banner-section {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .banner-content {
    bottom: 20px;
    left: 20px;
    padding: 10px;
  }
  
  .banner-content h2 {
    font-size: 24px;
  }
  
  .banner-content p {
    font-size: 14px;
    margin-bottom: 10px;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .el-carousel {
    height: 300px !important;
  }
  
  .banner-section {
    margin-bottom: 15px;
  }
}

.el-carousel {
  width: 100%;
}

/* 轮播图指示器样式 */
:deep(.el-carousel__indicators) {
  z-index: 10;
}

:deep(.el-carousel__indicator) {
  padding: 0 4px;
}

:deep(.el-carousel__indicator--horizontal .el-carousel__button) {
  width: 12px;
  height: 4px;
  border-radius: 2px;
  background-color: rgba(255, 255, 255, 0.6);
  transition: all 0.3s;
}

:deep(.el-carousel__indicator--horizontal.is-active .el-carousel__button) {
  width: 20px;
  background-color: #fff;
}
</style> 