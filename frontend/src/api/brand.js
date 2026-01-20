import request from '@/utils/request'

/**
 * 获取品牌列表
 */
export function getBrandList(params) {
  return request({
    url: '/api/brands/list',
    method: 'get',
    params
  })
}

/**
 * 获取品牌详情
 */
export function getBrandById(id) {
  return request({
    url: `/api/brands/${id}`,
    method: 'get'
  })
}

/**
 * 创建品牌
 */
export function createBrand(data) {
  return request({
    url: '/api/brands',
    method: 'post',
    data
  })
}

/**
 * 更新品牌
 */
export function updateBrand(id, data) {
  return request({
    url: `/api/brands/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除品牌
 */
export function deleteBrand(id) {
  return request({
    url: `/api/brands/${id}`,
    method: 'delete'
  })
}

/**
 * 获取所有启用的品牌
 */
export function getActiveBrands() {
  return request({
    url: '/api/brands/active',
    method: 'get'
  })
}
