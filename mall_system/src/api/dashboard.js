import request from '@/utils/request'

/**
 * 获取控制台统计数据
 * @returns {Promise}
 */
export const getDashboardStatsService = () => {
  // 获取订单统计数据
  return request.get('/api/orders/stats').then(orderStats => {
    if (orderStats && orderStats.code === 1) {
      // 获取用户和商品统计数据
      return request.get('/dashboard/stats').then(basicStats => {
        if (basicStats && basicStats.code === 1) {
          // 获取分类统计数据
          return request.get('/category/stats').then(categoryStats => {
            // 合并所有统计数据
            const stats = {
              ...basicStats.data,
              orderCount: orderStats.data.total || 0,
              totalSales: orderStats.data.totalAmount || 0,
              categoryCount: (categoryStats && categoryStats.code === 1) ? 
                (categoryStats.data.total || 0) : 0
            }
            return { code: 1, data: stats }
          }).catch(() => {
            // 如果获取分类统计失败，返回其他数据，分类总数设为0
            const stats = {
              ...basicStats.data,
              orderCount: orderStats.data.total || 0,
              totalSales: orderStats.data.totalAmount || 0,
              categoryCount: 0
            }
            return { code: 1, data: stats }
          })
        }
        return basicStats
      })
    }
    return { code: 0, msg: '获取订单统计数据失败' }
  }).catch(error => {
    console.error('获取控制台统计数据失败:', error)
    return { code: 0, msg: '获取控制台统计数据失败' }
  })
}

/**
 * 获取最近订单数据
 * @param {number} limit - 获取订单的数量限制
 * @returns {Promise}
 */
export const getRecentOrdersService = (limit = 5) => {
  // 使用真实API调用获取最近订单
  return request.get('/api/orders/admin/list', {
    params: { 
      page: 1, 
      pageSize: limit,
      // 按创建时间倒序排列，获取最新订单
      orderBy: 'createTime',
      orderDir: 'desc'
    }
  }).then(res => {
    if (res && res.code === 1 && res.data && res.data.list) {
      // 格式化API返回的订单数据
      const formattedOrders = res.data.list.map(order => ({
        id: order.orderNo || order.id,
        customerName: order.userName || '未知用户',
        amount: order.totalAmount || order.amount || 0,
        // 确保状态是字符串类型
        status: (order.status !== undefined && order.status !== null) ? order.status.toString() : '0',
        date: order.createTime || new Date()
      }))
      
      return {
        code: 1,
        msg: 'success',
        data: formattedOrders
      }
    }
    return res
  }).catch(error => {
    console.error('获取最近订单失败:', error)
    return { code: 0, msg: '获取最近订单失败', data: [] }
  })
} 