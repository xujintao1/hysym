import request from '@/utils/request'

/**
 * 获取导航项列表（分页）
 */
export function getNavigationItems(params) {
  return request({
    url: '/api/navigation/items',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的导航项（用于小程序）
 */
export function getActiveNavigationItems() {
  return request({
    url: '/api/navigation/items/active',
    method: 'get'
  })
}

/**
 * 获取导航项详情
 */
export function getNavigationItem(id) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'get'
  })
}

/**
 * 新增导航项
 */
export function createNavigationItem(data) {
  return request({
    url: '/api/navigation/items',
    method: 'post',
    data
  })
}

/**
 * 更新导航项
 */
export function updateNavigationItem(id, data) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除导航项
 */
export function deleteNavigationItem(id) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'delete'
  })
}

/**
 * 批量更新排序
 */
export function batchUpdateSort(items) {
  return request({
    url: '/api/navigation/items/sort',
    method: 'put',
    data: items
  })
}

/**
 * 切换导航项状态
 */
export function toggleNavigationItemStatus(id, status) {
  return request({
    url: `/api/navigation/items/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取导航统计信息
 */
export function getNavigationStatistics() {
  return request({
    url: '/api/navigation/items/statistics',
    method: 'get'
  })
}
