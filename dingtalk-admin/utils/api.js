/**
 * API接口模块
 */

const { get, post, put, del } = require('./request');

// ==================== 数据概览 ====================

/**
 * 获取首页统计数据（完整仪表板数据）
 * 后端接口：GET /api/dashboard/full
 */
function getDashboardStats() {
  return get('/dashboard/full');
}

/**
 * 获取待办事项（订单统计）
 * 后端接口：GET /api/order/statistics
 */
function getTodoItems() {
  return get('/order/statistics');
}

/**
 * 获取趋势数据（从日报表获取）
 * @param {string} type - 类型：sales/orders/members
 * @param {number} days - 天数
 */
function getTrendData(type, days = 7) {
  return get('/dashboard/statistics');
}

/**
 * 获取今日数据
 * 后端接口：GET /api/dashboard/today
 */
function getTodayData() {
  return get('/dashboard/today');
}

/**
 * 获取日报表数据
 * 后端接口：GET /api/finance/daily-report
 * @param {string} date - 日期 YYYY-MM-DD
 */
function getDailyReport(date) {
  return get('/finance/daily-report', { date });
}

/**
 * 获取月报表数据
 * 后端接口：GET /api/finance/monthly-report
 * @param {string} month - 月份 YYYY-MM
 */
function getMonthlyReport(month) {
  return get('/finance/monthly-report', { month });
}

// ==================== 订单管理 ====================

/**
 * 获取订单列表
 * 后端接口：GET /api/order/list
 * @param {Object} params - 查询参数
 */
function getOrderList(params) {
  return get('/order/list', params);
}

/**
 * 获取订单详情
 * 后端接口：GET /api/order/{id}/detail
 * @param {number} orderId - 订单ID
 */
function getOrderDetail(orderId) {
  return get(`/order/${orderId}/detail`);
}

/**
 * 确认发货
 * 后端接口：POST /api/order/{id}/deliver
 * @param {number} orderId - 订单ID
 * @param {Object} params - 发货信息
 */
function shipOrder(orderId, params = {}) {
  return post(`/order/${orderId}/deliver`, params);
}

/**
 * 获取订单统计
 * 后端接口：GET /api/order/statistics
 */
function getOrderStatistics() {
  return get('/order/statistics');
}

/**
 * 核销订单（门店自提）
 * @param {string} pickupCode - 核销码
 */
function verifyOrder(pickupCode) {
  return post('/order/merchant/scan-confirm', { pickupCode });
}

/**
 * 获取退款列表
 * @param {Object} params - 查询参数
 */
function getRefundList(params) {
  return get('/refund/admin/list', params);
}

/**
 * 处理退款
 * @param {number} refundId - 退款ID
 * @param {boolean} approved - 是否同意
 * @param {string} reason - 原因
 */
function handleRefund(refundId, approved, reason) {
  return post(`/refund/admin/${refundId}/handle`, { approved, reason });
}

// ==================== 财务管理 ====================

/**
 * 获取财务概览（日报表）
 * 后端接口：GET /api/finance/daily-report
 * @param {Object} params - 查询参数
 */
function getFinanceOverview(params) {
  return get('/finance/daily-report', params);
}

/**
 * 获取线上订单收入（从日报表获取）
 * 后端接口：GET /api/finance/daily-report
 * @param {Object} params - 查询参数
 */
function getOnlineIncome(params) {
  return get('/finance/daily-report', params);
}

/**
 * 获取线下收银流水（会员卡交易）
 * 后端接口：GET /api/member-card/transactions
 * @param {Object} params - 查询参数
 */
function getOfflineCashier(params) {
  return get('/member-card/transactions', params);
}

/**
 * 获取线下收入明细（从日报表获取）
 * 后端接口：GET /api/finance/daily-report
 * @param {Object} params - 查询参数
 */
function getOfflineRevenue(params) {
  return get('/finance/daily-report', params);
}

/**
 * 获取店铺营业额
 * 后端接口：GET /api/finance/shop-revenue
 * @param {Object} params - 查询参数 {shopId, startDate, endDate}
 */
function getShopRevenue(params) {
  return get('/finance/shop-revenue', params);
}

/**
 * 获取单个店铺营业额详情
 * 后端接口：GET /api/finance/shop-revenue/{shopId}
 * @param {number} shopId - 店铺ID
 * @param {Object} params - 查询参数
 */
function getShopRevenueDetail(shopId, params) {
  return get(`/finance/shop-revenue/${shopId}`, params);
}

// ==================== 会员管理 ====================

/**
 * 获取会员列表
 * @param {Object} params - 查询参数
 */
function getMemberList(params) {
  return get('/user/list', params);
}

/**
 * 获取会员详情
 * @param {number} userId - 用户ID
 */
function getMemberDetail(userId) {
  return get(`/user/${userId}`);
}

/**
 * 获取会员订单列表
 * @param {number} userId - 用户ID
 * @param {Object} params - 查询参数
 */
function getMemberOrders(userId, params) {
  return get(`/order/user/${userId}`, params);
}

