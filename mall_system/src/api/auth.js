import axios from 'axios'
import request from '@/utils/request'
import { getToken, setToken } from '@/utils/auth'

/**
 * 统一登录接口
 * @param {string} username 用户名
 * @param {string} password 密码
 */
export const login = (username, password) => {
  return axios.post('/auth/login', { username, password })
}

/**
 * 用户注册
 * @param {Object|FormData} data 注册信息
 * @returns {Promise}
 */
export function register(data) {
  // 检查是否为FormData类型
  const isFormData = data instanceof FormData;
  
  if (isFormData) {
    // 如果是FormData，打印所有字段名以进行调试
    console.log('FormData包含以下字段:');
    for (let pair of data.entries()) {
      // 不打印密码的实际值，只打印是否存在
      if (pair[0] === 'password') {
        console.log(pair[0] + ': ' + (pair[1] ? '已设置' : '未设置'));
      } else if (pair[0] === 'avatarFile') {
        console.log(pair[0] + ': ' + (pair[1].name || '文件已上传'));
      } else {
        console.log(pair[0] + ': ' + pair[1]);
      }
    }
    
    // 检查必要字段是否存在
    let missingFields = [];
    ['username', 'password', 'name', 'email'].forEach(field => {
      if (!data.has(field) || !data.get(field)) {
        missingFields.push(field);
      }
    });
    
    if (missingFields.length > 0) {
      console.error('FormData中缺少必要字段:', missingFields.join(', '));
      return Promise.reject(new Error(`注册信息不完整，缺少: ${missingFields.join(', ')}`));
    }
  } else {
    // 如果是JSON对象，检查必要字段
    let missingFields = [];
    ['username', 'password', 'name', 'email'].forEach(field => {
      if (!data[field]) {
        missingFields.push(field);
      }
    });
    
    if (missingFields.length > 0) {
      console.error('JSON对象中缺少必要字段:', missingFields.join(', '));
      return Promise.reject(new Error(`注册信息不完整，缺少: ${missingFields.join(', ')}`));
    }
  }
  
  // 如果是FormData，直接使用它，如果不是FormData则复制数据
  const registerData = isFormData ? data : { ...data };
  
  // 如果是普通对象且有头像，则移除头像字段，稍后单独上传
  const hasAvatar = !isFormData && data.avatar && data.avatar instanceof File;
  if (hasAvatar) {
    delete registerData.avatar;
  }
  
  // 打印调试信息
  console.log('开始注册，数据类型:', isFormData ? 'FormData' : 'JSON对象');
  
  // 设置请求头 - 对于FormData，让浏览器自动设置Content-Type
  const headers = isFormData ? {} : { 'Content-Type': 'application/json' };
  
  // 注册用户信息
  return request.post('/auth/register', registerData, { headers }).then(response => {
    // 确保response不为空
    if (!response) {
      console.error('注册响应无效:', response);
      return { code: 0, msg: '服务器响应无效', data: null };
    }
    
    // 如果注册成功且有头像需要上传
    if (response.code === 1 && hasAvatar) {
      // 保存token到localStorage，这样可以用于后续请求的授权
      const token = response.data;
      if (token) {
        setToken(token);  // 使用utils/auth.js的setToken函数保存token
      }
      
      // 创建FormData对象用于上传头像
      const formData = new FormData();
      formData.append('file', data.avatar);
      
      // 使用新保存的token进行头像上传
      return request.post('/auth/upload/avatar', formData, {
        headers: {
          'Authorization': token ? token : ''  // 确保token不为空
        }
      }).then(() => {
        return response;  // 返回原始注册响应
      }).catch(error => {
        console.error('Avatar upload failed:', error);
        // 即使头像上传失败，仍然返回注册成功
        return response;
      });
    }
    
    return response;
  });
}

/**
 * 发送邮箱验证码（用于登录）
 * @param {string} email 邮箱
 */
export const sendLoginCode = (email) => {
  return axios.post('/auth/sendCode', { email })
}

/**
 * 验证码登录
 * @param {string} email 邮箱
 * @param {string} code 验证码
 */
export const loginWithCode = (email, code) => {
  return axios.post('/auth/login/code', { email, code })
}

/**
 * 发送重置密码验证码
 * @param {string} email 邮箱
 */
export const sendResetPasswordCode = (email) => {
  return axios.post('/auth/forget/sendCode', { email })
}

/**
 * 重置密码
 * @param {string} email 邮箱
 * @param {string} code 验证码
 * @param {string} newPassword 新密码
 */
export const resetPassword = (email, code, newPassword) => {
  return axios.post('/auth/forget/reset', { 
    email, 
    code,
    newPassword 
  })
} 