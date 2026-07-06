/**
 * 图片处理工具函数
 */

/**
 * 获取完整的图片URL路径
 * 将相对路径转换为完整的URL
 * @param {string} url 原始图片URL
 * @returns {string} 完整的图片URL
 */
export const getFullImageUrl = (url) => {
  if (!url) return '';
  
  // 如果已经是完整URL，则直接返回
  if (url.startsWith('http') || url.startsWith('//') || url.startsWith('data:')) {
    return url;
  }
  
  // 服务器基础URL
  const baseUrl = window.location.origin;
  
  // 如果是相对路径，加上域名
  if (url.startsWith('/')) {
    return baseUrl + url;
  }
  
  // 其他情况，假设是相对于当前域名的路径
  return baseUrl + '/' + url;
};

/**
 * 获取商品图片URL
 * @param {string} url 原始URL
 * @returns {string} 处理后的URL
 */
export const getProductImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  
  // 使用固定的API服务器基础URL
  const baseUrl = 'http://localhost:8080';
  
  return `${baseUrl}${url}`;
};

/**
 * 获取头像URL完整路径
 * @param {string} url 原始URL
 * @returns {string} 完整URL
 */
export const getAvatarUrl = (url) => {
  if (!url) return '';
  
  // 如果已经是完整URL (包含http或https前缀)
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url;
  }
  
  // 使用固定的API服务器基础URL而不是环境变量
  const baseUrl = 'http://localhost:8080';
  
  // 如果是相对路径，添加基础URL
  if (url.startsWith('/')) {
    return baseUrl + url;
  }
  
  // 其他情况，假定是相对路径，加上斜杠后拼接
  return baseUrl + '/' + url;
};

/**
 * 图片加载错误回调处理
 * @param {Event} event 错误事件
 */
export const handleImageError = (event) => {
  console.warn('图片加载失败:', event.target.getAttribute('data-original-src') || event.target.src);
  // 使用占位图替换
  event.target.src = '/placeholder.svg';
}; 