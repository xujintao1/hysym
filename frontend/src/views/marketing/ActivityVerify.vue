<template>
  <div class="app-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>活动核销</h2>
      <el-tag type="info">平台管理员</el-tag>
    </div>

    <el-card shadow="never">

      <!-- 输入券码 -->
      <div class="input-section">
        <el-input
          v-model="voucherCode"
          placeholder="请输入或扫描活动券码 (ACT...)"
          size="large"
          clearable
          @keyup.enter="previewVoucher"
        >
          <template #prepend>
            <el-icon><Ticket /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="previewVoucher">查询</el-button>
          </template>
        </el-input>
        <div class="tips">
          <el-icon><InfoFilled /></el-icon>
          <span>支持扫码枪输入或手动输入券码（Web页面不支持摄像头扫码）</span>
        </div>
      </div>
    </el-card>

    <!-- 券码信息预览 -->
    <el-card v-if="voucherInfo" shadow="never" class="preview-card">
      <template #header>
        <span>券码信息</span>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="券码">
          <el-tag>{{ voucherInfo.voucherCode }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="voucherInfo.isCheckedIn" type="success">已签到</el-tag>
          <el-tag v-else-if="voucherInfo.signupStatus === 'approved'" type="warning">待签到</el-tag>
          <el-tag v-else-if="voucherInfo.signupStatus === 'cancelled'" type="info">已取消</el-tag>
          <el-tag v-else type="danger">待审核</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="活动名称" :span="2">
          {{ voucherInfo.activityTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">
          {{ voucherInfo.userId }}
        </el-descriptions-item>
        <el-descriptions-item label="积分">
          {{ voucherInfo.pointsDeducted }} 积分
        </el-descriptions-item>
        <el-descriptions-item label="报名时间">
          {{ formatTime(voucherInfo.signupTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="签到时间">
          {{ voucherInfo.checkInTime ? formatTime(voucherInfo.checkInTime) : '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 核销按钮 -->
      <div class="action-section">
        <el-alert
          v-if="!voucherInfo.canVerify"
          :title="voucherInfo.reason || '该券码无法核销'"
          type="warning"
          :closable="false"
          show-icon
        />
        <el-button
          v-else
          type="primary"
          size="large"
          :loading="verifying"
          @click="handleVerify"
        >
          <el-icon><Check /></el-icon>
          确认核销
        </el-button>
      </div>
    </el-card>

    <!-- 核销历史 -->
    <el-card shadow="never" class="history-card">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>最近核销记录</span>
          <el-button type="text" size="small" @click="loadHistory">刷新</el-button>
        </div>
      </template>
      
      <el-table :data="historyList" stripe>
        <el-table-column prop="voucherCode" label="券码" width="180" />
        <el-table-column prop="activityTitle" label="活动名称" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="pointsDeducted" label="积分" width="80" />
        <el-table-column prop="checkInTime" label="核销时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.checkInTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Ticket, InfoFilled, Check } from '@element-plus/icons-vue'
import { previewVoucherCode, verifyVoucherCode } from '@/api/activity'

const voucherCode = ref('')
const voucherInfo = ref(null)
const verifying = ref(false)
const historyList = ref([])

// 查询券码信息
const previewVoucher = async () => {
  if (!voucherCode.value.trim()) {
    ElMessage.warning('请输入券码')
    return
  }

  try {
    const data = await previewVoucherCode(voucherCode.value.trim())
    voucherInfo.value = data
  } catch (error) {
    ElMessage.error(error.message || '查询失败')
    voucherInfo.value = null
  }
}

// 核销券码
const handleVerify = async () => {
  try {
    await ElMessageBox.confirm(
      `确认核销券码 ${voucherCode.value} 吗？`,
      '确认核销',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    verifying.value = true
    const result = await verifyVoucherCode(voucherCode.value.trim())
    
    ElMessage.success('核销成功')
    
    // 清空输入并刷新历史
    voucherCode.value = ''
    voucherInfo.value = null
    loadHistory()
    
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '核销失败')
    }
  } finally {
    verifying.value = false
  }
}

// 加载核销历史
const loadHistory = () => {
  // TODO: 调用后端接口获取核销历史
  // 暂时使用空数组
  historyList.value = []
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.input-section {
  padding: 20px 0;
}

.tips {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.preview-card {
  margin-top: 20px;
}

.action-section {
  margin-top: 20px;
  text-align: center;
}

.action-section .el-button {
  width: 200px;
}

.action-section .el-alert {
  margin-bottom: 20px;
}

.history-card {
  margin-top: 20px;
}
</style>
