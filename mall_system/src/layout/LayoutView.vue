<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'collapsed': isCollapsed }">
      <div class="logo-container">
        <img src="../assets/logo.png" alt="Logo" class="logo" />
        <span v-if="!isCollapsed" class="logo-text">绿野优品系统</span>
      </div>
      
      <div class="menu">
        <div 
          v-for="(item, index) in menuItems" 
          :key="index"
          class="menu-item"
          :class="{ 'active': activeMenu === item.path }"
          @click="navigateTo(item.path)"
        >
          <div class="menu-icon">{{ item.icon }}</div>
          <span v-if="!isCollapsed" class="menu-title">{{ item.title }}</span>
        </div>
      </div>
      
      <div class="sidebar-footer">
        <div class="collapse-btn" @click="toggleSidebar">
          <span v-if="isCollapsed">➡️</span>
          <span v-else>⬅️</span>
        </div>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-content" :class="{ 'expanded': isCollapsed }">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <div class="breadcrumb">
            <span>首页</span>
            <span v-if="activeMenuTitle" class="breadcrumb-separator">/</span>
            <span v-if="activeMenuTitle" class="current-page">{{ activeMenuTitle }}</span>
          </div>
        </div>
        
        <div class="header-right">
          <div class="user-info">
            <span class="welcome-text">欢迎，</span>
            <div class="user-dropdown" @click="toggleUserMenu">
              <span class="username">{{ username }}</span>
              <div class="avatar">{{ username.charAt(0).toUpperCase() }}</div>
              
              <!-- 用户下拉菜单 -->
              <div v-if="showUserMenu" class="dropdown-menu">
                <div class="dropdown-item" @click="logout">
                  <span class="dropdown-icon">🚪</span>
                  <span class="dropdown-text">退出登录</span>
                </div>
                <div class="dropdown-item" @click="navigateTo('/profile')">
                  <span class="dropdown-icon">👤</span>
                  <span class="dropdown-text">个人资料</span>
                </div>
                <div class="dropdown-item" @click="navigateTo('/settings')">
                  <span class="dropdown-icon">⚙️</span>
                  <span class="dropdown-text">系统设置</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 页面内容 -->
      <div class="content">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { getCurrentUsername, clearUserInfo } from '../utils/auth'
import { showSuccess } from '../utils/message'

const router = useRouter()

// 侧边栏状态
const isCollapsed = ref(false)
const showUserMenu = ref(false)
const isMobile = ref(false)

// 当前激活的菜单
const activeMenu = ref('')

// 用户信息
const username = ref(getCurrentUsername())

// 菜单项配置
const menuItems = [
  { title: '控制台', path: '/dashboard', icon: '📊' },
  { title: '商品管理', path: '/products', icon: '📦' },
  { title: '订单管理', path: '/orders', icon: '📝' },
  { title: '用户管理', path: '/users', icon: '👥' },
  { title: '数据统计', path: '/statistics', icon: '📈' },
  { title: '系统设置', path: '/settings', icon: '⚙️' }
]

// 计算当前页面标题
const activeMenuTitle = computed(() => {
  const activeItem = menuItems.find(item => item.path === activeMenu.value)
  return activeItem ? activeItem.title : ''
})

// 切换侧边栏
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
  // 存储当前状态到本地存储，以便下次访问时保持状态
  localStorage.setItem('sidebarCollapsed', isCollapsed.value)
}

// 切换用户菜单
const toggleUserMenu = (e) => {
  e.stopPropagation() // 阻止事件冒泡
  showUserMenu.value = !showUserMenu.value
}

// 退出登录
const logout = () => {
  // 清除用户信息
  clearUserInfo()
  // 显示成功消息
  showSuccess('退出登录成功')
  // 跳转到登录页
  router.push('/login')
}

// 导航到指定路径
const navigateTo = (path) => {
  router.push(path)
  activeMenu.value = path
  showUserMenu.value = false // 关闭用户菜单
}

