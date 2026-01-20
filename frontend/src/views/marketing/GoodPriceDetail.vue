<template>
  <div class="good-price-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Goods /></el-icon>
        <h2 class="page-title">{{ pageTitle }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <el-row :gutter="24">
        <!-- 左侧：表单区域 -->
        <el-col :span="16">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">商品信息</span>
            </template>
            
            <template v-if="isView">
              <!-- 查看模式 -->
              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">商品名称</label>
                    <div class="info-value">{{ form.productName || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">原价</label>
                    <div class="info-value" style="text-decoration: line-through; color: #999;">¥{{ form.originalPrice }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">促销价</label>
                    <div class="info-value" style="color: #f56c6c; font-weight: bold; font-size: 18px;">¥{{ form.currentPrice }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">折扣</label>
                    <div class="info-value" style="color: #e6a23c; font-weight: bold;">{{ (form.discountRate * 10).toFixed(1) }}折</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">促销类型</label>
                    <div class="info-value">
                      <el-tag :type="getPromotionTypeTag(form.promotionType)">
                        {{ getPromotionTypeText(form.promotionType) }}
                      </el-tag>
                    </div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">库存</label>
                    <div class="info-value">{{ form.stock }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="info-item">
                    <label class="info-label">已售</label>
                    <div class="info-value">{{ form.totalSold }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">商品标签</label>
                    <div class="info-value">
                      <el-tag v-if="form.isRecommend === 1" size="small" type="success" style="margin-right: 8px;">推荐</el-tag>
                      <el-tag v-if="form.isHot === 1" size="small" type="danger" style="margin-right: 8px;">热卖</el-tag>
                      <el-tag v-if="form.isNew === 1" size="small" type="warning" style="margin-right: 8px;">新品</el-tag>
                      <span v-if="!form.isRecommend && !form.isHot && !form.isNew" style="color: #999;">无</span>
                    </div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">活动开始时间</label>
                    <div class="info-value">{{ formatDateTime(form.startTime) }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">活动结束时间</label>
                    <div class="info-value">{{ formatDateTime(form.endTime) }}</div>
                  </div>
                </el-col>
              </el-row>
            </template>

            <template v-else>
              <!-- 编辑/新建模式 -->
              <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
                <!-- 新建模式：选择商品 -->
                <el-form-item label="选择商品" prop="productId" v-if="isCreate">
                  <el-button type="primary" @click="showProductSelector" icon="Search" size="large">
                    {{ selectedProduct.productName || '点击选择商品' }}
                  </el-button>
                  <div class="form-tip" style="margin-top: 8px; color: #909399;">
                    请先选择商品，系统将自动填充商品信息和原价
                  </div>
                </el-form-item>

                <!-- 编辑模式：显示商品基础信息（不可编辑，来自商品表） -->
                <div v-if="isEdit">
                  <el-alert 
                    type="info" 
                    :closable="false" 
                    show-icon
                    style="margin-bottom: 16px;"
                  >
                    <template #title>
                      商品基础信息（名称、原价、库存）来自商品表，如需修改请前往<el-link type="primary" @click="goToProduct">商品管理</el-link>
                    </template>
                  </el-alert>
                  <el-form-item label="商品名称">
                    <el-input v-model="form.productName" disabled />
                  </el-form-item>
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <el-form-item label="原价">
                        <el-input v-model="form.originalPrice" disabled>
                          <template #prepend>¥</template>
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="8">
                      <el-form-item label="活动库存">
                        <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%;" />
                        <div class="form-tip" style="color: #909399; font-size: 12px; margin-top: 4px;">
                          商品总库存: {{ selectedProduct.stock || 0 }}，可设置本次活动的库存数量
                        </div>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>

                <el-divider content-position="left">促销设置</el-divider>

                <el-form-item label="促销类型" prop="promotionType">
                  <el-select v-model="form.promotionType" style="width: 100%;">
                    <el-option label="普通特价" value="normal" />
                    <el-option label="秒杀活动" value="flash" />
                    <el-option label="限时折扣" value="discount" />
                  </el-select>
                </el-form-item>

                <el-form-item label="促销标签">
                  <el-input v-model="form.promotionLabel" placeholder="例如：限时好价、爆款推荐" maxlength="50" />
                </el-form-item>

                <el-row :gutter="20" v-if="isCreate">
                  <el-col :span="12">
                    <el-form-item label="原价">
                      <el-input v-model="form.originalPrice" disabled>
                        <template #prepend>¥</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="活动库存">
                      <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%;" />
                      <div class="form-tip" style="color: #909399; font-size: 12px; margin-top: 4px;">
                        商品总库存: {{ selectedProduct.stock || 0 }}，可设置本次活动的库存数量
                      </div>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-form-item label="折扣方式" v-if="form.originalPrice > 0">
                  <el-radio-group v-model="discountMode" @change="handleDiscountModeChange">
                    <el-radio value="percent">按折扣比例</el-radio>
                    <el-radio value="price">直接设置价格</el-radio>
                  </el-radio-group>
                </el-form-item>

                <el-form-item v-if="discountMode === 'percent' && form.originalPrice > 0" label="折扣比例">
                  <el-slider 
                    v-model="discountPercent" 
                    :min="10" 
                    :max="99" 
                    :step="1"
                    show-input
                    @change="calculatePrice"
                  />
                  <div class="form-tip" style="margin-top: 8px; color: #67c23a; font-size: 14px; font-weight: 500;">
                    {{ discountPercent }}% = {{ (discountPercent / 10).toFixed(1) }}折，
                    原价 ¥{{ form.originalPrice }} → 促销价 <span style="color: #f56c6c; font-size: 16px;">¥{{ form.currentPrice }}</span>
                  </div>
                </el-form-item>

                <el-form-item v-if="discountMode === 'price'" label="促销价格" prop="currentPrice">
                  <el-input-number 
                    v-model="form.currentPrice" 
                    :min="0.01" 
                    :max="form.originalPrice" 
                    :precision="2"
                    style="width: 100%;"
                    @change="calculateDiscount"
                  >
                    <template #prefix>¥</template>
                  </el-input-number>
                  <div class="form-tip" style="margin-top: 8px; color: #909399;">
                    原价: ¥{{ form.originalPrice }}，折扣: {{ (form.discountRate * 10).toFixed(1) }}折
                  </div>
                </el-form-item>

                <el-divider content-position="left">标签设置</el-divider>

                <el-form-item label="商品标签">
                  <el-checkbox v-model="form.isRecommend" :true-value="1" :false-value="0">推荐</el-checkbox>
                  <el-checkbox v-model="form.isHot" :true-value="1" :false-value="0">热卖</el-checkbox>
                  <el-checkbox v-model="form.isNew" :true-value="1" :false-value="0">新品</el-checkbox>
                </el-form-item>

                <el-divider content-position="left">活动时间</el-divider>

                <el-form-item label="活动时间">
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-date-picker 
                        v-model="form.startTime" 
                        type="datetime" 
                        placeholder="开始时间" 
                        format="YYYY-MM-DD HH:mm:ss" 
                        value-format="YYYY-MM-DD HH:mm:ss" 
                        style="width: 100%;" 
                      />
                    </el-col>
                    <el-col :span="12">
                      <el-date-picker 
                        v-model="form.endTime" 
                        type="datetime" 
                        placeholder="结束时间" 
                        format="YYYY-MM-DD HH:mm:ss" 
                        value-format="YYYY-MM-DD HH:mm:ss" 
                        style="width: 100%;" 
                      />
                    </el-col>
                  </el-row>
                </el-form-item>

                <el-form-item label="排序" prop="sortOrder">
                  <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
                  <span style="margin-left: 10px; color: #909399; font-size: 12px;">数字越小越靠前</span>
                </el-form-item>

                <el-form-item label="状态" prop="status">
                  <el-radio-group v-model="form.status">
                    <el-radio :value="1">上架</el-radio>
                    <el-radio :value="0">下架</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </template>
          </el-card>

          <!-- 操作按钮 -->
          <div class="form-actions" v-if="!isView">
            <el-button @click="goBack">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              {{ isEdit ? '保存修改' : '添加商品' }}
            </el-button>
          </div>
        </el-col>

        <!-- 右侧：预览和状态 -->
        <el-col :span="8">
          <!-- 商品图片 -->
          <el-card class="preview-card" shadow="never">
            <template #header>
              <div class="card-header-with-tip">
                <span class="card-title">商品图片</span>
                <el-tag v-if="form.productImage || selectedProduct.mainImage" size="small" type="info">点击放大</el-tag>
              </div>
            </template>
            <div class="image-preview-container">
              <el-image 
                v-if="form.productImage || selectedProduct.mainImage" 
                :src="form.productImage || selectedProduct.mainImage" 
                fit="cover"
                :preview-src-list="[form.productImage || selectedProduct.mainImage]"
                :initial-index="0"
                :hide-on-click-modal="true"
                :preview-teleported="true"
                class="product-image"
              >
                <template #placeholder>
                  <div class="image-loading">
                    <el-icon class="is-loading" :size="30"><Loading /></el-icon>
                    <div>加载中...</div>
                  </div>
                </template>
                <template #error>
                  <div class="image-error">
                    <el-icon :size="40"><Picture /></el-icon>
                    <div>加载失败</div>
                  </div>
                </template>
              </el-image>
              <el-empty v-else description="暂无图片" :image-size="100">
                <template #image>
                  <el-icon :size="100" color="#d0d0d0"><Picture /></el-icon>
                </template>
              </el-empty>
            </div>
          </el-card>

          <!-- 价格预览 -->
          <el-card class="price-card" shadow="never" v-if="form.originalPrice">
            <template #header>
              <span class="card-title">价格预览</span>
            </template>
            <div class="price-preview">
              <div class="price-row">
                <span class="price-label">原价</span>
                <span class="price-value original">¥{{ form.originalPrice }}</span>
              </div>
              <div class="price-row">
                <span class="price-label">促销价</span>
                <span class="price-value current">¥{{ form.currentPrice }}</span>
              </div>
              <div class="price-row">
                <span class="price-label">优惠</span>
                <span class="price-value discount">-¥{{ (form.originalPrice - form.currentPrice).toFixed(2) }}</span>
              </div>
              <div class="price-row">
                <span class="price-label">折扣</span>
                <span class="price-value rate">{{ (form.discountRate * 10).toFixed(1) }}折</span>
              </div>
            </div>
          </el-card>

          <!-- 状态信息 -->
          <el-card class="status-card" shadow="never" v-if="isView || isEdit">
            <template #header>
              <span class="card-title">状态信息</span>
            </template>
            <div class="status-item">
              <span class="status-label">上架状态</span>
              <el-tag :type="form.status === 1 ? 'success' : 'info'">
                {{ form.status === 1 ? '已上架' : '已下架' }}
              </el-tag>
            </div>
            <div class="status-item">
              <span class="status-label">活动状态</span>
              <el-tag :type="getActivityStatusType(form)" size="small">
                {{ getActivityStatusText(form) }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 商品选择器 -->
    <ProductSelector
      v-model="productSelectorVisible"
      :multiple="false"
      @confirm="handleProductSelect"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Goods, Picture, Loading } from '@element-plus/icons-vue'
import ProductSelector from '@/components/ProductSelector.vue'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const productSelectorVisible = ref(false)
const selectedProduct = ref({})
const discountMode = ref('percent')
const discountPercent = ref(80)

// 页面模式
const isView = computed(() => route.path.includes('/view'))
const isEdit = computed(() => route.path.includes('/edit'))
const isCreate = computed(() => route.path.includes('/add'))
const pageTitle = computed(() => {
  if (isCreate.value) return '添加好价商品'
  if (isEdit.value) return '编辑好价商品'
  return '好价商品详情'
})

// 表单数据
const form = reactive({
  id: null,
  shopId: null,
  productId: null,
  productName: '',
  productImage: '',
  originalPrice: 0,
  currentPrice: 0,
  discountRate: 0.8,
  promotionType: 'normal',
  promotionLabel: '',
  stock: 0,
  totalSold: 0,
  isRecommend: 0,
  isHot: 0,
  isNew: 0,
  sortOrder: 0,
  startTime: null,
  endTime: null,
  status: 1
})

// 表单验证规则
const formRules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  promotionType: [{ required: true, message: '请选择促销类型', trigger: 'change' }],
  currentPrice: [{ required: true, message: '请设置促销价格', trigger: 'change' }]
}

const goBack = () => {
  router.push('/marketing/good-price')
}

// 跳转到商品管理页面
const goToProduct = () => {
  if (form.productId) {
    router.push(`/product/edit/${form.productId}`)
  } else {
    router.push('/product')
  }
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

// 促销类型
const getPromotionTypeText = (type) => {
  const map = { 'normal': '普通特价', 'flash': '秒杀活动', 'discount': '限时折扣' }
  return map[type] || '未知'
}

const getPromotionTypeTag = (type) => {
  const map = { 'normal': 'info', 'flash': 'danger', 'discount': 'warning' }
  return map[type] || 'info'
}

// 活动状态
const getActivityStatusText = (row) => {
  const now = new Date()
  const startTime = row.startTime ? new Date(row.startTime) : null
  const endTime = row.endTime ? new Date(row.endTime) : null
  
  if (!startTime && !endTime) return '长期有效'
  if (startTime && now < startTime) return '未开始'
  if (endTime && now > endTime) return '已结束'
  return '进行中'
}

const getActivityStatusType = (row) => {
  const status = getActivityStatusText(row)
  const map = { '长期有效': 'success', '未开始': 'warning', '已结束': 'info', '进行中': 'success' }
  return map[status] || 'info'
}

// 显示商品选择器
const showProductSelector = () => {
  productSelectorVisible.value = true
}

// 清除选中商品
const clearSelectedProduct = () => {
  selectedProduct.value = {}
  form.productId = null
  form.originalPrice = 0
  form.currentPrice = 0
}

// 商品选择确认
const handleProductSelect = (products) => {
  if (products && products.length > 0) {
    const product = products[0]
    selectedProduct.value = product
    form.productId = product.id
    form.productName = product.productName
    form.productImage = product.mainImage
    form.originalPrice = product.originalPrice || product.price || 0
    form.stock = product.stock || 0
    // 设置店铺ID（从商品中获取）
    form.shopId = product.shopId
    calculatePrice()
  }
}

// 处理折扣模式变化
const handleDiscountModeChange = () => {
  if (discountMode.value === 'percent') {
    calculatePrice()
  }
}

// 根据折扣计算价格
const calculatePrice = () => {
  if (form.originalPrice > 0) {
    form.currentPrice = parseFloat((form.originalPrice * discountPercent.value / 100).toFixed(2))
    form.discountRate = discountPercent.value / 100
  }
}

// 根据价格计算折扣
const calculateDiscount = () => {
  if (form.originalPrice > 0 && form.currentPrice > 0) {
    form.discountRate = parseFloat((form.currentPrice / form.originalPrice).toFixed(2))
    discountPercent.value = Math.round(form.discountRate * 100)
  }
}

// 加载详情
const loadDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/good-price/${id}`)
    if (res) {
      Object.assign(form, res)
      discountPercent.value = Math.round(form.discountRate * 100)
    } else {
      ElMessage.error('记录不存在')
    }
  } catch (error) {
    console.error('加载详情失败:', error)
    ElMessage.error('加载详情失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请完善必填信息')
    return
  }

  if (isCreate.value && !form.productId) {
    ElMessage.warning('请选择商品')
    return
  }

  submitting.value = true
  try {
    // 组装完整的提交数据
    const submitData = {
      id: form.id,
      shopId: form.shopId || selectedProduct.value?.shopId,  // 店铺ID（关键字段）
      productId: form.productId,
      productName: form.productName || selectedProduct.value?.productName,
      productImage: form.productImage || selectedProduct.value?.mainImage,
      originalPrice: form.originalPrice || selectedProduct.value?.price || 0,
      currentPrice: form.currentPrice,
      discountRate: form.discountRate,
      promotionType: form.promotionType,
      promotionLabel: form.promotionLabel,
      stock: form.stock || selectedProduct.value?.stock || 0,
      totalSold: form.totalSold || 0,
      sortOrder: form.sortOrder || 0,
      isRecommend: form.isRecommend,
      isHot: form.isHot,
      isNew: form.isNew,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status
    }
    
    console.log('提交数据:', submitData)

    if (isCreate.value) {
      await request.post('/api/good-price', submitData)
      ElMessage.success('添加成功')
    } else {
      await request.put(`/api/good-price/${form.id}`, submitData)
      ElMessage.success('保存成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (route.params.id) {
    await loadDetail()
  }
})
</script>

<style scoped lang="scss">
.good-price-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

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

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.detail-content {
  min-height: 400px;
}

.form-card, .preview-card, .price-card, .status-card {
  margin-bottom: 16px;
  border-radius: 8px;
  
  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1d2c;
}

.info-item {
  margin-bottom: 20px;
}

.info-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.info-value {
  font-size: 14px;
  color: #303133;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.6;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

:deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
  background-color: #f5f7fa;
  padding: 0 16px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  margin-top: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  
  .el-button {
    min-width: 100px;
    height: 40px;
    font-size: 14px;
  }
}

.selected-product-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  
  .product-info {
    flex: 1;
    
    .product-name {
      font-weight: 500;
      margin-bottom: 4px;
    }
    
    .product-price {
      font-size: 12px;
      color: #909399;
    }
  }
}

.card-header-with-tip {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.image-preview-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 280px;
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  position: relative;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 280px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  
  &:hover {
    transform: scale(1.02);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  
  :deep(img) {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.image-loading, .image-error {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  gap: 12px;
  color: #909399;
  
  div {
    font-size: 13px;
    margin-top: 8px;
  }
}

.price-preview {
  .price-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
      padding-bottom: 0;
    }
    
    &:first-child {
      padding-top: 0;
    }
  }
  
  .price-label {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }
  
  .price-value {
    font-weight: 600;
    font-size: 16px;
    
    &.original {
      text-decoration: line-through;
      color: #999;
      font-size: 14px;
    }
    
    &.current {
      color: #f56c6c;
      font-size: 20px;
      font-weight: 700;
    }
    
    &.discount {
      color: #67c23a;
      font-size: 16px;
    }
    
    &.rate {
      color: #e6a23c;
      font-size: 16px;
      background: linear-gradient(135deg, #ffd89b 0%, #e6a23c 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.status-label {
  font-size: 13px;
  color: #909399;
}
</style>
