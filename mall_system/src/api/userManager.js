//导入请求工具类
import request from '@/utils/request.js'

/**
 * 获取用户列表（分页）
 * @param {Object} params 查询参数对象
 * @returns {Promise} 请求的Promise对象
 */
export const getUserListService = (params) => {
  console.log('📝 Getting user list with params:', params)
  return request.get('/auth/admin/users', { params })
    .then(response => {
      console.log('✅ User list retrieved successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error getting user list:', error)
      throw error
    })
}

/**
 * 获取用户统计数据
 * @returns {Promise} 请求的Promise对象
 */
export const getUserStatsService = () => {
  console.log('📊 Getting user statistics')
  return request.get('/auth/admin/users/stats')
    .then(response => {
      console.log('✅ User statistics retrieved successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error getting user statistics:', error)
      throw error
    })
}

/**
 * 获取用户月度注册统计数据
 * @returns {Promise} 请求的Promise对象
 */
export const getUserMonthlyStatsService = () => {
  console.log('📊 Getting user monthly statistics')
  return request.get('/auth/admin/users/monthly-stats')
    .then(response => {
      console.log('✅ User monthly statistics retrieved successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error getting user monthly statistics:', error)
      throw error
    })
}

/**
 * 获取普通用户月度注册统计数据
 * @returns {Promise} 请求的Promise对象
 */
export const getNormalUserMonthlyStatsService = () => {
  console.log('📊 Getting normal user monthly statistics')
  return request.get('/auth/admin/users/normal-monthly-stats')
    .then(response => {
      console.log('✅ Normal user monthly statistics retrieved successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error getting normal user monthly statistics:', error)
      throw error
    })
}

/**
 * 添加用户
 * @param {Object} userData 用户数据
 * @returns {Promise} 请求的Promise对象
 */
export const addUserService = (userData) => {
  console.log('➕ Adding new user:', userData)
  return request.post('/auth/admin/users', userData)
    .then(response => {
      console.log('✅ User added successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error adding user:', error)
      throw error
    })
}

/**
 * 更新用户信息
 * @param {Object} userModel 用户数据模型
 * @returns {Promise} 请求的Promise对象
 */
export const updateUserService = (userModel) => {
  const userId = userModel.id
  // 移除id以适应后端API格式
  const { id, ...updateData } = userModel
  console.log('📝 Updating user:', userId, 'with data:', updateData)
  return request.put(`/auth/admin/users/${userId}`, updateData)
    .then(response => {
      console.log('✅ User updated successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error updating user:', error)
      throw error
    })
}

/**
 * 删除用户
 * @param {number} id 用户ID
 * @returns {Promise} 请求的Promise对象
 */
export const deleteUserService = (id) => {
  console.log('🗑️ Deleting user:', id)
  return request.delete(`/auth/admin/users/${id}`)
    .then(response => {
      console.log('✅ User deleted successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error deleting user:', error)
      throw error
    })
}

/**
 * 重置用户密码
 * @param {number} id 用户ID
 * @returns {Promise} 请求的Promise对象
 */
export const resetUserPasswordService = (id) => {
  console.log('🔑 Resetting password for user:', id)
  return request.post(`/auth/admin/users/${id}/reset-password`)
    .then(response => {
      console.log('✅ Password reset successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error resetting password:', error)
      throw error
    })
}

/**
 * 修改用户状态（启用/禁用）
 * @param {number} id 用户ID
 * @param {number} status 状态：1-启用，0-禁用
 * @returns {Promise} 请求的Promise对象
 */
export const updateUserStatusService = (id, status) => {
  console.log('🔄 Updating user status:', { id, status })
  return request.put(`/auth/admin/users/${id}/status`, { status })
    .then(response => {
      console.log('✅ User status updated successfully:', response)
      return response
    })
    .catch(error => {
      console.error('❌ Error updating user status:', error)
      throw error
    })
} 