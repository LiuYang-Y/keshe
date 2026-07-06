<template>
  <div class="top-nav-container">
    <div class="top-nav-bar">
      <div class="nav-bar-left">
        <div class="logo">
          <span class="logo-icon">🛍️</span>
          <h1>京特卖商城</h1>
        </div>
        <div class="nav-links">
          <router-link to="/" class="nav-item" active-class="active">
            <i class="nav-icon">🏠</i> 首页
          </router-link>
          <router-link to="/mall" class="nav-item" active-class="active" @click="resetSearch">
            <i class="nav-icon">🛒</i> 全部商品
          </router-link>
          <router-link to="/cart" class="nav-item" active-class="active">
            <i class="nav-icon">🛍️</i> 购物车
          </router-link>
          <router-link to="/orders" class="nav-item" active-class="active">
            <i class="nav-icon">📋</i> 我的订单
          </router-link>
          <router-link to="/user/favorites" class="nav-item favorite-item" active-class="active">
            <i class="nav-icon favorite-icon">❤️</i> 我的收藏
          </router-link>
          <router-link to="/user/reviews" class="nav-item review-item" active-class="active">
            <i class="nav-icon review-icon">⭐</i> 我的评价
          </router-link>
          <router-link to="/ai-assistant" class="nav-item ai-item" active-class="active">
            <i class="nav-icon ai-icon">🤖</i> AI助手
          </router-link>
          <router-link to="/news" class="nav-item" active-class="active">
            <i class="nav-icon">📢</i> 商城资讯
          </router-link>
        </div>
      </div>
      <div class="nav-bar-right">
        <div class="search-box">
          <input 
            type="text" 
            placeholder="搜索商品..." 
            v-model="searchKeyword"
            @keyup.enter="searchProducts"
          />
          <button class="search-btn" @click="searchProducts">
            <span class="search-icon">🔍</span>
          </button>
        </div>
        <div class="user-dropdown">
          <div class="user-info" @click.stop="toggleUserDropdown">
            <span class="user-avatar">👤</span>
            <span>{{ displayName }}</span>
            <i class="dropdown-arrow" :class="{ 'open': showUserDropdown }"></i>
          </div>
          <div class="dropdown-menu" v-show="showUserDropdown">
            <div class="dropdown-item" @click="goToProfile">
              <i class="icon-user"></i> 个人中心
            </div>
            <div class="dropdown-item" @click="goToAddressManage">
              <i class="icon-address"></i> 地址管理
            </div>
            <div class="dropdown-item" @click="logout">
              <i class="icon-logout"></i> 退出登录
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { searchProductsByPostService } from '../api/productManager'
import { ElMessage } from 'element-plus'

export default {
  name: 'TopNavBar',
  
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const displayName = ref('')
    const searchKeyword = ref('')
    const showUserDropdown = ref(false)
    const isMobile = ref(false)
    
    // 检测设备类型
    const checkDeviceType = () => {
      isMobile.value = window.innerWidth <= 768
    }
    
    // 加载用户名
    const loadUsername = () => {
      if (userStore.isAuthenticated) {
        displayName.value = userStore.getUserName
      } else {
        // 如果未登录，直接跳转到登录页
        router.push('/login')
      }
    }

    // 切换用户下拉菜单
    const toggleUserDropdown = () => {
      showUserDropdown.value = !showUserDropdown.value
    }

    // 关闭用户下拉菜单（点击外部区域时）
    const closeUserDropdown = (e) => {
      if (!e.target.closest('.user-dropdown')) {
        showUserDropdown.value = false
      }
    }

    // 跳转到个人中心
    const goToProfile = () => {
      router.push('/userInfo')
      showUserDropdown.value = false
    }

    // 跳转到地址管理页面
    const goToAddressManage = () => {
      router.push('/address')
      showUserDropdown.value = false
    }

    // 登出
    const logout = () => {
      userStore.logout()
      router.push('/login')
    }
    
    // 搜索商品
    const searchProducts = async () => {
      if (searchKeyword.value.trim()) {
        try {
          // 构造搜索参数
          const params = {
            keyword: searchKeyword.value.trim(),
            page: 1,
            pageSize: 50,
            status: 1 // 只获取上架商品
          }
          
          // 调用POST搜索API进行搜索
          const res = await searchProductsByPostService(params)
          
          if (res.code === 1 && res.data) {
            // 导航到商城页面并传递搜索关键词
            router.push({
              path: '/mall',
              query: { keyword: searchKeyword.value.trim() }
            })
            
            // 清空搜索框
            searchKeyword.value = ''
          } else {
            ElMessage.warning(res.msg || '搜索未返回结果')
          }
        } catch (error) {
          console.error('搜索商品失败:', error)
          ElMessage.error('搜索商品失败，请稍后再试')
        }
      }
    }
    
    // 重置搜索
    const resetSearch = () => {
      // 清空搜索关键字
      searchKeyword.value = ''
      
      // 导航到商城页面时移除keyword参数
      router.push({
        path: '/mall',
        query: {} // 清空查询参数
      })
    }
    
    onMounted(() => {
      loadUsername()
      // 添加全局点击事件监听，用于关闭下拉菜单
      document.addEventListener('click', closeUserDropdown)
      
      // 检测设备类型
      checkDeviceType()
      window.addEventListener('resize', checkDeviceType)
    })
    
    onUnmounted(() => {
      // 移除事件监听
      document.removeEventListener('click', closeUserDropdown)
      window.removeEventListener('resize', checkDeviceType)
    })
    
    return {
      displayName,
      searchKeyword,
      showUserDropdown,
      toggleUserDropdown,
      goToProfile,
      goToAddressManage,
      logout,
      searchProducts,
      resetSearch,
      isMobile
    }
  }
}
</script>

