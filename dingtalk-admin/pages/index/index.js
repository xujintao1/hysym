/**
 * 首页 - 数据概览
 */
const { getDashboardStats, getTodoItems, getShopRevenue } = require('../../utils/api');
const { formatMoney } = require('../../utils/util');

const app = getApp();

Page({
  data: {
    // 用户信息
    userInfo: null,
    // 问候语
    greeting: '',
    // 统计数据
    stats: {
      todaySales: 0,
      todaySalesText: '0.00',  // 预格式化的金额文本
      todayOrders: 0,
      todayMembers: 0,
      activeUsers: 0,
      salesGrowth: 0,
      orderGrowth: 0,
      memberGrowth: 0
    },
    // 待办事项
    todoList: [],
    // 店铺排行
    topShops: [],
    // 是否加载中
    loading: false
  },

  onLoad() {
    this.setGreeting();
    this.loadData();
  },

  onShow() {
    // 每次显示页面时刷新数据
    this.loadData();
  },

  onPullDownRefresh() {
    this.loadData().finally(() => {
      dd.stopPullDownRefresh();
    });
  },

  /**
   * 设置问候语
   */
  setGreeting() {
    const hour = new Date().getHours();
    let greeting = '';
    if (hour < 6) {
      greeting = '凌晨好';
    } else if (hour < 9) {
      greeting = '早上好';
    } else if (hour < 12) {
      greeting = '上午好';
    } else if (hour < 14) {
      greeting = '中午好';
    } else if (hour < 18) {
      greeting = '下午好';
    } else if (hour < 22) {
      greeting = '晚上好';
    } else {
      greeting = '夜深了';
    }
    
    this.setData({
      greeting,
      userInfo: app.globalData.userInfo
    });
  },

  /**
   * 加载所有数据
   */
  async loadData() {
    this.setData({ loading: true });
    
    try {
      await Promise.all([
        this.loadStats(),
        this.loadTodoList(),
        this.loadTopShops()
      ]);
    } catch (error) {
      console.error('加载数据失败:', error);
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 加载统计数据
   * 后端返回格式: { code: 200, data: { totalSales, totalOrders, totalUsers, ... } }
   */
  async loadStats() {
    try {
      const result = await getDashboardStats();
      console.log('Dashboard数据:', result);
      
      // 处理后端返回的数据格式
      const data = result.data || result;
      const todaySales = data.totalSales || 0;
      
      this.setData({
        stats: {
          todaySales: todaySales,
          todaySalesText: formatMoney(todaySales),  // 预格式化金额
          todayOrders: data.totalOrders || 0,
          todayMembers: data.totalUsers || 0,
          activeUsers: data.totalUsers || 0,
          salesGrowth: data.salesGrowth || 0,
          orderGrowth: data.ordersGrowth || 0,
          memberGrowth: data.usersGrowth || 0
        }
      });
    } catch (error) {
      console.error('加载统计数据失败:', error);
      // 网络请求失败时使用模拟数据（模拟器HTTP限制）
      console.log('⚠️ 使用模拟统计数据');
      this.setData({
        stats: {
          todaySales: 12580,
          todaySalesText: '12,580.00',
          todayOrders: 156,
          todayMembers: 2890,
          activeUsers: 428,
          salesGrowth: 15.6,
          orderGrowth: 8.2,
          memberGrowth: 12.3
        }
      });
    }
  },

  /**
   * 加载待办事项
   * 后端返回格式: { code: 200, data: { totalOrders, pendingPayOrders, deliveredOrders, ... } }
   */
  async loadTodoList() {
    try {
      const result = await getTodoItems();
      console.log('待办数据:', result);
      
      // 处理后端返回的数据格式
      const data = result.data || result;
      const todoList = [];
      
      // 待支付订单
      const pendingPay = data.pendingPayOrders || 0;
      if (pendingPay > 0) {
        todoList.push({
          type: 'pay',
          title: '待支付订单',
          count: pendingPay,
          icon: '/assets/icons/pay.png',
          url: '/pages/order/list/list?status=1'
        });
      }
      
      // 待发货/待提货订单
      const pendingShip = data.deliveredOrders || 0;
      if (pendingShip > 0) {
        todoList.push({
          type: 'ship',
          title: '待提货订单',
          count: pendingShip,
          icon: '/assets/icons/ship.png',
          url: '/pages/order/list/list?status=2'
        });
      }
      
      // 已完成订单
      const finished = data.finishedOrders || 0;
      if (finished > 0) {
        todoList.push({
          type: 'finished',
          title: '已完成订单',
          count: finished,
          icon: '/assets/icons/done.png',
          url: '/pages/order/list/list?status=4'
        });
      }
      
      // 总订单数
      const total = data.totalOrders || 0;
      if (total > 0 && todoList.length === 0) {
        todoList.push({
          type: 'all',
          title: '全部订单',
          count: total,
          icon: '/assets/icons/order.png',
          url: '/pages/order/list/list'
        });
      }
      
      this.setData({ todoList });
    } catch (error) {
      console.error('加载待办事项失败:', error);
      // 网络请求失败时使用模拟数据
      console.log('⚠️ 使用模拟待办数据');
      this.setData({
        todoList: [
          { type: 'ship', title: '待发货订单', count: 12, icon: '/assets/icons/ship.png', url: '/pages/order/list/list?status=2' },
          { type: 'pay', title: '待支付订单', count: 5, icon: '/assets/icons/pay.png', url: '/pages/order/list/list?status=1' }
        ]
      });
    }
  },

  /**
   * 加载店铺排行
   * 后端返回格式: { code: 200, data: { shopList, grandTotal, totalOrders, shopCount } }
   */
  async loadTopShops() {
    try {
      const today = this.formatDate(new Date());
      const result = await getShopRevenue({
        startDate: today,
        endDate: today
      });
      
      console.log('店铺营业额数据:', result);
      
      // 处理后端返回的数据格式
      const data = result.data || result;
      const shopList = data.shopList || [];
      
      if (shopList.length > 0) {
        // 按销售额排序取前5
        const topShops = shopList
          .sort((a, b) => (b.actualAmount || 0) - (a.actualAmount || 0))
          .slice(0, 5)
          .map(item => ({
            shopId: item.shopId,
            shopName: item.shopName,
            sales: item.actualAmount || 0,
            orderCount: item.orderCount || 0
          }));
        
        this.setData({ topShops });
      }
    } catch (error) {
      console.error('加载店铺排行失败:', error);
      // 网络请求失败时使用模拟数据
      console.log('⚠️ 使用模拟店铺数据');
      this.setData({
        topShops: [
          { shopId: 1, shopName: '时尚服饰店', sales: 8560, orderCount: 42 },
          { shopId: 2, shopName: '数码电子城', sales: 6890, orderCount: 28 },
          { shopId: 3, shopName: '家居生活馆', sales: 4520, orderCount: 35 },
          { shopId: 4, shopName: '美妆护肤店', sales: 3680, orderCount: 22 },
          { shopId: 5, shopName: '运动户外店', sales: 2890, orderCount: 18 }
        ]
      });
    }
  },

  /**
   * 刷新待办
   */
  refreshTodo() {
    this.loadTodoList();
  },

  /**
   * 待办点击
   */
  onTodoTap(e) {
    const { url } = e.currentTarget.dataset;
    if (url) {
      dd.navigateTo({ url });
    }
  },

  /**
   * 扫码核销
   */
  onScanTap() {
    dd.scan({
      type: 'qr',
      success: (res) => {
        const code = res.code;
        console.log('扫码结果:', code);
        
        // 判断二维码类型
        if (code.startsWith('PICKUP_')) {
          // 订单取货码
          this.verifyPickup(code);
        } else if (code.startsWith('MC_')) {
          // 会员卡
          dd.navigateTo({
            url: `/pages/member/detail/detail?cardNo=${code}`
          });
        } else if (code.startsWith('ACT')) {
          // 活动券码
          this.verifyActivity(code);
        } else {
          dd.alert({
            title: '提示',
            content: '无法识别的二维码',
            buttonText: '确定'
          });
        }
      },
      fail: (err) => {
        console.log('扫码取消或失败:', err);
      }
    });
  },

  /**
   * 核销活动券码
   */
  async verifyActivity(voucherCode) {
    try {
      dd.showLoading({ content: '核销中...' });
      const { request } = require('../../utils/api');
      
      const result = await request({
        url: `/api/activity/verify/${voucherCode}`,
        method: 'POST'
      });
      
      dd.hideLoading();
      
      // 显示核销成功信息
      dd.alert({
        title: '核销成功',
        content: `活动：${result.activityTitle}\n用户ID：${result.userId}\n积分：${result.pointsDeducted}`,
        buttonText: '确定'
      });
      
    } catch (error) {
      dd.hideLoading();
      dd.alert({
        title: '核销失败',
        content: error.message || '核销失败，请重试',
        buttonText: '确定'
      });
    }
  },

  /**
   * 核销订单
   */
  async verifyPickup(code) {
    try {
      dd.showLoading({ content: '核销中...' });
      const { verifyOrder } = require('../../utils/api');
      await verifyOrder(code);
      dd.hideLoading();
      dd.showToast({ content: '核销成功', type: 'success' });
      // 刷新待办
      this.loadTodoList();
    } catch (error) {
      dd.hideLoading();
      dd.alert({
        title: '核销失败',
        content: error.message,
        buttonText: '确定'
      });
    }
  },

  /**
   * 页面跳转
   */
  navigateTo(e) {
    const { url } = e.currentTarget.dataset;
    if (url) {
      dd.navigateTo({ url });
    }
  },

  /**
   * 格式化日期
   */
  formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  /**
   * 格式化金额（供模板使用）
   */
  formatMoney(amount) {
    return formatMoney(amount);
  }
});