// 点击外部关闭用户菜单
const handleClickOutside = (e) => {
  if (showUserMenu.value) {
    showUserMenu.value = false
  }
}

// 检测设备类型
const checkDeviceType = () => {
  isMobile.value = window.innerWidth <= 768
}

// 初始化
onMounted(() => {
  // 从本地存储中恢复侧边栏状态
  const savedState = localStorage.getItem('sidebarCollapsed')
  if (savedState !== null) {
    isCollapsed.value = savedState === 'true'
  }
  
  // 设置当前激活的菜单
  const currentPath = router.currentRoute.value.path
  activeMenu.value = currentPath
  
  // 添加点击事件监听器
  document.addEventListener('click', handleClickOutside)
  
  // 检测设备类型
  checkDeviceType()
  window.addEventListener('resize', checkDeviceType)
})

// 组件卸载前清理
onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('resize', checkDeviceType)
})
</script>

<style scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
  width: 100%;
  background-color: transparent;
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2;
}

/* 侧边栏样式 */
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, rgba(51, 51, 77, 0.95), rgba(40, 40, 77, 0.95));
  color: #fff;
  height: 100vh;
  position: fixed;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  z-index: 10;
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.1);
}

.sidebar.collapsed {
  width: 80px;
}

.logo-container {
  padding: 20px;
  display: flex;
  align-items: center;
  height: 80px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  object-fit: cover;
  margin-right: 10px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
}

.menu {
  flex: 1;
  overflow-y: auto;
  padding: 20px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 5px;
  border-radius: 0 8px 8px 0;
}

.menu-item:hover {
  background-color: rgba(255, 255, 255, 0.08);
}

.menu-item.active {
  background-color: rgba(255, 255, 255, 0.1);
  position: relative;
}

.menu-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 4px;
  height: 100%;
  background-color: #667eea;
}

.menu-icon {
  font-size: 20px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.menu-title {
  white-space: nowrap;
  margin-left: 10px;
  font-size: 15px;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  justify-content: center;
}

.collapse-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background-color: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.collapse-btn:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

/* 主内容区样式 */
.main-content {
  flex: 1;
  margin-left: 240px;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.main-content.expanded {
  margin-left: 80px;
}

.header {
  height: 80px;
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #7a7a7a;
}

.breadcrumb-separator {
  margin: 0 10px;
  color: #ccc;
}

.current-page {
  color: #333;
  font-weight: 500;
}

.user-info {
  display: flex;
  align-items: center;
  position: relative;
}

.welcome-text {
  margin-right: 10px;
  color: #7a7a7a;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.2s;
}

.user-dropdown:hover {
  background-color: rgba(0, 0, 0, 0.03);
}

.username {
  font-weight: 500;
  margin-right: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.dropdown-menu {
  position: absolute;
  top: 55px;
  right: 0;
  width: 200px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
  padding: 10px 0;
  z-index: 1000;
  animation: dropdownFadeIn 0.2s ease;
}

@keyframes dropdownFadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.dropdown-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  transition: all 0.2s;
  cursor: pointer;
}

.dropdown-item:hover {
  background-color: rgba(0, 0, 0, 0.03);
}

.dropdown-icon {
  margin-right: 12px;
  font-size: 18px;
}

.dropdown-text {
  font-size: 14px;
}

.content {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
    box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
  }
  
  .sidebar.collapsed {
    transform: translateX(0);
    width: 240px;
  }
  
  .main-content {
    margin-left: 0;
  }
  
  .main-content.expanded {
    margin-left: 0;
  }
  
  .header {
    padding: 0 20px;
  }
  
  .content {
    padding: 20px;
  }
  
  .menu-title {
    display: block;
  }
  
  .logo-text {
    display: block;
  }
  
  .collapse-btn span:first-child {
    display: none;
  }
  
  .collapse-btn span:last-child {
    display: block;
  }
}
</style> 