/**
 * 钉钉小程序配置文件
 * 注意：正式环境请勿将敏感信息提交到代码仓库
 */

// 钉钉应用配置
const DINGTALK_CONFIG = {
  // 应用AgentId
  agentId: '3987811757',
  // 应用AppKey
  appKey: 'dingfvnp92bs8elpdqq6',
  // 应用AppSecret（建议放在后端，前端不要存储）
  // appSecret: 'nqNv6UZV3PLSRcwUuHIiorrl8JURBGZ02fCcwKi9eqRhhosQX3DsvnCRoFIUQyPE',
  // 企业CorpId
  corpId: 'ding5e8a2836e08643e44ac5d6980864d335'
};

// API服务器配置
const API_CONFIG = {
  // 开发环境 - 使用本机IP，钉钉小程序无法访问localhost
  development: {
    baseUrl: 'http://192.168.16.251:8080/api'
  },
  // 测试环境
  staging: {
    baseUrl: 'https://test-api.your-domain.com/api'
  },
  // 生产环境
  production: {
    baseUrl: 'https://api.your-domain.com/api'
  }
};

// 当前环境（development | staging | production）
const ENV = 'development';

// 是否使用模拟数据（模拟器不支持HTTP请求时设为true）
// 设置为 true 可以在模拟器中测试UI
// 设置为 false 在真机或支持HTTP的环境中使用真实API
// 注意：钉钉模拟器不支持HTTP，只支持HTTPS
const USE_MOCK_DATA = false;

module.exports = {
  DINGTALK_CONFIG,
  API_CONFIG,
  ENV,
  USE_MOCK_DATA,
  // 获取当前环境API地址
  getBaseUrl: () => API_CONFIG[ENV].baseUrl
};
