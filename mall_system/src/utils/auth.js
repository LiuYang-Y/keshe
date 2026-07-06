/**
 * 认证相关工具函数
 */

import { jwtDecode } from 'jwt-decode'
import { showError } from './message'

/**
 * 自定义JWT解码函数，更健壮地处理Base64解码
 * @param {string} token JWT令牌
 * @returns {Object} 解码后的JWT载荷
 */
export const jwtDecodeCustom = (token) => {
  if (!token) {
    throw new Error('Token不能为空');
  }
  
  // 确保去除Bearer前缀
  const cleanToken = token.replace(/^Bearer\s+/i, '');
  
  try {
    // 尝试使用库函数解码
    return jwtDecode(cleanToken);
  } catch (error) {
    console.warn('使用jwtDecode库解码失败，尝试手动解码:', error);
    
    try {
      // 分割JWT并获取载荷部分
      const tokenParts = cleanToken.split('.');
      if (tokenParts.length !== 3) {
        throw new Error('无效的JWT格式');
      }
      
      const payloadBase64 = tokenParts[1];
      // 修正Base64编码以便正常解码（替换URL安全字符）
      const base64 = payloadBase64.replace(/-/g, '+').replace(/_/g, '/');
      // 添加Base64填充
      const paddedBase64 = base64.padEnd(base64.length + (4 - base64.length % 4) % 4, '=');
      
      // 尝试多种方式解码
      let jsonStr;
      try {
        // 方法1: 使用atob
        jsonStr = atob(paddedBase64);
      } catch (e) {
        console.warn('atob解码失败，尝试其他方法:', e);
        // 方法2: 使用更完整的解码方式
        const binary = window.atob(paddedBase64);
        const bytes = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
          bytes[i] = binary.charCodeAt(i);
        }
        jsonStr = new TextDecoder().decode(bytes);
      }
      
      // 解析JSON
      return JSON.parse(jsonStr);
    } catch (manualError) {
      console.error('手动解码JWT也失败:', manualError);
      throw new Error('JWT解码失败: ' + manualError.message);
    }
  }
}

// 获取当前标签页ID，如果不存在则使用默认值
export const getTabId = () => {
  return sessionStorage.getItem('tab_id') || 'default';
}

// Token在sessionStorage中的键名，使用标签页ID前缀
export const getTokenKey = () => `${getTabId()}_mall_token`;
// 角色在sessionStorage中的键名，使用标签页ID前缀
export const getRoleKey = () => `${getTabId()}_role`;
// 用户名在sessionStorage中的键名，使用标签页ID前缀
export const getUsernameKey = () => `${getTabId()}_username`;
export const getUserInfoKey = () => `${getTabId()}_userInfo`;
export const getUserInfoCacheKey = () => `${getTabId()}_userInfoCache`;
export const getUserIdKey = () => `${getTabId()}_userId`;
export const getCartCountKey = () => `${getTabId()}_cartCount`;
export const getFavoriteIdsKey = () => `${getTabId()}_favoriteIds`;
export const getShowUserInfoKey = () => `${getTabId()}_showUserInfo`;

/**
 * 保存用户信息到会话存储
 * @param {string} token JWT令牌
 */
export const saveUserInfo = (token) => {
  if (!token) {
    console.warn('[认证] 尝试保存空token');
    return false;
  }
  
  try {
    // 解析token
    const decoded = jwtDecodeCustom(token);
    console.log('[认证] JWT解析结果:', decoded);
    
    // 尝试从不同位置获取角色信息
    let role = 'user';
    if (decoded.claims && decoded.claims.claims && decoded.claims.claims.role) {
      role = decoded.claims.claims.role;
    }
    
    const username = decoded.claims?.claims?.username || 'user';
    
    // 保存详细用户信息
    const userInfo = {
      ...decoded.claims.claims,
      role,
      username,
      loginTime: Date.now()
    };
    
    // 保存信息到sessionStorage，使用标签页ID为前缀
    sessionStorage.setItem(getTokenKey(), token);
    sessionStorage.setItem(getRoleKey(), role);
    sessionStorage.setItem(getUsernameKey(), username);
    sessionStorage.setItem(getUserInfoKey(), JSON.stringify(userInfo));
    
    console.log(`[认证] 已保存用户信息, 用户名: ${username}, 角色: ${role}, 标签页: ${getTabId()}`);
    return true;
  } catch (error) {
    console.error('[认证] 保存用户信息失败:', error);
    return false;
  }
}

