/**
 * 会话恢复和用户数据加载工具
 * 用于在页面刷新后恢复用户会话和加载本地缓存的用户数据
 */

import { useUserStore } from '../stores/user'
import { getTabId, getUserInfoCacheKey } from './auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

/**
 * 从本地存储中加载用户数据作为备份
 * @returns {boolean} 是否成功加载了本地数据
 */
export const loadLocalUserData = () => {
  const userStore = useUserStore()
  try {
    // 获取标签页ID和缓存键
    const tabId = getTabId()
    const cacheKey = getUserInfoCacheKey()
    
    const storedUserInfo = sessionStorage.getItem(cacheKey)
    if (storedUserInfo) {
      const parsedInfo = JSON.parse(storedUserInfo)
      console.log(`[会话恢复] 从本地加载用户数据(标签页ID: ${tabId}):`, parsedInfo)
      
      // 确保数据有效
      if (parsedInfo && parsedInfo.id && parsedInfo.username) {
        // 将本地数据加载到userStore
        if (!userStore.isAuthenticated) {
          userStore.username = parsedInfo.username
          userStore.role = parsedInfo.role || 'user'
          userStore.userInfo = parsedInfo
          // 注意：这里不设置token和isAuthenticated，因为这只是临时数据
        }
        return true
      }
    }
  } catch (error) {
    console.error('[会话恢复] 加载本地用户数据失败', error)
  }
  return false
}

/**
 * 保存用户数据到本地以备刷新使用
 * @param {Object} userInfo 用户信息
 */
export const saveUserDataToLocal = (userInfo) => {
  try {
    if (userInfo && userInfo.id && userInfo.username) {
      // 获取标签页ID和缓存键
      const tabId = getTabId()
      const cacheKey = getUserInfoCacheKey()
      
      sessionStorage.setItem(cacheKey, JSON.stringify(userInfo))
      console.log(`[会话恢复] 已缓存用户数据到本地存储(标签页ID: ${tabId})`)
    }
  } catch (error) {
    console.error('[会话恢复] 缓存用户数据失败', error)
  }
}

/**
 * 检查并恢复用户会话的通用方法
 * 先加载本地用户数据作为临时显示，然后尝试恢复token会话
 * @param {string} pageName 页面名称，用于日志标识
 * @param {boolean} redirectOnFailure 认证失败时是否重定向
 * @returns {Promise<boolean>} 是否成功恢复会话
 */
export const checkAndRestoreSession = async (pageName = '页面', redirectOnFailure = true) => {
  const userStore = useUserStore()
  const router = useRouter()
  
  // 首先加载本地数据作为临时显示
  const hasLocalData = loadLocalUserData()
  console.log(`[${pageName}] 从本地加载用户数据: ${hasLocalData ? '成功' : '无本地数据'}`)
  
  // 尝试恢复用户会话，增加重试机制
  let restored = false
  try {
    // 添加重试机制，最多尝试3次
    for (let i = 0; i < 3; i++) {
      restored = await userStore.restoreSession()
      if (restored) break
      // 短暂延迟后重试
      await new Promise(resolve => setTimeout(resolve, 300))
    }
    
    // 如果仍然失败，尝试从localStorage恢复
    if (!restored && !userStore.isAuthenticated) {
      try {
        const globalLoginState = localStorage.getItem('global_login_state')
        if (globalLoginState) {
          const loginData = JSON.parse(globalLoginState)
          // 如果登录数据不超过24小时，尝试恢复
          const isTokenFresh = (Date.now() - loginData.time) < (24 * 60 * 60 * 1000)
          
          if (isTokenFresh && loginData.token) {
            restored = await userStore.setUserInfo(loginData.token)
          }
        }
      } catch (e) {
        console.error(`[${pageName}] 从localStorage恢复会话失败:`, e)
      }
    }
  } catch (error) {
    console.error(`[${pageName}] 恢复会话失败:`, error)
  }
  
  // 恢复成功，保存最新用户数据到本地
  if (restored && userStore.userInfo) {
    saveUserDataToLocal(userStore.userInfo)
  }
  
  // 如果恢复失败且需要重定向
  if (!userStore.isAuthenticated && redirectOnFailure) {
    console.warn(`[${pageName}] 用户未登录或会话恢复失败`)
    
    // 仅在用户主动操作时才重定向，而不是在页面刷新时
    if (!document.referrer.includes(window.location.host)) {
      ElMessage.warning('您需要登录才能访问此页面')
      
      // 获取当前页面路径，用于登录后跳回
      const currentPath = window.location.pathname
      router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
    }
    return false
  }
  
  return true
} 