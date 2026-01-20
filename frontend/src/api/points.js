import request from '@/utils/request'

// ==================== 积分规则管理API ====================

/**
 * 获取积分规则列表
 */
export function getPointsRules(params) {
  return request({
    url: '/api/points/rules',
    method: 'get',
    params
  })
}

/**
 * 获取积分规则详情
 */
export function getPointsRuleDetail(id) {
  return request({
    url: `/api/points/rules/${id}`,
    method: 'get'
  })
}

/**
 * 创建积分规则
 */
export function createPointsRule(data) {
  return request({
    url: '/api/points/rules',
    method: 'post',
    data
  })
}

/**
 * 更新积分规则
 */
export function updatePointsRule(id, data) {
  return request({
    url: `/api/points/rules/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除积分规则
 */
export function deletePointsRule(id) {
  return request({
    url: `/api/points/rules/${id}`,
    method: 'delete'
  })
}

/**
 * 启用/禁用积分规则
 */
export function togglePointsRuleStatus(id, status) {
  return request({
    url: `/api/points/rules/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// ==================== 积分明细API ====================

/**
 * 获取积分明细列表（分页）
 */
export function getPointsRecords(params) {
  return request({
    url: '/api/points/records',
    method: 'get',
    params
  })
}

/**
 * 获取用户积分明细
 */
export function getUserPointsRecords(userId, params) {
  return request({
    url: `/api/points/records/user/${userId}`,
    method: 'get',
    params
  })
}

/**
 * 手动调整积分
 */
export function adjustPoints(data) {
  return request({
    url: '/api/points/adjust',
    method: 'post',
    data: {
      userId: data.userId,
      points: data.points,
      type: data.type,      // 1-增加 2-减少
      reason: data.reason,
      remark: data.remark
    }
  })
}

/**
 * 导出积分明细
 */
export function exportPointsRecords(params) {
  return request({
    url: '/api/points/records/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 积分统计API ====================

/**
 * 获取积分统计数据
 */
export function getPointsStatistics(params) {
  return request({
    url: '/api/points/statistics',
    method: 'get',
    params
  })
}

/**
 * 获取积分趋势数据
 */
export function getPointsTrend(params) {
  return request({
    url: '/api/points/trend',
    method: 'get',
    params: {
      period: params.period || 'week',  // day/week/month
      startDate: params.startDate,
      endDate: params.endDate
    }
  })
}

/**
 * 获取积分来源分析
 */
export function getPointsSourceAnalysis() {
  return request({
    url: '/api/points/source-analysis',
    method: 'get'
  })
}

/**
 * 获取积分TOP用户
 */
export function getPointsTopUsers(params) {
  return request({
    url: '/api/points/top-users',
    method: 'get',
    params: {
      limit: params.limit || 10
    }
  })
}

// ==================== 积分兑换API ====================

/**
 * 获取积分兑换记录
 */
export function getPointsExchangeRecords(params) {
  return request({
    url: '/api/points/exchange/records',
    method: 'get',
    params
  })
}

/**
 * 积分兑换商品
 */
export function exchangePoints(data) {
  return request({
    url: '/api/points/exchange',
    method: 'post',
    data
  })
}

// ==================== 兑换码核销API ====================

/**
 * 根据兑换码查询信息
 */
export function queryExchangeCode(code) {
  return request({
    url: '/api/points-mall/verify/query',
    method: 'get',
    params: { code }
  })
}

/**
 * 核销兑换码
 */
export function verifyExchangeCode(code) {
  return request({
    url: '/api/points-mall/verify/confirm',
    method: 'post',
    data: { code }
  })
}
