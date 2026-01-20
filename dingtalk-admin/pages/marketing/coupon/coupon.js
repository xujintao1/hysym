/**
 * 优惠券管理页面
 */
const { getCoupons, getCouponStats } = require('../../../utils/api');

Page({
  data: {
    currentTab: 'all',
    couponList: [],
    stats: {},
    page: 1, pageSize: 20, hasMore: true, loading: false
  },

  onLoad() {
    this.loadStats();
    this.loadData();
  },

  onPullDownRefresh() {
    this.refreshData().finally(() => dd.stopPullDownRefresh());
  },

  async loadStats() {
    try {
      const stats = await getCouponStats();
      this.setData({ stats: stats || {} });
    } catch (e) {
      console.error('加载统计失败:', e);
    }
  },

  async refreshData() {
    this.setData({ page: 1, hasMore: true, couponList: [] });
    await this.loadData();
  },

  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const status = this.data.currentTab === 'all' ? null : (this.data.currentTab === 'active' ? 1 : 0);
      const result = await getCoupons({
        status,
        page: this.data.page, size: this.data.pageSize
      });
      const coupons = result.records || [];
      const newList = this.data.page === 1 ? coupons : [...this.data.couponList, ...coupons];
      
      this.setData({
        couponList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (e) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    if (tab !== this.data.currentTab) {
      this.setData({ currentTab: tab });
      this.refreshData();
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadData(); }
});
