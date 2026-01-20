import request from '@/utils/request'

export default {
  // 获取促销活动列表
  getList(params) {
    return request({
      url: '/promotion/list',
      method: 'get',
      params
    })
  },

  // 创建促销活动
  create(data) {
    return request({
      url: '/promotion',
      method: 'post',
      data
    })
  },

  // 更新促销活动
  update(id, data) {
    return request({
      url: `/promotion/${id}`,
      method: 'put',
      data
    })
  },

  // 删除促销活动
  delete(id) {
    return request({
      url: `/promotion/${id}`,
      method: 'delete'
    })
  },

  // 更新状态
  updateStatus(id, status) {
    return request({
      url: `/promotion/${id}/status`,
      method: 'put',
      data: { status }
    })
  }
}