/**
 * 清除用户信息
 */
export const clearUserInfo = () => {
  // 清除token和基本用户信息
  sessionStorage.removeItem(getTokenKey())
  sessionStorage.removeItem(getRoleKey())
  sessionStorage.removeItem(getUsernameKey())
  sessionStorage.removeItem(getUserInfoKey())
  
  // 清除用户信息缓存
  sessionStorage.removeItem(getUserInfoCacheKey())
  // 清除用户ID
  sessionStorage.removeItem(getUserIdKey())
  
  // 清除可能存在的其他相关用户数据
  sessionStorage.removeItem(getCartCountKey())
  sessionStorage.removeItem(getFavoriteIdsKey())
  sessionStorage.removeItem(getShowUserInfoKey())
  
  // 打印日志确认清除
  console.log(`用户信息已完全清除 (标签页: ${getTabId()})`)
}

/**
 * 解析JWT token
 * @param {string} token JWT令牌
 * @returns {Object|null} 解析后的载荷对象
 */
export const parseJwt = (token) => {
  try {
    // 分割JWT并获取载荷部分
    const tokenParts = token.split('.')
    const payloadBase64 = tokenParts[1]
    // 修正Base64编码以便正常解码（替换URL安全字符）
    const base64 = payloadBase64.replace(/-/g, '+').replace(/_/g, '/')
    // 如果长度不是4的倍数，添加适当的填充
    const paddedBase64 = base64.padEnd(base64.length + (4 - base64.length % 4) % 4, '=')
    // 解码Base64
    const jsonStr = atob(paddedBase64)
    const payload = JSON.parse(jsonStr)
    
    return payload
  } catch (error) {
    console.error('解析JWT失败:', error)
    return null
  }
}

/**
 * 获取用户角色
 * @returns {string} 用户角色，默认为'user'
 */
export const getUserRole = () => {
  try {
    const token = sessionStorage.getItem(getTokenKey())
    if (!token) return 'user'
    
    const decoded = jwtDecodeCustom(token)
    
    // 从嵌套的claims中获取角色信息
    if (decoded.claims && decoded.claims.claims && decoded.claims.claims.role) {
      return decoded.claims.claims.role
    }
    
    return 'user'
  } catch (error) {
    return 'user'
  }
}

/**
 * 获取用户名
 * @returns {string} 用户名
 */
export const getCurrentUsername = () => {
  try {
    const token = sessionStorage.getItem(getTokenKey())
    if (!token) return '用户'
    
    const decoded = jwtDecodeCustom(token)
    return decoded.sub || decoded.username || '用户'
  } catch (error) {
    return '用户'
  }
}

/**
 * 检查用户是否已登录
 * @returns {boolean} 是否已登录
 */
export const isLoggedIn = () => {
  // 先从当前标签页的sessionStorage中获取token
  const token = sessionStorage.getItem(getTokenKey())
  
  // 如果找到token，继续验证
  if (token) {
    return validateToken(token)
  }
  
  // 如果sessionStorage中没有token，尝试从localStorage的全局状态中获取
  try {
    const globalState = localStorage.getItem('global_login_state')
    if (globalState) {
      const parsed = JSON.parse(globalState)
      if (parsed && parsed.token) {
        console.log('[认证] 从全局登录状态获取token用于验证')
        
        // 验证全局token
        if (validateToken(parsed.token)) {
          // 如果全局token有效，设置到当前标签页的sessionStorage中
          saveUserInfo(parsed.token)
          return true
        }
      }
    }
  } catch (e) {
    console.error('[认证] 验证全局token失败', e)
  }
  
  // 如果没有找到有效token，则未登录
  return false
}

