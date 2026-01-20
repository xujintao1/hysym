/**
 * 商贸城会员系统 - 钉钉小程序管理端
 * 入口文件
 */
const { dingtalkLogin, checkLoginStatus } = require('./utils/auth');
const { DINGTALK_CONFIG, getBaseUrl } = require('./utils/config');

App({
  globalData: {
    // 用户信息
    userInfo: null,
    // 登录Token
    token: null,
    // API基础地址（开发时可改成实际后端地址）
    baseUrl: getBaseUrl(),
    // 钉钉配置
    dingtalkConfig: DINGTALK_CONFIG,
    // 是否已登录
    isLoggedIn: false,
    // 钉钉用户ID
    dingtalkUserId: null,
    // 权限列表
    permissions: []
  },

  onLaunch() {
    console.log('商贸城管理端启动');
    
    // 检查登录状态
    this.checkLogin();
  },

  /**
   * 检查登录状态
   */
  async checkLogin() {
    try {
      const token = dd.getStorageSync({ key: 'token' }).data;
      
      if (token) {
        // 验证Token有效性
        const isValid = await checkLoginStatus(token);
        if (isValid) {
          this.globalData.token = token;
          this.globalData.isLoggedIn = true;
          this.globalData.userInfo = dd.getStorageSync({ key: 'userInfo' }).data;
          return;
        }
      }
      
      // Token无效或不存在，执行钉钉免登
      await this.dingtalkAuth();
    } catch (error) {
      console.error('检查登录状态失败:', error);
      await this.dingtalkAuth();
    }
  },

  /**
   * 钉钉免登授权
   */
  async dingtalkAuth() {
    try {
      dd.showLoading({ content: '登录中...' });
      
      // 获取免登授权码 - 必须传corpId
      let authResult;
      try {
        authResult = await new Promise((resolve, reject) => {
          dd.getAuthCode({
            corpId: DINGTALK_CONFIG.corpId,
            success: (res) => resolve(res),
            fail: (err) => reject(err)
          });
        });
      } catch (authError) {
        // 模拟器环境不支持getAuthCode，使用模拟登录
        console.log('getAuthCode失败，使用模拟登录:', authError);
        dd.hideLoading();
        this.globalData.isLoggedIn = true;
        this.globalData.userInfo = {
          userId: 'test_user',
          nickname: '测试管理员',
          avatar: ''
        };
        this.globalData.token = 'mock_token_for_dev';
        console.log('模拟登录成功');
        return;
      }
      
      console.log('获取授权码成功:', authResult.authCode);
      
      // 调用后端接口换取用户信息
      const loginResult = await dingtalkLogin(authResult.authCode);
      
      if (loginResult.success) {
        // 保存登录信息
        this.globalData.token = loginResult.token;
        this.globalData.userInfo = loginResult.userInfo;
        this.globalData.isLoggedIn = true;
        this.globalData.dingtalkUserId = loginResult.dingtalkUserId;
        this.globalData.permissions = loginResult.permissions || [];
        
        // 持久化存储
        dd.setStorageSync({
          key: 'token',
          data: loginResult.token
        });
        dd.setStorageSync({
          key: 'userInfo',
          data: loginResult.userInfo
        });
        
        dd.hideLoading();
        dd.showToast({ content: '登录成功', type: 'success' });
      } else {
        throw new Error(loginResult.message || '登录失败');
      }
    } catch (error) {
      dd.hideLoading();
      console.error('钉钉授权失败:', error);
      dd.alert({
        title: '登录失败',
        content: error.message || '请检查网络连接后重试',
        buttonText: '确定'
      });
    }
  },

  /**
   * 退出登录
   */
  logout() {
    this.globalData.token = null;
    this.globalData.userInfo = null;
    this.globalData.isLoggedIn = false;
    
    dd.removeStorageSync({ key: 'token' });
    dd.removeStorageSync({ key: 'userInfo' });
    
    // 重新登录
    this.dingtalkAuth();
  },

  /**
   * 检查权限
   */
  hasPermission(permission) {
    return this.globalData.permissions.includes(permission) || 
           this.globalData.permissions.includes('*');
  }
});
