/**
 * 钉钉认证模块
 */

const { post, get } = require('./request');

/**
 * 钉钉免登登录
 * @param {string} authCode - 钉钉授权码
 */
async function dingtalkLogin(authCode) {
  try {
    const result = await post('/dingtalk/login', {
      authCode: authCode
    }, { showError: false });

    return {
      success: true,
      token: result.token,
      userInfo: result.userInfo,
      dingtalkUserId: result.dingtalkUserId,
      permissions: result.permissions || []
    };
  } catch (error) {
    console.error('钉钉登录失败:', error);
    return {
      success: false,
      message: error.message
    };
  }
}

/**
 * 检查登录状态
 * @param {string} token - JWT Token
 */
async function checkLoginStatus(token) {
  try {
    await get('/dingtalk/check-login', {}, {
      showError: false,
      header: {
        'Authorization': `Bearer ${token}`
      }
    });
    return true;
  } catch (error) {
    console.error('Token验证失败:', error);
    return false;
  }
}

/**
 * 获取当前用户信息
 */
async function getUserInfo() {
  try {
    return await get('/dingtalk/user-info');
  } catch (error) {
    console.error('获取用户信息失败:', error);
    return null;
  }
}

/**
 * 刷新Token
 */
async function refreshToken() {
  const app = getApp();
  try {
    const result = await post('/dingtalk/refresh-token');
    if (result.token) {
      app.globalData.token = result.token;
      dd.setStorageSync({ key: 'token', data: result.token });
      return true;
    }
    return false;
  } catch (error) {
    console.error('刷新Token失败:', error);
    return false;
  }
}

module.exports = {
  dingtalkLogin,
  checkLoginStatus,
  getUserInfo,
  refreshToken
};