<style scoped>
.top-nav-container {
  position: relative;
  width: 100%;
  z-index: 25;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.top-nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  height: 64px;
  background: linear-gradient(to right, #1890ff, #36cfc9);
  color: white;
  box-shadow: 0 2px 15px rgba(24, 144, 255, 0.15);
  position: relative;
  width: 100%;
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.nav-bar-left, .nav-bar-right {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
  transition: all 0.3s;
}

.logo:hover {
  transform: scale(1.05);
}

.logo-icon {
  font-size: 28px;
  margin-right: 10px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

.logo h1 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  background: linear-gradient(to right, #ffffff, #f0f8ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.nav-links {
  display: flex;
}

.nav-item {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  margin: 0 5px;
  border-radius: 4px;
  transition: all 0.3s;
  position: relative;
  font-weight: 500;
  letter-spacing: 0.3px;
}

.nav-item:hover {
  background-color: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.nav-item.active {
  background-color: rgba(255, 255, 255, 0.3);
  font-weight: 600;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background-color: #fff;
  border-radius: 3px;
}

.nav-item.favorite-item {
  display: flex;
  align-items: center;
  color: #fff;
  transition: all 0.3s;
}

.nav-item.favorite-item:hover {
  background-color: rgba(255, 105, 180, 0.2);
}

.nav-item.favorite-item.active {
  background-color: rgba(255, 105, 180, 0.3);
}

.favorite-icon {
  margin-right: 5px;
  font-size: 14px;
}

.search-box {
  display: flex;
  margin-right: 20px;
  width: 280px;
  transition: all 0.3s;
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-box:focus-within {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  width: 320px;
}

.search-box input {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 20px 0 0 20px;
  font-size: 14px;
  background-color: rgba(255, 255, 255, 0.95);
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  background-color: #fff;
}

.search-btn {
  background-color: #fff;
  border: none;
  padding: 10px 16px;
  border-radius: 0 20px 20px 0;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn:hover {
  background-color: #f0f8ff;
}

.search-btn:active {
  transform: scale(0.95);
}

.search-icon {
  font-size: 16px;
  color: #1890ff;
}

/* 用户下拉菜单样式 */
.user-dropdown {
  position: relative;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 20px;
  background-color: rgba(255, 255, 255, 0.15);
  transition: all 0.3s;
}

.user-info:hover {
  background-color: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.user-avatar {
  font-size: 18px;
  margin-right: 8px;
}

.dropdown-arrow {
  margin-left: 8px;
  border-style: solid;
  border-width: 5px 5px 0 5px;
  border-color: white transparent transparent transparent;
  transition: transform 0.3s;
}

.dropdown-arrow.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  width: 160px;
  margin-top: 8px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  overflow: hidden;
  transform-origin: top right;
  animation: dropdown-appear 0.2s ease;
}

@keyframes dropdown-appear {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.dropdown-item {
  padding: 10px 15px;
  color: #333;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  transition: all 0.2s;
}

.dropdown-item:hover {
  background-color: #f5f5f5;
}

.icon-user:before { content: "👤"; margin-right: 8px; }
.icon-address:before { content: "📍"; margin-right: 8px; }
.icon-logout:before { content: "🚪"; margin-right: 8px; }

/* 响应式设计 */
@media (max-width: 992px) {
  .top-nav-bar {
    padding: 0 1rem;
  }
  
  .logo h1 {
    font-size: 1.2rem;
  }
  
  .nav-item {
    padding: 8px 10px;
    margin: 0 2px;
  }
  
  .search-box {
    width: 200px;
  }
}

@media (max-width: 768px) {
  .top-nav-bar {
    flex-direction: column;
    height: auto;
    padding: 10px;
  }
  
  .nav-bar-left, .nav-bar-right {
    width: 100%;
    justify-content: space-between;
  }
  
  .nav-bar-right {
    margin-top: 10px;
  }
  
  .nav-links {
    overflow-x: auto;
    padding-bottom: 5px;
  }
  
  .search-box {
    width: 100%;
    margin-right: 0;
    margin-bottom: 10px;
  }
}

.nav-item.review-item {
  display: flex;
  align-items: center;
  color: #fff;
  transition: all 0.3s;
}

.nav-item.review-item:hover {
  background-color: rgba(255, 215, 0, 0.2);
}

.nav-item.review-item.active {
  background-color: rgba(255, 215, 0, 0.3);
}

.review-icon {
  margin-right: 4px;
}

.nav-icon {
  margin-right: 4px;
  font-size: 14px;
}

.favorite-icon {
  color: #ff6b8b;
}

.review-icon {
  color: #ffcc00;
}
</style> 