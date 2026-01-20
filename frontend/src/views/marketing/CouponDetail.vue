<template>
  <div class="coupon-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Ticket /></el-icon>
        <h2 class="page-title">{{ isCreate ? '新增优惠券' : (isEdit ? '编辑优惠券' : '优惠券详情') }}</h2>
      </div>
      <div class="header-right">
                <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="coupon || isEdit">
        <el-row :gutter="24">
          <!-- 左侧：基本信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">券类型</span>
              </template>
              
              <template v-if="isEdit">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
                  <el-form-item label="券类型" prop="couponCategory">
                    <el-radio-group v-model="form.couponCategory">
                      <el-radio value="SHOP">店铺券</el-radio>
                      <el-radio value="UNIVERSAL">通用券</el-radio>
                    </el-radio-group>
                  </el-form-item>

                  <el-form-item v-if="form.couponCategory === 'SHOP'" label="选择店铺" prop="shopId">
                    <el-select v-model="form.shopId" filterable placeholder="请选择店铺" style="width: 100%">
                      <el-option v-for="shop in shopList" :key="shop.id" :label="`${shop.shopName} - ${shop.address || '无地址'}`" :value="shop.id" />
                    </el-select>
                  </el-form-item>

                  <el-form-item v-if="form.couponCategory === 'BRAND'" label="选择品牌" prop="brandId">
                    <el-select v-model="form.brandId" filterable placeholder="请选择品牌" style="width: 100%">
                      <el-option v-for="brand in brandList" :key="brand.id" :label="brand.name" :value="brand.id" />
                    </el-select>
                  </el-form-item>

                  <el-form-item v-if="form.couponCategory === 'CATEGORY'" label="选择品类" prop="categoryId">
                    <el-select v-model="form.categoryId" filterable placeholder="请选择品类" style="width: 100%">
                      <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
                    </el-select>
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">券类型</label>
                      <div class="info-value">
                        <el-tag v-if="coupon.couponCategory === 'SHOP'" type="warning">店铺券</el-tag>
                        <el-tag v-else-if="coupon.couponCategory === 'BRAND'" type="primary">品牌券</el-tag>
                        <el-tag v-else-if="coupon.couponCategory === 'CATEGORY'" type="success">品类券</el-tag>
                        <el-tag v-else type="info">通用券</el-tag>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">适用范围</label>
                      <div class="info-value">{{ coupon.shopName || coupon.brandName || coupon.categoryName || '全场通用' }}</div>
                    </div>
                  </el-col>
                </el-row>
                <el-row v-if="coupon.couponCategory === 'SHOP' && coupon.shopLocation" :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">店铺位置</label>
                      <div class="info-value">{{ coupon.shopLocation }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>

            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">优惠券信息</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="100px">
                  <el-form-item label="优惠券名称" prop="name" required>
                    <el-input v-model="form.name" placeholder="请输入优惠券名称" maxlength="50" show-word-limit />
                  </el-form-item>
                  
                  <el-form-item label="详细描述">
                    <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入详细描述" />
                  </el-form-item>

                  <el-form-item label="优惠券类型">
                    <el-radio-group v-model="form.type">
                      <el-radio value="DISCOUNT">折扣券</el-radio>
                      <el-radio value="CASH">现金券</el-radio>
                    </el-radio-group>
                  </el-form-item>

                  <el-form-item v-if="form.type === 'CASH'" label="优惠金额">
                    <el-input-number v-model="form.amount" :min="0.01" :precision="2" style="width: 100%" />
                  </el-form-item>

                  <el-form-item v-if="form.type === 'DISCOUNT'" label="折扣率">
                    <el-input-number v-model="form.amount" :min="0.1" :max="0.9" :step="0.1" :precision="1" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="使用门槛">
                    <el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width: 100%" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">优惠券名称</label>
                      <div class="info-value">{{ coupon.name || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">券码</label>
                      <div class="info-value code">{{ coupon.couponCode || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">详细描述</label>
                      <div class="info-value description">{{ coupon.description || '暂无描述' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">优惠券类型</label>
                      <div class="info-value">
                        <el-tag :type="coupon.type === 'DISCOUNT' ? 'warning' : 'success'">
                          {{ coupon.type === 'DISCOUNT' ? '折扣券' : '现金券' }}
                        </el-tag>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">优惠</label>
                      <div class="info-value price">
                        {{ coupon.type === 'DISCOUNT' ? (coupon.amount * 10).toFixed(1) + '折' : '¥' + coupon.amount }}
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">使用门槛</label>
                      <div class="info-value">{{ coupon.minAmount > 0 ? '满' + coupon.minAmount + '可用' : '无门槛' }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>

            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">领取设置</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="100px">
                  <el-form-item label="发放数量" required>
                    <el-input-number v-model="form.totalCount" :min="1" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="每人限领" required>
                    <el-input-number v-model="form.limitPerUser" :min="1" :max="10" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="优先级">
                    <el-input-number v-model="form.priority" :min="0" :max="100" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="排序">
                    <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">发放数量</label>
                      <div class="info-value">{{ coupon.totalCount || 0 }} 张</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">已领取</label>
                      <div class="info-value">{{ coupon.receivedCount || 0 }} 张</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">已使用</label>
                      <div class="info-value">{{ coupon.usedCount || 0 }} 张</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">每人限领</label>
                      <div class="info-value">{{ coupon.limitPerUser || 1 }} 张</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">优先级</label>
                      <div class="info-value">{{ coupon.priority || 0 }}</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="info-item">
                      <label class="info-label">排序</label>
                      <div class="info-value">{{ coupon.sortOrder || 0 }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>

            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">有效期设置</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="100px">
                  <el-form-item label="有效期类型">
                    <el-radio-group v-model="form.validityType">
                      <el-radio value="FIXED">固定日期</el-radio>
                      <el-radio value="RELATIVE">领取后生效</el-radio>
                    </el-radio-group>
                  </el-form-item>

                  <el-form-item v-if="form.validityType === 'FIXED'" label="有效期">
                    <el-row :gutter="10">
                      <el-col :span="12">
                        <el-date-picker v-model="form.startTime" type="datetime" placeholder="开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
                      </el-col>
                      <el-col :span="12">
                        <el-date-picker v-model="form.endTime" type="datetime" placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
                      </el-col>
                    </el-row>
                  </el-form-item>

                  <el-form-item v-if="form.validityType === 'RELATIVE'" label="有效天数">
                    <el-input-number v-model="form.validDays" :min="1" :max="365" style="width: 100%" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">有效期类型</label>
                      <div class="info-value">
                        <el-tag v-if="coupon.validityType === 'FIXED'" type="warning">固定日期</el-tag>
                        <el-tag v-else type="success">领取后 {{ coupon.validDays }} 天</el-tag>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="12" v-if="coupon.validityType === 'FIXED'">
                    <div class="info-item">
                      <label class="info-label">有效期</label>
                      <div class="info-value">{{ coupon.startTime }} ~ {{ coupon.endTime }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">状态设置</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="80px">
                  <el-form-item label="领券中心">
                    <el-switch v-model="form.isShown" :active-value="1" :inactive-value="0" active-text="展示" inactive-text="隐藏" />
                  </el-form-item>

                  <el-form-item label="启用状态">
                    <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <div class="info-item">
                  <label class="info-label">领券中心</label>
                  <div class="info-value">
                    <el-tag :type="coupon.isShown === 1 ? 'success' : 'info'">{{ coupon.isShown === 1 ? '展示中' : '已隐藏' }}</el-tag>
                  </div>
                </div>

                <div class="info-item">
                  <label class="info-label">启用状态</label>
                  <div class="info-value">
                    <el-tag :type="coupon.status === 1 ? 'success' : 'danger'">{{ coupon.status === 1 ? '启用' : '停用' }}</el-tag>
                  </div>
                </div>

                <div class="info-item">
                  <label class="info-label">有效期状态</label>
                  <div class="info-value">
                    <el-tag v-if="getValidityStatus(coupon) === 'valid'" type="success">生效中</el-tag>
                    <el-tag v-else-if="getValidityStatus(coupon) === 'expired'" type="info">已过期</el-tag>
                    <el-tag v-else type="warning">未开始</el-tag>
                  </div>
                </div>
              </template>
            </el-card>

            <el-card v-if="!isEdit && coupon" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">领取统计</span>
              </template>
              
              <div class="stats-info">
                <div class="stat-row">
                  <span class="stat-label">剩余库存</span>
                  <span class="stat-value">{{ (coupon.totalCount || 0) - (coupon.receivedCount || 0) }} 张</span>
                </div>
                <el-progress :percentage="calcPercentage(coupon)" :color="getProgressColor(coupon)" style="margin-top: 10px" />
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 编辑模式下的操作按钮 -->
        <div v-if="isEdit" class="action-footer">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="优惠券不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Edit, Ticket } from '@element-plus/icons-vue'
import { getCouponById, createCoupon, updateCoupon } from '@/api/coupon'
import { getShopList } from '@/api/shop'
import { getBrandList } from '@/api/brand'
import { getCategoryList } from '@/api/category'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const coupon = ref(null)
const formRef = ref(null)
const shopList = ref([])
const brandList = ref([])
const categoryList = ref([])

const isEdit = computed(() => route.path.includes('/edit'))
const isCreate = computed(() => !route.params.id)

const form = reactive({
  couponCategory: 'UNIVERSAL',
  shopId: null,
  brandId: null,
  categoryId: null,
  name: '',
  description: '',
  coverImage: '',
  type: 'CASH',
  amount: 10,
  minAmount: 0,
  totalCount: 100,
  limitPerUser: 1,
  priority: 0,
  sortOrder: 0,
  validityType: 'FIXED',
  startTime: '',
  endTime: '',
  validDays: 7,
  isShown: 1,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  couponCategory: [{ required: true, message: '请选择券类型', trigger: 'change' }]
}

const goBack = () => {
  router.push('/marketing/coupon')
}


const calcPercentage = (row) => {
  if (!row || !row.totalCount) return 0
  return Math.round(((row.receivedCount || 0) / row.totalCount) * 100)
}

const getProgressColor = (row) => {
  const percentage = calcPercentage(row)
  if (percentage >= 80) return '#f56c6c'
  if (percentage >= 50) return '#e6a23c'
  return '#67c23a'
}

const getValidityStatus = (coupon) => {
  if (!coupon) return 'unknown'
  const now = new Date()
  if (coupon.validityType === 'FIXED') {
    const start = new Date(coupon.startTime)
    const end = new Date(coupon.endTime)
    if (now < start) return 'pending'
    if (now > end) return 'expired'
    return 'valid'
  }
  return 'valid'
}

const loadCoupon = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getCouponById(id)
    if (res) {
      coupon.value = res
      if (isEdit.value) {
        Object.assign(form, res)
      }
    } else {
      ElMessage.error('优惠券不存在')
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
    ElMessage.error('加载优惠券失败')
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  try {
    const [shops, brands, categories] = await Promise.all([
      getShopList({ current: 1, size: 100 }),
      getBrandList({ current: 1, size: 100 }),
      getCategoryList({ current: 1, size: 100 })
    ])
    shopList.value = shops?.records || shops || []
    brandList.value = brands?.records || brands || []
    categoryList.value = categories?.records || categories || []
  } catch (error) {
    console.error('加载选项失败:', error)
  }
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const data = { ...form }
    
    // 同步店铺/品牌/品类名称
    if (data.couponCategory === 'SHOP' && data.shopId) {
      const shop = shopList.value.find(s => s.id === data.shopId)
      data.shopName = shop?.shopName || ''
      data.shopLocation = shop?.address || ''
    } else if (data.couponCategory === 'BRAND' && data.brandId) {
      const brand = brandList.value.find(b => b.id === data.brandId)
      data.brandName = brand?.name || ''
    } else if (data.couponCategory === 'CATEGORY' && data.categoryId) {
      const cat = categoryList.value.find(c => c.id === data.categoryId)
      data.categoryName = cat?.name || ''
    }
    
    if (isCreate.value) {
      await createCoupon(data)
      ElMessage.success('优惠券创建成功')
    } else {
      await updateCoupon({ id: route.params.id, ...data })
      ElMessage.success('优惠券更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存优惠券失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadOptions()
  if (route.params.id) {
    await loadCoupon()
  }
})
</script>

<style scoped lang="scss">
.coupon-detail-page {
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

.detail-content {
  min-height: 400px;
}

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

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
      font-size: 18px;
      font-weight: 600;
      color: #f56c6c;
    }
    
    &.code {
      font-family: monospace;
      background: #f5f7fa;
      padding: 4px 8px;
      border-radius: 4px;
    }
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

.image-display {
  .cover-image {
    width: 100%;
    max-height: 200px;
    border-radius: 8px;
  }
  
  .no-image {
    height: 150px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 8px;
    color: #909399;
  }
}

.stats-info {
  .stat-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .stat-label {
      color: #606266;
    }
    
    .stat-value {
      font-weight: 600;
      color: #303133;
    }
  }
}

.action-footer {
  margin-top: 16px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}
</style>
