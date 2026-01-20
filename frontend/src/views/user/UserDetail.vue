<template>
  <div class="user-detail-page">
    <!-- 返回按钮和标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">用户详情</h2>
      </div>
      <div class="header-actions">
        <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
      </div>
    </div>

    <div class="detail-container" v-loading="loading">
      <!-- 用户基本信息卡片 -->
      <el-card class="info-card" shadow="never">
        <div class="user-profile">
          <el-avatar :size="80" :src="userInfo.avatar">
            <el-icon :size="40"><User /></el-icon>
          </el-avatar>
          <div class="user-main-info">
            <div class="user-name">
              {{ userInfo.nickname || '未设置昵称' }}
              <el-tag :type="userInfo.hasCard === 1 ? 'success' : 'info'" size="small">
                {{ userInfo.hasCard === 1 ? '会员' : '非会员' }}
              </el-tag>
              <el-tag v-if="userInfo.status === 0" type="danger" size="small">已禁用</el-tag>
            </div>
            <div class="user-meta">
              <span><el-icon><Phone /></el-icon> {{ userInfo.phone || '未绑定' }}</span>
              <span><el-icon><Calendar /></el-icon> 注册{{ formatDate(userInfo.createTime) }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 资产概览 -->
      <div class="assets-section">
        <div class="section-title">资产概览</div>
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="asset-card points">
              <div class="asset-icon">💰</div>
              <div class="asset-info">
                <div class="asset-value">{{ userInfo.points || 0 }}</div>
                <div class="asset-label">积分</div>
              </div>
              <el-button size="small" type="primary" plain @click="showPointsDialog">调整</el-button>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="asset-card balance">
              <div class="asset-icon">💳</div>
              <div class="asset-info">
                <div class="asset-value">¥{{ stats.balance || '0.00' }}</div>
                <div class="asset-label">会员卡余额</div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="asset-card coupons">
              <div class="asset-icon">🎫</div>
              <div class="asset-info">
                <div class="asset-value">{{ couponCount }}</div>
                <div class="asset-label">优惠券</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 详细信息 -->
      <el-card class="detail-card" shadow="never">
        <template #header>
          <span class="card-title">详细信息</span>
        </template>
        <el-descriptions :column="2" >
          <el-descriptions-item label="用户ID">{{ userInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="微信OpenID">
            <span class="openid-text">{{ userInfo.openid || '未绑定' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="性别">
            {{ userInfo.gender === 1 ? '男' : userInfo.gender === 2 ? '女' : '未知' }}
          </el-descriptions-item>
          <el-descriptions-item label="成长值">{{ userInfo.growthValue || 0 }}</el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ formatDate(userInfo.lastLoginTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">
            <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'" size="small">
              {{ userInfo.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 消费统计 -->
      <el-card class="stats-card" shadow="never">
        <template #header>
          <span class="card-title">消费统计</span>
        </template>
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-value">¥{{ stats.totalConsume || '0.00' }}</div>
              <div class="stat-label">累计消费</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-value">{{ stats.orderCount || 0 }}</div>
              <div class="stat-label">订单数量</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-value">¥{{ stats.avgOrderAmount || '0.00' }}</div>
              <div class="stat-label">平均客单价</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-value">{{ stats.balance || '0.00' }}</div>
              <div class="stat-label">会员卡余额</div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <!-- 订单记录 -->
      <el-card class="orders-card" shadow="never">
        <template #header>
          <div class="card-header-flex">
            <span class="card-title">订单记录 ({{ recentOrders.length }})</span>
            <el-button type="primary" link @click="viewAllOrders">查看全部</el-button>
          </div>
        </template>
        <div class="table-scroll-container">
          <el-table :data="recentOrders" style="width: 100%" empty-text="暂无订单记录" :max-height="300" >
            <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
            <el-table-column prop="payAmount" label="金额" min-width="100" align="right" >
              <template #default="{ row }">
                <span class="amount-text">¥{{ row.payAmount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderStatus" label="状态" min-width="100" align="center" >
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.orderStatus)" size="small">
                  {{ getOrderStatusText(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" min-width="160" align="center" >
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>

      <!-- 优惠券列表 -->
      <el-card class="coupons-card" shadow="never">
        <template #header>
          <div class="card-header-flex">
            <span class="card-title">优惠券({{ userCoupons.length }})</span>
            <el-button type="primary" link @click="showCouponDialog">发放优惠券</el-button>
          </div>
        </template>
        <div class="table-scroll-container">
          <el-table :data="userCoupons" style="width: 100%" empty-text="暂无优惠券" :max-height="300" >
            <el-table-column prop="couponName" label="优惠券名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="couponCategory" label="类型" min-width="100" align="center" >
              <template #default="{ row }">
                <el-tag :type="getCouponCategoryTagType(row.couponCategory)" size="small" effect="plain">
                  {{ getCouponCategoryText(row.couponCategory) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" min-width="80" align="center" >
              <template #default="{ row }">
                <el-tag :type="getCouponStatusType(row)" size="small">
                  {{ getCouponStatusText(row) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="expireTime" label="过期时间" min-width="160" align="center" >
              <template #default="{ row }">{{ formatDate(row.expireTime) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>

    <!-- 积分调整对话框 -->
    <el-dialog v-model="pointsDialogVisible" title="调整积分" width="400px">
      <el-form :model="pointsForm" label-width="80px">
        <el-form-item label="当前积分">
          <span class="current-value">{{ userInfo.points || 0 }}</span>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-radio-group v-model="pointsForm.type">
            <el-radio label="add">增加</el-radio>
            <el-radio label="reduce">扣减</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数量">
          <el-input-number v-model="pointsForm.amount" :min="1" :max="99999" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="pointsForm.remark" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPoints" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 余额调整对话框 -->
    <el-dialog v-model="balanceDialogVisible" title="调整余额" width="400px">
      <el-form :model="balanceForm" label-width="80px">
        <el-form-item label="当前余额">
          <span class="current-value">¥{{ userInfo.balance || '0.00' }}</span>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-radio-group v-model="balanceForm.type">
            <el-radio label="add">充值</el-radio>
            <el-radio label="reduce">扣减</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="balanceForm.amount" :min="0.01" :precision="2" :step="10" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="balanceForm.remark" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="balanceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBalance" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发放优惠券对话框 -->
    <el-dialog v-model="couponDialogVisible" title="发放优惠券" width="500px">
      <el-form :model="couponForm" label-width="100px">
        <el-form-item label="选择优惠券">
          <el-select v-model="couponForm.couponId" placeholder="请选择优惠券" style="width: 100%">
            <el-option 
              v-for="coupon in availableCoupons" 
              :key="coupon.id" 
              :label="coupon.name" 
              :value="coupon.id"
            >
              <span>{{ coupon.name }}</span>
              <span style="color: #999; margin-left: 10px;">
                {{ coupon.type === 1 ? `{coupon.minAmount}{coupon.discount}` : `${coupon.discount}折` }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="couponDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCoupon" :loading="submitting">确定发放</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, User, Phone, Calendar } from '@element-plus/icons-vue'
import { 
  getMemberDetail, 
  getMemberStats,
  adjustMemberPoints, 
  adjustMemberBalance,
  getMemberOrders,
  getMemberCoupons,
  grantCouponToMember
} from '@/api/user'
import { getCouponList } from '@/api/marketing'

const route = useRoute()
const router = useRouter()
const userId = ref(null)
const loading = ref(false)
const submitting = ref(false)

// 用户数据
const userInfo = ref({})
const stats = ref({})
const recentOrders = ref([])
const userCoupons = ref([])
const couponCount = ref(0)
const availableCoupons = ref([])

// 对话框
const pointsDialogVisible = ref(false)
const balanceDialogVisible = ref(false)
const couponDialogVisible = ref(false)

// 表单
const pointsForm = ref({ type: 'add', amount: 100, remark: '' })
const balanceForm = ref({ type: 'add', amount: 100, remark: '' })
const couponForm = ref({ couponId: null })

// 返回
const goBack = () => {
  router.back()
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 订单状态
const getOrderStatusType = (status) => {
  const map = { 1: 'warning', 2: 'primary', 3: 'info', 4: 'success', 5: 'info', 6: 'danger' }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  const map = { 1: '待支付', 2: '已支付', 3: '已发货', 4: '已完成', 5: '已取消', 6: '已退款' }
  return map[status] || '未知'
}

// 优惠券状态（需要判断过期时间）
const getCouponStatusType = (coupon) => {
  if (coupon.status === 1) return 'info' // 已使用
  // 检查是否过期
  if (coupon.expireTime && new Date(coupon.expireTime) < new Date()) {
    return 'danger' // 已过期
  }
  return 'success' // 可用
}

const getCouponStatusText = (coupon) => {
  if (coupon.status === 1) return '已使用'
  // 检查是否过期
  if (coupon.expireTime && new Date(coupon.expireTime) < new Date()) {
    return '已过期'
  }
  return '可用'
}

// 获取优惠券分类文本
const getCouponCategoryText = (category) => {
  const categoryMap = {
    'SHOP': '店铺券',
    'BRAND': '品牌券',
    'CATEGORY': '品类券',
    'UNIVERSAL': '通用券'
  }
  return categoryMap[category] || '通用券'
}

// 获取优惠券分类标签类型
const getCouponCategoryTagType = (category) => {
  const typeMap = {
    'SHOP': 'success',
    'BRAND': 'primary',
    'CATEGORY': 'warning',
    'UNIVERSAL': 'info'
  }
  return typeMap[category] || 'info'
}

// 加载用户数据
const loadUserData = async () => {
  loading.value = true
  try {
    // 用户详情
    const detailRes = await getMemberDetail(userId.value)
    userInfo.value = detailRes?.data || detailRes || {}
    
    // 消费统计
    const statsRes = await getMemberStats(userId.value)
    stats.value = statsRes?.data || statsRes || {}
    console.log('消费统计数据:', stats.value)
    
    // 订单记录（获取更多）
    const ordersRes = await getMemberOrders(userId.value, { page: 1, size: 20 })
    const ordersData = ordersRes?.data || ordersRes
    recentOrders.value = ordersData?.records || ordersData || []
    
    // 优惠券
    const couponsRes = await getMemberCoupons(userId.value)
    userCoupons.value = couponsRes?.data || couponsRes || []
    couponCount.value = Array.isArray(userCoupons.value) ? userCoupons.value.filter(c => c.status === 0).length : 0
    
  } catch (error) {
    console.error('加载用户数据失败:', error)
    ElMessage.error('加载用户数据失败')
  } finally {
    loading.value = false
  }
}

// 加载可用优惠券
const loadAvailableCoupons = async () => {
  try {
    const res = await getCouponList({ status: 1, page: 1, size: 100 })
    availableCoupons.value = res?.records || []
  } catch (error) {
    console.error('加载优惠券失败', error)
  }
}

// 编辑资料
const handleEdit = () => {
  ElMessage.info('编辑功能开发中')
}

// 查看全部订单
const viewAllOrders = () => {
  router.push({ path: '/order/list', query: { userId: userId.value } })
}

// 显示对话框
const showPointsDialog = () => {
  pointsForm.value = { type: 'add', amount: 100, remark: '' }
  pointsDialogVisible.value = true
}

const showBalanceDialog = () => {
  if (userInfo.value.hasCard !== 1) {
    ElMessage.warning('该用户未开通会员卡')
    return
  }
  balanceForm.value = { type: 'add', amount: 100, remark: '' }
  balanceDialogVisible.value = true
}

const showCouponDialog = () => {
  couponForm.value = { couponId: null }
  couponDialogVisible.value = true
}

// 提交积分调整
const submitPoints = async () => {
  submitting.value = true
  try {
    // 转换为后端期望的数据格式
    const data = {
      userId: userId.value,
      points: pointsForm.value.amount,
      type: pointsForm.value.type === 'add' ? 1 : 2,  // 1增加 2减少
      reason: pointsForm.value.remark || (pointsForm.value.type === 'add' ? '管理员增加' : '管理员扣减')
    }
    await adjustMemberPoints(data)
    ElMessage.success('积分调整成功')
    pointsDialogVisible.value = false
    loadUserData()
  } catch (error) {
    ElMessage.error('积分调整失败')
  } finally {
    submitting.value = false
  }
}

// 提交余额调整
const submitBalance = async () => {
  submitting.value = true
  try {
    await adjustMemberBalance(userId.value, {
      type: balanceForm.value.type,
      amount: balanceForm.value.amount,
      remark: balanceForm.value.remark || (balanceForm.value.type === 'add' ? '管理员充值' : '管理员扣减')
    })
    ElMessage.success('余额调整成功')
    balanceDialogVisible.value = false
    loadUserData()
  } catch (error) {
    ElMessage.error('余额调整失败')
  } finally {
    submitting.value = false
  }
}

// 提交发放优惠券
const submitCoupon = async () => {
  if (!couponForm.value.couponId) {
    ElMessage.warning('请选择优惠券')
    return
  }
  submitting.value = true
  try {
    await grantCouponToMember({
      userId: userId.value,
      couponId: couponForm.value.couponId
    })
    ElMessage.success('优惠券发放成功')
    couponDialogVisible.value = false
    loadUserData()
  } catch (error) {
    ElMessage.error('优惠券发放失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  userId.value = route.params.id
  if (userId.value) {
    loadUserData()
    loadAvailableCoupons()
  } else {
    ElMessage.error('用户ID无效')
    router.back()
  }
})
</script>

<style scoped>
.user-detail-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

/* 用户信息卡片 */
.info-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 10px;
}

.user-main-info {
  flex: 1;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-meta {
  display: flex;
  gap: 24px;
  color: #666;
  font-size: 14px;
}

.user-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 资产卡片 - 柔和配色 */
.assets-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.asset-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid #e5e7eb;
}

.asset-card.points {
  background: #f5f3ff;
  border-color: #ddd6fe;
}

.asset-card.points .asset-value {
  color: #7c3aed;
}

.asset-card.points .asset-label {
  color: #8b5cf6;
}

.asset-card.balance {
  background: #ecfdf5;
  border-color: #a7f3d0;
}

.asset-card.balance .asset-value {
  color: #059669;
}

.asset-card.balance .asset-label {
  color: #10b981;
}

.asset-card.coupons {
  background: #fef3c7;
  border-color: #fcd34d;
}

.asset-card.coupons .asset-value {
  color: #d97706;
}

.asset-card.coupons .asset-label {
  color: #f59e0b;
}

.asset-icon {
  font-size: 32px;
}

.asset-info {
  flex: 1;
}

.asset-value {
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.asset-label {
  font-size: 13px;
  color: #666;
  margin-top: 2px;
}

/* 详情卡片 */
.detail-card, .stats-card, .orders-card, .coupons-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.card-title {
  font-weight: 600;
  font-size: 15px;
}

.card-header-flex {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.openid-text {
  font-family: monospace;
  font-size: 12px;
  color: #999;
}

/* 消费统计 */
.stats-card :deep(.el-card__body) {
  padding: 0;
}

.stats-row {
  background: #fafafa;
  border-radius: 8px;
  margin: 0 !important;
}

.stats-row .stat-item {
  text-align: center;
  padding: 24px 16px;
  border-right: 1px solid #eee;
}

.stats-row .el-col:last-child .stat-item {
  border-right: none;
}

.stat-item .stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #333;
}

.stat-item .stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 6px;
}

/* 订单记录表格 */
.orders-card :deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

.orders-card :deep(.el-table th) {
  background: #f9fafb !important;
  color: #6b7280;
  font-weight: 500;
  font-size: 13px;
}

.orders-card :deep(.el-table td) {
  padding: 14px 0;
  font-size: 13px;
}

.orders-card :deep(.el-table__empty-text) {
  color: #9ca3af;
}

/* 优惠券表格 */
.coupons-card :deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

.coupons-card :deep(.el-table th) {
  background: #f9fafb !important;
  color: #6b7280;
  font-weight: 500;
  font-size: 13px;
}

.coupons-card :deep(.el-table td) {
  padding: 14px 0;
  font-size: 13px;
}

.coupons-card :deep(.el-table__empty-text) {
  color: #9ca3af;
}

/* 表格滚动容器 */
.table-scroll-container {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

/* 金额文字 */
.amount-text {
  color: #f56c6c;
  font-weight: 600;
}

/* 对话框 */
.current-value {
  font-size: 18px;
  font-weight: 600;
  color: #409EFF;
}
</style>
