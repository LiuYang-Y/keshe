import { defineStore } from 'pinia'
import { jwtDecode } from 'jwt-decode'
import { showSuccess, showError } from '../utils/message'
import { login as loginApi, loginWithCode as loginWithCodeApi } from '../api/auth'
import router from '../router'

// 获取当前标签页ID，如果不存在则生成一个唯一ID
const getTabId = () => {
  // 检查URL中是否包含新标签页参数
  const url = new URL(window.location.href);
  const isNewTab = url.searchParams.get('new_tab') === 'true';
  const urlTabId = url.searchParams.get('tab_id');
  
  // 如果URL中指定了新标签页ID，则使用该ID
  if (isNewTab && urlTabId) {
    sessionStorage.setItem('tab_id', urlTabId);
    return urlTabId;
  }
  
  // 否则使用已有ID或生成新ID
  let tabId = sessionStorage.getItem('tab_id');
  if (!tabId) {
    tabId = 'tab_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
    sessionStorage.setItem('tab_id', tabId);
  }
  return tabId;
};

// 确保在新标签页打开时强制生成新的标签页ID
(() => {
  // 检查是否需要强制更新标签页ID
  const lastUrl = sessionStorage.getItem('last_page_url');
  const currentUrl = window.location.href;
  
  // 如果是新加载的页面且URL相同，而且不是通过我们的方法打开的新标签页，很可能是用户手动打开的新标签页
  const url = new URL(window.location.href);
  const isNewTab = url.searchParams.get('new_tab') === 'true';
  
  // 记录当前页面URL供下次判断（不包含查询参数，避免干扰）
  const baseUrl = window.location.origin + window.location.pathname + window.location.hash.split('?')[0];
  sessionStorage.setItem('last_page_url', baseUrl);
})();

