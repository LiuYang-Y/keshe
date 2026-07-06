import request from '@/utils/request'

/**
 * 添加或更新收藏状态
 * @param {number} productId - 商品ID
 * @param {number} status - 收藏状态：0取消，1收藏
 * @returns {Promise}
 */
export const toggleFavoriteService = (productId, status) => {
  // 确保参数是数字类型
  const productIdNum = Number(productId);
  const statusNum = Number(status);
  
  // 使用URL参数来匹配后端的@RequestParam
  return request.post('/favorite/toggle', null, {
    params: { 
      productId: productIdNum, 
      status: statusNum 
    }
  })
}

/**
 * 获取收藏状态
 * @param {number} productId - 商品ID
 * @returns {Promise}
 */
export const getFavoriteStatusService = (productId) => {
  // 确保参数是数字类型
  const productIdNum = Number(productId);
  
  return request.get('/favorite/status', {
    params: { productId: productIdNum }
  })
}

/**
 * 获取用户收藏列表
 * @param {number} page - 页码
 * @param {number} pageSize - 每页数量
 * @returns {Promise}
 */
export const getFavoriteListService = (page = 1, pageSize = 10) => {
  return request.get('/favorite/list', {
    params: { page, pageSize }
  })
}

/**
 * 删除收藏
 * @param {number} id - 收藏ID
 * @returns {Promise}
 */
export const deleteFavoriteService = (id) => {
  // 确保参数是数字类型
  const idNum = Number(id);
  
  // 使用URL参数来匹配后端的@RequestParam
  return request.post('/favorite/delete', null, {
    params: { id: idNum }
  })
} 