/**
 * 获取会员卡列表
 * @param {Object} params - 查询参数
 */
function getMemberCardList(params) {
  return get('/member-card/admin/list', params);
}

/**
 * 获取会员卡详情
 * @param {number} cardId - 会员卡ID
 */
function getMemberCardDetail(cardId) {
  return get(`/member-card/admin/${cardId}`);
}

/**
 * 获取交易记录
 * @param {Object} params - 查询参数
 */
function getTransactionList(params) {
  return get('/member-card/admin/transactions', params);
}

/**
 * 获取会员卡列表（别名）
 * @param {Object} params - 查询参数
 */
function getMemberCards(params) {
  return get('/member-card/admin/list', params);
}

/**
 * 获取会员卡统计数据
 */
function getMemberCardStats() {
  return get('/member-card/admin/stats');
}

// ==================== 店铺管理 ====================

/**
 * 获取店铺列表
 * @param {Object} params - 查询参数
 */
function getShopList(params) {
  return get('/shops/list', params);
}

/**
 * 获取店铺详情
 * @param {number} shopId - 店铺ID
 */
function getShopDetail(shopId) {
  return get(`/shops/${shopId}`);
}

/**
 * 获取入驻申请列表
 * @param {Object} params - 查询参数
 */
function getShopApplyList(params) {
  return get('/shops/apply/list', params);
}

/**
 * 审核入驻申请
 * @param {number} applyId - 申请ID
 * @param {boolean} approved - 是否通过
 * @param {string} reason - 原因
 */
function auditShopApply(applyId, approved, reason) {
  return post(`/shops/apply/${applyId}/audit`, { approved, reason });
}

/**
 * 更新店铺状态
 * @param {number} shopId - 店铺ID
 * @param {number} status - 状态
 */
function updateShopStatus(shopId, status) {
  return put(`/shops/${shopId}/status`, { status });
}

// ==================== 商品管理 ====================

/**
 * 获取商品列表
 * @param {Object} params - 查询参数
 */
function getProductList(params) {
  return get('/product/list', params);
}

/**
 * 获取商品详情
 * @param {number} productId - 商品ID
 */
function getProductDetail(productId) {
  return get(`/product/${productId}`);
}

/**
 * 上下架商品
 * @param {number} productId - 商品ID
 * @param {boolean} onSale - 是否上架
 */
function updateProductStatus(productId, onSale) {
  return put(`/product/${productId}/status`, { onSale: onSale ? 1 : 0 });
}

/**
 * 审核商品
 * @param {number} productId - 商品ID
 * @param {boolean} approved - 是否通过
 * @param {string} reason - 原因
 */
function auditProduct(productId, approved, reason) {
  return post(`/product/${productId}/audit`, { approved, reason });
}

// ==================== 营销管理 ====================

/**
 * 获取优惠券列表
 * @param {Object} params - 查询参数
 */
function getCouponList(params) {
  return get('/coupon/list', params);
}

/**
 * 获取优惠券列表（别名）
 * @param {Object} params - 查询参数
 */
function getCoupons(params) {
  return get('/coupon/list', params);
}

/**
 * 获取优惠券统计数据
 */
function getCouponStats() {
  return get('/coupon/stats');
}

/**
 * 获取轮播图列表
 * @param {Object} params - 查询参数
 */
function getBannerList(params) {
  return get('/banner/list', params);
}

// ==================== 系统管理 ====================

/**
 * 获取管理员列表
 * @param {Object} params - 查询参数
 */
function getAdminList(params) {
  return get('/admin/list', params);
}

/**
 * 获取系统设置
 */
function getSystemSettings() {
  return get('/settings');
}

/**
 * 更新系统设置
 * @param {Object} settings - 设置项
 */
function updateSystemSettings(settings) {
  return put('/settings', settings);
}

// 导出所有函数
module.exports = {
  // 数据概览
  getDashboardStats,
  getTodoItems,
  getTrendData,
  getTodayData,
  getDailyReport,
  getMonthlyReport,
  // 订单管理
  getOrderList,
  getOrderDetail,
  shipOrder,
  verifyOrder,
  getRefundList,
  handleRefund,
  getOrderStatistics,
  // 财务管理
  getFinanceOverview,
  getOnlineIncome,
  getOfflineCashier,
  getOfflineRevenue,
  getShopRevenue,
  getShopRevenueDetail,
  // 会员管理
  getMemberList,
  getMemberDetail,
  getMemberOrders,
  getMemberCardList,
  getMemberCardDetail,
  getTransactionList,
  getMemberCards,
  getMemberCardStats,
  // 店铺管理
  getShopList,
  getShopDetail,
  getShopApplyList,
  auditShopApply,
  updateShopStatus,
  // 商品管理
  getProductList,
  getProductDetail,
  updateProductStatus,
  auditProduct,
  // 营销管理
  getCouponList,
  getCoupons,
  getCouponStats,
  getBannerList,
  // 系统管理
  getAdminList,
  getSystemSettings,
  updateSystemSettings
};
