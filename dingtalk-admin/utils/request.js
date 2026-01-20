/**
 * 网络请求封装
 */

const { getBaseUrl } = require('./config');

/**
 * 发送HTTP请求
 * @param {Object} options - 请求配置
 * @param {string} options.url - 请求地址（相对路径）
 * @param {string} options.method - 请求方法
 * @param {Object} options.data - 请求数据
 * @param {Object} options.header - 请求头
 * @param {boolean} options.showLoading - 是否显示加载提示
 * @param {boolean} options.showError - 是否显示错误提示
 */
function request(options) {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    showLoading = false,
    showError = true
  } = options;

  return new Promise((resolve, reject) => {
    // 延迟获取app实例，避免模块加载时App未初始化
    const app = getApp();
    
    if (showLoading) {
      dd.showLoading({ content: '加载中...' });
    }

    // 构建完整URL - 优先使用config，兼容app.globalData
    const baseUrl = (app && app.globalData && app.globalData.baseUrl) || getBaseUrl();
    const fullUrl = url.startsWith('http') ? url : `${baseUrl}${url}`;

    // 构建请求头
    const headers = {
      'Content-Type': 'application/json',
      ...header
    };

    // 添加认证Token
    if (app && app.globalData && app.globalData.token) {
      headers['Authorization'] = `Bearer ${app.globalData.token}`;
    }

    console.log('🚀 发送请求:', fullUrl);
    
    // 设置超时计时器
    let timeoutId = setTimeout(() => {
      console.error('⏰ 请求超时:', fullUrl);
      reject(new Error('HTTP请求超时'));
    }, 10000); // 10秒超时
    
    dd.httpRequest({
      url: fullUrl,
      method: method.toUpperCase(),
      data: data,
      headers: headers,
      dataType: 'json',
      timeout: 10000,
      success: (res) => {
        clearTimeout(timeoutId);
        if (showLoading) {
          dd.hideLoading();
        }

        console.log('✅ 请求成功:', fullUrl, res);
        const { status, data: responseData } = res;

        // HTTP状态码判断
        if (status >= 200 && status < 300) {
          // 业务状态码判断 - 兼容多种返回格式
          if (responseData && (responseData.code === 200 || responseData.code === 0 || responseData.success === true)) {
            const result = responseData.data !== undefined ? responseData.data : responseData;
            console.log('📦 返回数据:', result);
            resolve(result);
          } else if (responseData && responseData.code === 401) {
            // Token过期，重新登录
            if (app && app.dingtalkAuth) {
              app.dingtalkAuth();
            }
            reject(new Error('登录已过期，请重新登录'));
          } else if (responseData) {
            // 即使没有code字段，如果有数据也返回
            console.log('📦 直接返回数据:', responseData);
            resolve(responseData);
          } else {
            const errorMsg = (responseData && (responseData.message || responseData.msg)) || '请求失败';
            if (showError) {
              dd.showToast({ content: errorMsg, type: 'fail' });
            }
            reject(new Error(errorMsg));
          }
        } else if (status === 401) {
          if (app && app.dingtalkAuth) {
            app.dingtalkAuth();
          }
          reject(new Error('登录已过期'));
        } else {
          const errorMsg = `请求失败(${status})`;
          if (showError) {
            dd.showToast({ content: errorMsg, type: 'fail' });
          }
          reject(new Error(errorMsg));
        }
      },
      fail: (err) => {
        clearTimeout(timeoutId);
        if (showLoading) {
          dd.hideLoading();
        }
        console.error('❌ 请求失败:', fullUrl, err);
        console.error('错误详情:', JSON.stringify(err));
        
        // 检查是否是HTTP不安全错误
        let errorMsg = '网络请求失败';
        if (err && err.errorMessage) {
          errorMsg = err.errorMessage;
        }
        if (err && err.error === 19) {
          errorMsg = 'HTTP请求被拒绝，模拟器需要HTTPS';
        }
        
        if (showError) {
          dd.showToast({ content: errorMsg, type: 'fail' });
        }
        reject(new Error(errorMsg));
      }
    });
  });
}

/**
 * GET请求
 */
function get(url, params = {}, options = {}) {
  // 将params转换为查询字符串
  const queryString = Object.keys(params)
    .filter(key => params[key] !== undefined && params[key] !== null && params[key] !== '')
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&');

  const fullUrl = queryString ? `${url}?${queryString}` : url;

  return request({
    url: fullUrl,
    method: 'GET',
    ...options
  });
}

/**
 * POST请求
 */
function post(url, data = {}, options = {}) {
  return request({
    url,
    method: 'POST',
    data,
    ...options
  });
}

/**
 * PUT请求
 */
function put(url, data = {}, options = {}) {
  return request({
    url,
    method: 'PUT',
    data,
    ...options
  });
}

/**
 * DELETE请求
 */
function del(url, data = {}, options = {}) {
  return request({
    url,
    method: 'DELETE',
    data,
    ...options
  });
}

module.exports = {
  request,
  get,
  post,
  put,
  del
};
