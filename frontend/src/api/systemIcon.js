import request from '@/utils/request'

/**
 * 系统图标管理API
 */

// 获取所有图标配置（分页）
export function getIcons(params) {
  return request({
    url: '/api/system/icons',
    method: 'get',
    params
  })
}

// 获取所有图标分组
export function getIconGroups() {
  return request({
    url: '/api/system/icons/groups',
    method: 'get'
  })
}

// 按分组获取图标
export function getIconsByGroup(group) {
  return request({
    url: `/api/system/icons/group/${group}`,
    method: 'get'
  })
}

// 获取所有图标（按分组整理）
export function getAllIconsGrouped() {
  return request({
    url: '/api/system/icons/all',
    method: 'get'
  })
}

// 获取图标详情
export function getIconById(id) {
  return request({
    url: `/api/system/icons/${id}`,
    method: 'get'
  })
}

// 更新图标信息
export function updateIcon(id, data) {
  return request({
    url: `/api/system/icons/${id}`,
    method: 'put',
    data
  })
}

// 上传图标文件
export function uploadIcon(file, iconKey) {
  const formData = new FormData()
  formData.append('file', file)
  if (iconKey) {
    formData.append('iconKey', iconKey)
  }
  return request({
    url: '/api/system/icons/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 批量更新状态
export function batchUpdateStatus(ids, status) {
  return request({
    url: '/api/system/icons/batch-status',
    method: 'put',
    data: { ids, status }
  })
}

// 重置为默认图标
export function resetIcon(id) {
  return request({
    url: `/api/system/icons/${id}/reset`,
    method: 'post'
  })
}

// 获取图标配置版本
export function getIconVersion() {
  return request({
    url: '/api/system/icons/version',
    method: 'get'
  })
}

// 获取小程序端图标配置
export function getMiniprogramIcons() {
  return request({
    url: '/api/system/icons/miniprogram',
    method: 'get'
  })
}

// 更新图标属性配置
export function updateIconAttributes(id, data) {
  return request({
    url: `/api/system/icons/${id}/attributes`,
    method: 'put',
    data
  })
}
