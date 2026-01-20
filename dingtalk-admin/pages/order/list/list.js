/**
 * 订单列表页面
 */
const { getOrderList, shipOrder } = require('../../../utils/api');
const { formatMoney, formatDate, getOrderStatusText, getOrderStatusType } = require('../../../utils/util');
const apiShipOrder = shipOrder;

Page({
  data: {
    // 搜索关键词
    keyword: '',
    // 当前状态
    currentStatus: '',
    // 状态Tab
    statusTabs: [
      { label: '全部', value: '', count: 0 },
      { label: '待支付', value: '1', count: 0 },
      { label: '待发货', value: '2', count: 0 },
      { label: '已发货', value: '3', count: 0 },
      { label: '已完成', value: '4', count: 0 },
      { label: '已取消', value: '5', count: 0 }
    ],
    // 订单列表
    orderList: [],
    // 分页
    page: 1,
    pageSize: 10,
    hasMore: true,
    // 加载状态
    loading: false
  },

  onLoad(options) {
    // 从参数获取初始状态
    if (options.status) {
      this.setData({ currentStatus: options.status });
    }
    this.loadOrderList();
  },

  onShow() {
    // 刷新订单列表
    this.refreshList();
  },

  onPullDownRefresh() {
    this.refreshList().finally(() => {
      dd.stopPullDownRefresh();
    });
  },

  /**
   * 刷新列表
   */
  async refreshList() {
    this.setData({
      page: 1,
      hasMore: true,
      orderList: []
    });
    await this.loadOrderList();
  },

  /**
   * 加载订单列表
   */
  async loadOrderList() {
    if (this.data.loading || !this.data.hasMore) return;

    this.setData({ loading: true });

    try {
      const params = {
        current: this.data.page,
        size: this.data.pageSize
      };

      if (this.data.currentStatus) {
        params.orderStatus = parseInt(this.data.currentStatus);
      }

      if (this.data.keyword) {
        params.orderNo = this.data.keyword;
      }

      const result = await getOrderList(params);
      console.log('订单列表:', result);
      
      // 处理后端返回的数据格式 { code: 200, data: { records, total, ... } }
      const data = result.data || result;
      const records = data.records || data.list || (Array.isArray(data) ? data : []);
      const total = data.total || records.length;
      
      const newList = this.data.page === 1 ? records : [...this.data.orderList, ...records];
      const hasMore = newList.length < total;

      this.setData({
        orderList: newList,
        hasMore,
        page: this.data.page + 1
      });
    } catch (error) {
      console.error('加载订单列表失败:', error);
      // 网络请求失败时使用模拟数据
      console.log('⚠️ 使用模拟订单数据');
      this.setData({
        orderList: [
          { id: 1, orderNo: 'ORD202412090001', totalAmount: 299.00, orderStatus: 2, statusText: '待发货', createTime: '2025-12-09 10:30:00', userName: '张三' },
          { id: 2, orderNo: 'ORD202412090002', totalAmount: 158.00, orderStatus: 4, statusText: '已完成', createTime: '2025-12-09 09:15:00', userName: '李四' },
          { id: 3, orderNo: 'ORD202412090003', totalAmount: 520.00, orderStatus: 1, statusText: '待支付', createTime: '2025-12-09 08:45:00', userName: '王五' }
        ],
        hasMore: false
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadOrderList();
    }
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  /**
   * 执行搜索
   */
  onSearch() {
    this.refreshList();
  },

  /**
   * 清除搜索
   */
  clearSearch() {
    this.setData({ keyword: '' });
    this.refreshList();
  },

  /**
   * 切换状态
   */
  onStatusChange(e) {
    const value = e.currentTarget.dataset.value;
    if (value !== this.data.currentStatus) {
      this.setData({ currentStatus: value });
      this.refreshList();
    }
  },

  /**
   * 查看订单详情
   */
  viewOrderDetail(e) {
    const id = e.currentTarget.dataset.id;
    dd.navigateTo({
      url: `/pages/order/detail/detail?id=${id}`
    });
  },

  /**
   * 确认发货
   */
  async shipOrder(e) {
    const id = e.currentTarget.dataset.id;
    
    const confirm = await new Promise(resolve => {
      dd.confirm({
        title: '确认发货',
        content: '确定要发货这个订单吗？',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        success: (res) => resolve(res.confirm)
      });
    });

    if (!confirm) return;

    try {
      dd.showLoading({ content: '处理中...' });
      await apiShipOrder(id);
      dd.hideLoading();
      dd.showToast({ content: '发货成功', type: 'success' });
      this.refreshList();
    } catch (error) {
      dd.hideLoading();
      dd.showToast({ content: error.message || '发货失败', type: 'fail' });
    }
  },

  /**
   * 格式化金额
   */
  formatMoney(amount) {
    return formatMoney(amount);
  },

  /**
   * 格式化时间
   */
  formatTime(time) {
    return formatDate(time, 'MM-dd HH:mm');
  },

  /**
   * 获取状态文本
   */
  getStatusText(status) {
    return getOrderStatusText(status);
  },

  /**
   * 获取状态类型
   */
  getStatusType(status) {
    return getOrderStatusType(status);
  }
});
