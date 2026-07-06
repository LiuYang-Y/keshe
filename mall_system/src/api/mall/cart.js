import request from '@/utils/request'

/**
 * 添加商品到购物车
 * @param {number} productId - 商品ID
 * @param {number} quantity - 商品数量
 * @returns {Promise}
 */
export const addToCartService = (productId, quantity) => {
  // 确保参数是数字类型
  const productIdNum = Number(productId);
  const quantityNum = Number(quantity);
  
  // 使用URL参数来匹配后端的@RequestParam
  return request.post('/api/cart/add', null, {
    params: {
      productId: productIdNum,
      quantity: quantityNum
    }
  })
}

/**
 * 获取购物车列表
 * @param {number} page - 页码
 * @param {number} pageSize - 每页数量
 * @returns {Promise}
 */
export const getCartListService = (page = 1, pageSize = 10) => {
  return request.get('/api/cart/list', {
    params: { page, pageSize }
  })
}

/**
 * 获取购物车商品数量
 * @returns {Promise}
 */
export const getCartCountService = () => {
  return request.get('/api/cart/count')
}

/**
 * 检查商品是否已在购物车中
 * @param {number} productId - 商品ID
 * @returns {Promise}
 */
export const checkInCartService = (productId) => {
  // 确保参数是数字类型
  const productIdNum = Number(productId);
  
  return request.get('/api/cart/check', {
    params: { productId: productIdNum }
  })
}

/**
 * 删除购物车商品
 * @param {number} id - 购物车ID
 * @returns {Promise}
 */
export const deleteCartItemService = (id) => {
  // 确保参数是数字类型
  const idNum = Number(id);
  
  // 使用URL参数来匹配后端的@RequestParam
  return request.post('/api/cart/delete', null, {
    params: { id: idNum }
  })
}

/**
 * 更新购物车商品数量
 * @param {number} id - 购物车ID
 * @param {number} quantity - 新的商品数量
 * @returns {Promise}
 */
export const updateCartItemQuantityService = (id, quantity) => {
  // 确保参数是数字类型
  const idNum = Number(id);
  const quantityNum = Number(quantity);
  
  // 使用URL参数来匹配后端的@RequestParam
  return request.post('/api/cart/update', null, {
    params: {
      id: idNum,
      quantity: quantityNum
    }
  })
}

/**
 * 清空购物车
 * @returns {Promise}
 */
export const clearCartService = () => {
  return request.post('/api/cart/clear')
}

/**
 * 根据ID列表获取购物车商品
 * @param {Array<number>} ids - 购物车ID列表
 * @returns {Promise}
 */
export const getCartListByIds = (ids) => {
  // 确保ids是有效的数组
  if (!ids || !Array.isArray(ids) || ids.length === 0) {
    return Promise.reject(new Error('购物车ID列表不能为空'));
  }
  
  // 将数组转换为逗号分隔的字符串
  const idsStr = ids.join(',');
  console.log('请求购物车商品列表，IDs:', idsStr);
  
  return request.get('/api/cart/items', {
    params: { ids: idsStr }
  }).then(response => {
    console.log('购物车商品列表响应:', response);
    return response;
  }).catch(error => {
    console.error('获取购物车商品失败:', error);
    return Promise.reject(error);
  });
} 