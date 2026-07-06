import request from '@/utils/request'

/**
 * 获取分类统计信息
 * @returns {Promise}
 */
export const getCategoryStatsService = () => {
  return request.get('/category/stats')
}

/**
 * 获取分类列表（分页）
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export const getCategoryListService = (params) => {
  return request.get('/category/list', { params })
}

/**
 * 获取所有分类（用于下拉选择）
 * @returns {Promise}
 */
export const getAllCategoriesService = () => {
  return request.get('/category/all')
}

/**
 * 添加分类
 * @param {Object} categoryData - 分类数据
 * @returns {Promise}
 */
export const addCategoryService = (categoryData) => {
  return request.post('/category/add', categoryData)
}

/**
 * 更新分类
 * @param {Object} categoryModel - 分类模型，包含id和需要更新的数据
 * @returns {Promise}
 */
export const updateCategoryService = (categoryModel) => {
  return request.post('/category/update', categoryModel)
}

/**
 * 删除分类
 * @param {string|number} id - 分类ID
 * @returns {Promise}
 */
export const deleteCategoryService = (id) => {
  return request.post('/category/delete', { id })
}
