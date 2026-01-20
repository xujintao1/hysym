/**
 * 商品列表页面
 */
const { getProductList, updateProductStatus, auditProduct } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');
const apiAuditProduct = auditProduct;

Page({
  data: { keyword: '', currentStatus: '', productList: [], page: 1, pageSize: 10, hasMore: true, loading: false },

  onLoad() { this.loadProductList(); },
  onShow() { this.refreshList(); },
  onPullDownRefresh() { this.refreshList().finally(() => dd.stopPullDownRefresh()); },

  async refreshList() {
    this.setData({ page: 1, hasMore: true, productList: [] });
    await this.loadProductList();
  },

  async loadProductList() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    try {
      const params = { page: this.data.page, size: this.data.pageSize };
      if (this.data.keyword) params.keyword = this.data.keyword;
      if (this.data.currentStatus) params.status = this.data.currentStatus;
      
      const result = await getProductList(params);
      const records = result.records || [];
      const newList = this.data.page === 1 ? records : [...this.data.productList, ...records];

      this.setData({
        productList: newList,
        hasMore: newList.length < (result.total || 0),
        page: this.data.page + 1
      });
    } catch (error) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() { if (this.data.hasMore && !this.data.loading) this.loadProductList(); },
  onSearchInput(e) { this.setData({ keyword: e.detail.value }); },
  onSearch() { this.refreshList(); },
  onStatusChange(e) {
    const status = e.currentTarget.dataset.status;
    if (status !== this.data.currentStatus) {
      this.setData({ currentStatus: status });
      this.refreshList();
    }
  },

  async updateStatus(e) {
    const { id, status } = e.currentTarget.dataset;
    const action = status === '1' ? '上架' : '下架';
    const confirm = await new Promise(resolve => {
      dd.confirm({ title: `确认${action}`, content: `确定${action}该商品吗？`, success: res => resolve(res.confirm) });
    });
    if (!confirm) return;

    try {
      dd.showLoading({ content: '处理中...' });
      await updateProductStatus(id, status === '1');
      dd.hideLoading();
      dd.showToast({ content: `${action}成功`, type: 'success' });
      this.refreshList();
    } catch (error) {
      dd.hideLoading();
      dd.showToast({ content: error.message || '操作失败', type: 'fail' });
    }
  },

  async auditProduct(e) {
    const id = e.currentTarget.dataset.id;
    dd.confirm({
      title: '审核商品',
      content: '请选择审核结果',
      confirmButtonText: '通过',
      cancelButtonText: '拒绝',
      success: async (res) => {
        try {
          dd.showLoading({ content: '处理中...' });
          await apiAuditProduct(id, res.confirm, '');
          dd.hideLoading();
          dd.showToast({ content: res.confirm ? '审核通过' : '已拒绝', type: 'success' });
          this.refreshList();
        } catch (error) {
          dd.hideLoading();
          dd.showToast({ content: error.message || '操作失败', type: 'fail' });
        }
      }
    });
  },

  formatMoney(amount) { return formatMoney(amount); }
});
