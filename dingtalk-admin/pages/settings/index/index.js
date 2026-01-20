/**
 * 设置页面（我的）
 */
const app = getApp();

Page({
  data: {
    // 用户信息
    userInfo: null,
    // 待审核数量
    pendingShopAudit: 0,
    pendingRefund: 0,
    // 缓存大小
    cacheSize: '0KB',
    // 版本号
    version: '1.0.0'
  },

  onLoad() {
    this.loadUserInfo();
    this.loadPendingCount();
    this.calculateCache();
  },

  onShow() {
    this.loadUserInfo();
    this.loadPendingCount();
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    this.setData({
      userInfo: app.globalData.userInfo || {}
    });
  },

  /**
   * 加载待处理数量
   */
  async loadPendingCount() {
    try {
      const { getTodoItems } = require('../../../utils/api');
      const result = await getTodoItems();
      this.setData({
        pendingShopAudit: result.pendingAudit || 0,
        pendingRefund: result.pendingRefund || 0
      });
    } catch (error) {
      console.error('加载待办数量失败:', error);
    }
  },

  /**
   * 计算缓存大小
   */
  calculateCache() {
    try {
      const info = dd.getStorageInfoSync();
      const size = info.currentSize || 0;
      let cacheSize = '0KB';
      
      if (size >= 1024) {
        cacheSize = (size / 1024).toFixed(2) + 'MB';
      } else {
        cacheSize = size + 'KB';
      }
      
      this.setData({ cacheSize });
    } catch (error) {
      console.error('获取缓存信息失败:', error);
    }
  },

  /**
   * 清除缓存
   */
  async clearCache() {
    const confirm = await new Promise(resolve => {
      dd.confirm({
        title: '清除缓存',
        content: '确定要清除所有缓存数据吗？',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        success: (res) => resolve(res.confirm)
      });
    });

    if (!confirm) return;

    try {
      // 保存登录信息
      const token = dd.getStorageSync({ key: 'token' }).data;
      const userInfo = dd.getStorageSync({ key: 'userInfo' }).data;
      
      // 清除所有缓存
      dd.clearStorageSync();
      
      // 恢复登录信息
      if (token) {
        dd.setStorageSync({ key: 'token', data: token });
      }
      if (userInfo) {
        dd.setStorageSync({ key: 'userInfo', data: userInfo });
      }
      
      this.calculateCache();
      dd.showToast({ content: '缓存已清除', type: 'success' });
    } catch (error) {
      console.error('清除缓存失败:', error);
      dd.showToast({ content: '清除失败', type: 'fail' });
    }
  },

  /**
   * 显示关于
   */
  showAbout() {
    dd.alert({
      title: '商贸城会员管理系统',
      content: '钉钉小程序管理端\n版本：1.0.0\n\n提供订单管理、财务统计、会员管理、店铺管理等功能。',
      buttonText: '确定'
    });
  },

  /**
   * 退出登录
   */
  async logout() {
    const confirm = await new Promise(resolve => {
      dd.confirm({
        title: '退出登录',
        content: '确定要退出当前账号吗？',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        success: (res) => resolve(res.confirm)
      });
    });

    if (!confirm) return;

    app.logout();
  },

  /**
   * 页面跳转
   */
  navigateTo(e) {
    const { url } = e.currentTarget.dataset;
    if (url) {
      dd.navigateTo({ url });
    }
  }
});
