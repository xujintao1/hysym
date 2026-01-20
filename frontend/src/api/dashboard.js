import request from '@/utils/request'

// ==================== Dashboard数据API ====================

/**
 * 获取Dashboard综合数据
 */
export function getDashboardData() {
  return request({
    url: '/api/dashboard/overview',
    method: 'get'
  })
}

/**
 * 获取实时数据
 */
export function getRealtimeData() {
  return request({
    url: '/api/dashboard/realtime',
    method: 'get'
  })
}

/**
 * 获取今日数据
 */
export function getTodayData() {
  return request({
    url: '/api/dashboard/today',
    method: 'get'
  })
}

/**
 * 获取销售趋势
 */
export function getSalesTrend(params) {
  return request({
    url: '/api/dashboard/sales-trend',
    method: 'get',
    params: {
      period: params?.period || 'week', // day/week/month/year
      startDate: params?.startDate,
      endDate: params?.endDate
    }
  })
}

/**
 * 获取订单统计
 */
export function getOrderStatistics(params) {
  return request({
    url: '/api/dashboard/order-stats',
    method: 'get',
    params
  })
}

/**
 * 获取订单状态分布
 */
export function getOrderStatusDistribution() {
  return request({
    url: '/api/dashboard/order-status-distribution',
    method: 'get'
  })
}

/**
 * 获取商品排行榜
 */
export function getProductRanking(params) {
  return request({
    url: '/api/dashboard/product-ranking',
    method: 'get',
    params: {
      type: params?.type || 'sales', // sales/views/favorites/reviews
      limit: params?.limit || 10
    }
  })
}

/**
 * 获取用户增长趋势
 */
export function getUserGrowthTrend(params) {
  return request({
    url: '/api/dashboard/user-growth',
    method: 'get',
    params: {
      period: params?.period || 'week'
    }
  })
}

/**
 * 获取分类销售占比
 */
export function getCategorySalesDistribution() {
  return request({
    url: '/api/dashboard/category-sales',
    method: 'get'
  })
}

/**
 * 获取支付方式分布
 */
export function getPaymentMethodDistribution() {
  return request({
    url: '/api/dashboard/payment-method',
    method: 'get'
  })
}

/**
 * 获取地域分布
 */
export function getRegionDistribution() {
  return request({
    url: '/api/dashboard/region-distribution',
    method: 'get'
  })
}

/**
 * 获取营销数据
 */
export function getMarketingData() {
  return request({
    url: '/api/dashboard/marketing',
    method: 'get'
  })
}

/**
 * 获取转化漏斗数据
 */
export function getConversionFunnel() {
  return request({
    url: '/api/dashboard/conversion-funnel',
    method: 'get'
  })
}

/**
 * 获取新模块统计数据（导航、积分、退款、物流）
 */
export function getModuleStats() {
  return request({
    url: '/api/dashboard/module-stats',
    method: 'get'
  })
}

/**
 * 获取导航统计
 */
export function getNavigationStats() {
  return request({
    url: '/api/dashboard/navigation-stats',
    method: 'get'
  })
}

/**
 * 获取积分统计
 */
export function getPointsStats() {
  return request({
    url: '/api/dashboard/points-stats',
    method: 'get'
  })
}

/**
 * 获取退款统计
 */
export function getRefundStats() {
  return request({
    url: '/api/dashboard/refund-stats',
    method: 'get'
  })
}

/**
 * 获取物流统计
 */
export function getLogisticsStats() {
  return request({
    url: '/api/dashboard/logistics-stats',
    method: 'get'
  })
}
