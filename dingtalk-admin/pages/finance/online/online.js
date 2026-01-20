/**
 * 线上收入明细页面
 */
const { getOnlineIncome } = require('../../../utils/api');
const { formatMoney, formatDate } = require('../../../utils/util');

Page({
  data: {
    startDate: '', endDate: '', records: [], totalAmount: 0, orderCount: 0, avgAmount: 0,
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
    this.setData({ page: 1, hasMore: true, records: [] });
    await this.loadData();
  },

  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const result = await getOnlineIncome({
        startDate: this.data.startDate, endDate: this.data.endDate,
        page: this.data.page, size: this.data.pageSize
      });
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.records, ...records];
      
      this.setData({
        records: newList,
        totalAmount: result.totalAmount || 0,
        orderCount: result.orderCount || 0,
        avgAmount: result.orderCount ? (result.totalAmount / result.orderCount) : 0,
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
