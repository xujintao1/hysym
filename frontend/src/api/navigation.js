import request from '@/utils/request'

// ==================== 导航管理API ====================

/**
 * 获取导航列表
 */
export function getNavigationList(params) {
  return request({
    url: '/api/navigation/items',
    method: 'get',
    params
  })
}

/**
 * 获取导航详情
 */
export function getNavigationDetail(id) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'get'
  })
}

/**
 * 创建导航
 */
export function createNavigation(data) {
  return request({
    url: '/api/navigation/items',
    method: 'post',
    data
  })
}

/**
 * 更新导航
 */
export function updateNavigation(id, data) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除导航
 */
export function deleteNavigation(id) {
  return request({
    url: `/api/navigation/items/${id}`,
    method: 'delete'
  })
}

/**
 * 上传图标
 */
export function uploadIcon(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/api/navigation/upload-icon',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 保存排序
 */
export function saveNavigationSort(data) {
  return request({
    url: '/api/navigation/items/sort',
    method: 'put',
    data
  })
}

/**
 * 启用/禁用导航
 */
export function toggleNavigationStatus(id, status) {
  return request({
    url: `/api/navigation/items/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取图标库
 */
export function getIconLibrary() {
  return request({
    url: '/api/navigation/icon-library',
    method: 'get'
  })
}
