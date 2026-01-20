<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>{{ pageTitle }}</h2>
      </div>
      <div class="header-right">
        <el-button :icon="ArrowLeft" @click="goBack">返回列表</el-button>
      </div>
    </div>

    <!-- 查看模式 -->
    <el-card v-if="mode === 'view'" v-loading="loading" shadow="hover" class="detail-card">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="商品ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="商品分类">
          <el-tag :type="getCategoryType(detail.category)">{{ getCategoryText(detail.category) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联优惠券" v-if="detail.category === 'COUPON'">
          <span v-if="detail.couponId">优惠券ID: {{ detail.couponId }}</span>
          <span v-else style="color: #f56c6c">未关联优惠券</span>
        </el-descriptions-item>
        <el-descriptions-item label="优惠券剩余库存" v-if="detail.category === 'COUPON' && detail.couponId">
          <span style="color: #67c23a; font-weight: bold;">{{ detail.couponRemainingStock ?? '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="所需积分">
          <span class="points-price">{{ detail.pointsPrice }} 积分</span>
        </el-descriptions-item>
        <el-descriptions-item label="市场价">¥{{ detail.originalPrice || 0 }}</el-descriptions-item>
        <el-descriptions-item label="库存数量">{{ detail.stock }}</el-descriptions-item>
        <el-descriptions-item label="已兑换数量">{{ detail.exchangedCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="每人限兑">{{ detail.limitPerUser || '不限' }}</el-descriptions-item>
        <el-descriptions-item label="排序权重">{{ detail.sortOrder || 0 }}</el-descriptions-item>
        <el-descriptions-item label="商品状态">
          <el-tag :type="detail.status === 1 ? 'success' : 'info'">{{ detail.status === 1 ? '上架中' : '已下架' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品图片" :span="2">
          <el-image v-if="detail.image" :src="detail.image" style="width: 120px; height: 120px; border-radius: 8px" fit="cover" :preview-src-list="[detail.image]" />
          <span v-else>暂无图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">
          <div class="description-text">{{ detail.description || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detail.updatedAt }}</el-descriptions-item>
      </el-descriptions>
      
      </el-card>

    <!-- 编辑/新增模式 -->
    <el-card v-else v-loading="loading" shadow="hover" class="form-card">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="120px">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="category">
              <el-select v-model="form.category" placeholder="选择分类" style="width: 100%">
                <el-option label="优惠券" value="COUPON" />
                <el-option label="礼品" value="GIFT" />
                <!-- <el-option label="虚拟商品" value="VIRTUAL" /> -->
                <!-- <el-option label="通用" value="GENERAL" /> -->
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <!-- 优惠券类型时显示关联优惠券选择 -->
        <el-row :gutter="24" v-if="form.category === 'COUPON'">
          <el-col :span="24">
            <el-form-item label="关联优惠券" prop="couponId" :rules="[{ required: form.category === 'COUPON', message: '请选择关联优惠券', trigger: 'change' }]">
              <el-select v-model="form.couponId" placeholder="选择要发放的优惠券" style="width: 100%" filterable @change="onCouponSelect">
                <el-option v-for="c in couponList" :key="c.id" :label="`${c.name} (${getCouponTypeText(c)})`" :value="c.id">
                  <div style="display: flex; justify-content: space-between; align-items: center; gap: 12px;">
                    <div style="display: flex; align-items: center; gap: 8px;">
                      <el-tag :type="getCouponTagType(c)" size="small">{{ getCouponTypeText(c) }}</el-tag>
                      <span>{{ c.name }}</span>
                    </div>
                    <div style="display: flex; align-items: center; gap: 12px;">
                      <span style="color: #ff4757; font-weight: bold;">满{{ c.minAmount }}减{{ c.amount }}</span>
                      <span style="color: #909399; font-size: 12px;">库存: {{ getCouponStock(c) }}</span>
                    </div>
                  </div>
                </el-option>
              </el-select>
              <div class="form-tip">用户兑换后，该优惠券将自动发放至用户卡包（库存与优惠券同步）</div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="所需积分" prop="pointsPrice">
              <el-input-number v-model="form.pointsPrice" :min="1" :max="99999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="市场价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="库存数量" prop="stock">
              <el-input-number v-model="form.stock" :min="0" :max="99999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每人限兑">
              <el-input-number v-model="form.limitPerUser" :min="0" placeholder="0表示不限" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="排序权重">
              <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="商品图片">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            accept=".jpg,.jpeg,.png,.gif,.webp"
          >
            <div class="upload-wrapper">
              <el-image v-if="form.image" :src="form.image" class="uploaded-image" fit="cover" />
              <div v-else class="upload-placeholder">
                <el-icon :size="32"><Plus /></el-icon>
                <div class="upload-text">点击上传</div>
              </div>
              <!-- 悬浮遮罩层 -->
              <div v-if="form.image" class="upload-overlay">
                <el-icon :size="24"><Edit /></el-icon>
                <span>点击更换</span>
              </div>
            </div>
          </el-upload>
          <div class="upload-tip">支持 JPG/PNG/GIF/WEBP 格式，大小不超过2MB，建议尺寸 400x400</div>
        </el-form-item>
        
        <!-- 使用说明字段（礼品类显示） -->
        <el-row :gutter="24" v-if="form.category !== 'COUPON'">
          <el-col :span="12">
            <el-form-item label="有效期">
              <el-input v-model="form.validPeriod" placeholder="如：兑换后30天内有效" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用时间">
              <el-input v-model="form.useTime" placeholder="如：周一至周日 09:00-22:00" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="使用须知" v-if="form.category !== 'COUPON'">
          <el-input v-model="form.useNotice" type="textarea" :rows="4" placeholder="多条须知请用换行分隔，如：&#10;1、凭兑换码到客服台领取&#10;2、每人限兑一次&#10;3、逾期作废" />
          <div class="form-tip">多条须知请用换行分隔，将在小程序中分条显示</div>
        </el-form-item>
        
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
        </el-form-item>
      </el-form>
      
      <div class="footer-actions">
        <el-button size="large" @click="goBack">取消</el-button>
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '创建商品' }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const detail = ref(null)

// 图片上传配置
const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  const isValidType = allowedTypes.includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isValidType) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WEBP 格式的图片')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200 && response.data) {
    form.image = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const mode = computed(() => {
  if (route.path.includes('/add')) return 'add'
  if (route.path.includes('/edit')) return 'edit'
  return 'view'
})

const isEdit = computed(() => mode.value === 'edit')
const pageTitle = computed(() => {
  if (mode.value === 'add') return '新增积分商品'
  if (mode.value === 'edit') return '编辑积分商品'
  return '积分商品详情'
})

const form = reactive({
  name: '',
  category: 'GENERAL',
  couponId: null,  // 关联优惠券ID
  pointsPrice: 100,
  originalPrice: 0,
  stock: 100,
  limitPerUser: 0,
  sortOrder: 0,
  status: 1,
  image: '',
  description: ''
})

// 优惠券列表
const couponList = ref([])

// 加载优惠券列表
const loadCouponList = async () => {
  try {
    // 1. 加载所有启用的优惠券
    const couponRes = await request({ url: '/api/coupon/list', method: 'get', params: { status: 1, size: 100 } })
    let allCoupons = couponRes?.records || couponRes || []
    console.log('📋 加载优惠券总数:', allCoupons.length)
    
    // 2. 加载所有积分商品，获取已使用的优惠券ID列表
    const productsRes = await request({ url: '/api/points-mall/products', method: 'get', params: { size: 1000 } })
    const allProducts = productsRes?.records || productsRes || []
    console.log('📦 加载积分商品总数:', allProducts.length)
    
    // 3. 提取所有已使用的优惠券ID（排除当前编辑的商品）
    const currentProductId = route.params.id ? parseInt(route.params.id) : null
    console.log('🔑 当前编辑商品ID:', currentProductId)
    
    const usedCouponProducts = allProducts.filter(p => {
      const isCouponType = p.category === 'COUPON'
      const hasCouponId = p.couponId != null && p.couponId !== ''
      const isNotCurrent = p.id !== currentProductId
      return isCouponType && hasCouponId && isNotCurrent
    })
    
    console.log('🎫 已使用优惠券的积分商品:', usedCouponProducts.map(p => ({
      商品ID: p.id,
      商品名: p.name,
      优惠券ID: p.couponId
    })))
    
    const usedCouponIds = usedCouponProducts.map(p => p.couponId)
    console.log('🚫 已使用的优惠券ID列表:', usedCouponIds)
    
    // 4. 过滤掉已被使用的优惠券
    couponList.value = allCoupons.filter(c => {
      const isUsed = usedCouponIds.includes(c.id)
      if (isUsed) {
        console.log('❌ 过滤掉已使用的优惠券:', c.id, c.name)
      }
      return !isUsed
    })
    
    console.log('✅ 可用优惠券数量:', couponList.value.length)
    console.log('✅ 可用优惠券列表:', couponList.value.map(c => ({ ID: c.id, 名称: c.name })))
  } catch (e) {
    console.error('❌ 加载优惠券列表失败', e)
  }
}

// 获取优惠券类型文本
const getCouponTypeText = (coupon) => {
  if (coupon.shopId) return '店铺券'
  if (coupon.couponCategory === 'BRAND') return '品牌券'
  if (coupon.couponCategory === 'CATEGORY') return '品类券'
  return '通用券'
}

// 获取优惠券类型标签颜色
const getCouponTagType = (coupon) => {
  if (coupon.shopId) return 'warning'
  if (coupon.couponCategory === 'BRAND') return 'success'
  if (coupon.couponCategory === 'CATEGORY') return 'info'
  return ''
}

// 获取优惠券剩余库存
const getCouponStock = (coupon) => {
  const total = coupon.totalCount || 0
  const received = coupon.receivedCount || 0
  return total - received
}

// 选择优惠券后自动填充商品信息
const onCouponSelect = (couponId) => {
  const coupon = couponList.value.find(c => c.id === couponId)
  if (!coupon) return
  
  // 自动填充商品名称
  form.name = coupon.name
  
  // 自动填充库存（优惠券剩余库存）
  form.stock = getCouponStock(coupon)
  
  // 自动填充每人限兑（使用优惠券的限领数量）
  form.limitPerUser = coupon.limitPerUser || 1
  
  // 自动填充商品描述
  const typeText = getCouponTypeText(coupon)
  const validText = coupon.validDays ? `领取后${coupon.validDays}天内有效` : '详见优惠券规则'
  form.description = `${typeText}｜满${coupon.minAmount}元减${coupon.amount}元｜${validText}`
  
  // 自动填充市场价（优惠券面值）
  form.originalPrice = coupon.amount || 0
  
  // 如果优惠券有封面图片，自动填充（字段名是coverImage）
  if (coupon.coverImage) {
    form.image = coupon.coverImage
  } else if (coupon.brandLogo) {
    // 如果没有封面图，使用品牌Logo
    form.image = coupon.brandLogo
  }
  
  ElMessage.success('已根据优惠券信息自动填充')
}

const formRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  pointsPrice: [{ required: true, message: '请输入所需积分', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const loadDetail = async () => {
  const id = route.params.id
  if (!id) return
  
  loading.value = true
  try {
    const res = await request({ url: `/api/points-mall/products/${id}`, method: 'get' })
    if (res) {
      detail.value = res
      if (mode.value === 'edit') {
        Object.assign(form, res)
      }
    } else {
      ElMessage.error('商品不存在')
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    const url = isEdit.value 
      ? `/api/points-mall/admin/products/${route.params.id}` 
      : '/api/points-mall/admin/products'
    const method = isEdit.value ? 'put' : 'post'
    
    await request({ url, method, data: form })
    ElMessage.success(isEdit.value ? '保存成功' : '创建成功')
    router.push('/points/mall')
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

const goBack = () => router.push('/points/mall')
const goEdit = (id) => router.push(`/points/mall/edit/${id}`)

const getCategoryText = (category) => {
  const map = { COUPON: '优惠券', GIFT: '礼品', VIRTUAL: '虚拟商品', GENERAL: '通用' }
  return map[category] || category
}

const getCategoryType = (category) => {
  const map = { COUPON: 'success', GIFT: 'warning', VIRTUAL: 'info', GENERAL: '' }
  return map[category] || ''
}

onMounted(() => {
  loadCouponList()  // 加载优惠券列表
  if (route.params.id) loadDetail()
})
</script>

<style scoped>
.admin-page-container { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; padding: 20px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.header-left h2 { margin: 0; font-size: 24px; color: #2c3e50; font-weight: 600; }
.detail-card, .form-card { border-radius: 12px; border: none; }
.footer-actions { display: flex; justify-content: center; gap: 20px; margin-top: 24px; padding-top: 24px; border-top: 1px solid #eee; }
.points-price { color: #ff4757; font-weight: bold; font-size: 16px; }
.description-text { white-space: pre-wrap; line-height: 1.6; }
.image-uploader { display: inline-block; }
.image-uploader :deep(.el-upload) { border: 2px dashed #dcdfe6; border-radius: 8px; cursor: pointer; transition: border-color 0.3s; overflow: hidden; }
.image-uploader :deep(.el-upload:hover) { border-color: #409eff; }
.uploaded-image { width: 150px; height: 150px; display: block; }
.upload-placeholder { width: 150px; height: 150px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #8c939d; background: #fafafa; }
.upload-text { margin-top: 8px; font-size: 14px; }
.upload-tip { margin-top: 8px; font-size: 12px; color: #909399; }
.form-tip { margin-top: 8px; font-size: 12px; color: #67c23a; }
.upload-wrapper { position: relative; width: 150px; height: 150px; }
.upload-overlay { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; opacity: 0; transition: opacity 0.3s; cursor: pointer; border-radius: 8px; }
.upload-wrapper:hover .upload-overlay { opacity: 1; }
</style>
