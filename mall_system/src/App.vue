<template>
  <div id="app">
    <div class="app-content" style='position: absolute; width: 100%;'>
      <TransitionView />
    </div>
    <GlobalBackground />
  </div>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from './stores/user'
import { watch } from 'vue'
import GlobalBackground from './components/GlobalBackground.vue'
import TransitionView from './components/TransitionView.vue'

const route = useRoute()
const userStore = useUserStore()

// 特殊路由列表，这些路由需要更强的会话恢复机制
const specialRoutes = ['/cart', '/orders', '/userInfo', '/address', '/pay', '/favorites', '/user/favorites']

// 检查会话状态并尝试恢复
const checkSession = async () => {
  const currentPath = window.location.pathname
  // 修改：对于admin页面也强制检查
  const isSpecialRoute = specialRoutes.some(route => currentPath.startsWith(route)) || currentPath.startsWith('/admin')
  
  // 只在特殊路由上执行强制恢复操作，或者当前未认证状态
  if (isSpecialRoute || !userStore.isAuthenticated) {
    // 从所有可能的来源尝试恢复会话
    const restored = await userStore.restoreSession()
    
    // 如果恢复失败且在特殊路由上，尝试最多两次额外的恢复
    if (!restored) {
      // 尝试恢复的次数
      let attempts = 0;
      const maxAttempts = 2;
      
      // 尝试从全局状态恢复
      while (!userStore.isAuthenticated && attempts < maxAttempts) {
        attempts++;
        
        try {
          const globalLoginState = localStorage.getItem('global_login_state')
          if (globalLoginState) {
            const loginData = JSON.parse(globalLoginState)
            const isTokenFresh = (Date.now() - loginData.time) < (24 * 60 * 60 * 1000)
            
            if (isTokenFresh && loginData.token) {
              const success = await userStore.setUserInfo(loginData.token)
              if (success) break
            }
          }
        } catch (e) {
          console.error('[会话检查] 额外恢复尝试失败:', e)
        }
        
        // 短暂延迟后重试
        await new Promise(resolve => setTimeout(resolve, 300))
      }
    }
  }
}

// 添加localStorage事件监听器，实现跨标签页会话同步
const handleStorageChange = (event) => {
  // 当localStorage中的登录状态发生变化时
  if (event.key === 'global_login_state') {
    // 尝试从localStorage获取全局登录状态
    const globalState = JSON.parse(event.newValue || '{}')
    
    // 如果有有效的token，且当前标签页没有登录
    if (globalState.token && !userStore.isAuthenticated) {
      userStore.setUserInfo(globalState.token)
    }
  }
}

onMounted(() => {
  // 尝试恢复用户会话
  userStore.restoreSession()
  
  // 注册localStorage事件监听
  window.addEventListener('storage', handleStorageChange)
  
  // 如果此标签页已登录，更新全局登录状态
  if (userStore.isAuthenticated && userStore.token) {
    localStorage.setItem('global_login_state', JSON.stringify({
      token: userStore.token,
      role: userStore.role,
      username: userStore.username,
      time: Date.now()
    }))
  }
  
  // 执行初始会话检查
  checkSession()
  
  // 特殊处理：每5秒检查一次会话状态，特别是针对特殊路由
  const interval = setInterval(() => {
    const currentPath = window.location.pathname
    const isSpecialRoute = specialRoutes.some(route => currentPath.startsWith(route))
    
    if (isSpecialRoute) {
      checkSession()
    }
  }, 5000)
  
  // 保存定时器引用，以便在卸载时清除
  window._sessionCheckerInterval = interval
})

onUnmounted(() => {
  // 移除事件监听器，避免内存泄漏
  window.removeEventListener('storage', handleStorageChange)
  
  // 清除定时器
  if (window._sessionCheckerInterval) {
    clearInterval(window._sessionCheckerInterval)
  }
})

// 监听路由变化
watch(() => route.path, () => {
  checkSession()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  width: 100%;
  overflow-x: hidden;
  position: relative;
}

body {
  font-family: 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  background-color: transparent;
}

#app {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  min-height: 100vh;
  overflow-x: hidden;
}

.app-content {
  position: relative;
  z-index: 1;
  width: 100%;
  min-height: 100vh;
  height: 100%;
}

/* 淡入淡出效果 - 简洁实用 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 平滑滑入效果 - 适度 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.5s ease;
}
.slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 缩放效果 - 适度 */
.zoom-enter-active,
.zoom-leave-active {
  transition: all 0.5s ease;
}
.zoom-enter-from,
.zoom-leave-to {
  opacity: 0;
  transform: scale(0.97);
}

/* 侧滑效果 - 适度 */
.slide-side-enter-active,
.slide-side-leave-active {
  transition: all 0.5s ease;
}
.slide-side-enter-from {
  opacity: 0;
  transform: translateX(10px);
}
.slide-side-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style> 