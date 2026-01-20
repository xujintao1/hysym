import request from '@/utils/request'

export default {
  // 获取签到配置
  getConfig() {
    return request({
      url: '/sign-in/config',
      method: 'get'
    })
  },

  // 保存签到配置
  saveConfig(data) {
    return request({
      url: '/sign-in/config',
      method: 'post',
      data
    })
  },

  // 获取签到统计
  getStatistics() {
    return request({
      url: '/sign-in/statistics',
      method: 'get'
    })
  },

  // 获取签到记录列表
  getRecords(params) {
    return request({
      url: '/sign-in/records',
      method: 'get',
      params
    })
  }
}
