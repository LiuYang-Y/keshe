import request from '@/utils/request';

/**
 * 创建订单
 * @param {Object} data 订单数据
 * @param {Array} data.items 订单商品列表，每个商品包含productId和quantity
 * @param {String} data.recvAddress 收货地址
 * @param {String} data.recvPhone 收货电话
 * @param {String} data.remark 订单备注
 * @returns {Promise} 创建结果
 */
export function createOrder(data) {
  return request({
    url: '/api/orders',
    method: 'post',
    data
  });
}

/**
 * 获取订单列表
 * @param {Object} params 查询参数
 * @returns {Promise} 订单列表
 */
export function getOrderList(params) {
  return request({
    url: `/api/mall/orders/list`,
    method: 'get',
    params
  });
}

/**
 * 获取用户订单列表
 * @param {String|Number} userId 用户ID
 * @param {Object} params 查询参数
 * @returns {Promise} 订单列表
 */
export function getOrderListByUserId(userId, params) {
  return request({
    url: `/api/mall/orders/user/${userId}`,
    method: 'get',
    params
  });
}

/**
 * 获取订单详情
 * @param {String|Number} id 订单ID
 * @returns {Promise} 订单详情
 */
export function getOrderDetail(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'get'
  });
}

/**
 * 取消订单
 * @param {String|Number} id 订单ID
 * @returns {Promise} 取消结果
 */
export function cancelOrder(id) {
  return request({
    url: `/api/orders/${id}/cancel`,
    method: 'post'
  });
}

/**
 * 支付订单
 * @param {String|Number} id 订单ID
 * @returns {Promise} 支付结果
 */
export function payOrder(id) {
  return request({
    url: `/api/orders/${id}/pay`,
    method: 'post',
    data: { checkPaymentStatus: true }
  });
}

/**
 * 删除订单
 * @param {String|Number} id 订单ID
 * @returns {Promise} 删除结果
 */
export function deleteOrder(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'delete'
  });
}

/**
 * 立即购买商品（创建预订单）
 * @param {Object} data 商品信息: productId, quantity
 * @returns {Object} 预订单信息
 */
export function buyNow(data) {
  // 这里仅返回客户端构建的预订单对象，不调用后端
  return {
    productId: data.productId,
    quantity: data.quantity,
    // 其他字段在确认订单页面完善
  };
}

/**
 * 获取订单状态信息
 * @param {Number} status 订单状态码
 * @returns {Object} 状态信息
 */
export function getOrderStatusInfo(status) {
  const statusMap = {
    0: { text: '待付款', type: 'warning', icon: 'Timer' },
    1: { text: '待发货', type: 'primary', icon: 'Box' },
    2: { text: '待收货', type: 'success', icon: 'Van' },
    3: { text: '已完成', type: 'info', icon: 'CircleCheck' },
    4: { text: '已取消', type: 'danger', icon: 'CircleClose' }
  };
  
  return statusMap[status] || { text: '未知状态', type: 'info', icon: 'QuestionFilled' };
}

/**
 * 更新订单状态
 * @param {Object} data 订单数据：id, status
 * @returns {Promise} 更新结果
 */
export function updateOrderStatus(data) {
  return request({
    url: `/api/mall/orders/${data.id}/status`,
    method: 'put',
    data: { status: data.status }
  });
}

/**
 * 确认收货
 * @param {String|Number} id 订单ID
 * @returns {Promise} 确认结果
 */
export function confirmReceive(id) {
  return request({
    url: `/api/orders/${id}/receive`,
    method: 'post'
  });
}

/**
 * 通过用户ID和订单ID获取订单详情（新方法）
 * @param {Number} userId 用户ID
 * @param {String|Number} orderId 订单ID
 * @returns {Promise} 订单详情
 */
export function getOrderDetailByUserId(userId, orderId) {
  return request({
    url: `/api/mall/orders/user/${userId}/detail/${orderId}`,
    method: 'get'
  });
}

/**
 * 调试用：获取所有订单（仅用于测试）
 * @returns {Promise} 订单列表
 */
export function getAllOrdersForDebug() {
  return request({
    url: '/api/mall/orders/debug/all',
    method: 'get'
  });
}

