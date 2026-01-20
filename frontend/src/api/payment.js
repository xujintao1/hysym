import request from '@/utils/request'

export default {
  // 获取支付记录列表
  getList(params) {
    return request({
      url: '/payment/list',
      method: 'get',
      params
    })
  },

  // 获取支付统计
  getStatistics() {
    return request({
      url: '/payment/statistics',
      method: 'get'
    })
  },

  // 发起退款
  refund(id) {
    return request({
      url: `/payment/${id}/refund`,
      method: 'post'
    })
  },

  // 获取支付配置
  getConfig() {
    return request({
      url: '/payment/config',
      method: 'get'
    })
  },

  // 保存微信支付配置
  saveWechatConfig(data) {
    return request({
      url: '/payment/config/wechat',
      method: 'post',
      data
    })
  },

  // 保存支付宝配置
  saveAlipayConfig(data) {
    return request({
      url: '/payment/config/alipay',
      method: 'post',
      data
    })
  },

  // 保存通用配置
  saveCommonConfig(data) {
    return request({
      url: '/payment/config/common',
      method: 'post',
      data
    })
  },

  // 测试微信支付连接
  testWechat(data) {
    return request({
      url: '/payment/config/wechat/test',
      method: 'post',
      data
    })
  },

  // 测试支付宝连接
  testAlipay(data) {
    return request({
      url: '/payment/config/alipay/test',
      method: 'post',
      data
    })
  }
}
