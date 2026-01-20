/**
 * 店铺入驻审核页面
 */
const { getShopApplyList, auditShopApply } = require('../../../utils/api');

Page({
  data: { currentStatus: '0', auditList: [], pendingCount: 0, page: 1, pageSize: 10, hasMore: true, loading: false },

  onLoad() { this.loadAuditList(); },
  onShow() { this.refreshList(); },
  onPullDownRefresh() { this.refreshList().finally(() => dd.stopPullDownRefresh()); },

  async refreshList() {
    this.setData({ page: 1, hasMore: true, auditList: [] });
    await this.loadAuditList();
  },

  async loadAuditList() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const params = { page: this.data.page, size: this.data.pageSize };
      if (this.data.currentStatus) params.status = this.data.currentStatus;
      
      const result = await getShopApplyList(params);
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.auditList, ...records];
      
      this.setData({
        auditList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1,
        pendingCount: records.filter(r => r.status === 0).length
      });
    } catch (error) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadAuditList(); },

  onStatusChange(e) {
    const status = e.currentTarget.dataset.status;
    if (status !== this.data.currentStatus) {
      this.setData({ currentStatus: status });
      this.refreshList();
    }
  },

  previewImage(e) {
    dd.previewImage({ urls: [e.currentTarget.dataset.url], current: 0 });
  },

  async approveAudit(e) {
    const id = e.currentTarget.dataset.id;
    const confirm = await new Promise(resolve => {
      dd.confirm({ title: '通过审核', content: '确定通过此店铺的入驻申请吗？', success: res => resolve(res.confirm) });
    });
    if (!confirm) return;

    try {
      dd.showLoading({ content: '处理中...' });
      await auditShopApply(id, true, '');
      dd.hideLoading();
      dd.showToast({ content: '审核通过', type: 'success' });
      this.refreshList();
    } catch (error) {
      dd.hideLoading();
      dd.showToast({ content: error.message || '处理失败', type: 'fail' });
    }
  },

  async rejectAudit(e) {
    const id = e.currentTarget.dataset.id;
    dd.prompt({
      title: '拒绝入驻',
      message: '请输入拒绝原因',
      placeholder: '请输入原因',
      success: async (res) => {
        if (res.ok) {
          try {
            dd.showLoading({ content: '处理中...' });
            await auditShopApply(id, false, res.inputValue || '');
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
  }
});
