/**
 * 店铺列表页面
 */
const { getShopList } = require('../../../utils/api');

Page({
  data: { keyword: '', currentStatus: '', shopList: [], page: 1, pageSize: 10, hasMore: true, loading: false },

  onLoad() { this.loadShopList(); },
  onShow() { this.refreshList(); },
  onPullDownRefresh() { this.refreshList().finally(() => dd.stopPullDownRefresh()); },

  async refreshList() {
    this.setData({ page: 1, hasMore: true, shopList: [] });
    await this.loadShopList();
  },

  async loadShopList() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const params = { page: this.data.page, size: this.data.pageSize };
      if (this.data.keyword) params.keyword = this.data.keyword;
      if (this.data.currentStatus) params.status = this.data.currentStatus;
      
      const result = await getShopList(params);
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.shopList, ...records];

      this.setData({
        shopList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (error) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadShopList(); },
  onSearchInput(e) { this.setData({ keyword: e.detail.value }); },
  onSearch() { this.refreshList(); },
  onStatusChange(e) {
    const status = e.currentTarget.dataset.status;
    if (status !== this.data.currentStatus) {
      this.setData({ currentStatus: status });
      this.refreshList();
    }
  },
  viewDetail(e) { dd.navigateTo({ url: `/pages/shop/detail/detail?id=${e.currentTarget.dataset.id}` }); }
});
