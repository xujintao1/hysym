<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>兑换记录详情</h2>
      </div>
      <div class="header-right">
        <el-button :icon="ArrowLeft" @click="goBack">返回列表</el-button>
      </div>
    </div>

    <!-- 详情内容 -->
    <el-card v-loading="loading" shadow="hover" class="detail-card">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="兑换单号">{{ detail.exchangeNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detail.userId }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="消耗积分">
          <span class="points-cost">{{ detail.pointsCost }} 积分</span>
        </el-descriptions-item>
        <el-descriptions-item label="兑换数量">{{ detail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="兑换状态">
          <el-tag :type="getStatusType(detail.status)">{{ getStatusText(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品图片" :span="2">
          <el-image v-if="detail.productImage" :src="detail.productImage" style="width: 100px; height: 100px; border-radius: 8px" fit="cover" :preview-src-list="[detail.productImage]" />
          <span v-else>暂无图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="商品类型">
          <el-tag v-if="detail.couponId" type="success">优惠券</el-tag>
          <el-tag v-else-if="detail.exchangeCode" type="warning">礼品</el-tag>
          <el-tag v-else type="info">虚拟商品</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联优惠券ID" v-if="detail.couponId">{{ detail.couponId }}</el-descriptions-item>
        <!-- 礼品类显示兑换码和核销状态 -->
        <el-descriptions-item label="兑换码" v-if="detail.exchangeCode">
          <el-tag type="warning" effect="plain">{{ detail.exchangeCode }}</el-tag>
          <el-button type="primary" link size="small" @click="copyCode(detail.exchangeCode)" style="margin-left: 8px">复制</el-button>
        </el-descriptions-item>
        <el-descriptions-item label="核销状态" v-if="detail.exchangeCode">
          <el-tag :type="detail.codeStatus === 1 ? 'success' : 'warning'">{{ detail.codeStatus === 1 ? '已核销' : '待核销' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="核销时间" v-if="detail.exchangeCode && detail.verifyTime">{{ detail.verifyTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2" v-if="detail.remark">
          {{ detail.remark }}
        </el-descriptions-item>
        <el-descriptions-item label="兑换时间">{{ detail.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detail.updatedAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 退款提示说明 -->
    <div class="footer-actions info-tip" v-if="detail && detail.status !== 3 && detail.status !== 4">
      <el-alert :title="refundTipText" :type="refundTipType" :closable="false" show-icon />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)

// 退款提示文本
const refundTipText = computed(() => {
  if (!detail.value) return ''
  // 礼品已核销
  if (detail.value.exchangeCode && detail.value.codeStatus === 1) {
    return '该礼品已核销，用户已领取实物，无法退款'
  }
  return '用户可在小程序"兑换记录"页面自助申请退款（兑换后7天内）'
})

// 退款提示类型
const refundTipType = computed(() => {
  if (!detail.value) return 'info'
  if (detail.value.exchangeCode && detail.value.codeStatus === 1) {
    return 'warning'
  }
  return 'info'
})

const loadDetail = async () => {
  loading.value = true
  try {
    // request返回的直接是res.data，即分页对象
    const data = await request({ url: '/api/points-mall/admin/exchanges', method: 'get', params: { page: 1, size: 9999 } })
    const id = parseInt(route.params.id)
    detail.value = (data?.records || []).find(r => r.id === id)
    if (!detail.value) {
      ElMessage.error('兑换记录不存在')
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/points/exchange')

// 复制兑换码
const copyCode = (code) => {
  navigator.clipboard.writeText(code).then(() => {
    ElMessage.success('兑换码已复制')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '已发货', 2: '已完成', 3: '已取消', 4: '已退回' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger' }
  return map[status] || ''
}

onMounted(() => loadDetail())
</script>

<style scoped>
.admin-page-container { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; padding: 20px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.header-left h2 { margin: 0; font-size: 24px; color: #2c3e50; font-weight: 600; }
.detail-card { border-radius: 12px; border: none; }
.footer-actions { display: flex; justify-content: center; gap: 20px; margin-top: 24px; padding: 24px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.footer-actions.info-tip { padding: 16px 24px; }
.points-cost { color: #ff4757; font-weight: bold; font-size: 16px; }
</style>
