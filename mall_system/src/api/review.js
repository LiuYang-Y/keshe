import request from '../utils/request'

/**
 * 获取所有评价列表
 * @param {Object} params 查询参数
 * @returns {Promise} 请求Promise
 */
export function getAllReviews(params) {
  return request({
    url: '/api/admin/reviews',
    method: 'get',
    params
  })
}

/**
 * 获取评价详情
 * @param {Number} id 评价ID
 * @returns {Promise} 请求Promise
 */
export function getReviewById(id) {
  return request({
    url: `/api/admin/reviews/${id}`,
    method: 'get'
  })
}

/**
 * 审核评价
 * @param {Number} id 评价ID
 * @param {Number} status 审核状态: 1-通过, 2-拒绝
 * @returns {Promise} 请求Promise
 */
export function reviewApproval(id, status) {
  return request({
    url: `/api/admin/reviews/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 删除评价
 * @param {Number} id 评价ID
 * @returns {Promise} 请求Promise
 */
export function deleteReview(id) {
  return request({
    url: `/api/admin/reviews/${id}`,
    method: 'delete'
  })
}

/**
 * 批量审核评价
 * @param {Array} ids 评价ID列表
 * @param {Number} status 审核状态: 1-通过, 2-拒绝
 * @returns {Promise} 请求Promise
 */
export function batchReviewApproval(ids, status) {
  return request({
    url: '/api/admin/reviews/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

/**
 * 批量删除评价
 * @param {Array} ids 评价ID列表
 * @returns {Promise} 请求Promise
 */
export function batchDeleteReviews(ids) {
  return request({
    url: '/api/admin/reviews/batch',
    method: 'delete',
    data: { ids }
  })
}

/**
 * 获取商品评价统计
 * @returns {Promise} 请求Promise
 */
export function getReviewStats() {
  return request({
    url: '/api/admin/reviews/stats',
    method: 'get'
  })
} 