import request from '@/utils/request';

/**
 * 获取商品详情
 * @param {Number} id 商品ID
 * @returns {Promise} 商品详情
 */
export function getProductDetail(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'get'
  });
}

/**
 * 获取商品列表
 * @param {Object} params 查询参数
 * @returns {Promise} 商品列表
 */
export function getProductList(params) {
  return request({
    url: '/api/products',
    method: 'get',
    params
  });
}

/**
 * 根据分类获取商品列表
 * @param {Number} categoryId 分类ID
 * @param {Object} params 查询参数
 * @returns {Promise} 商品列表
 */
export function getProductsByCategory(categoryId, params) {
  return request({
    url: `/api/category/${categoryId}/products`,
    method: 'get',
    params
  });
} 