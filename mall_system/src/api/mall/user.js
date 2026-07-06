import axios from 'axios'
import { getAvatarUrl } from '@/utils/imageUtils'
import { getTabId, getUserInfoCacheKey } from '@/utils/auth'

/**
 * 处理图像URL，确保返回完整的URL
 * @param {string} url 原始URL
 * @returns {string} 处理后的URL
 */
const processImageUrl = (url) => {
  return getAvatarUrl(url);
};

/**
 * 获取当前登录用户信息
 * @returns {Promise} 包含用户信息的Promise对象
 */
export const getUserInfo = () => {
  // 获取当前标签页ID
  const tabId = getTabId();
  // 使用标签页ID获取token
  const tokenKey = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(tokenKey);
  // 用户信息缓存键
  const cacheKey = getUserInfoCacheKey();
  
  console.log(`[用户API] 开始获取用户信息, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}, 标签页ID: ${tabId}`);
  
  // 显式设置headers以确保token能被正确传递
  const headers = {
    'Authorization': token,
    'Content-Type': 'application/json'
  };
  
  return axios.get('/auth/user/info', { headers })
    .then(response => {
      console.log('[用户API] 原始响应结果:', response.data);
      
      // 处理响应数据
      if (response.data && response.data.code === 1 && response.data.data) {
        // 如果头像URL不是完整URL，添加基础路径
        if (response.data.data.avatar) {
          response.data.data.avatar = getAvatarUrl(response.data.data.avatar);
          console.log('[用户API] 处理后的头像URL:', response.data.data.avatar);
        }
        
        // 将成功获取的用户信息保存到本地，以便在刷新页面时使用
        try {
          sessionStorage.setItem(cacheKey, JSON.stringify(response.data.data));
          console.log(`[用户API] 用户数据已缓存到本地, 标签页ID: ${tabId}`);
        } catch (e) {
          console.warn('[用户API] 缓存用户数据失败:', e);
        }
      } else if (response.data && response.data.id && response.data.username) {
        // 直接返回用户数据的情况
        if (response.data.avatar) {
          response.data.avatar = getAvatarUrl(response.data.avatar);
          console.log('[用户API] 处理后的直接返回头像URL:', response.data.avatar);
        }
        
        // 缓存用户信息
        try {
          sessionStorage.setItem(cacheKey, JSON.stringify(response.data));
          console.log(`[用户API] 直接返回的用户数据已缓存到本地, 标签页ID: ${tabId}`);
        } catch (e) {
          console.warn('[用户API] 缓存用户数据失败:', e);
        }
        
        // 包装成标准格式返回
        return {
          code: 1,
          msg: 'success',
          data: response.data
        };
      } else if (response.data && response.data.code === 1 && !response.data.data) {
        // 如果code=1但data为空，尝试从本地缓存获取数据
        console.log(`[用户API] 服务器返回空数据，尝试从缓存获取, 标签页ID: ${tabId}`);
        const cachedData = sessionStorage.getItem(cacheKey);
        
        if (cachedData) {
          try {
            const parsedData = JSON.parse(cachedData);
            console.log('[用户API] 使用缓存数据:', parsedData);
            // 替换响应中的数据
            response.data.data = parsedData;
          } catch (e) {
            console.warn('[用户API] 解析缓存数据失败:', e);
          }
        }
      }
      
      // 直接返回响应data部分，而不是整个response
      return response.data;
    })
    .catch(error => {
      console.error('[用户API] 获取用户信息失败:', error);
      
      // 尝试从本地缓存返回数据
      const cachedData = sessionStorage.getItem(cacheKey);
      if (cachedData) {
        try {
          const userData = JSON.parse(cachedData);
          console.log(`[用户API] 使用缓存数据响应(标签页ID: ${tabId}):`, userData);
          return {
            code: 1,
            msg: 'success (from cache)',
            data: userData
          };
        } catch (e) {
          console.warn('[用户API] 解析缓存数据失败:', e);
        }
      }
      
      throw error;
    });
}

/**
 * 更新当前登录用户信息
 * @param {Object} userInfo 用户信息对象
 * @returns {Promise} 包含更新结果的Promise对象
 */
