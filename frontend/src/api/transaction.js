import request from '@/utils/request'

/**
 * 获取交易记录列表（分页）
 */
export function getTransactions(params) {
  return request({
    url: '/api/member-card/admin/transactions',
    method: 'get',
    params: {
      page: params.page || 1,
      size: params.size || 20,
      userId: params.userId,
      cardNumber: params.cardNumber,
      transactionType: params.transactionType,
      startDate: params.startDate,
      endDate: params.endDate
    }
  })
}

/**
 * 获取交易统计
 */
export function getTransactionStatistics(params) {
  return request({
    url: '/api/member-card/admin/transactions/statistics',
    method: 'get',
    params
  })
}

/**
 * 删除交易记录
 */
export function deleteTransaction(id) {
  return request({
    url: `/api/member-card/admin/transactions/${id}`,
    method: 'delete'
  })
}

/**
 * 更新交易记录备注
 */
export function updateTransactionRemark(id, remark) {
  return request({
    url: `/api/member-card/admin/transactions/${id}/remark`,
    method: 'put',
    data: { remark }
  })
}

/**
 * 导出交易记录
 */
export function exportTransactions(params) {
  return request({
    url: '/api/member-card/admin/transactions/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 获取充值记录列表（分页）
 */
export function getRechargeRecords(params) {
  return request({
    url: '/api/member-card/admin/recharge-records',
    method: 'get',
    params: {
      page: params.page || 1,
      size: params.size || 20,
      userId: params.userId,
      status: params.status
    }
  })
}

/**
 * 获取充值统计
 */
export function getRechargeStatistics(params) {
  return request({
    url: '/api/member-card/admin/recharge-records/statistics',
    method: 'get',
    params
  })
}

/**
 * 删除充值记录
 */
export function deleteRechargeRecord(id) {
  return request({
    url: `/api/member-card/admin/recharge-records/${id}`,
    method: 'delete'
  })
}

/**
 * 更新充值记录备注
 */
export function updateRechargeRemark(id, remark) {
  return request({
    url: `/api/member-card/admin/recharge-records/${id}/remark`,
    method: 'put',
    data: { remark }
  })
}

/**
 * 导出充值记录
 */
export function exportRechargeRecords(params) {
  return request({
    url: '/api/member-card/admin/recharge-records/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 手动充值
 */
export function manualRecharge(data) {
  return request({
    url: '/api/member-card/admin/recharge',
    method: 'post',
    data: {
      userId: data.userId,
      amount: data.amount,
      paymentMethod: data.paymentMethod,
      remark: data.remark || '后台手动充值'
    }
  })
}
