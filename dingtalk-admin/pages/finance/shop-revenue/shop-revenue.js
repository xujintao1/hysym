/**
 * 店铺营业额页面
 */
const { getShopRevenue } = require('../../../utils/api');
const { formatMoney, formatDate } = require('../../../utils/util');

Page({
  data: {
    startDate: '', endDate: '', shopList: [], totalRevenue: 0, shopCount: 0,
    page: 1, pageSize: 20, hasMore: true, loading: false
  },

  onLoad() {
    const today = formatDate(new Date());
    const weekAgo = formatDate(new Date(Date.now() - 7 * 24 * 60 * 60 * 1000));
    this.setData({ startDate: weekAgo, endDate: today });
    this.loadData();
  },

  onPullDownRefresh() { this.refreshData().finally(() => dd.stopPullDownRefresh()); },

  async refreshData() {
    this.setData({ page: 1, hasMore: true, shopList: [] });
    await this.loadData();
  },

  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const result = await getShopRevenue({
        startDate: this.data.startDate, endDate: this.data.endDate,
        page: this.data.page, size: this.data.pageSize
      });
      const shops = result.records || [];
      const newList = this.data.page === 1 ? shops : [...this.data.shopList, ...shops];
      
      this.setData({
        shopList: newList,
        totalRevenue: result.totalRevenue || 0,
        shopCount: result.shopCount || 0,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (e) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadData(); },
  onStartDateChange(e) { this.setData({ startDate: e.detail.value }); this.refreshData(); },
  onEndDateChange(e) { this.setData({ endDate: e.detail.value }); this.refreshData(); },
  formatMoney(v) { return formatMoney(v); }
});
