import request from '@/utils/request'

// 获取系统配置列表
export const getSystemConfigList = (params) => {
  return request.get('/api/system/config/list', { params })
}

// 获取系统配置详情
export const getSystemConfigDetail = (id) => {
  return request.get(`/api/system/config/${id}`)
}

// 更新系统配置
export const updateSystemConfig = (id, data) => {
  return request.put(`/api/system/config/${id}`, data)
}

// 批量更新系统配置
export const batchUpdateSystemConfig = (data) => {
  return request.put('/api/system/config/batch', data)
}

// 获取系统信息
export const getSystemInfo = () => {
  return request.get('/api/system/info')
}

// 清理缓存
export const clearCache = () => {
  return request.post('/api/system/cache/clear')
}

// 获取系统日志
export const getSystemLogs = (params) => {
  return request.get('/api/system/logs', { params })
}

// 导出系统日志
export const exportSystemLogs = (params) => {
  return request.get('/api/system/logs/export', { 
    params, 
    responseType: 'blob' 
  })
}

// 系统备份
export const backupSystem = () => {
  return request.post('/api/system/backup')
}

// 获取备份列表
export const getBackupList = (params) => {
  return request.get('/api/system/backup/list', { params })
}

// 恢复系统备份
export const restoreBackup = (backupId) => {
  return request.post(`/api/system/backup/${backupId}/restore`)
}

// 删除备份
export const deleteBackup = (backupId) => {
  return request.delete(`/api/system/backup/${backupId}`)
}

// ==================== 图标版本管理 ====================

// 获取版本历史列表
export const getIconVersions = (params) => {
  return request.get('/api/system/icons/versions', { params })
}

// 获取版本详情
export const getIconVersionDetail = (id) => {
  return request.get(`/api/system/icons/versions/${id}`)
}

// 回退到指定版本
export const rollbackIconVersion = (id, data) => {
  return request.post(`/api/system/icons/versions/${id}/rollback`, data)
}

// 获取图标操作日志
export const getIconLogs = (params) => {
  return request.get('/api/system/icons/logs', { params })
}

// ==================== 图标资源库 ====================

// 获取资源库分类
export const getResourceCategories = () => {
  return request.get('/api/system/icon-resources/categories')
}

// 获取资源库列表
export const getIconResources = (params) => {
  return request.get('/api/system/icon-resources', { params })
}

// 上传图标到资源库
export const uploadIconResource = (formData) => {
  return request.post('/api/system/icon-resources/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 更新资源信息
export const updateIconResource = (id, data) => {
  return request.put(`/api/system/icon-resources/${id}`, data)
}

// 更新资源信息（含文件）
export const updateIconResourceWithFile = (id, formData) => {
  return request.put(`/api/system/icon-resources/${id}/with-file`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 更新资源状态
export const updateResourceStatus = (id, status) => {
  return request.put(`/api/system/icon-resources/${id}/status`, null, { params: { status } })
}

// 删除资源
export const deleteIconResource = (id) => {
  return request.delete(`/api/system/icon-resources/${id}`)
}

// 获取资源统计
export const getResourceStats = () => {
  return request.get('/api/system/icon-resources/stats')
}

// ==================== 草稿与发布 ====================

// 保存图标为草稿
export const saveIconDraft = (id, resourceUrl) => {
  return request.post(`/api/system/icons/${id}/draft`, { resourceUrl })
}

// 取消草稿
export const cancelIconDraft = (id) => {
  return request.delete(`/api/system/icons/${id}/draft`)
}

// 获取草稿统计
export const getDraftStats = () => {
  return request.get('/api/system/icons/draft/stats')
}

// 发布所有草稿
export const publishDrafts = (note) => {
  return request.post('/api/system/icons/publish', { note })
}
