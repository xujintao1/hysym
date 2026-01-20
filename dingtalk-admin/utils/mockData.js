/**
 * 模拟数据模块
 * 当模拟器无法发送HTTP请求时使用
 */

// 仪表盘统计数据
const dashboardStats = {
  totalSales: 125680,
  totalOrders: 1560,
  totalUsers: 2890,
  salesGrowth: 15.6,
  ordersGrowth: 8.2,
  usersGrowth: 12.3,
  totalProducts: 358
};

// 订单统计
const orderStatistics = {
  totalOrders: 1560,
  pendingPayOrders: 23,
  deliveredOrders: 45,
  finishedOrders: 1420
};

// 店铺营业额
const shopRevenue = {
  shopList: [
    { shopId: 1, shopName: '时尚服饰店', actualAmount: 28560, orderCount: 142, cardPayAmount: 8560, onlinePayAmount: 20000 },
    { shopId: 2, shopName: '数码电子城', actualAmount: 36890, orderCount: 98, cardPayAmount: 12890, onlinePayAmount: 24000 },
    { shopId: 3, shopName: '家居生活馆', actualAmount: 14520, orderCount: 85, cardPayAmount: 4520, onlinePayAmount: 10000 },
    { shopId: 4, shopName: '美妆护肤店', actualAmount: 23680, orderCount: 122, cardPayAmount: 8680, onlinePayAmount: 15000 },
    { shopId: 5, shopName: '运动户外店', actualAmount: 18290, orderCount: 78, cardPayAmount: 6290, onlinePayAmount: 12000 }
  ],
  grandTotal: 121940,
  totalOrders: 525,
  shopCount: 5
};

// 订单列表
const orderList = {
  records: [
    { id: 1, orderNo: 'ORD202412090001', totalAmount: 299.00, actualAmount: 279.00, orderStatus: 2, statusText: '待发货', createTime: '2025-12-09 10:30:00', userName: '张三', shopName: '时尚服饰店' },
    { id: 2, orderNo: 'ORD202412090002', totalAmount: 158.00, actualAmount: 158.00, orderStatus: 4, statusText: '已完成', createTime: '2025-12-09 09:15:00', userName: '李四', shopName: '数码电子城' },
    { id: 3, orderNo: 'ORD202412090003', totalAmount: 520.00, actualAmount: 500.00, orderStatus: 1, statusText: '待支付', createTime: '2025-12-09 08:45:00', userName: '王五', shopName: '家居生活馆' },
    { id: 4, orderNo: 'ORD202412090004', totalAmount: 89.00, actualAmount: 89.00, orderStatus: 3, statusText: '待提货', createTime: '2025-12-08 16:20:00', userName: '赵六', shopName: '美妆护肤店' },
    { id: 5, orderNo: 'ORD202412090005', totalAmount: 1280.00, actualAmount: 1200.00, orderStatus: 4, statusText: '已完成', createTime: '2025-12-08 14:30:00', userName: '钱七', shopName: '运动户外店' }
  ],
  total: 5,
  current: 1,
  size: 10
};

// 会员列表
const memberList = {
  records: [
    { id: 1, nickname: '张三', phone: '138****1234', balance: 580.00, points: 1200, level: '银卡会员', createTime: '2025-01-15' },
    { id: 2, nickname: '李四', phone: '139****5678', balance: 1280.00, points: 3500, level: '金卡会员', createTime: '2024-11-20' },
    { id: 3, nickname: '王五', phone: '137****9012', balance: 200.00, points: 450, level: '普通会员', createTime: '2025-03-08' }
  ],
  total: 3,
  current: 1,
  size: 10
};

// 日报表数据
const dailyReport = {
  date: '2025-12-09',
  totalSales: 25680,
  orderCount: 186,
  newMembers: 12,
  rechargeAmount: 8500,
  consumeAmount: 18200,
  onlineAmount: 17120,
  offlineAmount: 8560
};

module.exports = {
  dashboardStats,
  orderStatistics,
  shopRevenue,
  orderList,
  memberList,
  dailyReport
};
