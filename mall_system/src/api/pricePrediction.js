import request from '../utils/request'

/**
 * 获取商品的预测价格
 * @param {Number} productId 商品ID
 * @returns {Promise} 预测结果
 */
export function getPredictedPrice(productId) {
  return request({
    url: `/api/price-prediction/product/${productId}`,
    method: 'get'
  })
}

/**
 * 获取所有可用于预测的商品ID列表
 * @returns {Promise} 可用商品ID列表
 */
export function getAvailableProductIds() {
  return request({
    url: '/api/price-prediction/available-products',
    method: 'get'
  })
}

/**
 * 强制重新预测价格（即使数据库中已有数据）
 * @param {Number} productId 商品ID
 * @returns {Promise} 预测结果
 */
export function forceRefreshPrediction(productId) {
  return request({
    url: `/api/price-prediction/refresh/${productId}`,
    method: 'post'
  })
}

/**
 * 批量更新所有商品的预测价格
 * @returns {Promise} 批量预测结果
 */
export function batchPredictPrices() {
  return request({
    url: '/api/price-prediction/batch-predict',
    method: 'post'
  })
} 