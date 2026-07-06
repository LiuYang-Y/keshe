import request from '@/utils/request'
import axios from 'axios'

/**
 * 获取收货地址列表
 * @returns {Promise}
 */
export const getAddressListService = () => {
  // 使用request实例而不是直接用axios
  return request.get('/api/address/list')
    .then(response => {
      return response
    })
    .catch(error => {
      throw error
    })
}

/**
 * 获取收货地址列表（兼容新组件调用）
 * @returns {Promise}
 */
export function getAddressList() {
  return getAddressListService();
}

/**
 * 获取收货地址详情
 * @param {number} id 地址ID
 * @returns {Promise}
 */
export const getAddressDetailService = (id) => {
  // 使用request实例
  return request.get('/api/address/detail', {
    params: { id }
  })
    .then(response => {
      return response
    })
    .catch(error => {
      throw error
    })
}

/**
 * 新增收货地址
 * @param {Object} address 地址信息
 * @returns {Promise}
 */
export const addAddressService = (address) => {
  // 使用request实例
  return request.post('/api/address/add', address)
    .then(response => {
      return response
    })
    .catch(error => {
      throw error
    })
}

/**
 * 更新收货地址
 * @param {Object} address 地址信息
 * @returns {Promise}
 */
export const updateAddressService = (address) => {
  // 使用request实例
  return request.post('/api/address/update', address)
    .then(response => {
      return response
    })
    .catch(error => {
      throw error
    })
}

/**
 * 删除收货地址
 * @param {number} id 地址ID
 * @returns {Promise}
 */
export const deleteAddressService = (id) => {
  // 使用request实例
  return request.post('/api/address/delete', null, {
    params: { id }
  })
    .then(response => {
      return response
    })
    .catch(error => {
      throw error
    })
} 