export const updateUserInfo = (userInfo) => {
  // 获取当前标签页ID
  const tabId = getTabId();
  // 使用标签页ID获取token
  const tokenKey = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(tokenKey);
  
  console.log(`[用户API] 更新用户信息, 用户名: ${userInfo.username}, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  // 确保使用与其他API相同的方式传递token
  return axios.put('/auth/user/info', userInfo, {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json'
    }
  });
}

/**
 * 更新当前登录用户密码
 * @param {string} oldPassword 旧密码
 * @param {string} newPassword 新密码
 * @param {number} userId 用户ID
 * @returns {Promise} 包含更新结果的Promise对象
 */
export const changeUserPassword = (oldPassword, newPassword, userId) => {
  // 获取当前标签页ID
  const tabId = getTabId();
  // 使用标签页ID获取token
  const tokenKey = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(tokenKey);
  
  console.log(`[用户API] 更新用户密码, 用户ID: ${userId}, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  
  return axios.put('/auth/user/password', {
    oldPassword,
    newPassword,
    userId // 添加用户ID到请求体
  }, {
    headers: {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId // 添加标签页ID到请求头
    }
  });
}

// 重命名原有函数，使其符合我们在组件中使用的名称
export const updatePassword = changeUserPassword;

/**
 * 获取用户订单列表
 * @param {Object} params 查询参数
 * @returns {Promise} 包含订单列表的Promise对象
 */
export const getUserOrders = (params) => {
  return axios.get('/auth/user/orders', { params })
}

/**
 * 上传用户头像
 * @param {FormData} formData 包含文件的表单数据
 * @returns {Promise} 包含上传结果的Promise对象
 */
export const uploadUserAvatar = (formData) => {
  // 获取当前标签页ID
  const tabId = getTabId();
  // 使用标签页ID获取token
  const tokenKey = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(tokenKey);
  
  console.log(`[用户API] 上传头像, 标签页ID: ${tabId}`);
  
  // 修改为正确的API端点，与后端controller对应
  return axios.post('/auth/upload/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
      'Authorization': token
    }
  });
}

// 重命名原有函数，使其符合我们在组件中使用的名称
export const uploadAvatar = uploadUserAvatar;

/**
 * 获取当前用户名称
 * @returns {Promise} 包含用户名称的Promise对象
 */
export const getUserName = () => {
  return axios.get('/auth/user/name')
}

/**
 * 根据ID获取用户信息
 * @param {number} userId 用户ID
 * @returns {Promise} 包含用户信息的Promise对象
 */
export const getUserById = (userId) => {
  // 获取当前标签页ID
  const tabId = getTabId();
  // 使用标签页ID获取token
  const tokenKey = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(tokenKey);
  // 用户信息缓存键
  const cacheKey = getUserInfoCacheKey();
  
  console.log(`[用户API] 通过ID获取用户信息, userId: ${userId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}, 标签页ID: ${tabId}`);
  
  // 显式设置headers以确保token能被正确传递
  const headers = {
    'Authorization': token,
    'Content-Type': 'application/json'
  };
  
  return axios.get(`/auth/user/${userId}`, { headers })
    .then(response => {
      console.log('[用户API] 通过ID获取用户原始响应:', response.data);
      
      // 处理响应数据
      if (response.data && response.data.code === 1 && response.data.data) {
        // 如果头像URL不是完整URL，添加基础路径
        if (response.data.data.avatar) {
          response.data.data.avatar = getAvatarUrl(response.data.data.avatar);
          console.log('[用户API] 处理后的头像URL:', response.data.data.avatar);
        }
        
        // 将成功获取的用户信息保存到本地，以便在刷新页面时使用
        try {
          sessionStorage.setItem(cacheKey, JSON.stringify(response.data.data));
          console.log(`[用户API] 用户数据已缓存到本地, 标签页ID: ${tabId}`);
        } catch (e) {
          console.warn('[用户API] 缓存用户数据失败:', e);
        }
      } else if (response.data && response.data.id && response.data.username) {
        // 处理直接返回用户数据的情况
        if (response.data.avatar) {
          response.data.avatar = getAvatarUrl(response.data.avatar);
          console.log('[用户API] 处理后的头像URL:', response.data.avatar);
        }
        
        // 缓存用户信息
        try {
          sessionStorage.setItem(cacheKey, JSON.stringify(response.data));
        } catch (e) {
          console.warn('[用户API] 缓存用户数据失败:', e);
        }
      } else if (response.data && response.data.code === 1 && !response.data.data) {
        // 如果code=1但data为空，尝试从本地缓存获取数据
        console.log(`[用户API] 服务器返回空数据，尝试从缓存获取, 标签页ID: ${tabId}`);
        const cachedData = sessionStorage.getItem(cacheKey);
        
        if (cachedData) {
          try {
            const parsedData = JSON.parse(cachedData);
            console.log('[用户API] 使用缓存数据:', parsedData);
            // 替换响应中的数据
            response.data.data = parsedData;
          } catch (e) {
            console.warn('[用户API] 解析缓存数据失败:', e);
          }
        }
      }
      
      // 直接返回响应data部分，而不是整个response
      return response.data;
    })
    .catch(error => {
      console.error('[用户API] 根据ID获取用户信息失败:', error);
      
      // 尝试从本地缓存返回数据
      const cachedData = sessionStorage.getItem(cacheKey);
      if (cachedData) {
        try {
          const userData = JSON.parse(cachedData);
          console.log(`[用户API] 使用缓存数据响应(标签页ID: ${tabId}):`, userData);
          return {
            code: 1,
            msg: 'success (from cache)',
            data: userData
          };
        } catch (e) {
          console.warn('[用户API] 解析缓存数据失败:', e);
        }
      }
      
      throw error;
    });
}