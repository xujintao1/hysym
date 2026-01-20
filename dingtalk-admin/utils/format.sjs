// 公共格式化工具 - SJS文件
// 钉钉小程序AXML模板可直接调用

// 格式化金额（分转元）
var formatMoney = function(value) {
  if (value === null || value === undefined) {
    return '0.00';
  }
  var num = Number(value);
  if (num !== num) {
    return '0.00';
  }
  var yuan = num / 100;
  return yuan.toFixed(2);
};

// 格式化大金额（万/亿）
var formatLargeMoney = function(value) {
  if (value === null || value === undefined) {
    return '0';
  }
  var num = Number(value);
  if (num !== num) {
    return '0';
  }
  var yuan = num / 100;
  if (yuan >= 100000000) {
    return (yuan / 100000000).toFixed(2) + '亿';
  }
  if (yuan >= 10000) {
    return (yuan / 10000).toFixed(2) + '万';
  }
  return yuan.toFixed(2);
};

// 取绝对值
var abs = function(value) {
  if (value === null || value === undefined) {
    return 0;
  }
  var num = Number(value);
  return num < 0 ? -num : num;
};

// 补零
var padZero = function(num) {
  return num < 10 ? '0' + num : '' + num;
};

// 获取订单状态文本
var getOrderStatusText = function(status) {
  var s = String(status);
  if (s === '1') return '待支付';
  if (s === '2') return '待发货';
  if (s === '3') return '已发货';
  if (s === '4') return '已完成';
  if (s === '5') return '已取消';
  return '未知';
};

// 获取订单状态类型（用于CSS类名）
var getOrderStatusType = function(status) {
  var s = String(status);
  if (s === '1') return 'warning';
  if (s === '2') return 'primary';
  if (s === '3') return 'info';
  if (s === '4') return 'success';
  if (s === '5') return 'default';
  return 'default';
};

// 格式化日期时间
var formatDateTime = function(dateStr) {
  if (!dateStr) return '';
  // 简单处理：取月-日 时:分
  var str = String(dateStr);
  // 处理 "2025-12-09 10:30:00" 格式
  var parts = str.split(' ');
  if (parts.length === 2) {
    var datePart = parts[0].split('-');
    var timePart = parts[1].split(':');
    if (datePart.length >= 3 && timePart.length >= 2) {
      return datePart[1] + '-' + datePart[2] + ' ' + timePart[0] + ':' + timePart[1];
    }
  }
  return str;
};

export default {
  formatMoney: formatMoney,
  formatLargeMoney: formatLargeMoney,
  abs: abs,
  padZero: padZero,
  getOrderStatusText: getOrderStatusText,
  getOrderStatusType: getOrderStatusType,
  formatDateTime: formatDateTime
};
