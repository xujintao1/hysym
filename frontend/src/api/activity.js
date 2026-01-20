import request from '@/utils/request'

/**
 * 查询券码信息（核销前预览）
 */
export function previewVoucherCode(voucherCode) {
  return request({
    url: `/api/activity/verify/preview/${voucherCode}`,
    method: 'get'
  })
}

/**
 * 核销券码
 */
export function verifyVoucherCode(voucherCode) {
  return request({
    url: `/api/activity/verify/${voucherCode}`,
    method: 'post'
  })
}

/**
 * 获取活动列表
 */
export function getActivityList(params) {
  return request({
    url: '/api/activity/list',
    method: 'get',
    params
  })
}

/**
 * 获取活动详情
 */
export function getActivityDetail(id) {
  return request({
    url: `/api/activity/${id}`,
    method: 'get'
  })
}
