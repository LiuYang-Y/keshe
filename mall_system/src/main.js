import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import axios from 'axios'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { showError } from './utils/message'
import { initRequestWithPinia } from './utils/request'

// 确保每个标签页都有一个唯一ID
if (!sessionStorage.getItem('tab_id')) {
  // 检查URL中是否包含新标签页参数
  const url = new URL(window.location.href);
  const isNewTab = url.searchParams.get('new_tab') === 'true';
  const urlTabId = url.searchParams.get('tab_id');
  
  // 如果URL中指定了新标签页ID，则使用该ID
  if (isNewTab && urlTabId) {
    sessionStorage.setItem('tab_id', urlTabId);
  } else {
    // 否则生成新ID
    const tabId = 'tab_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
    sessionStorage.setItem('tab_id', tabId);
    
    // 写入localStorage以便在页面重新加载时可以识别是否是同一个标签页
    try {
      // 存储当前标签页ID和时间戳到localStorage
      const tabInfo = {
        id: tabId,
        time: Date.now()
      };
      localStorage.setItem('last_active_tab', JSON.stringify(tabInfo));
    } catch (e) {
      console.error('[标签页] 无法保存标签页信息到localStorage:', e);
    }
  }
}

// 获取标签页ID
const tabId = sessionStorage.getItem('tab_id');

const app = createApp(App)
const pinia = createPinia()

// 在全局窗口对象上保存 pinia 实例，以便在路由守卫中使用
window.$pinia = pinia

// 定义常量
const TOKEN_KEY = 'mall_token'
const ROLE_KEY = 'role'

// Configure axios
axios.defaults.baseURL = '' // 移除 /auth 前缀，使用 vite 的代理配置
axios.defaults.headers.post['Content-Type'] = 'application/json;charset=UTF-8'
app.config.globalProperties.$axios = axios

// Add axios interceptor for token
axios.interceptors.request.use(
  config => {
    try {
      // 尝试从 sessionStorage 获取当前标签的token
      const tabId = sessionStorage.getItem('tab_id') || 'default';
      const token = sessionStorage.getItem(`${tabId}_mall_token`);
      const role = sessionStorage.getItem(`${tabId}_role`);
      
      if (token) {
        config.headers.Authorization = token;
      }
      
      if (role) {
        config.headers.Role = role;
      }
      
      // 只有当token不存在时才尝试从pinia获取
      if (!token && window.$pinia) {
      // 尝试从 pinia 存储中获取 token
        const userStore = window.$pinia.state.value[`user-${tabId}`];
        if (userStore && userStore.token) {
          config.headers.Authorization = userStore.token;
        }
        
        // 添加角色到请求头
        if (userStore && userStore.role) {
          config.headers.Role = userStore.role;
        }
      }
    } catch (error) {
      console.error('请求拦截器错误', error);
    }
    
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 添加响应拦截器，处理通用错误
axios.interceptors.response.use(
  response => {
    return response
  },
  error => {
    // 处理401未授权错误
    if (error.response && error.response.status === 401) {
      showError('登录已过期，请重新登录')
      
      try {
        // 尝试从 pinia 存储中获取 userStore 并登出
        const pinia = app._context.provides.pinia
        if (pinia) {
          const userStore = pinia.state.value.user
          if (userStore) {
            // 使用 pinia 的登出方法
            app._context.provides.pinia._s.get('user').logout()
            return Promise.reject(error)
          }
        }
      } catch (e) {
        console.error('响应拦截器错误', e)
      }
      
      // 作为备选，清除会话存储并跳转到登录页
      sessionStorage.removeItem(TOKEN_KEY)
      sessionStorage.removeItem(ROLE_KEY)
      router.push('/login')
    } else if (error.response && error.response.status === 403) {
      showError('权限不足，无法访问')
    }
    
    return Promise.reject(error)
  }
)

// 先安装 pinia，确保路由守卫可以访问到用户存储
app.use(pinia)

// 将 pinia 实例传递给请求模块
initRequestWithPinia(pinia)

// 然后安装路由和其他插件
app.use(router)
app.use(ElementPlus)

app.mount('#app')
