import request from '@/utils/request'

// 停车场管理
export function getParkingLots(params) {
  return request({
    url: '/api/parking/lots',
    method: 'get',
    params
  })
}

// 获取所有停车场（后台管理用，包括已关闭的）
export function getAllParkingLotsForAdmin(params) {
  return request({
    url: '/api/parking/admin/lots',
    method: 'get',
    params
  })
}

export function createParkingLot(data) {
  return request({
    url: '/api/parking/lots',
    method: 'post',
    data
  })
}

export function updateParkingLot(id, data) {
  return request({
    url: `/api/parking/lots/${id}`,
    method: 'put',
    data
  })
}

export function deleteParkingLot(id) {
  return request({
    url: `/api/parking/lots/${id}`,
    method: 'delete'
  })
}

// 停车记录管理
export function getParkingRecords(params) {
  return request({
    url: '/api/parking/records',
    method: 'get',
    params
  })
}

export function getParkingRecordDetail(id) {
  return request({
    url: `/api/parking/records/${id}`,
    method: 'get'
  })
}

export function createParkingRecord(data) {
  return request({
    url: '/api/parking/records',
    method: 'post',
    data
  })
}

export function updateParkingRecord(id, data) {
  return request({
    url: `/api/parking/records/${id}`,
    method: 'put',
    data
  })
}

export function deleteParkingRecord(id) {
  return request({
    url: `/api/parking/records/${id}`,
    method: 'delete'
  })
}

// 停车优惠券管理
export function getParkingCoupons(params) {
  return request({
    url: '/api/parking/coupons',
    method: 'get',
    params
  })
}

export function createParkingCoupon(data) {
  return request({
    url: '/api/parking/coupons',
    method: 'post',
    data
  })
}

export function updateParkingCoupon(id, data) {
  return request({
    url: `/api/parking/coupons/${id}`,
    method: 'put',
    data
  })
}

export function deleteParkingCoupon(id) {
  return request({
    url: `/api/parking/coupons/${id}`,
    method: 'delete'
  })
}

// 发票管理
export function getParkingInvoices(params) {
  return request({
    url: '/api/parking/invoices',
    method: 'get',
    params
  })
}

export function updateInvoiceStatus(id, status) {
  return request({
    url: `/api/parking/invoices/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 用户车牌管理
export function getUserCarPlates(userId) {
  return request({
    url: '/api/parking/car-plates',
    method: 'get',
    params: { userId }
  })
}

// 统计数据
export function getParkingStatistics() {
  return request({
    url: '/api/parking/statistics',
    method: 'get'
  })
}
