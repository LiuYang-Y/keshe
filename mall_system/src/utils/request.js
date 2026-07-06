import axios from 'axios'
import { showError } from './message'
import { useUserStore } from '../stores/user'
import { getToken, getTokenKey, getRoleKey, getUsernameKey, getUserInfoKey, getTabId, jwtDecodeCustom } from './auth'

// 创建axios实例
const request = axios.create({
  baseURL: '', // 使用 Vite 的代理配置，不需要设置 baseURL
  timeout: 10000 // 请求超时时间
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    try {
      // 获取当前标签页ID
      const tabId = getTabId();
      
      // 添加标签页ID到请求头
      config.headers['X-Tab-ID'] = tabId;
      
      // 检查是否是FormData
      const isFormData = config.data instanceof FormData;
      
      // 确保不干扰FormData的Content-Type
      if(isFormData && !config.headers['Content-Type']) {
        delete config.headers['Content-Type'];
      }
      
      // 尝试获取 pinia store
      let token = null;
      
      // 检查全局 window 对象是否有 $pinia
      if (window.$pinia) {
        const storeId = `user-${tabId}`;
        const userStore = window.$pinia._s.get(storeId);
        if (userStore && userStore.token) {
          token = userStore.token;
        }
      }
      
      // 如果通过 pinia 没有获取到 token，尝试从 sessionStorage 获取
      if (!token) {
        // 使用带有标签页ID的键获取token
        const tokenKey = `${tabId}_mall_token`;
        token = sessionStorage.getItem(tokenKey);
      }

      // 如果以上方法都没有获取到token，尝试从localStorage全局状态获取
      if (!token) {
        try {
          const globalState = localStorage.getItem('global_login_state');
          if (globalState) {
            const parsed = JSON.parse(globalState);
            if (parsed && parsed.token) {
              token = parsed.token;
              
              // 更新当前标签页的会话存储
              if (window.$pinia) {
                const storeId = `user-${tabId}`;
                const userStore = window.$pinia._s.get(storeId);
                if (userStore && !userStore.isAuthenticated) {
                  userStore.setUserInfo(token);
                }
              }
            }
          }
        } catch (e) {
          console.error('[请求] 全局token解析失败', e);
        }
      }
      
      // 如果有token则添加到请求头
      if (token) {
        // 不使用Bearer前缀，直接发送token，让后端更容易处理
        config.headers.Authorization = token;
        
        // 尝试解析token以获取用户ID
        try {
          // 使用健壮的JWT解码函数
          const decoded = jwtDecodeCustom(token);
          if (decoded && decoded.claims && decoded.claims.claims && decoded.claims.claims.id) {
            const userId = decoded.claims.claims.id;
            // 添加用户ID到请求头
            config.headers['X-User-ID'] = userId;
            
            // 同时在本地存储用户ID (可能用于会话恢复)
            sessionStorage.setItem(`${tabId}_userId`, userId);
          }
        } catch (e) {
          console.error('[请求] 解析token获取用户ID失败:', e);
        }
      } else {
        // 当找不到token时，调用调试函数但不打印信息
        debugAuthStatus(false);
      }
    } catch (error) {
      console.error('[请求错误]', error);
    }
    
    return config;
  },
  error => {
    console.error('[请求错误]', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 如果响应码不是1，但有数据，记录详细信息
    if (response.data && response.data.code !== 1) {
      console.warn(`[响应警告] 请求成功但业务码异常: code=${response.data.code}, msg=${response.data.msg}`);
    }
    
    // 直接返回响应数据
    return response.data
  },
  error => {
    // 提供详细的错误信息
    let errorMessage = '请求失败'
    const config = error.config || {}
    
    // 错误日志记录
    console.error('[响应错误]:', error);
    
    if (error.response) {
      // 服务器返回了错误状态码
      const status = error.response.status
      const path = config.url
      
      // 判断是否是需要排除的路径（如注册等无需登录的接口）
      const excludedPaths = ['/auth/register', '/auth/login', '/auth/sendCode', 
                            '/auth/login/code', '/auth/forget/sendCode', '/auth/forget/reset']
      const isExcludedPath = excludedPaths.some(p => path.includes(p))
      
      if (status === 401) {
        // 如果是排除的路径，不需要跳转登录页面
        if (isExcludedPath) {
          errorMessage = '请求未授权，请检查您的输入'
        } else {
          // token过期或未登录，清除会话存储并跳转到登录页
          try {
            // 使用auth.js中的函数获取标签页ID
            const tabId = getTabId();
            
            // 尝试获取 pinia store 进行登出
            if (window.$pinia) {
              const storeId = `user-${tabId}`;
              const userStore = window.$pinia._s.get(storeId);
              if (userStore) {
                userStore.logout();
                errorMessage = '登录已过期，请重新登录';
                return Promise.reject(error);
              }
            }
          } catch (e) {
            console.error('登出失败', e);
          }
          
          // 如果无法通过 pinia 登出，则使用传统方式清除会话
          sessionStorage.removeItem(getTokenKey());
          sessionStorage.removeItem(getRoleKey());
          sessionStorage.removeItem(getUsernameKey());
          sessionStorage.removeItem(getUserInfoKey());
          
          errorMessage = '登录已过期，请重新登录'
          
          // 跳转到登录页
          if (typeof window !== 'undefined') {
            // 获取当前页面路径，用于登录后跳回
            const currentPath = window.location.pathname + window.location.search
            
            // 特殊处理 /user/profile 路径，替换为 /user/userInfo
            const redirectPath = currentPath.replace('/user/profile', '/user/userInfo')
            
            const loginPath = `/login?redirect=${encodeURIComponent(redirectPath)}`
            
            // 防止在登录页面再次跳转到登录页面，导致无限循环
            if (!window.location.pathname.includes('/login')) {
              setTimeout(() => {
                window.location.href = loginPath
              }, 1500) // 延迟跳转，让用户看到提示
            }
          }
        }
      } else if (status === 403) {
        errorMessage = '没有权限访问该资源'
      } else if (status === 404) {
        errorMessage = '请求的资源不存在'
      } else if (status === 500) {
        errorMessage = '服务器内部错误'
      } else {
        errorMessage = `请求错误：${status}`
      }
    } else if (error.request) {
      // 请求发送但没有收到响应
      errorMessage = '服务器无响应'
    } else {
      // 请求设置有误
      errorMessage = error.message || '请求设置有误'
    }
    
    // 显示错误消息
    showError(errorMessage)
    
    // 返回错误信息
    return Promise.reject(error)
  }
)

/**
 * 初始化请求拦截器中的pinia
 * @param {*} pinia 
 */
export function initRequestWithPinia(pinia) {
  window.$pinia = pinia
}

/**
 * 调试函数：打印当前登录状态和令牌信息
 * @param {boolean} printToConsole 是否打印到控制台，默认为true
 */
export function debugAuthStatus(printToConsole = true) {
  const tabId = getTabId();
  
  // 检查sessionStorage
  const tokenKey = `${tabId}_mall_token`;
  const sessionToken = sessionStorage.getItem(tokenKey);
  
  // 检查Pinia Store
  let piniaAuthenticated = false;
  if (window.$pinia) {
    const storeId = `user-${tabId}`;
    const userStore = window.$pinia._s.get(storeId);
    if (userStore) {
      piniaAuthenticated = userStore.isAuthenticated;
    }
  }
  
  // 检查localStorage
  const globalState = localStorage.getItem('global_login_state');
  let localStorageToken = false;
  if (globalState) {
    try {
      const parsed = JSON.parse(globalState);
      localStorageToken = !!parsed.token;
    } catch (e) {
      // 解析错误，不处理
    }
  }
  
  return {
    tabId,
    sessionToken: !!sessionToken,
    piniaAuthenticated,
    localStorageToken
  };
}

export default request 