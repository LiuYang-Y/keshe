import request from '../../utils/request'

/**
 * 获取用户个性化推荐商品
 * @param {number} userId - 用户ID
 * @returns {Promise} 用户的个性化推荐结果
 */
export function getRecommendationsForUser(userId) {
  // 添加时间戳和随机参数，确保每次请求获得不同结果
  const timestamp = Date.now();
  const randomSeed = Math.floor(Math.random() * 1000);
  
  return request({
    url: `/recommend/user/${userId}`,
    method: 'get',
    params: {
      _t: timestamp,
      _r: randomSeed
    }
  }).then(res => {
    return res
  }).catch(err => {
    throw err
  })
}

/**
 * 更新所有用户的推荐（通常由管理员触发）
 * @returns {Promise} 更新结果
 */
export function updateAllRecommendations() {
  return request({
    url: '/recommend/update',
    method: 'post'
  }).then(res => {
    return res
  }).catch(err => {
    throw err
  })
} 