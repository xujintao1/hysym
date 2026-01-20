import request from '@/utils/request'

// ==================== 订单管理API ====================

/**
 * 获取订单列表（分页）
 */
export function getOrderList(params) {
  return request({
    url: '/api/order/list',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情（根据订单ID）
 */
export function getOrderDetail(id) {
  return request({
    url: `/api/order/${id}/detail`,
    method: 'get'
  })
}

/**
 * 根据订单号获取订单详情
 */
export function getOrderDetailByNo(orderNo) {
  return request({
    url: `/api/order/by-no/${orderNo}/detail`,
    method: 'get'
  })
}

/**
 * 更新订单状态
 */
export function updateOrderStatus(id, orderStatus) {
  return request({
    url: `/api/order/${id}/status`,
    method: 'post',
    params: { orderStatus }
  })
}

/**
 * 取消订单
 */
export function cancelOrder(id, reason) {
  return request({
    url: `/api/order/${id}/cancel`,
    method: 'put',
    params: { reason }
  })
}

/**
 * 发货（带物流信息）
 */
export function deliverOrder(data) {
  return request({
    url: `/api/order/${data.orderId}/deliver`,
    method: 'post',
    data: {
      deliveryType: data.deliveryType,
      logisticsCompany: data.logisticsCompany,
      trackingNumber: data.trackingNumber,  // 修复：使用trackingNumber而不是logisticsNo
      pickupCode: data.pickupCode,
      remark: data.remark
    }
  })
}

/**
 * 批量发货
 */
export function batchDeliverOrders(data) {
  return request({
    url: '/api/order/batch-deliver',
    method: 'post',
    data
  })
}

/**
 * 完成订单
 */
export function finishOrder(id) {
  return request({
    url: `/api/order/${id}/confirm`,
    method: 'put'
  })
}

/**
 * 获取订单统计
 */
export function getOrderStats() {
  return request({
    url: '/api/order/statistics',
    method: 'get'
  })
}

// ==================== 物流跟踪API ====================

/**
 * 获取物流信息
 */
export function getLogisticsInfo(orderNo) {
  return request({
    url: `/api/logistics/track/${orderNo}`,
    method: 'get'
  })
}

/**
 * 查询物流公司列表
 */
export function getLogisticsCompanies() {
  return request({
    url: '/api/logistics/companies',
    method: 'get'
  })
}

// ==================== 订单导出API ====================

/**
 * 导出订单Excel
 */
export function exportOrders(params) {
  return request({
    url: '/api/order/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 导出订单（POST方式，支持大批量）
 */
export function exportOrdersPost(data) {
  return request({
    url: '/api/order/export',
    method: 'post',
    data,
    responseType: 'blob'
  })
}

// ==================== 订单商品项API ====================

/**
 * 获取订单商品列表
 */
export function getOrderItems(orderId) {
  return request({
    url: `/api/order/${orderId}/items`,
    method: 'get'
  })
}

// ==================== 商家扫码确认提货API ====================

/**
 * 查询提货订单信息（不执行确认）
 */
export function queryPickupOrder(pickupCode) {
  return request({
    url: '/api/order/merchant/pickup/query',
    method: 'get',
    params: {
      pickupCode
    }
  })
}

/**
 * 商家扫码确认提货
 */
export function merchantScanConfirm(pickupCode) {
  return request({
    url: '/api/order/merchant/scan-confirm',
    method: 'post',
    data: {
      pickupCode
    }
  })
}
