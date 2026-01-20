import request from './request'

/**
 * 获取优惠券列表
 */
export function getCouponList(params) {
  return request({
    url: '/api/coupon/list',
    method: 'get',
    params
  })
}

/**
 * 获取优惠券详情
 */
export function getCouponById(id) {
  return request({
    url: `/api/coupon/${id}`,
    method: 'get'
  })
}

/**
 * 创建优惠券
 */
export function createCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'post',
    data
  })
}

/**
 * 更新优惠券
 */
export function updateCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'put',
    data
  })
}

/**
 * 删除优惠券
 */
export function deleteCoupon(id) {
  return request({
    url: `/api/coupon/${id}`,
    method: 'delete'
  })
}

/**
 * 更新优惠券状态
 */
export function updateCouponStatus(id, status) {
  return request({
    url: `/api/coupon/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取优惠券统计
 */
export function getCouponStats() {
  return request({
    url: '/api/coupon/stats',
    method: 'get'
  })
}
