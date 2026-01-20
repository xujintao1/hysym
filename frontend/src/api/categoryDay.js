import request from './request'

/**
 * 品类日API
 */

// 获取品类日列表
export function getCategoryDayList(params) {
  return request({
    url: '/api/category-day',
    method: 'get',
    params
  })
}

// 创建品类日
export function createCategoryDay(data) {
  return request({
    url: '/api/category-day',
    method: 'post',
    data
  })
}

// 更新品类日
export function updateCategoryDay(data) {
  return request({
    url: '/api/category-day',
    method: 'put',
    data
  })
}

// 删除品类日
export function deleteCategoryDay(id) {
  return request({
    url: `/api/category-day/${id}`,
    method: 'delete'
  })
}

// 批量删除
export function batchDeleteCategoryDay(ids) {
  return request({
    url: '/api/category-day/batch',
    method: 'delete',
    data: { ids }
  })
}

// 获取品类日详情
export function getCategoryDayDetail(id) {
  return request({
    url: `/api/category-day/${id}`,
    method: 'get'
  })
}

// 更新状态
export function updateCategoryDayStatus(id, status) {
  return request({
    url: `/api/category-day/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 获取品类日商品列表
export function getCategoryDayProducts(id) {
  return request({
    url: `/api/category-day/${id}/products`,
    method: 'get'
  })
}

// 批量保存品类日商品
export function saveCategoryDayProducts(id, products) {
  return request({
    url: `/api/category-day/${id}/products/batch`,
    method: 'post',
    data: { products }
  })
}

// 获取统计数据（从列表数据计算）
export function getCategoryDayStats() {
  return getCategoryDayList({ current: 1, size: 1000 }).then(response => {
    const list = response.data?.records || []
    return {
      code: 200,
      data: {
        totalActivities: list.length,
        totalSales: 0, // 需要后端支持
        totalViews: 0, // 需要后端支持
        totalOrders: 0 // 需要后端支持
      }
    }
  })
}

export default {
  list: getCategoryDayList,
  create: createCategoryDay,
  update: updateCategoryDay,
  delete: deleteCategoryDay,
  batchDelete: batchDeleteCategoryDay,
  detail: getCategoryDayDetail,
  updateStatus: updateCategoryDayStatus,
  getProducts: getCategoryDayProducts,
  saveProducts: saveCategoryDayProducts,
  stats: getCategoryDayStats
}
