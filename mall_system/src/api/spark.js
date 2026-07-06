import axios from 'axios';

// 创建一个新的axios实例，专门用于星火API请求
const sparkAPI = axios.create({
  baseURL: '/api/spark',
  timeout: 30000, // 增加超时时间到30秒
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器，添加token
sparkAPI.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器，处理错误
sparkAPI.interceptors.response.use(
  response => {
    return response;
  },
  error => {
    if (error.response) {
      // 服务器返回错误状态码
      console.error('星火API请求错误:', error.response.status, error.response.data);
    } else if (error.request) {
      // 请求发送但没有收到响应
      console.error('星火API请求无响应');
    } else {
      // 请求配置出错
      console.error('星火API请求配置错误:', error.message);
    }
    return Promise.reject(error);
  }
);

/**
 * 单轮对话API
 * @param {string} message 用户消息
 * @returns {Promise} 响应Promise对象
 */
export function chatWithSpark(message) {
  return sparkAPI.post('/chat', { message });
}

/**
 * 多轮对话API，保持会话历史
 * @param {string} message 用户消息
 * @returns {Promise} 响应Promise对象
 */
export function chatWithSparkSession(message) {
  return sparkAPI.post('/chat/session', { message });
}

/**
 * 清空历史对话记录
 * @returns {Promise} 响应Promise对象
 */
export function clearSparkHistory() {
  return sparkAPI.post('/clear');
} 