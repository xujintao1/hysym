/**
 * 工具函数
 */

/**
 * 格式化日期
 * @param {Date|string|number} date - 日期
 * @param {string} format - 格式，默认 yyyy-MM-dd HH:mm:ss
 */
function formatDate(date, format = 'yyyy-MM-dd HH:mm:ss') {
  if (!date) return '';
  
  const d = new Date(date);
  if (isNaN(d.getTime())) return '';
  
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');
  
  return format
    .replace('yyyy', year)
    .replace('MM', month)
    .replace('dd', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds);
}

/**
 * 格式化金额
 * @param {number|string} amount - 金额
 * @param {number} decimals - 小数位数
 */
function formatMoney(amount, decimals = 2) {
  if (amount === null || amount === undefined) return '0.00';
  
  const num = parseFloat(amount);
  if (isNaN(num)) return '0.00';
  
  return num.toFixed(decimals).replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

/**
 * 格式化数字（带单位）
 * @param {number} num - 数字
 */
function formatNumber(num) {
  if (num === null || num === undefined) return '0';
  
  const n = parseFloat(num);
  if (isNaN(n)) return '0';
  
  if (n >= 100000000) {
    return (n / 100000000).toFixed(1) + '亿';
  } else if (n >= 10000) {
    return (n / 10000).toFixed(1) + '万';
  } else if (n >= 1000) {
    return (n / 1000).toFixed(1) + 'k';
  }
  return String(n);
}

/**
 * 格式化手机号（隐藏中间4位）
 * @param {string} phone - 手机号
 */
function formatPhone(phone) {
  if (!phone || phone.length !== 11) return phone;
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
}

/**
 * 获取订单状态文本
 * @param {number} status - 订单状态
 */
function getOrderStatusText(status) {
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消',
    6: '已退款'
  };
  return statusMap[status] || '未知';
}

/**
 * 获取订单状态标签类型
 * @param {number} status - 订单状态
 */
function getOrderStatusType(status) {
  const typeMap = {
    1: 'warning',
    2: 'primary',
    3: 'primary',
    4: 'success',
    5: 'default',
    6: 'danger'
  };
  return typeMap[status] || 'default';
}

/**
 * 获取交易类型文本
 * @param {number} type - 交易类型
 */
function getTransactionTypeText(type) {
  const typeMap = {
    1: '充值',
    2: '消费',
    3: '退款'
  };
  return typeMap[type] || '未知';
}

/**
 * 获取交易类型标签类型
 * @param {number} type - 交易类型
 */
function getTransactionTypeTagType(type) {
  const typeMap = {
    1: 'success',
    2: 'warning',
    3: 'primary'
  };
  return typeMap[type] || 'default';
}

/**
 * 获取店铺状态文本
 * @param {number} status - 店铺状态
 */
function getShopStatusText(status) {
  const statusMap = {
    0: '待审核',
    1: '正常营业',
    2: '已关闭',
    3: '已驳回'
  };
  return statusMap[status] || '未知';
}

/**
 * 获取店铺状态标签类型
 * @param {number} status - 店铺状态
 */
function getShopStatusType(status) {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'default',
    3: 'danger'
  };
  return typeMap[status] || 'default';
}

/**
 * 防抖函数
 * @param {Function} fn - 要执行的函数
 * @param {number} delay - 延迟时间（毫秒）
 */
function debounce(fn, delay = 300) {
  let timer = null;
  return function (...args) {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
}

/**
 * 节流函数
 * @param {Function} fn - 要执行的函数
 * @param {number} interval - 间隔时间（毫秒）
 */
function throttle(fn, interval = 300) {
  let lastTime = 0;
  return function (...args) {
    const now = Date.now();
    if (now - lastTime >= interval) {
      lastTime = now;
      fn.apply(this, args);
    }
  };
}

/**
 * 深拷贝
 * @param {Object} obj - 要拷贝的对象
 */
function deepClone(obj) {
  if (obj === null || typeof obj !== 'object') return obj;
  
  if (Array.isArray(obj)) {
    return obj.map(item => deepClone(item));
  }
  
  const cloned = {};
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      cloned[key] = deepClone(obj[key]);
    }
  }
  return cloned;
}

/**
 * 生成唯一ID
 */
function generateId() {
  return Date.now().toString(36) + Math.random().toString(36).substr(2, 9);
}

/**
 * 判断是否为空
 * @param {any} value - 值
 */
function isEmpty(value) {
  if (value === null || value === undefined) return true;
  if (typeof value === 'string') return value.trim() === '';
  if (Array.isArray(value)) return value.length === 0;
  if (typeof value === 'object') return Object.keys(value).length === 0;
  return false;
}

/**
 * 获取相对时间
 * @param {Date|string|number} date - 日期
 */
function getRelativeTime(date) {
  const now = Date.now();
  const d = new Date(date).getTime();
  const diff = now - d;
  
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;
  
  if (diff < minute) {
    return '刚刚';
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前';
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前';
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前';
  } else {
    return formatDate(date, 'MM-dd HH:mm');
  }
}

module.exports = {
  formatDate,
  formatMoney,
  formatNumber,
  formatPhone,
  getOrderStatusText,
  getOrderStatusType,
  getTransactionTypeText,
  getTransactionTypeTagType,
  getShopStatusText,
  getShopStatusType,
  debounce,
  throttle,
  deepClone,
  generateId,
  isEmpty,
  getRelativeTime
};
