import request from '@/utils/request'

/**
 * 店铺分类API
 * 用于管理店铺分类数据，其他需要选择店铺分类的页面可以引入此模块
 */

/**
 * 获取店铺分类树形结构（所有分类）
 * @returns {Promise} 分类树
 */
export function getShopCategoryTree() {
  return request({
    url: '/api/shop-categories/tree',
    method: 'get'
  })
}

/**
 * 获取启用的店铺分类树形结构
 * @returns {Promise} 启用的分类树
 */
export function getEnabledShopCategoryTree() {
  return request({
    url: '/api/shop-categories/enabled-tree',
    method: 'get'
  })
}

/**
 * 获取店铺分类列表（扁平结构）
 * @returns {Promise} 分类列表
 */
export function getShopCategoryList() {
  return request({
    url: '/api/shop-categories/list',
    method: 'get'
  })
}

/**
 * 获取店铺分类详情
 * @param {number} id 分类ID
 * @returns {Promise} 分类详情
 */
export function getShopCategoryById(id) {
  return request({
    url: `/api/shop-categories/${id}`,
    method: 'get'
  })
}

/**
 * 创建店铺分类
 * @param {Object} data 分类数据
 * @returns {Promise}
 */
export function createShopCategory(data) {
  return request({
    url: '/api/shop-categories',
    method: 'post',
    data
  })
}

/**
 * 更新店铺分类
 * @param {Object} data 分类数据
 * @returns {Promise}
 */
export function updateShopCategory(data) {
  return request({
    url: '/api/shop-categories',
    method: 'put',
    data
  })
}

/**
 * 删除店铺分类
 * @param {number} id 分类ID
 * @returns {Promise}
 */
export function deleteShopCategory(id) {
  return request({
    url: `/api/shop-categories/${id}`,
    method: 'delete'
  })
}

/**
 * 检查店铺分类是否可删除
 * @param {number} id 分类ID
 * @returns {Promise} 检查结果
 */
export function checkShopCategoryDelete(id) {
  return request({
    url: `/api/shop-categories/${id}/check-delete`,
    method: 'get'
  })
}

/**
 * 更新店铺分类状态
 * @param {number} id 分类ID
 * @param {number} status 状态 0-禁用 1-启用
 * @returns {Promise}
 */
export function updateShopCategoryStatus(id, status) {
  return request({
    url: `/api/shop-categories/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 批量导入店铺分类
 * @param {Array} categories 分类数据列表
 * @returns {Promise}
 */
export function batchImportCategories(categories) {
  return request({
    url: '/api/shop-categories/batch-import',
    method: 'post',
    data: categories
  })
}

/**
 * 下载店铺分类导入模板
 * @returns {Promise}
 */
export function downloadCategoryTemplate() {
  return request({
    url: '/api/shop-categories/template',
    method: 'get',
    responseType: 'blob'
  })
}
