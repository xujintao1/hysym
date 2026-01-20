<template>
  <div class="product-detail-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Goods /></el-icon>
        <h2 class="page-title">商品详情</h2>
      </div>
      <div class="header-right">
        <!-- 已通过状态：显示编辑按钮 -->
        <el-button v-if="product && product.auditStatus === 1" type="primary" @click="handleEdit">
          <el-icon><Edit /></el-icon>
          编辑商品
        </el-button>
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>
    
    <!-- 待审核/已拒绝提示横幅 -->
    <el-alert
      v-if="product && product.auditStatus === 0"
      title="该商品正在等待审核，请仔细检查商品信息后进行审核操作"
      type="warning"
      :closable="false"
      show-icon
      class="status-alert"
    />
    <el-alert
      v-if="product && product.auditStatus === 2"
      :title="'该商品审核已被拒绝，拒绝原因：' + (product.auditRemark || '无')"
      type="error"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <div class="detail-content" v-loading="loading">
      <template v-if="product">
        <el-row :gutter="24">
          <!-- 左侧：基本信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">基本信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">商品名称</label>
                    <div class="info-value">{{ product.productName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">商品编码</label>
                    <div class="info-value">{{ product.productCode || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">所属店铺</label>
                    <div class="info-value">{{ product.shopName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">所属品牌</label>
                    <div class="info-value">{{ product.brandName || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">商品分类</label>
                    <div class="info-value">{{ product.categoryName || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-divider content-position="left">价格与库存</el-divider>

              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">售价</label>
                    <div class="info-value price">¥{{ product.price || 0 }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">原价</label>
                    <div class="info-value original-price">¥{{ product.originalPrice || 0 }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">库存</label>
                    <div class="info-value">{{ product.stock || 0 }} 件</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">销量</label>
                    <div class="info-value">{{ product.salesCount || 0 }} 件</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">创建时间</label>
                    <div class="info-value">{{ formatDateTime(product.createTime) }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-divider content-position="left">商品描述</el-divider>

              <div class="info-item">
                <label class="info-label">商品描述</label>
                <div class="info-value description">{{ product.description || '暂无描述' }}</div>
              </div>

              <el-divider content-position="left">商品规格</el-divider>

              <div class="info-item" v-if="specifications.length > 0">
                <div class="specs-list">
                  <div v-for="(spec, index) in specifications" :key="index" class="spec-item">
                    <span class="spec-name">{{ spec.name }}：</span>
                    <el-tag 
                      v-for="(value, vIndex) in spec.values" 
                      :key="vIndex" 
                      size="small"
                      class="spec-tag"
                    >
                      {{ value }}
                    </el-tag>
                  </div>
                </div>
              </div>
              <div v-else class="info-value">暂无规格信息</div>
            </el-card>
          </el-col>

          <!-- 右侧：图片和状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">商品图片</span>
              </template>

              <div class="info-item">
                <label class="info-label">主图</label>
                <div class="image-display">
                  <el-image
                    v-if="product.mainImage"
                    :src="product.mainImage"
                    fit="cover"
                    class="main-image-preview"
                    :preview-src-list="getPreviewImages()"
                    :z-index="3000"
                    preview-teleported
                  />
                  <div v-else class="no-image">暂无主图</div>
                </div>
              </div>
              
              <div class="info-item" v-if="carouselImages.length > 0">
                <label class="info-label">轮播图 ({{ carouselImages.length }}张)</label>
                <div class="image-list">
                  <el-image
                    v-for="(img, idx) in carouselImages"
                    :key="idx"
                    :src="img"
                    fit="cover"
                    class="thumbnail-image"
                    :preview-src-list="getPreviewImages()"
                    :initial-index="idx + 1"
                    :z-index="3000"
                    preview-teleported
                  />
                </div>
              </div>
            </el-card>

            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">状态信息</span>
              </template>

              <div class="info-item">
                <label class="info-label">审核状态</label>
                <div class="info-value">
                  <el-tag :type="getAuditStatusType(product.auditStatus)" size="small">
                    {{ getAuditStatusText(product.auditStatus) }}
                  </el-tag>
                </div>
              </div>

              <div class="info-item">
                <label class="info-label">上架状态</label>
                <div class="info-value">
                  <el-tag :type="product.status === 1 ? 'success' : 'info'" size="small">
                    {{ product.status === 1 ? '已上架' : '已下架' }}
                  </el-tag>
                </div>
              </div>

              <div class="info-item">
                <label class="info-label">推荐商品</label>
                <div class="info-value">
                  <el-tag :type="product.isRecommend === 1 ? 'warning' : 'info'" size="small">
                    {{ product.isRecommend === 1 ? '是' : '否' }}
                  </el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 审核操作区域（仅待审核和已拒绝状态显示） -->
        <el-card v-if="product.auditStatus === 0 || product.auditStatus === 2" class="action-card" shadow="never">
          <div class="action-content">
            <div class="action-info">
              <el-icon :size="24" :color="product.auditStatus === 0 ? '#e6a23c' : '#f56c6c'">
                <WarningFilled v-if="product.auditStatus === 0" />
                <CircleCloseFilled v-else />
              </el-icon>
              <div class="action-text">
                <div class="action-title">{{ product.auditStatus === 0 ? '待审核商品' : '已拒绝商品' }}</div>
                <div class="action-desc">{{ product.auditStatus === 0 ? '请审核该商品信息' : '可以重新提交审核' }}</div>
              </div>
            </div>
            <div class="action-buttons">
              <template v-if="product.auditStatus === 0">
                <el-button type="success" size="large" @click="handleApprove">
                  <el-icon><Select /></el-icon>
                  通过审核
                </el-button>
                <el-button type="danger" size="large" @click="showRejectDialog">
                  <el-icon><CloseBold /></el-icon>
                  拒绝审核
                </el-button>
              </template>
              <el-button v-else type="warning" size="large" @click="handleReAudit">
                <el-icon><RefreshRight /></el-icon>
                重新审核
              </el-button>
            </div>
          </div>
        </el-card>
      </template>

      <el-empty v-else-if="!loading" description="商品不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, Edit, Select, CloseBold, RefreshRight, WarningFilled, CircleCloseFilled, Goods } from '@element-plus/icons-vue'
import { getProductById, auditProduct } from '@/api/product'
import { getImageUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const product = ref(null)
const rejectDialogVisible = ref(false)
const rejectRemark = ref('')

// 解析轮播图
const carouselImages = computed(() => {
  if (!product.value || !product.value.images) return []
  try {
    const images = typeof product.value.images === 'string' 
      ? JSON.parse(product.value.images) 
      : product.value.images
    return Array.isArray(images) ? images.map(img => getImageUrl(img)) : []
  } catch {
    return []
  }
})

// 解析规格
const specifications = computed(() => {
  if (!product.value || !product.value.specifications) return []
  try {
    const specs = typeof product.value.specifications === 'string'
      ? JSON.parse(product.value.specifications)
      : product.value.specifications
    return Array.isArray(specs) ? specs : []
  } catch {
    return []
  }
})

// 获取预览图片列表
const getPreviewImages = () => {
  const images = []
  if (product.value?.mainImage) {
    images.push(getImageUrl(product.value.mainImage))
  }
  images.push(...carouselImages.value)
  return images
}

// 格式化时间
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  return timeStr.replace('T', ' ').substring(0, 19)
}

// 审核状态文本
const getAuditStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

// 审核状态类型
const getAuditStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 返回列表
const goBack = () => {
  router.push('/product/list')
}

// 编辑商品 - 跳转到编辑页面
const handleEdit = () => {
  router.push(`/product/edit/${product.value.id}`)
}

// 通过审核
const handleApprove = async () => {
  try {
    await ElMessageBox.confirm('确定通过该商品的审核吗？', '确认审核', {
      confirmButtonText: '确定通过',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await auditProduct(product.value.id, { auditStatus: 1, auditRemark: '' })
    ElMessage.success('审核通过')
    loadProduct() // 重新加载数据
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
  }
}

// 显示拒绝对话框
const showRejectDialog = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', {
      confirmButtonText: '确定拒绝',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请输入拒绝原因...',
      inputValidator: (val) => {
        if (!val || !val.trim()) {
          return '请输入拒绝原因'
        }
        return true
      }
    })
    
    await auditProduct(product.value.id, { auditStatus: 2, auditRemark: value })
    ElMessage.success('已拒绝该商品')
    loadProduct()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 重新审核（将已拒绝改为待审核）
const handleReAudit = async () => {
  try {
    await ElMessageBox.confirm('确定将该商品重新设为待审核状态吗？', '重新审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await auditProduct(product.value.id, { auditStatus: 0, auditRemark: '' })
    ElMessage.success('已重置为待审核状态')
    loadProduct()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 加载商品详情
const loadProduct = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('商品ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await getProductById(id)
    if (res) {
      // 处理图片URL
      if (res.mainImage) {
        res.mainImage = getImageUrl(res.mainImage)
      }
      product.value = res
    } else {
      ElMessage.error('商品不存在')
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
    ElMessage.error('加载商品详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped lang="scss">
.product-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

/* 状态提示 */
.status-alert {
  margin-bottom: 16px;
  border-radius: 8px;
}

/* 主内容区 */
.detail-content {
  min-height: 400px;
}

.main-card {
  border-radius: 12px;
  margin-bottom: 16px;
}

/* 商品头部区域 */
.product-header {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.product-main-image {
  flex-shrink: 0;
  .main-image {
    width: 200px;
    height: 200px;
    border-radius: 8px;
    cursor: pointer;
  }
  .no-image {
    width: 200px;
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 8px;
    color: #909399;
  }
}

.product-basic {
  flex: 1;
  .product-name {
    font-size: 22px;
    font-weight: 600;
    color: #1a1d2c;
    margin: 0 0 12px;
    line-height: 1.4;
  }
  .product-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 16px;
  }
  .product-price {
    .current-price {
      font-size: 28px;
      font-weight: 700;
      color: #f56c6c;
    }
    .original-price {
      margin-left: 12px;
      font-size: 16px;
      color: #909399;
      text-decoration: line-through;
    }
  }
}

/* 内容区块 */
.section-block {
  margin-top: 24px;
  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #1a1d2c;
    margin: 0 0 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.thumbnail-image {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #ebeef5;
}

.description-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin: 0;
  white-space: pre-wrap;
}

/* 商品规格 */
.specs-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.spec-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.spec-name {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  min-width: 60px;
}

.spec-tag {
  margin-right: 8px;
}

/* 审核操作区域 */
.action-card {
  border-radius: 12px;
  background: linear-gradient(135deg, #fef3e2 0%, #fff9f0 100%);
  border: 1px solid #fde2b3;
}

.action-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.action-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.action-text {
  .action-title {
    font-size: 16px;
    font-weight: 600;
    color: #1a1d2c;
  }
  .action-desc {
    font-size: 13px;
    color: #858b9c;
    margin-top: 4px;
  }
}

.action-buttons {
  display: flex;
  gap: 12px;
}

/* 卡片样式 */
.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

/* 信息项样式 */
.info-item {
  margin-bottom: 16px;
  
  .info-label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  .info-value {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    
    &.price {
      font-size: 20px;
      font-weight: 600;
      color: #f56c6c;
    }
    
    &.original-price {
      color: #909399;
      text-decoration: line-through;
    }
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

/* 图片展示 */
.image-display {
  .main-image-preview {
    width: 200px;
    height: 200px;
    border-radius: 8px;
    cursor: pointer;
  }
  
  .no-image {
    width: 200px;
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 8px;
    color: #909399;
    font-size: 14px;
  }
}

.action-card {
  margin-top: 16px;
}
</style>
