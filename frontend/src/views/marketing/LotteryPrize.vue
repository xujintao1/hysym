<template>
  <div class="lottery-prize-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Present /></el-icon>
        <h2 class="page-title">{{ isEdit ? '编辑奖品' : '添加奖品' }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content">
      <el-row :gutter="24">
        <!-- 左侧：奖品信息 -->
        <el-col :span="16">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">奖品类型</span>
            </template>
            <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
              <el-form-item label="奖品类型" prop="type">
                <el-radio-group v-model="form.type" @change="handleTypeChange">
                  <el-radio value="POINTS">积分</el-radio>
                  <el-radio value="COUPON">优惠券</el-radio>
                  <el-radio value="GIFT">实物礼品</el-radio>
                  <el-radio value="THANKS">谢谢参与</el-radio>
                </el-radio-group>
              </el-form-item>
              
              <!-- 优惠券类型：选择关联优惠券 -->
              <el-form-item v-if="form.type === 'COUPON'" label="关联优惠券" prop="couponId">
                <el-select v-model="form.couponId" filterable placeholder="请选择要关联的优惠券" style="width: 100%" @change="handleCouponChange">
                  <el-option v-for="coupon in couponList" :key="coupon.id" 
                             :label="formatCouponLabel(coupon)" :value="coupon.id">
                    <div class="coupon-option">
                      <span class="coupon-name">{{ coupon.name }}</span>
                      <span class="coupon-info">面额¥{{ coupon.amount || coupon.discountAmount }}</span>
                      <span class="coupon-stock" :class="{ 'low-stock': getStock(coupon) <= 10 }">
                        库存: {{ getStock(coupon) === -1 ? '无限' : getStock(coupon) }}
                      </span>
                    </div>
                  </el-option>
                </el-select>
                <div class="form-tip">选择通用优惠券，中奖后自动发放到用户账户</div>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">奖品信息</span>
            </template>
            <el-form :model="form" :rules="rules" ref="formRef2" label-width="120px">
              <el-form-item label="奖品名称" prop="name">
                <el-input v-model="form.name" placeholder="如：100积分、10元优惠券、精美礼品" maxlength="50" show-word-limit />
              </el-form-item>
              
              <el-form-item label="奖品价值" v-if="form.type !== 'THANKS'">
                <el-input-number v-model="form.value" :min="0" :step="10" style="width: 200px" />
                <span class="form-tip">
                  {{ form.type === 'POINTS' ? '积分数量' : (form.type === 'COUPON' ? '优惠券面额（元）' : '礼品价值（元）') }}
                </span>
              </el-form-item>

              <el-form-item label="奖品图片" v-if="form.type === 'GIFT'">
                <ImageUpload v-model="form.image" tip="建议尺寸: 200x200px, 支持jpg/png格式" />
              </el-form-item>
              
              <el-form-item label="礼品说明" v-if="form.type === 'GIFT'">
                <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入礼品详细说明，如领取方式、有效期等" />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">概率与库存</span>
            </template>
            <el-form :model="form" label-width="120px">
              <el-form-item label="中奖概率">
                <el-input-number v-model="form.probability" :min="0" :max="100" :precision="2" :step="1" style="width: 200px" />
                <span class="form-tip">%（建议所有奖品概率总和为100%）</span>
              </el-form-item>
              
              <el-form-item label="库存数量">
                <el-input-number v-model="form.stock" :min="0" style="width: 200px" />
                <span class="form-tip">0表示无限量供应</span>
              </el-form-item>
              
              <el-form-item label="排序位置">
                <el-input-number v-model="form.sortOrder" :min="0" :max="8" style="width: 200px" />
                <span class="form-tip">0-8，盲盒随机展示，无需严格排序</span>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
        
        <!-- 右侧：状态与预览 -->
        <el-col :span="8">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">状态设置</span>
            </template>
            <el-form :model="form" label-width="80px">
              <el-form-item label="启用状态">
                <el-switch v-model="form.status" :active-value="1" :inactive-value="0" 
                           active-text="启用" inactive-text="停用" />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="form-card preview-card" shadow="never">
            <template #header>
              <span class="card-title">奖品预览</span>
            </template>
            <div class="prize-preview">
              <div class="preview-icon" :class="form.type.toLowerCase()">
                <el-icon :size="40">
                  <Coin v-if="form.type === 'POINTS'" />
                  <Ticket v-else-if="form.type === 'COUPON'" />
                  <Present v-else-if="form.type === 'GIFT'" />
                  <Close v-else />
                </el-icon>
              </div>
              <div class="preview-name">{{ form.name || '奖品名称' }}</div>
              <div class="preview-value" v-if="form.type !== 'THANKS'">
                价值：{{ form.type === 'POINTS' ? form.value + '积分' : '¥' + form.value }}
              </div>
              <div class="preview-probability">中奖概率：{{ form.probability }}%</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 底部操作栏 -->
      <div class="action-footer">
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          <el-icon><Check /></el-icon>
          保存奖品
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { Present, Back, Check, Coin, Ticket, Close } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)
const couponList = ref([])

const prizeId = computed(() => route.params.id)
const isEdit = computed(() => prizeId.value && prizeId.value !== 'add')

