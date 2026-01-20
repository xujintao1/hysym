/**
 * 会员列表页面
 */
const { getMemberList } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');

Page({
  data: { keyword: '', memberList: [], page: 1, pageSize: 10, hasMore: true, loading: false },

  onLoad() { this.loadMemberList(); },
  onShow() { this.refreshList(); },
  onPullDownRefresh() { this.refreshList().finally(() => dd.stopPullDownRefresh()); },

  async refreshList() {
    this.setData({ page: 1, hasMore: true, memberList: [] });
    await this.loadMemberList();
  },

  async loadMemberList() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const params = { page: this.data.page, size: this.data.pageSize };
      if (this.data.keyword) params.keyword = this.data.keyword;
      
      const result = await getMemberList(params);
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.memberList, ...records];

      this.setData({
        memberList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (error) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadMemberList(); },
  onSearchInput(e) { this.setData({ keyword: e.detail.value }); },
  onSearch() { this.refreshList(); },
  viewDetail(e) { dd.navigateTo({ url: `/pages/member/detail/detail?id=${e.currentTarget.dataset.id}` }); },
  formatMoney(amount) { return formatMoney(amount); }
});
