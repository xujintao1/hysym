import request from '@/utils/request'

// 获取核心指标数据
export const getCoreMetrics = () => {
  return request.get('/api/statistics/core-metrics')
}

// 获取销售趋势数据
export const getSalesTrend = (params) => {
  return request.get('/api/statistics/sales-trend', { params })
}

// 获取订单状态分布
export const getOrderStatusDistribution = () => {
  return request.get('/api/statistics/order-status-distribution')
}

// 获取商品销量排行
export const getProductRanking = (params) => {
  return request.get('/api/statistics/product-ranking', { params })
}

// 获取用户增长趋势
export const getUserGrowthTrend = (params) => {
  return request.get('/api/statistics/user-growth-trend', { params })
}

// 获取地区销售分布
export const getRegionSalesDistribution = () => {
  return request.get('/api/statistics/region-sales-distribution')
}

// 获取热销商品明细
export const getHotProductsDetail = (params) => {
  return request.get('/api/statistics/hot-products-detail', { params })
}

// 获取用户活跃度统计
export const getUserActivityStats = () => {
  return request.get('/api/statistics/user-activity-stats')
}

// 获取销售报表
export const getSalesReport = (params) => {
  return request.get('/api/statistics/sales-report', { params })
}

// 导出销售报表
export const exportSalesReport = (params) => {
  return request.get('/api/statistics/export-sales-report', { 
    params, 
    responseType: 'blob' 
  })
}

// 获取用户分析报告
export const getUserAnalysisReport = (params) => {
  return request.get('/api/statistics/user-analysis-report', { params })
}

// 获取商品分析报告
export const getProductAnalysisReport = (params) => {
  return request.get('/api/statistics/product-analysis-report', { params })
}

// 导出统计数据为Excel
export const exportStatistics = (params) => {
  return request.get('/api/statistics/export', { 
    params, 
    responseType: 'blob' 
  })
}
