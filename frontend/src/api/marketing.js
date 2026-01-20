import request from '@/utils/request'

// 优惠券管理API
export function getCouponList(params) {
  return request({
    url: '/api/coupon/list',
    method: 'get',
    params
  })
}

export function getCouponDetail(id) {
  return request({
    url: `/api/coupon/${id}`,
    method: 'get'
  })
}

export function createCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'put',
    data
  })
}

export function deleteCoupon(id) {
  return request({
    url: `/api/coupon/${id}`,
    method: 'delete'
  })
}

export function enableCoupon(id) {
  return request({
    url: `/api/coupon/${id}/enable`,
    method: 'post'
  })
}

export function disableCoupon(id) {
  return request({
    url: `/api/coupon/${id}/disable`,
    method: 'post'
  })
}

export function toggleCouponStatus(id, status) {
  return request({
    url: `/api/coupon/${id}/status`,
    method: 'post',
    params: { status }
  })
}

// 轮播图管理API
export function getBannerList(params) {
  return request({
    url: '/api/banner/list',
    method: 'get',
    params
  })
}

export function getBannerDetail(id) {
  return request({
    url: `/api/banner/${id}`,
    method: 'get'
  })
}

export function createBanner(data) {
  return request({
    url: '/api/banner',
    method: 'post',
    data
  })
}

export function updateBanner(data) {
  return request({
    url: '/api/banner',
    method: 'put',
    data
  })
}

export function deleteBanner(id) {
  return request({
    url: `/api/banner/${id}`,
    method: 'delete'
  })
}

export function updateBannerSort(id, sortOrder) {
  return request({
    url: `/api/banner/${id}/sort`,
    method: 'post',
    params: { sortOrder }
  })
}

export function toggleBannerStatus(id, status) {
  return request({
    url: `/api/banner/${id}/status`,
    method: 'post',
    params: { status }
  })
}
