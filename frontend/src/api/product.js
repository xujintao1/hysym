import request from '@/utils/request'

// 商品管理API
export function getProductList(params) {
  return request({
    url: '/api/product/list',
    method: 'get',
    params
  })
}

export function getProductById(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'get'
  })
}

export function createProduct(data) {
  return request({
    url: '/api/product',
    method: 'post',
    data
  })
}

export function updateProduct(data) {
  return request({
    url: '/api/product',
    method: 'put',
    data
  })
}

export function deleteProduct(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'delete'
  })
}

export function updateProductStock(id, quantity) {
  return request({
    url: `/api/product/${id}/stock`,
    method: 'post',
    params: { quantity }
  })
}

export function onlineProduct(id) {
  return request({
    url: `/api/product/${id}/online`,
    method: 'post'
  })
}

export function offlineProduct(id) {
  return request({
    url: `/api/product/${id}/offline`,
    method: 'post'
  })
}

export function getRecommendProducts(params) {
  return request({
    url: '/api/product/recommend',
    method: 'get',
    params
  })
}

/**
 * 审核商品
 * @param {number} id - 商品ID
 * @param {object} data - { auditStatus: 0|1|2, auditRemark: string }
 */
export function auditProduct(id, data) {
  return request({
    url: `/api/product/${id}/audit`,
    method: 'post',
    data
  })
}

/**
 * 获取待审核商品列表
 */
export function getPendingAuditProducts(params) {
  return request({
    url: '/api/product/audit/pending',
    method: 'get',
    params
  })
}
