import request from '@/utils/request';

/**
 * 发送支付宝支付请求
 * @param {String|Number} orderId 订单ID
 * @returns {Promise} 支付响应
 */
export function reqAlipay(orderId) {
  return request({
    url: '/api/pay/alipay',
    method: 'post',
    data: { id: orderId }
  });
}

/**
 * 查询订单支付状态
 * @param {String} orderNo 订单号
 * @returns {Promise} 支付状态
 */
export function queryPayStatus(orderNo) {
  return request({
    url: `/api/pay/query/${orderNo}`,
    method: 'get'
  });
} 