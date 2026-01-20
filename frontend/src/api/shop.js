import request from '@/utils/request'

/**
 * 获取店铺列表（分页）
 */
export function getShopList(params) {
  return request({
    url: '/api/shops/list',
    method: 'get',
    params
  })
}

/**
 * 获取所有店铺（用于下拉选择）
 */
export function getAllShops() {
  return request({
    url: '/api/shops/all',
    method: 'get'
  })
}

/**
 * 获取店铺详情
 */
export function getShopById(id) {
  return request({
    url: `/api/shops/${id}`,
    method: 'get'
  })
}

/**
 * 创建店铺
 */
export function createShop(data) {
  return request({
    url: '/api/shops',
    method: 'post',
    data
  })
}

/**
 * 更新店铺
 */
export function updateShop(data) {
  return request({
    url: '/api/shops',
    method: 'put',
    data
  })
}

/**
 * 删除店铺
 */
export function deleteShop(id) {
  return request({
    url: `/api/shops/${id}`,
    method: 'delete'
  })
}

/**
 * 获取待审核店铺列表
 */
export function getPendingAuditList(params) {
  return request({
    url: '/api/admin/shops/pending-audit',
    method: 'get',
    params
  })
}

/**
 * 获取店铺详情（含待审核变更）
 */
export function getShopDetail(shopId) {
  return request({
    url: `/api/admin/shops/${shopId}/detail`,
    method: 'get'
  })
}

/**
 * 审核店铺
 */
export function auditShop(data) {
  return request({
    url: '/api/admin/shops/audit',
    method: 'post',
    data
  })
}

/**
 * 获取审核统计
 */
export function getAuditStats() {
  return request({
    url: '/api/admin/shops/audit-stats',
    method: 'get'
  })
}

/**
 * 更新店铺状态
 */
export function updateShopStatus(shopId, status) {
  return request({
    url: `/api/admin/shops/${shopId}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 批量导入商户
 * @param {Array} shops 商户数据列表
 */
export function batchImportShops(shops) {
  return request({
    url: '/api/admin/shops/batch-import',
    method: 'post',
    data: shops
  })
}

/**
 * 获取待认领店铺列表
 */
export function getUnclaimedShops() {
  return request({
    url: '/api/admin/shops/unclaimed',
    method: 'get'
  })
}

/**
 * 手动绑定店铺到用户
 */
export function bindShopToUser(shopId, userId) {
  return request({
    url: `/api/admin/shops/${shopId}/bind-user/${userId}`,
    method: 'post'
  })
}
