/**
 * 通用格式化工具函数
 */

/**
 * 格式化日期时间，将ISO格式（如2023-12-18T10:04:17）转换为易读格式
 * @param {string} dateStr - ISO格式的日期字符串
 * @param {boolean} showTime - 是否显示时间，默认true
 * @returns {string} 格式化后的日期时间字符串
 */
export const formatDateTime = (dateStr, showTime = true) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  
  if (!showTime) {
    return `${year}-${month}-${day}`
  }
  
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

/**
 * 格式化日期（不含时间）
 * @param {string} dateStr - ISO格式的日期字符串
 * @returns {string} 格式化后的日期字符串
 */
export const formatDate = (dateStr) => {
  return formatDateTime(dateStr, false)
}

/**
 * 格式化金额
 * @param {number} amount - 金额
 * @param {number} decimals - 小数位数，默认2
 * @returns {string} 格式化后的金额字符串
 */
export const formatMoney = (amount, decimals = 2) => {
  if (amount === null || amount === undefined) return '-'
  return `¥${Number(amount).toFixed(decimals)}`
}

export default {
  formatDateTime,
  formatDate,
  formatMoney
}
