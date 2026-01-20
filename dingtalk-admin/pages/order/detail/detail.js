/**
 * 订单详情页面
 */
const { getOrderDetail, shipOrder, verifyOrder } = require('../../../utils/api');
const { formatMoney } = require('../../../utils/util');
const apiShipOrder = shipOrder;
const apiVerifyOrder = verifyOrder;

Page({
  data: {
    orderId: null,
    orderDetail: {},
    loading: true
  },

  onLoad(options) {
    this.setData({ orderId: options.id });
    this.loadOrderDetail();
  },

  /**
   * 加载订单详情
   */
  async loadOrderDetail() {
    if (!this.data.orderId) return;
    
    dd.showLoading({ content: '加载中...' });
    
    try {
      const result = await getOrderDetail(this.data.orderId);
      this.setData({ orderDetail: result, loading: false });
    } catch (error) {
      console.error('加载订单详情失败:', error);
      dd.showToast({ content: '加载失败', type: 'fail' });
    } finally {
      dd.hideLoading();
    }
  },

  /**
   * 复制订单号
   */
  copyOrderNo() {
    dd.setClipboard({
      text: this.data.orderDetail.orderNo,
      success: () => {
        dd.showToast({ content: '已复制', type: 'success' });
      }
    });
  },

  /**
   * 确认发货
   */
  async shipOrder() {
    const confirm = await new Promise(resolve => {
      dd.confirm({
        title: '确认发货',
        content: '确定要发货这个订单吗？',
        success: (res) => resolve(res.confirm)
      });
    });

    if (!confirm) return;

    try {
      dd.showLoading({ content: '处理中...' });
      await apiShipOrder(this.data.orderId);
      dd.hideLoading();
      dd.showToast({ content: '发货成功', type: 'success' });
      this.loadOrderDetail();
    } catch (error) {
      dd.hideLoading();
      dd.showToast({ content: error.message || '发货失败', type: 'fail' });
    }
  },

  /**
   * 扫码核销
   */
  verifyOrder() {
    dd.scan({
      type: 'qr',
      success: async (res) => {
        try {
          dd.showLoading({ content: '核销中...' });
          await apiVerifyOrder(res.code);
          dd.hideLoading();
          dd.showToast({ content: '核销成功', type: 'success' });
          this.loadOrderDetail();
        } catch (error) {
          dd.hideLoading();
          dd.showToast({ content: error.message || '核销失败', type: 'fail' });
        }
      }
    });
  },

  /**
   * 格式化金额
   */
  formatMoney(amount) {
    return formatMoney(amount);
  }
});
