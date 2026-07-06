import request from '../utils/request'

/**
 * 获取所有轮播图列表（管理员使用）
 * @returns {Promise} 轮播图列表
 */
export function getAllCarousels() {
  return request({
    url: '/carousel/list',
    method: 'get'
  })
}

/**
 * 获取已启用的轮播图列表
 * @returns {Promise} 启用的轮播图列表
 */
export function getEnabledCarousels() {
  return request({
    url: '/carousel/enabled',
    method: 'get'
  })
}

/**
 * 根据ID获取轮播图
 * @param {number} id 轮播图ID
 * @returns {Promise} 轮播图详情
 */
export function getCarouselById(id) {
  return request({
    url: `/carousel/${id}`,
    method: 'get'
  })
}

/**
 * 添加轮播图
 * @param {Object} data 轮播图数据
 * @returns {Promise}
 */
export function addCarousel(data) {
  return request({
    url: '/carousel/add',
    method: 'post',
    data
  })
}

/**
 * 更新轮播图
 * @param {Object} data 轮播图数据
 * @returns {Promise}
 */
export function updateCarousel(data) {
  return request({
    url: '/carousel/update',
    method: 'post',
    data
  })
}

/**
 * 删除轮播图
 * @param {Number} id 轮播图ID
 * @returns {Promise}
 */
export function deleteCarousel(id) {
  return request({
    url: '/carousel/delete',
    method: 'post',
    data: { id }
  })
}

/**
 * 更改轮播图状态
 * @param {Number} id 轮播图ID
 * @param {Number} status 状态(0-禁用 1-启用)
 * @returns {Promise}
 */
export function changeCarouselStatus(id, status) {
  return request({
    url: '/carousel/status',
    method: 'post',
    data: { id, status }
  })
}

/**
 * 上传轮播图图片
 * @param {FormData} data 包含图片的表单数据
 * @returns {Promise}
 */
export function uploadCarouselImage(data) {
  return request({
    url: '/carousel/uploadImage',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}   