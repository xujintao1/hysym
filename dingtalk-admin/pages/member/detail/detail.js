/**
 * 会员详情页面
 */
const { getMemberDetail, getMemberOrders } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');

Page({
  data: {
    memberId: null,
    member: {},
    orderList: []
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ memberId: options.id });
      this.loadMemberDetail();
      this.loadMemberOrders();
    }
  },

  onPullDownRefresh() {
    Promise.all([this.loadMemberDetail(), this.loadMemberOrders()])
      .finally(() => dd.stopPullDownRefresh());
  },

  async loadMemberDetail() {
    try {
      const member = await getMemberDetail(this.data.memberId);
      this.setData({ member: member || {} });
    } catch (e) {
      dd.showToast({ content: '加载失败', type: 'fail' });
    }
  },

  async loadMemberOrders() {
    try {
      const result = await getMemberOrders(this.data.memberId, { page: 1, size: 5 });
      this.setData({ orderList: result.records || [] });
    } catch (e) {
      console.error('加载订单失败:', e);
    }
  },

  formatMoney(v) { return formatMoney(v); }
});
