import request from '@/utils/request'

/**
 * 获取商品列表（分页）
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export const getProductListService = (params) => {
  return request.get('/product/list', { params })
}

/**
 * 获取热门商品列表
 * @param {Object} params 查询参数
 * @returns {Promise} 包含商品列表的Promise对象
 */
export function getHotProductsService(params = {}) {
  // 确保每次请求都有时间戳，避免缓存
  const timestamp = params._t || Date.now();
  
  return request({
    url: '/product/list',
    method: 'get',
    params: {
      ...params,
      _t: timestamp
    }
  })
}

/**
 * 搜索商品 
 * @param {string} keyword - 搜索关键词
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export const searchProductsService = (keyword, params = {}) => {
  return request.get('/product/search', { 
    params: { 
      ...params,
      name: keyword  // 修改参数名为name，匹配后端接口
    } 
  })
}

/**
 * 搜索商品（使用POST请求） 
 * @param {Object} params - 搜索参数对象 
 * @returns {Promise}
 */
export const searchProductsByPostService = (params = {}) => {
  // 提取关键词，确保与后端接口匹配
  const { keyword, ...otherParams } = params
  
  return request.post('/product/searchByPost', { 
    ...otherParams,
    name: keyword  // 修改参数名为name，匹配后端接口
  })
}

/**
 * 获取商品统计数据
 * @returns {Promise}
 */
export const getProductStatsService = () => {
  return request.get('/product/stats')
}

/**
 * 添加商品
 * @param {Object} productData - 商品数据
 * @returns {Promise}
 */
export const addProductService = (productData) => {
  return request.post('/product/add', productData)
}

/**
 * 更新商品信息
 * @param {Object} productModel - 商品数据模型
 * @returns {Promise}
 */
export const updateProductService = (productModel) => {
  return request.post('/product/update', productModel)
}

/**
 * 删除商品
 * @param {number} id - 商品ID
 * @returns {Promise}
 */
export const deleteProductService = (id) => {
  return request.post('/product/delete', { id })
}

/**
 * 更新商品状态（上架/下架）
 * @param {number} id - 商品ID
 * @param {number} status - 状态：1-上架，0-下架
 * @returns {Promise}
 */
export const updateProductStatusService = (id, status) => {
  return request.post('/product/status', { id, status })
}

/**
 * 上传商品图片
 * @param {File} file - 图片文件
 * @returns {Promise}
 */
export const uploadProductImageService = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/product/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传商品描述中的图片
 * @param {File} file - 图片文件
 * @returns {Promise}
 */
export const uploadDescriptionImageService = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/product/upload/description', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 确认商品图片上传
 * @param {string} filename - 临时文件名
 * @param {string} oldFilename - 旧文件名（可选）
 * @returns {Promise}
 */
export const confirmUploadService = (filename, oldFilename) => {
  return request.post('/product/confirmUpload', null, {
    params: { filename, oldFilename }
  })
}

/**
 * 取消商品图片上传
 * @param {string} filename - 临时文件名
 * @returns {Promise}
 */
export const cancelUploadService = (filename) => {
  return request.post('/product/cancelUpload', null, {
    params: { filename }
  })
}

/**
 * 获取销量最高的商品
 * @param {number} limit - 获取数量
 * @returns {Promise}
 */
export const getTopSellingProductsService = (limit = 10) => {
  return request.get('/product/top-selling', { params: { limit } })
}

/**
 * 获取商品详情
 * @param {number} id - 商品ID
 * @returns {Promise}
 */
export const getProductDetailService = (id) => {
  return request.get(`/product/${id}`)
}

/**
 * 根据名称搜索商品
 * @param {Object|string} params - 商品名称关键词或查询参数对象
 * @returns {Promise}
 */
export const searchProductsByName = (params) => {
  // 处理不同类型的参数
  const queryParams = typeof params === 'string' 
    ? { name: params } 
    : (params || {})
    
  return request.get('/product/search', { 
    params: queryParams
  })
} 