/**
 * 获取包含商品信息的用户订单列表
 * @param {String|Number} userId 用户ID
 * @param {Object} params 查询参数
 * @returns {Promise} 订单列表（包含商品信息）
 */
export function getOrderListWithProductInfo(userId, params) {
  return request({
    url: `/api/mall/orders/user/${userId}/with-product`,
    method: 'get',
    params
  });
}

/**
 * 通过用户ID和订单ID获取订单详情（包含商品信息）
 * @param {Number} userId 用户ID
 * @param {String|Number} orderId 订单ID
 * @returns {Promise} 订单详情（包含商品信息）
 */
export function getOrderDetailWithProductInfo(userId, orderId) {
  return request({
    url: `/api/mall/orders/user/${userId}/detail/${orderId}/with-product`,
    method: 'get'
  });
}

/**
 * 格式化日期时间，正确处理时区问题
 * @param {String|Date} dateTime 日期时间
 * @returns {String} 格式化后的日期时间
 */
export function formatDateTime(dateTime) {
  if (!dateTime) {
    return '';
  }
  
  try {
    // 判断是否为标准格式的字符串 (YYYY-MM-DD HH:MM:SS)
    if (typeof dateTime === 'string' && dateTime.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) {
      // 解析时间字符串为年月日时分秒
      const [datePart, timePart] = dateTime.split(' ');
      const [year, month, day] = datePart.split('-').map(Number);
      const [hours, minutes, seconds] = timePart.split(':').map(Number);
      
      // 使用UTC时间创建Date对象，避免自动时区转换
      // JavaScript月份是0-11，所以需要减1
      const date = new Date(Date.UTC(year, month - 1, day, hours, minutes, seconds));
      
      // 计算时区偏移（中国是UTC+8，即+8小时）
      const tzOffset = 8 * 60 * 60 * 1000; // 8小时转毫秒
      
      // 应用偏移以获取正确的UTC时间
      date.setTime(date.getTime() - tzOffset);
      
      // 格式化日期为原始格式
      const formattedYear = date.getUTCFullYear();
      const formattedMonth = String(date.getUTCMonth() + 1).padStart(2, '0');
      const formattedDay = String(date.getUTCDate()).padStart(2, '0');
      const formattedHours = String(date.getUTCHours()).padStart(2, '0');
      const formattedMinutes = String(date.getUTCMinutes()).padStart(2, '0');
      const formattedSeconds = String(date.getUTCSeconds()).padStart(2, '0');
      
      // 返回原始格式的时间字符串
      return `${formattedYear}-${formattedMonth}-${formattedDay} ${formattedHours}:${formattedMinutes}:${formattedSeconds}`;
    }
    
    // 对于其他格式，直接返回原值
    return dateTime;
  } catch (error) {
    console.error('日期格式化错误:', error);
    // 出错时返回原始值
    return dateTime;
  }
}

/**
 * 通过订单号获取订单信息
 * @param {String} orderNo 订单号
 * @returns {Promise} 订单信息
 */
export function getOrderByOrderNo(orderNo) {
  return request({
    url: `/api/orders/no/${orderNo}`,
    method: 'get'
  });
}

/**
 * 获取订单列表（分页）
 * @param {Object} params 查询参数
 * @param {Number} params.page 页码
 * @param {Number} params.pageSize 每页大小
 * @param {Number} params.status 订单状态(可选)
 * @returns {Promise} 订单列表
 */
export function getOrdersByPage(params) {
  return request({
    url: '/api/orders/page',
    method: 'get',
    params
  });
}

/**
 * 获取用户最近的订单信息（通用备用方法，不依赖特定接口格式）
 * @param {String|Number} orderId 订单ID
 * @returns {Promise} 订单信息
 */
export function getRecentOrder(orderId) {
  return request({
    url: `/api/orders/recent/${orderId}`,
    method: 'get'
  });
}

/**
 * 取消超时订单
 * @param {String|Number} orderId 订单ID
 * @returns {Promise} 取消结果
 */
export function cancelTimeoutOrder(orderId) {
  return request({
    url: `/api/orders/${orderId}/cancel-timeout`,
    method: 'post',
    data: { reason: '订单超时自动取消' }
  });
} 