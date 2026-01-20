import request from '@/utils/request'

// 商户报修API
export function getRepairList(params) {
  return request({
    url: '/api/merchant/repair/admin/list',
    method: 'get',
    params
  })
}

export function getRepairDetail(id) {
  return request({
    url: `/api/merchant/repair/${id}`,
    method: 'get'
  })
}

export function handleRepair(data) {
  return request({
    url: '/api/merchant/repair/admin/handle',
    method: 'post',
    data
  })
}

export function deleteRepair(id) {
  return request({
    url: `/api/merchant/repair/${id}`,
    method: 'delete'
  })
}

// 商户建议API
export function getSuggestionList(params) {
  return request({
    url: '/api/merchant/suggestion/admin/list',
    method: 'get',
    params
  })
}

export function getSuggestionDetail(id) {
  return request({
    url: `/api/merchant/suggestion/${id}`,
    method: 'get'
  })
}

export function handleSuggestion(data) {
  return request({
    url: '/api/merchant/suggestion/admin/handle',
    method: 'post',
    data
  })
}

export function deleteSuggestion(id) {
  return request({
    url: `/api/merchant/suggestion/${id}`,
    method: 'delete'
  })
}
