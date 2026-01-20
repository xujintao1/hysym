import request from '@/utils/request'

// ==================== 会员卡管理API ====================

/**
 * 获取会员卡全局统计数据
 */
export function getMemberCardStatistics() {
  return request({
    url: '/api/member-card/admin/statistics',
    method: 'get'
  })
}

/**
 * 导出会员卡列表
 */
export function exportMemberCards(params) {
  return request({
    url: '/api/member-card/admin/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 会员卡退款申请管理API ====================

/**
 * 获取退款申请列表（分页）
 */
export function getRefundApplications(params) {
  return request({
    url: '/api/member-card/refund-applications',
    method: 'get',
    params: {
      page: params.page || 1,
      size: params.size || 20,
      status: params.status,
      userId: params.userId
    }
  })
}

/**
 * 审核退款申请
 * @param {Object} data - { id, status, processRemark }
 * status: 1-通过，2-拒绝
 */
export function auditRefundApplication(data) {
  return request({
    url: `/api/member-card/refund-application/${data.id}/audit`,
    method: 'put',
    data: {
      status: data.status,
      processRemark: data.processRemark
    }
  })
}

/**
 * 删除退款申请（仅允许删除已拒绝的申请）
 * @param {Number} id - 退款申请ID
 */
export function deleteRefundApplication(id) {
  return request({
    url: `/api/member-card/refund-application/${id}`,
    method: 'delete'
  })
}

/**
 * 获取退款统计信息
 */
export function getRefundStatistics() {
  return request({
    url: '/api/member-card/refund-statistics',
    method: 'get'
  })
}

/**
 * 获取退款申请详情
 */
export function getRefundApplicationDetail(id) {
  return request({
    url: `/api/member-card/refund-application/${id}`,
    method: 'get'
  })
}

/**
 * 获取退款申请统计（新）
 */
export function getRefundApplicationStatistics() {
  return request({
    url: '/api/member-card/refund-applications/statistics',
    method: 'get'
  })
}

/**
 * 导出退款申请记录
 */
export function exportRefundApplications(params) {
  return request({
    url: '/api/member-card/refund-applications/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 创建退款申请
 * @param {Object} data - { userId, cardNumber, refundAmount, reason }
 */
export function createRefundApplication(data) {
  return request({
    url: '/api/member-card/refund-application',
    method: 'post',
    data
  })
}

// ==================== 批量充值API ====================

/**
 * 单个用户平台充值
 * @param {Object} data - { userId, amount, type, remark }
 */
export function platformRecharge(data) {
  return request({
    url: '/api/admin/member-card/recharge',
    method: 'post',
    params: data
  })
}

/**
 * 批量平台充值
 * @param {Object} data - { userIds, amount, type, remark }
 */
export function batchPlatformRecharge(data) {
  return request({
    url: '/api/admin/member-card/batch-recharge',
    method: 'post',
    data
  })
}
