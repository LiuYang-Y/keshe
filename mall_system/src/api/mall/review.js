import request from '@/utils/request'

/**
 * 提交商品评价
 * @param {Object} reviewData 评价数据
 * @returns {Promise} 请求Promise
 */
export function submitReview(reviewData) {
  return request({
    url: '/api/mall/reviews',
    method: 'post',
    data: reviewData
  })
}

/**
 * 获取商品评价列表
 * @param {Number} productId 商品ID
 * @param {Object} params 查询参数
 * @returns {Promise} 请求Promise
 */
export function getProductReviews(productId, params) {
  return request({
    url: `/api/mall/reviews/product/${productId}`,
    method: 'get',
    params
  })
}

/**
 * 获取用户评价列表
 * @param {Object} params 查询参数
 * @returns {Promise} 请求Promise
 */
export function getUserReviews(params) {
  return request({
    url: '/api/mall/reviews/user',
    method: 'get',
    params
  })
}

/**
 * 获取订单商品的评价状态
 * @param {Number} orderId 订单ID
 * @returns {Promise} 请求Promise
 */
export function getOrderReviewStatus(orderId) {
  return request({
    url: `/api/mall/reviews/order/${orderId}/status`,
    method: 'get'
  })
}

/**
 * 检查订单是否已完全评价
 * @param {Number} orderId 订单ID
 * @returns {Promise} 请求Promise
 */
export function isOrderFullyReviewed(orderId) {
  return request({
    url: `/api/mall/reviews/order/${orderId}/is-fully-reviewed`,
    method: 'get'
  })
}

/**
 * 检查用户是否已评价商品
 * @param {Number} userId 用户ID
 * @param {Number} productId 商品ID
 * @param {Number} orderId 订单ID
 * @returns {Promise} 请求Promise
 */
export function checkUserProductOrderReview(userId, productId, orderId) {
  return request({
    url: '/api/mall/reviews/check',
    method: 'get',
    params: { userId, productId, orderId }
  })
}

/**
 * 更新商品评价
 * @param {Number} reviewId 评价ID
 * @param {Object} reviewData 评价数据
 * @returns {Promise} 请求Promise
 */
export function updateReview(reviewId, reviewData) {
  return request({
    url: `/api/mall/reviews/${reviewId}`,
    method: 'put',
    data: reviewData
  })
}

/**
 * 删除商品评价
 * @param {Number} reviewId 评价ID
 * @returns {Promise} 请求Promise
 */
export function deleteReview(reviewId) {
  return request({
    url: `/api/mall/reviews/${reviewId}`,
    method: 'delete'
  })
} 