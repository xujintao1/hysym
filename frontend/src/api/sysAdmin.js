import request from '@/utils/request'

const API_BASE = '/api/sys-admin'

/**
 * 获取管理员列表
 */
export function getAdminList(params) {
  return request({
    url: `${API_BASE}/list`,
    method: 'get',
    params
  })
}

/**
 * 获取管理员详情
 */
export function getAdminDetail(id) {
  return request({
    url: `${API_BASE}/${id}`,
    method: 'get'
  })
}

/**
 * 添加管理员
 */
export function addAdmin(data) {
  return request({
    url: API_BASE,
    method: 'post',
    data
  })
}

/**
 * 更新管理员
 */
export function updateAdmin(data) {
  return request({
    url: API_BASE,
    method: 'put',
    data
  })
}

/**
 * 删除管理员
 */
export function deleteAdmin(id) {
  return request({
    url: `${API_BASE}/${id}`,
    method: 'delete'
  })
}

/**
 * 重置密码
 */
export function resetPassword(id, newPassword = '123456') {
  return request({
    url: `${API_BASE}/${id}/reset-password`,
    method: 'post',
    params: { newPassword }
  })
}

/**
 * 修改密码
 */
export function changePassword(id, oldPassword, newPassword) {
  return request({
    url: `${API_BASE}/${id}/change-password`,
    method: 'post',
    params: { oldPassword, newPassword }
  })
}

/**
 * 更新状态
 */
export function updateStatus(id, status) {
  return request({
    url: `${API_BASE}/${id}/status`,
    method: 'post',
    params: { status }
  })
}
