import request from '@/utils/request';

/**
 * 获取文章列表
 * @param {Object} params - 查询参数
 * @param {string} [params.title] - 文章标题
 * @param {number} [params.status] - 文章状态
 * @param {number} [params.pageNum=1] - 页码
 * @param {number} [params.pageSize=10] - 每页大小
 * @returns {Promise} - 返回Promise对象
 */
export function getArticleList(params) {
  return request({
    url: '/api/article/list',
    method: 'get',
    params
  });
}

/**
 * 获取文章详情
 * @param {number} id - 文章ID
 * @returns {Promise} - 返回Promise对象
 */
export function getArticleById(id) {
  return request({
    url: `/api/article/${id}`,
    method: 'get'
  });
}

/**
 * 添加文章
 * @param {Object} data - 文章数据
 * @returns {Promise} - 返回Promise对象
 */
export function addArticle(data) {
  return request({
    url: '/api/article',
    method: 'post',
    data
  });
}

/**
 * 更新文章
 * @param {number} id - 文章ID
 * @param {Object} data - 文章数据
 * @returns {Promise} - 返回Promise对象
 */
export function updateArticle(id, data) {
  return request({
    url: `/api/article/${id}`,
    method: 'put',
    data
  });
}

/**
 * 删除文章
 * @param {number} id - 文章ID
 * @returns {Promise} - 返回Promise对象
 */
export function deleteArticle(id) {
  return request({
    url: `/api/article/${id}`,
    method: 'delete'
  });
}

/**
 * 更新文章状态
 * @param {number} id - 文章ID
 * @param {number} status - 状态值 (0下架, 1上架)
 * @returns {Promise} - 返回Promise对象
 */
export function updateArticleStatus(id, status) {
  return request({
    url: `/api/article/${id}/status`,
    method: 'put',
    params: { status }
  });
}

/**
 * 上传文章封面图
 * @param {FormData} formData - 包含文件的表单数据
 * @returns {Promise} - 返回Promise对象
 */
export function uploadArticleCover(formData) {
  return request({
    url: '/api/article/upload/cover',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

/**
 * 上传文章内容图片
 * @param {FormData} formData - 包含文件的表单数据
 * @returns {Promise} - 返回Promise对象
 */
export function uploadArticleImage(formData) {
  return request({
    url: '/api/article/upload/image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

/**
 * 获取文章统计数据
 * @returns {Promise} - 返回Promise对象
 */
export function getArticleStats() {
  return request({
    url: '/api/article/stats',
    method: 'get'
  });
}

/**
 * 增加文章浏览量
 * @param {number} id - 文章ID
 * @returns {Promise} - 返回Promise对象
 */
export function incrementViewCount(id) {
  return request({
    url: `/api/article/${id}/view`,
    method: 'put'
  });
} 