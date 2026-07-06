import request from '../utils/request'

/**
 * 获取所有通知列表（管理员使用）
 * @returns {Promise} 通知列表
 */
export function getAllNotices() {
  return request({
    url: '/notice/list',
    method: 'get'
  })
}

/**
 * 获取已启用的通知列表
 * @returns {Promise} 启用的通知列表
 */
export function getEnabledNotices() {
  return request({
    url: '/notice/enabled',
    method: 'get'
  })
}

/**
 * 根据ID获取通知
 * @param {number} id 通知ID
 * @returns {Promise} 通知详情
 */
export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

/**
 * 添加通知
 * @param {Object} data 通知数据
 * @returns {Promise}
 */
export function addNotice(data) {
  return request({
    url: '/notice/add',
    method: 'post',
    data
  })
}

/**
 * 更新通知
 * @param {Object} data 通知数据
 * @returns {Promise}
 */
export function updateNotice(data) {
  return request({
    url: '/notice/update',
    method: 'put',
    data
  })
}

/**
 * 删除通知
 * @param {Number} id 通知ID
 * @returns {Promise}
 */
export function deleteNotice(id) {
  return request({
    url: `/notice/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除通知
 * @param {Array} ids 通知ID数组
 * @returns {Promise}
 */
export function batchDeleteNotices(ids) {
  return request({
    url: '/notice/batchDelete',
    method: 'delete',
    data: { ids }
  })
} 