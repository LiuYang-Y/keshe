import request from '@/utils/request'

/**
 * 获取订单列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getOrders(params) {
  return request({
    url: '/api/orders/page',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情
 * @param {Number} id - 订单ID
 * @returns {Promise}
 */
export function getOrderDetail(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'get'
  })
}

/**
 * 取消订单
 * @param {Number} id - 订单ID
 * @returns {Promise}
 */
export function cancelOrder(id) {
  return request({
    url: `/api/orders/${id}/cancel`,
    method: 'post'
  })
}

/**
 * 支付订单
 * @param {Number} id - 订单ID
 * @returns {Promise}
 */
export function payOrder(id) {
  return request({
    url: `/api/orders/${id}/pay`,
    method: 'post'
  })
}

/**
 * 删除订单
 * @param {Number} id - 订单ID
 * @returns {Promise}
 */
export function deleteOrder(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'delete'
  })
}

/**
 * 根据订单号查询订单
 * @param {String} orderNo - 订单号
 * @returns {Promise}
 */
export function getOrderByOrderNo(orderNo) {
  return request({
    url: `/api/orders/no/${orderNo}`,
    method: 'get'
  })
}

/**
 * 管理员获取订单列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getOrdersAdmin(params) {
  return request({
    url: '/api/orders/admin/list',
    method: 'get',
    params
  })
}

/**
 * 获取订单统计信息
 * @returns {Promise}
 */
export function getOrderStatistics() {
  return request({
    url: '/api/orders/stats',
    method: 'get'
  })
}

/**
 * 管理员更新订单状态
 * @param {Number} id - 订单ID
 * @param {Number} status - 订单状态
 * @returns {Promise}
 */
export function updateOrderStatus(id, status) {
  return request({
    url: `/api/orders/admin/${id}/status`,
    method: 'post',
    data: { status }
  })
}
