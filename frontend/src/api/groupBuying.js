import request from '@/utils/request'

// ==================== 拼团活动管理API ====================

/**
 * 获取拼团活动列表
 */
export function getGroupBuyingList(params) {
  return request({
    url: '/api/group-buying/list',
    method: 'get',
    params
  })
}

/**
 * 获取拼团活动详情
 */
export function getGroupBuyingDetail(id) {
  return request({
    url: `/api/group-buying/${id}`,
    method: 'get'
  })
}

/**
 * 创建拼团活动
 */
export function createGroupBuying(data) {
  return request({
    url: '/api/group-buying',
    method: 'post',
    data
  })
}

/**
 * 更新拼团活动
 */
export function updateGroupBuying(id, data) {
  return request({
    url: `/api/group-buying/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除拼团活动
 */
export function deleteGroupBuying(id) {
  return request({
    url: `/api/group-buying/${id}`,
    method: 'delete'
  })
}

/**
 * 开始/结束活动
 */
export function toggleGroupBuyingStatus(id, status) {
  return request({
    url: `/api/group-buying/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// ==================== 拼团订单管理API ====================

/**
 * 获取拼团订单列表
 */
export function getGroupOrders(params) {
  return request({
    url: '/api/group-buying/orders',
    method: 'get',
    params
  })
}

/**
 * 获取拼团订单详情
 */
export function getGroupOrderDetail(id) {
  return request({
    url: `/api/group-buying/orders/${id}`,
    method: 'get'
  })
}

/**
 * 强制成团
 */
export function forceCompleteGroup(id) {
  return request({
    url: `/api/group-buying/orders/${id}/force-complete`,
    method: 'post'
  })
}

/**
 * 取消拼团
 */
export function cancelGroup(id, reason) {
  return request({
    url: `/api/group-buying/orders/${id}/cancel`,
    method: 'post',
    data: { reason }
  })
}

// ==================== 拼团统计API ====================

/**
 * 获取拼团统计数据
 */
export function getGroupStatistics(params) {
  return request({
    url: '/api/group-buying/statistics',
    method: 'get',
    params
  })
}

/**
 * 获取成团趋势
 */
export function getGroupTrend(params) {
  return request({
    url: '/api/group-buying/trend',
    method: 'get',
    params
  })
}

/**
 * 获取热门商品TOP10
 */
export function getGroupTopProducts(params) {
  return request({
    url: '/api/group-buying/top-products',
    method: 'get',
    params: {
      limit: params?.limit || 10
    }
  })
}

/**
 * 获取成团率分析
 */
export function getGroupSuccessRate() {
  return request({
    url: '/api/group-buying/success-rate',
    method: 'get'
  })
}