/**
 * 验证token是否有效
 * @param {string} token JWT令牌
 * @returns {boolean} 是否有效
 */
export const validateToken = (token) => {
  if (!token) return false

  try {
    // 验证token格式
    const parts = token.split('.')
    if (parts.length !== 3) {
      clearUserInfo()
      return false
    }

    // 验证token是否过期
    const decoded = jwtDecodeCustom(token)
    if (!decoded || !decoded.exp) {
      clearUserInfo()
      return false
    }
    
    const currentTime = Date.now() / 1000
    
    if (decoded.exp < currentTime) {
      clearUserInfo()
      return false
    }
    
    // 确保token包含必要的用户数据
    if (!decoded.claims || !decoded.claims.claims || !decoded.claims.claims.id) {
      clearUserInfo()
      return false
    }
    
    return true
  } catch (e) {
    clearUserInfo()
    return false
  }
}

/**
 * 获取认证令牌
 * @returns {string|null} JWT令牌
 */
export const getToken = () => {
  const tabId = getTabId();
  const key = `${tabId}_mall_token`;
  const token = sessionStorage.getItem(key);
  console.log(`[auth] 获取token, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
  return token;
}

/**
 * 移除认证令牌
 */
export const removeToken = () => {
  clearUserInfo()
}

/**
 * 处理登录成功
 * @param {Object} response 登录响应数据
 * @param {string} redirectUrl 可选的重定向URL
 * @returns {Object} 包含用户角色和重定向路径的对象
 */
export const handleLoginSuccess = (response, redirectUrl) => {
  if (!response || !response.data || response.data.code !== 1) {
    throw new Error(response?.data?.msg || '登录失败')
  }
  
  // 先清除所有会话信息
  clearUserInfo()
  
  // 再清除可能存在的localStorage中的残留信息
  localStorage.removeItem('mall_token')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userInfoCache')
  localStorage.removeItem('userId')
  localStorage.removeItem('cartCount')
  localStorage.removeItem('favoriteIds')
  
  // response.data.data 就是 token
  const success = saveUserInfo(response.data.data)
  if (!success) {
    throw new Error('保存用户信息失败')
  }
  
  const role = getUserRole()
  
  // 如果有指定的重定向URL，并且不是登录页，则使用该URL
  // 确保重定向URL以斜杠开头，并且不是登录页
  let redirectPath = role === 'admin' ? '/admin' : '/mall'
  
  if (redirectUrl && 
      redirectUrl.startsWith('/') && 
      !redirectUrl.startsWith('/login') &&
      redirectUrl !== '/') {
    redirectPath = redirectUrl
  }
  
  return {
    role,
    redirectPath
  }
}

/**
 * 获取当前用户角色
 * @returns {string} 用户角色
 */
export const getCurrentRole = () => {
  return sessionStorage.getItem(getRoleKey()) || 'user'
}

/**
 * 设置认证令牌到会话存储
 * @param {string} token JWT令牌
 */
export function setToken(token) {
  sessionStorage.setItem(getTokenKey(), token)
}

/**
 * 设置用户信息到会话存储
 * @param {Object} userInfo 用户信息对象
 */
export function setUserInfo(userInfo) {
  sessionStorage.setItem(getUserInfoKey(), JSON.stringify(userInfo))
}

/**
 * 从会话存储获取用户信息
 * @returns {Object|null} 用户信息对象
 */
export const getUserInfoFromStorage = () => {
  const userInfoStr = sessionStorage.getItem(getUserInfoKey())
  if (!userInfoStr) return null

  try {
    return JSON.parse(userInfoStr)
  } catch (e) {
    console.error('解析用户信息失败:', e)
    return null
  }
}

/**
 * 获取用户名
 * @returns {string} 用户名
 */
export const getUserName = () => {
  try {
    // 先尝试从存储的用户信息获取
    const userInfo = getUserInfoFromStorage()
    if (userInfo && userInfo.username) {
      return userInfo.username
    }
    
    // 再尝试从专门保存的用户名获取
    const username = sessionStorage.getItem(getUsernameKey())
    if (username) {
      return username
    }
    
    // 最后尝试从token获取
    return getCurrentUsername()
  } catch (error) {
    return '用户'
  }
}

/**
 * 获取当前用户ID
 * @returns {number|null} 用户ID
 */
export const getCurrentUserId = () => {
  const tabId = getTabId();
  try {
    // 先尝试从专用ID存储中获取
    const userId = sessionStorage.getItem(getUserIdKey());
    if (userId) {
      console.log(`[auth] 从userIdKey获取到用户ID: ${userId}, 标签页ID: ${tabId}`);
      return userId;
    }
    
    // 尝试从存储的用户信息获取
    const userInfoStr = sessionStorage.getItem(getUserInfoKey());
    if (userInfoStr) {
      try {
        const userInfo = JSON.parse(userInfoStr);
        if (userInfo && userInfo.id) {
          console.log(`[auth] 从userInfo获取到用户ID: ${userInfo.id}, 标签页ID: ${tabId}`);
          return userInfo.id;
        }
      } catch (parseError) {
        console.error(`[auth] 解析用户信息失败, 标签页ID: ${tabId}`, parseError);
      }
    }
    
    // 尝试从缓存信息获取
    const cacheInfoStr = sessionStorage.getItem(getUserInfoCacheKey());
    if (cacheInfoStr) {
      try {
        const cacheInfo = JSON.parse(cacheInfoStr);
        if (cacheInfo && cacheInfo.id) {
          console.log(`[auth] 从缓存获取到用户ID: ${cacheInfo.id}, 标签页ID: ${tabId}`);
          return cacheInfo.id;
        }
      } catch (parseError) {
        console.error(`[auth] 解析缓存信息失败, 标签页ID: ${tabId}`, parseError);
      }
    }
    
    // 尝试从token获取
    const token = getToken();
    if (token) {
      try {
        const decoded = jwtDecodeCustom(token);
        if (decoded.claims && decoded.claims.claims && decoded.claims.claims.id) {
          const id = decoded.claims.claims.id;
          console.log(`[auth] 从token获取到用户ID: ${id}, 标签页ID: ${tabId}`);
          // 保存到sessionStorage以便下次使用
          sessionStorage.setItem(getUserIdKey(), id);
          return id;
        }
      } catch (tokenError) {
        console.error(`[auth] 从token解析用户ID失败, 标签页ID: ${tabId}`, tokenError);
      }
    }
    
    console.warn(`[auth] 无法获取用户ID, 标签页ID: ${tabId}`);
    return null;
  } catch (error) {
    console.error(`[auth] 获取用户ID时发生错误, 标签页ID: ${tabId}`, error);
    return null;
  }
}

/**
 * 获取用户角色列表
 * @returns {Array} 角色列表
 */
export function getUserRoles() {
  const role = getUserRole()
  return role ? [role] : []
}

/**
 * 检查用户是否拥有指定角色
 * @param {string|Array} roles 角色或角色列表
 * @returns {boolean} 是否拥有角色
 */
export function hasRole(roles) {
  const userRole = getUserRole()
  
  if (typeof roles === 'string') {
    return userRole === roles
  }
  
  if (Array.isArray(roles)) {
    return roles.includes(userRole)
  }
  
  return false
}

/**
 * 从token解析用户信息
 * @param {string} token JWT令牌
 * @returns {Object} 用户信息
 */
export function parseUserFromToken(token) {
  try {
    const decoded = jwtDecodeCustom(token)
    
    if (decoded.claims && decoded.claims.claims) {
      return decoded.claims.claims
    }
    
    return {}
  } catch (error) {
    console.error('解析Token失败:', error)
    return {}
  }
} 