import request from '@/utils/request'

// ==================== 物流管理API ====================

/**
 * 获取物流公司列表
 */
export function getLogisticsCompanies() {
  return request({
    url: '/api/logistics/companies',
    method: 'get'
  })
}

/**
 * 查询物流信息
 * @param {string} orderNo - 订单号
 */
export function trackLogistics(orderNo) {
  return request({
    url: `/api/logistics/track/${orderNo}`,
    method: 'get'
  })
}

/**
 * 创建物流信息
 */
export function createLogistics(data) {
  return request({
    url: '/api/logistics',
    method: 'post',
    data: {
      orderId: data.orderId,
      orderNo: data.orderNo,
      logisticsCompany: data.logisticsCompany,
      logisticsCode: data.logisticsCode,
      trackingNumber: data.trackingNumber
    }
  })
}

/**
 * 更新物流公司状态
 */
export function updateCompanyStatus(id, status) {
  return request({
    url: `/api/logistics/companies/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 批量查询物流
 */
export function batchTrackLogistics(orderNos) {
  return request({
    url: '/api/logistics/batch-track',
    method: 'post',
    data: { orderNos }
  })
}
