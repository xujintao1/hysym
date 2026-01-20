/**
 * 退款处理页面
 */
const { getRefundList, handleRefund } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');

Page({
  data: {
    currentStatus: '0',
    refundList: [],
    pendingCount: 0,
    page: 1,
    pageSize: 10,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadRefundList();
  },

  onShow() {
    this.refreshList();
  },

  onPullDownRefresh() {
    this.refreshList().finally(() => dd.stopPullDownRefresh());
  },

  async refreshList() {
    this.setData({ page: 1, hasMore: true, refundList: [] });
    await this.loadRefundList();
  },

  async loadRefundList() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const params = { page: this.data.page, size: this.data.pageSize };
      if (this.data.currentStatus !== '') params.status = this.data.currentStatus;
      
      const result = await getRefundList(params);
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.refundList, ...records];
      
      // 统计待处理数量
      if (this.data.currentStatus === '' || this.data.currentStatus === '0') {
        const pending = records.filter(r => r.status === 0).length;
        this.setData({ pendingCount: pending });
      }

      this.setData({
        refundList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (error) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() {
    if (this.data.hasMore && !this.data.loading) this.loadRefundList();
  },

  onStatusChange(e) {
    const status = e.currentTarget.dataset.status;
    if (status !== this.data.currentStatus) {
      this.setData({ currentStatus: status });
      this.refreshList();
    }
  },

  async approveRefund(e) {
    const id = e.currentTarget.dataset.id;
    const confirm = await new Promise(resolve => {
      dd.confirm({ title: '确认退款', content: '确定同意此退款申请吗？退款后金额将原路返回', success: res => resolve(res.confirm) });
    });
    if (!confirm) return;

    try {
      dd.showLoading({ content: '处理中...' });
      await handleRefund(id, true, '');
      dd.hideLoading();
      dd.showToast({ content: '退款成功', type: 'success' });
      this.refreshList();
    } catch (error) {
      dd.hideLoading();
      dd.showToast({ content: error.message || '处理失败', type: 'fail' });
    }
  },

  async rejectRefund(e) {
    const id = e.currentTarget.dataset.id;
    dd.prompt({
      title: '拒绝退款',
      message: '请输入拒绝原因',
      placeholder: '请输入原因',
      success: async (res) => {
        if (res.ok) {
          try {
            dd.showLoading({ content: '处理中...' });
            await handleRefund(id, false, res.inputValue || '');
            dd.hideLoading();
            dd.showToast({ content: '已拒绝', type: 'success' });
            this.refreshList();
          } catch (error) {
            dd.hideLoading();
            dd.showToast({ content: error.message || '处理失败', type: 'fail' });
          }
        }
      }
    });
  },

  formatMoney(amount) { return formatMoney(amount); }
});
