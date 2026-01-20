/**
 * 图片URL处理工具
 */

// 获取图片基础URL
const getImageBaseUrl = () => {
  return import.meta.env.VITE_API_BASE_URL !== undefined ? import.meta.env.VITE_API_BASE_URL : ''
}

// 旧的图片服务器地址（用于兼容数据库中已存储的旧URL）
const OLD_IMAGE_HOSTS = [
  'http://192.168.16.251:8080',
  'http://192.168.16.251'
]

/**
 * 转换图片路径为完整URL
 * @param {string} path - 图片路径
 * @returns {string} 完整的图片URL
 */
export function getImageUrl(path) {
  if (!path) return ''
  
  const baseUrl = getImageBaseUrl()
  
  // 如果已经是完整URL（http://或https://）
  if (path.startsWith('http://') || path.startsWith('https://')) {
    // 检查是否包含旧的服务器地址，如果是则替换为新地址
    for (const oldHost of OLD_IMAGE_HOSTS) {
      if (path.startsWith(oldHost)) {
        return path.replace(oldHost, baseUrl)
      }
    }
    return path
  }
  
  // 如果是相对路径，拼接基础URL
  if (path.startsWith('/')) {
    return baseUrl + path
  }
  
  // 其他情况，添加斜杠后拼接
  return baseUrl + '/' + path
}

/**
 * 处理图片数组
 * @param {Array<string>} images - 图片路径数组
 * @returns {Array<string>} 完整URL数组
 */
export function getImageUrls(images) {
  if (!Array.isArray(images)) return []
  return images.map(img => getImageUrl(img))
}

/**
 * 处理商品对象中的图片字段
 * @param {Object} product - 商品对象
 * @returns {Object} 处理后的商品对象
 */
export function processProductImages(product) {
  if (!product) return product
  
  const result = { ...product }
  
  // 处理主图
  if (result.mainImage) {
    result.mainImage = getImageUrl(result.mainImage)
  }
  
  // 处理轮播图（JSON字符串或数组）
  if (result.images) {
    try {
      const images = typeof result.images === 'string' 
        ? JSON.parse(result.images) 
        : result.images
      result.images = getImageUrls(images)
      result.carouselImages = result.images // 兼容字段
    } catch (e) {
      result.images = []
      result.carouselImages = []
    }
  }
  
  return result
}

/**
 * 批量处理商品列表中的图片
 * @param {Array<Object>} products - 商品列表
 * @returns {Array<Object>} 处理后的商品列表
 */
export function processProductList(products) {
  if (!Array.isArray(products)) return []
  return products.map(product => processProductImages(product))
}
