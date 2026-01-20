import request from '@/utils/request'

/**
 * 扫描会员卡获取信息
 */
export function scanMemberCard(code) {
  return request({
    url: '/api/cashier/scan',
    method: 'post',
    data: { code }
  })
}

/**
 * 收银台支付
 */
export function cashierPay(data) {
  return request({
    url: '/api/cashier/pay',
    method: 'post',
    data
  })
}

/**
 * 获取今日收银统计
 */
export function getTodayStatistics() {
  return request({
    url: '/api/cashier/statistics/today',
    method: 'get'
  })
}

/**
 * 获取收银记录
 */
export function getCashierRecords(params) {
  return request({
    url: '/api/cashier/records',
    method: 'get',
    params
  })
}

/**
 * 核销核销码
 */
export function verifyPickupCode(pickupCode) {
  return request({
    url: '/api/cashier/verify-pickup',
    method: 'post',
    data: { pickupCode }
  })
}
