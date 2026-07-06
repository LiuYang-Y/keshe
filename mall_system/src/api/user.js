import request from '@/utils/request'
import { getTabId, getTokenKey } from '@/utils/auth'
import axios from 'axios'

// 获取当前用户信息
export function getUserInfo() {
  const tabId = getTabId();
  const token = sessionStorage.getItem(`${tabId}_mall_token`);
  console.log(`[API] 获取当前用户信息, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  // 尝试直接使用axios而不是request工具
  return axios.get('/auth/user/info', {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId,
      'X-Debug': 'true'
    },
    params: {
      tabId: tabId,
      debug: true,
      _t: Date.now() // 添加时间戳防止缓存
    }
  }).then(response => {
    console.log('[API直接调用] 获取用户信息响应:', response);
    return response.data;
  }).catch(error => {
    console.error('[API直接调用] 获取用户信息失败:', error);
    throw error;
  });
}

// 根据ID获取用户信息
export function getUserById(id) {
  const tabId = getTabId();
  const token = sessionStorage.getItem(`${tabId}_mall_token`);
  console.log(`[API] 根据ID获取用户信息, ID: ${id}, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  // 尝试直接使用axios而不是request工具
  return axios.get(`/auth/user/${id}`, {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId,
      'X-Debug': 'true'
    },
    params: {
      tabId: tabId,
      debug: true,
      _t: Date.now() // 添加时间戳防止缓存
    }
  }).then(response => {
    console.log(`[API直接调用] 获取用户ID=${id}信息响应:`, response);
    return response.data;
  }).catch(error => {
    console.error(`[API直接调用] 获取用户ID=${id}信息失败:`, error);
    throw error;
  });
}

// 更新用户信息
export function updateUserInfo(data) {
  const tabId = getTabId();
  const token = sessionStorage.getItem(`${tabId}_mall_token`);
  console.log(`[API] 更新用户信息, 用户名: ${data.username}, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  // 尝试直接使用axios而不是request工具
  return axios.put('/auth/user/info', data, {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId,
      'X-Debug': 'true'
    },
    params: {
      tabId: tabId,
      debug: true
    }
  }).then(response => {
    console.log('[API直接调用] 更新用户信息响应:', response);
    return response.data;
  }).catch(error => {
    console.error('[API直接调用] 更新用户信息失败:', error);
    throw error;
  });
}

// 修改密码
export function updatePassword(data) {
  const tabId = getTabId();
  const token = sessionStorage.getItem(`${tabId}_mall_token`);
  console.log(`[API] 修改密码, 用户ID: ${data.userId}, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  const requestData = {
    oldPassword: data.oldPassword,
    newPassword: data.newPassword,
    userId: data.userId // 添加用户ID
  };
  
  // 尝试直接使用axios而不是request工具
  return axios.put('/auth/user/password', requestData, {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId,
      'X-Debug': 'true',
      'X-User-ID': data.userId // 在请求头中也添加用户ID
    },
    params: {
      tabId: tabId,
      debug: true,
      userId: data.userId // 添加到URL参数
    }
  }).then(response => {
    console.log('[API直接调用] 修改密码响应:', response);
    return response.data;
  }).catch(error => {
    console.error('[API直接调用] 修改密码失败:', error);
    throw error;
  });
}

// 上传用户头像
export function uploadAvatar(file) {
  const tabId = getTabId();
  const token = sessionStorage.getItem(`${tabId}_mall_token`);
  console.log(`[API] 上传头像, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  const formData = new FormData();
  formData.append('file', file);
  formData.append('tabId', tabId); // 添加标签页ID到表单数据
  
  // 尝试直接使用axios而不是request工具
  return axios.post('/auth/upload/avatar', formData, {
    headers: {
      'Authorization': token,
      'Content-Type': 'multipart/form-data',
      'X-Tab-ID': tabId,
      'X-Debug': 'true'
    },
    params: {
      tabId: tabId,
      debug: true
    }
  }).then(response => {
    console.log('[API直接调用] 上传头像响应:', response);
    return response.data;
  }).catch(error => {
    console.error('[API直接调用] 上传头像失败:', error);
    throw error;
  });
} 