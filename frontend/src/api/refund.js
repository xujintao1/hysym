import request from '@/utils/request'

// ==================== 退款管理API ====================

/**
 * 获取退款列表（分页）
 */
export function getRefundList(params) {
  return request({
    url: '/api/refund/list',
    method: 'get',
    params
  })
}

/**
 * 获取退款详情
 */
export function getRefundDetail(id) {
  return request({
    url: `/api/refund/${id}`,
    method: 'get'
  })
}

/**
 * 审核退款（同意/拒绝）
 */
export function auditRefund(data) {
  return request({
    url: `/api/refund/${data.id}/audit`,
    method: 'post',
    data: {
      status: data.status,      // 2-同意 3-拒绝
      auditRemark: data.auditRemark
    }
  })
}

/**
 * 通过退款
 */
export function approveRefund(id, remark) {
  return request({
    url: `/api/refund/${id}/audit`,
    method: 'post',
    data: {
      status: 2,
      auditRemark: remark
    }
  })
}

/**
 * 拒绝退款
 */
export function rejectRefund(id, remark) {
  return request({
    url: `/api/refund/${id}/audit`,
    method: 'post',
    data: {
      status: 3,
      auditRemark: remark
    }
  })
}

/**
 * 退款处理（确认退款）
 */
export function processRefund(data) {
  return request({
    url: `/api/refund/${data.id}/process`,
    method: 'post',
    data: {
      refundMethod: data.refundMethod,  // 1-原路退回 2-退到余额
      remark: data.remark
    }
  })
}

/**
 * 获取退款统计
 */
export function getRefundStats() {
  return request({
    url: '/api/refund/statistics',
    method: 'get'
  })
}

/**
 * 获取退款趋势（图表数据）
 */
export function getRefundTrend(params) {
  return request({
    url: '/api/refund/trend',
    method: 'get',
    params
  })
}

/**
 * 获取退款原因分析
 */
export function getRefundReasonAnalysis() {
  return request({
    url: '/api/refund/reason-analysis',
    method: 'get'
  })
}

/**
 * 批量审核退款
 */
export function batchAuditRefund(data) {
  return request({
    url: '/api/refund/batch-audit',
    method: 'post',
    data
  })
}

/**
 * 导出退款记录
 */
export function exportRefunds(params) {
  return request({
    url: '/api/refund/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 手动创建退款（管理员专用，用于线下退货）
 * @param {Object} data 
 * @param {String} data.orderNo - 订单号
 * @param {Number} data.userId - 用户ID
 * @param {Number} data.amount - 退款金额
 * @param {String} data.reason - 退款原因
 * @param {Number} data.refundMethod - 退款方式 1-原路退回 2-退到余额
 * @param {String} data.auditRemark - 审核备注（可选）
 */
export function createManualRefund(data) {
  return request({
    url: '/api/refund/manual',
    method: 'post',
    data
  })
}