const form = reactive({
  id: null,
  lotteryId: 1,
  name: '',
  type: 'POINTS',
  value: 0,
  probability: 0,
  stock: 0,
  sortOrder: 0,
  status: 1,
  couponId: null,
  image: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入奖品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择奖品类型', trigger: 'change' }],
  couponId: [{ required: true, message: '请选择关联优惠券', trigger: 'change' }]
}

onMounted(() => {
  loadCoupons()
  if (isEdit.value) {
    loadPrize()
  }
})

// 加载通用优惠券列表
async function loadCoupons() {
  try {
    const res = await request.get('/api/coupon/list', { params: { category: 'UNIVERSAL', status: 1, size: 100 } })
    // 后端返回 {code, data: {records: [...], total, ...}}
    const records = res.data?.records || res.records || res.data || res.list || res || []
    console.log('优惠券列表:', records)
    couponList.value = Array.isArray(records) ? records : []
  } catch (e) {
    console.error('加载优惠券失败:', e)
  }
}

async function loadPrize() {
  try {
    const list = await request.get('/api/lottery/admin/prizes')
    const prize = list.find(p => p.id == prizeId.value)
    if (prize) {
      Object.assign(form, prize)
      // 如果是优惠券类型，等待优惠券列表加载后同步实时库存
      if (prize.type === 'COUPON' && prize.couponId) {
        syncCouponStock(prize.couponId)
      }
    }
  } catch (e) {
    console.error('加载奖品失败:', e)
  }
}

// 同步优惠券实时库存（编辑时使用）
function syncCouponStock(couponId) {
  // 等待优惠券列表加载完成
  const trySync = () => {
    if (couponList.value.length > 0) {
      const coupon = couponList.value.find(c => c.id === couponId)
      if (coupon) {
        const stock = getStock(coupon)
        console.log('同步优惠券实时库存:', stock)
        form.stock = stock === -1 ? 0 : stock
      }
    } else {
      // 如果列表还没加载，100ms后重试
      setTimeout(trySync, 100)
    }
  }
  trySync()
}

// 类型变更处理
function handleTypeChange(type) {
  form.couponId = null
  if (type === 'THANKS') {
    form.value = 0
  }
}

// 获取优惠券剩余库存
function getStock(coupon) {
  // 优先使用后端计算好的remainingCount
  if (coupon.remainingCount !== undefined && coupon.remainingCount !== null) {
    return coupon.remainingCount
  }
  // 否则自己计算
  if (!coupon.totalCount || coupon.totalCount === 0) {
    return -1 // 无限量
  }
  const received = coupon.receivedCount || 0
  return coupon.totalCount - received
}

// 格式化优惠券标签
function formatCouponLabel(coupon) {
  const amount = coupon.amount || coupon.discountAmount || 0
  const stock = getStock(coupon)
  const stockText = stock === -1 ? '无限' : stock
  return `${coupon.name} (面额¥${amount}, 库存:${stockText})`
}

// 选择优惠券时自动同步库存和奖品价值
function handleCouponChange(couponId) {
  const coupon = couponList.value.find(c => c.id === couponId)
  console.log('选择优惠券:', couponId, '数据:', coupon)
  if (coupon) {
    console.log('优惠券库存信息: totalCount=', coupon.totalCount, 'receivedCount=', coupon.receivedCount)
    const stock = getStock(coupon)
    console.log('计算得到库存:', stock)
    // 自动同步库存（无限量时设为0表示不限）
    form.stock = stock === -1 ? 0 : stock
    // 自动同步奖品价值（优惠券面额）
    form.value = coupon.amount || coupon.discountAmount || 0
    // 自动填充奖品名称（如果为空）
    if (!form.name) {
      form.name = coupon.name
    }
  }
}

async function handleSave() {
  try {
    await formRef.value.validate()
    saving.value = true
    
    if (isEdit.value) {
      await request.put(`/api/lottery/admin/prizes/${prizeId.value}`, form)
    } else {
      await request.post('/api/lottery/admin/prizes', form)
    }
    
    ElMessage.success('保存成功')
    goBack()
  } catch (e) {
    if (e !== false) {
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}

function goBack() {
  router.push('/marketing/lottery?tab=prizes')
}
</script>

<style scoped lang="scss">
.lottery-prize-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 8px;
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

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
}

.form-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-title {
  font-weight: 600;
  color: #1a1d2c;
}

.form-tip {
  margin-left: 12px;
  color: #909399;
  font-size: 13px;
}

.preview-card {
  .prize-preview {
    text-align: center;
    padding: 20px;
  }
  
  .preview-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 16px;
    
    &.points {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
    }
    
    &.coupon {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      color: #fff;
    }
    
    &.gift {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      color: #fff;
    }
    
    &.thanks {
      background: #f5f5f5;
      color: #909399;
    }
  }
  
  .preview-name {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .preview-value {
    font-size: 14px;
    color: #f56c6c;
    margin-bottom: 4px;
  }
  
  .preview-probability {
    font-size: 13px;
    color: #909399;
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

// 优惠券选项样式
.coupon-option {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  
  .coupon-name {
    flex: 1;
    font-weight: 500;
    color: #303133;
  }
  
  .coupon-info {
    color: #f56c6c;
    font-size: 13px;
  }
  
  .coupon-stock {
    color: #67c23a;
    font-size: 13px;
    padding: 2px 8px;
    background: #f0f9eb;
    border-radius: 4px;
    
    &.low-stock {
      color: #e6a23c;
      background: #fdf6ec;
    }
  }
}
</style>
