import request from '@/utils/request'

/**
 * 获取分类列表
 */
export function getCategoryList(params) {
  return request({
    url: '/api/category/list',
    method: 'get',
    params
  })
}

/**
 * 获取所有分类（树形结构）
 */
export function getCategoryTree() {
  return request({
    url: '/api/category/tree',
    method: 'get'
  })
}

/**
 * 获取分类详情
 */
export function getCategoryById(id) {
  return request({
    url: `/api/category/${id}`,
    method: 'get'
  })
}

/**
 * 创建分类
 */
export function createCategory(data) {
  return request({
    url: '/api/category',
    method: 'post',
    data
  })
}

/**
 * 更新分类
 */
export function updateCategory(data) {
  return request({
    url: '/api/category',
    method: 'put',
    data
  })
}

/**
 * 删除分类
 */
export function deleteCategory(id) {
  return request({
    url: `/api/category/${id}`,
    method: 'delete'
  })
}

/**
 * 检查分类是否可以删除
 */
export function checkCategoryDelete(id) {
  return request({
    url: `/api/category/${id}/check`,
    method: 'get'
  })
}

/**
 * 更新分类排序
 */
export function updateCategorySort(data) {
  return request({
    url: '/api/category/sort',
    method: 'put',
    data
  })
}

/**
 * 批量导入分类
 */
export function batchImportCategories(data) {
  return request({
    url: '/api/category/batch-import',
    method: 'post',
    data
  })
}
