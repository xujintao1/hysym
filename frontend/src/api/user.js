import request from '@/utils/request'

// ==================== 会员管理API ====================

/**
 * 获取会员统计数据
 */
export function getMemberStatistics() {
  return request({
    url: '/api/member/statistics',
    method: 'get'
  })
}

/**
 * 获取商户用户统计数据
 */
export function getMerchantStatistics() {
  return request({
    url: '/api/member/merchant/statistics',
    method: 'get'
  })
}

/**
 * 获取会员列表（分页）
 */
export function getMemberList(params) {
  return request({
    url: '/api/member/list',
    method: 'get',
    params
  })
}

/**
 * 获取会员详情
 */
export function getMemberDetail(id) {
  return request({
    url: `/api/member/${id}`,
    method: 'get'
  })
}

/**
 * 新增会员
 */
export function createMember(data) {
  return request({
    url: '/api/member',
    method: 'post',
    data
  })
}

/**
 * 更新会员信息
 */
export function updateMember(data) {
  return request({
    url: '/api/member',
    method: 'put',
    data
  })
}

/**
 * 解除商户身份（软删除关联数据）
 */
export function deleteMember(id) {
  return request({
    url: `/api/member/${id}`,
    method: 'delete'
  })
}

/**
 * 获取商户关联数据统计（解除前预览）
 */
export function getMerchantDataStats(id) {
  return request({
    url: `/api/member/${id}/merchant-data-stats`,
    method: 'get'
  })
}

// ==================== 积分管理API ====================

/**
 * 调整会员积分（增加/减少）
 */
export function adjustMemberPoints(data) {
  return request({
    url: '/api/points/adjust',
    method: 'post',
    data
  })
}

/**
 * 扣减积分
 */
export function deductMemberPoints(data) {
  return request({
    url: '/api/points/deduct',
    method: 'post',
    data
  })
}

/**
 * 获取会员积分余额
 */
export function getMemberPointsBalance(userId) {
  return request({
    url: `/api/points/balance/${userId}`,
    method: 'get'
  })
}

/**
 * 获取会员积分明细
 */
export function getMemberPointsRecords(userId, params) {
  return request({
    url: `/api/points/records/${userId}`,
    method: 'get',
    params
  })
}

// ==================== 余额管理API ====================

/**
 * 调整会员余额
 */
export function adjustMemberBalance(id, amount) {
  return request({
    url: `/api/member/${id}/balance`,
    method: 'post',
    params: { amount }
  })
}

// ==================== 优惠券管理API ====================

/**
 * 给会员发放优惠券
 */
export function grantCouponToMember(data) {
  return request({
    url: '/api/user-coupon/grant',
    method: 'post',
    data
  })
}

/**
 * 批量发放优惠券
 */
export function batchGrantCoupon(data) {
  return request({
    url: '/api/user-coupon/batch-grant',
    method: 'post',
    data
  })
}

/**
 * 获取会员的优惠券列表
 */
export function getMemberCoupons(userId, params) {
  return request({
    url: `/api/user-coupon/member/${userId}`,
    method: 'get',
    params
  })
}

// ==================== 订单相关API ====================

/**
 * 获取会员的订单列表
 */
export function getMemberOrders(userId, params) {
  return request({
    url: '/api/order/list',
    method: 'get',
    params: { ...params, userId }
  })
}

// ==================== 地址相关API ====================

/**
 * 获取会员的收货地址列表
 */
export function getMemberAddresses(userId) {
  return request({
    url: `/api/user-address/user/${userId}`,
    method: 'get'
  })
}

// ==================== 统计相关API ====================

/**
 * 获取单个会员的消费统计数据
 */
export function getMemberStats(userId) {
  return request({
    url: `/api/member/${userId}/statistics`,
    method: 'get'
  })
}

/**
 * 获取会员消费趋势
 */
export function getMemberConsumeTrend(userId, params) {
  return request({
    url: `/api/member/${userId}/consume-trend`,
    method: 'get',
    params
  })
}

// ==================== 兼容旧API（保留） ====================

export function getUserList(params) {
  return getMemberList(params)
}

export function getUserDetail(id) {
  return getMemberDetail(id)
}

export function updateUser(data) {
  return updateMember(data)
}

export function deleteUser(id) {
  return deleteMember(id)
}

export function updateUserPoints(id, points) {
  return adjustMemberPoints({ userId: id, points })
}

export function getUserStatistics() {
  return request({
    url: '/api/user/statistics',
    method: 'get'
  })
}