// 使用 defineStore 创建用户状态管理，并使用标签页ID作为存储ID的一部分
export const useUserStore = defineStore(`user-${getTabId()}`, {
  // 状态数据
  state: () => ({
    token: null,
    role: null,
    username: null,
    userInfo: null,
    isAuthenticated: false,
    tabId: getTabId() // 存储当前标签页ID
  }),
  
  // 获取派生状态的计算属性
  getters: {
    // 判断是否是管理员
    isAdmin: (state) => state.role === 'admin',
    
    // 获取用户名
    getUserName: (state) => {
      if (state.userInfo && state.userInfo.name) {
        return state.userInfo.name
      }
      if (state.userInfo && state.userInfo.username) {
        return state.userInfo.username
      }
      return state.username || '用户'
    },
    
    // 获取用户ID
    getUserId: (state) => {
      return state.userInfo?.id || null
    }
  },
  
  // 定义修改状态的方法
  actions: {
    // 基于标签页ID获取认证状态
    isAuthenticatedByTabId(tabId) {
      // 如果是当前标签页，直接返回状态
      if (tabId === this.tabId) {
        return this.isAuthenticated;
      }
      
      // 否则从sessionStorage中获取该标签页的token
      const token = sessionStorage.getItem(`${tabId}_mall_token`);
      return !!token;
    },
    
    // 基于标签页ID获取用户角色
    getRoleByTabId(tabId) {
      // 如果是当前标签页，直接返回状态
      if (tabId === this.tabId) {
        return this.role;
      }
      
      // 否则从sessionStorage中获取该标签页的角色
      return sessionStorage.getItem(`${tabId}_role`) || 'user';
    },
    
    // 保存用户登录信息
    setUserInfo(token) {
      if (!token) {
        console.warn('[认证] 尝试保存空token')
        return false
      }
      
      try {
        // 解析token
        const decoded = jwtDecode(token)
        
        // 提取角色信息
        let role = 'user'
        if (decoded.claims && decoded.claims.claims && decoded.claims.claims.role) {
          role = decoded.claims.claims.role
        }
        
        // 提取用户名
        const username = decoded.claims?.claims?.username || 'user'
        
        // 保存用户信息
        const userInfo = {
          ...decoded.claims.claims,
          role,
          username,
          loginTime: Date.now()
        }
        
        // 更新状态
        this.token = token
        this.role = role
        this.username = username
        this.userInfo = userInfo
        this.isAuthenticated = true
        
        // 同时保存到 sessionStorage，使用标签页ID作为前缀
        const tabId = this.tabId;
        sessionStorage.setItem(`${tabId}_mall_token`, token)
        sessionStorage.setItem(`${tabId}_role`, role)
        sessionStorage.setItem(`${tabId}_username`, username)
        sessionStorage.setItem(`${tabId}_userInfo`, JSON.stringify(userInfo))
        
        // 保存到localStorage以便跨标签页共享登录状态
        localStorage.setItem('global_login_state', JSON.stringify({
          token: token,
          time: Date.now()
        }))
        
        return true
      } catch (error) {
        console.error('[认证] 保存用户信息失败:', error)
        return false
      }
    },
    
    // 使用账号密码登录
    async login(username, password) {
      try {
        // 清空当前标签页的状态
        this.clearUserState()
        
        const response = await loginApi(username, password)
        if (!response || !response.data || response.data.code !== 1) {
          throw new Error(response?.data?.msg || '登录失败')
        }
        
        // response.data.data 就是 token
        const success = this.setUserInfo(response.data.data)
        if (!success) {
          throw new Error('保存用户信息失败')
        }
        
        // 根据用户角色跳转到对应页面
        if (this.role === 'admin') {
          router.push('/admin')
        } else {
          router.push('/')
        }
        
        showSuccess(this.role === 'admin' ? '管理员登录成功' : '登录成功')
        
        return true
      } catch (error) {
        console.error('登录失败', error)
        showError(error.message || '登录失败，请检查用户名和密码')
        return false
      }
    },
    
    // 使用验证码登录
    async loginWithCode(email, code) {
      try {
        // 清空当前标签页的状态
        this.clearUserState()
        
        const response = await loginWithCodeApi(email, code)
        if (!response || !response.data || response.data.code !== 1) {
          throw new Error(response?.data?.msg || '验证码登录失败')
        }
        
        // response.data.data 就是 token
        const success = this.setUserInfo(response.data.data)
        if (!success) {
          throw new Error('保存用户信息失败')
        }
        
        // 始终跳转到首页
        router.push('/')
        showSuccess(this.role === 'admin' ? '管理员登录成功' : '登录成功')
        
        return true
      } catch (error) {
        console.error('验证码登录失败', error)
        showError(error.message || '验证码登录失败，请稍后重试')
        return false
      }
    },
    
    // 恢复用户会话（检查token是否有效）
    restoreSession() {
      try {
        // 如果已经有用户信息，直接返回
        if (this.isAuthenticated && this.token) {
          return true
        }
        
        // 从会话存储中获取token，使用标签页ID作为前缀
        const tabId = this.tabId;
        let token = sessionStorage.getItem(`${tabId}_mall_token`)
        
        // 如果当前标签页没有token，尝试从localStorage中恢复
        if (!token) {
          try {
            const globalLoginState = localStorage.getItem('global_login_state')
            if (globalLoginState) {
              const loginData = JSON.parse(globalLoginState)
              if (loginData && loginData.token) {
                token = loginData.token
              }
            }
          } catch (e) {
            console.error('[认证] 从全局状态恢复token失败', e)
          }
        }
        
        // 仍然没有token，返回失败
        if (!token) {
          return false
        }
        
        // 验证token格式
        const parts = token.split('.')
        if (parts.length !== 3) {
          this.clearUserState()
          return false
        }
        
        // 验证token是否过期
        const decoded = jwtDecode(token)
        if (!decoded || !decoded.exp) {
          this.clearUserState()
          return false
        }
        
        const currentTime = Date.now() / 1000
        if (decoded.exp < currentTime) {
          this.clearUserState()
          return false
        }
        
        // 确保token包含必要的用户数据
        if (!decoded.claims || !decoded.claims.claims || !decoded.claims.claims.id) {
          this.clearUserState()
          return false
        }
        
        // token有效，保存用户信息
        return this.setUserInfo(token)
      } catch (e) {
        this.clearUserState()
        return false
      }
    },
    
    // 登出
    logout() {
      // 清除与当前标签页相关的存储
      const tabId = this.tabId;
      
      // 清除会话存储中的信息
      sessionStorage.removeItem(`${tabId}_mall_token`)
      sessionStorage.removeItem(`${tabId}_role`)
      sessionStorage.removeItem(`${tabId}_username`)
      sessionStorage.removeItem(`${tabId}_userInfo`)
      sessionStorage.removeItem(`${tabId}_userInfoCache`)
      sessionStorage.removeItem(`${tabId}_userId`)
      sessionStorage.removeItem(`${tabId}_cartCount`)
      sessionStorage.removeItem(`${tabId}_favoriteIds`)

      // 清除全局登录状态，使其他标签页也能感知到登出
      localStorage.removeItem('global_login_state')
      
      // 清除状态
      this.clearUserState()
      
      router.push('/login')
      showSuccess('已退出登录')
    },
    
    // 清除用户状态
    clearUserState() {
      this.token = null
      this.role = null
      this.username = null
      this.userInfo = null
      this.isAuthenticated = false
    },
    
    // 更新用户信息
    updateUserInfo(updatedUserInfo) {
      if (this.userInfo && updatedUserInfo) {
        // 更新状态中的用户信息
        this.userInfo = {
          ...this.userInfo,
          ...updatedUserInfo
        }
        
        // 更新缓存中的用户信息
        const tabId = this.tabId
        sessionStorage.setItem(`${tabId}_userInfo`, JSON.stringify(this.userInfo))
        
        return true
      }
      return false
    }
  }
}) 