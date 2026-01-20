/**
 * 会员卡管理页面
 */
const { getMemberCards, getMemberCardStats } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');

Page({
  data: {
    currentTab: 'all',
    cardList: [],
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
      const stats = await getMemberCardStats();
      this.setData({ stats: stats || {} });
    } catch (e) {
      console.error('加载统计失败:', e);
    }
  },

  async refreshData() {
    this.setData({ page: 1, hasMore: true, cardList: [] });
    await this.loadData();
  },

  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const result = await getMemberCards({
        status: this.data.currentTab === 'all' ? null : (this.data.currentTab === 'active' ? 1 : 0),
        page: this.data.page, size: this.data.pageSize
      });
      const cards = result.records || [];
      const newList = this.data.page === 1 ? cards : [...this.data.cardList, ...cards];
      
      this.setData({
        cardList: newList,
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

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadData(); },
  formatMoney(v) { return formatMoney(v); }
});
