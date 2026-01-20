<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>积分商品核销</h2>
      <p class="header-desc">输入兑换码核销积分礼品</p>
    </div>

    <!-- 核销卡片 -->
    <el-card class="verify-card">
      <div class="verify-input-area">
        <el-input
          v-model="exchangeCode"
          placeholder="请输入8位兑换码"
          size="large"
          class="code-input"
          maxlength="8"
          @keyup.enter="queryCode"
        >
          <template #prefix>
            <el-icon><Ticket /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" size="large" @click="queryCode" :loading="querying">
          查询
        </el-button>
      </div>

      <!-- 查询结果 -->
      <div class="result-area" v-if="queryResult">
        <el-alert
          v-if="queryResult.codeStatus === 1"
          title="该兑换码已被核销"
          type="warning"
          :closable="false"
          show-icon
        />
        <div class="result-card" v-else>
          <div class="result-header">
            <el-tag type="success" size="large">待核销</el-tag>
          </div>
          <div class="result-info">
            <div class="info-row">
              <span class="label">商品名称：</span>
              <span class="value">{{ queryResult.productName }}</span>
            </div>
            <div class="info-row">
              <span class="label">兑换码：</span>
              <span class="value code">{{ queryResult.exchangeCode }}</span>
            </div>
            <div class="info-row">
              <span class="label">兑换数量：</span>
              <span class="value">{{ queryResult.quantity }} 件</span>
            </div>
            <div class="info-row">
              <span class="label">消耗积分：</span>
              <span class="value">{{ queryResult.pointsCost }} 积分</span>
            </div>
            <div class="info-row">
              <span class="label">兑换时间：</span>
              <span class="value">{{ queryResult.createdAt }}</span>
            </div>
          </div>
          <el-button type="success" size="large" class="verify-btn" @click="confirmVerify" :loading="verifying">
            确认核销
          </el-button>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="!queryResult && searched" description="未找到兑换记录" />
    </el-card>

    <!-- 今日核销记录 -->
    <el-card class="records-card">
      <template #header>
        <span>今日核销记录</span>
      </template>
      <el-table :data="todayRecords" style="width: 100%">
        <el-table-column prop="exchangeCode" label="兑换码" width="120" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="verifyTime" label="核销时间" width="180" />
      </el-table>
      <el-empty v-if="todayRecords.length === 0" description="今日暂无核销记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Ticket } from '@element-plus/icons-vue'
import { queryExchangeCode, verifyExchangeCode } from '@/api/points'

const exchangeCode = ref('')
const queryResult = ref(null)
const searched = ref(false)
const querying = ref(false)
const verifying = ref(false)
const todayRecords = ref([])

// 查询兑换码
const queryCode = async () => {
  if (!exchangeCode.value || exchangeCode.value.length !== 8) {
    ElMessage.warning('请输入8位兑换码')
    return
  }
  
  querying.value = true
  searched.value = true
  queryResult.value = null
  
  try {
    const res = await queryExchangeCode(exchangeCode.value)
    if (res.code === 200) {
      queryResult.value = res.data
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '查询失败')
  } finally {
    querying.value = false
  }
}

// 确认核销
const confirmVerify = async () => {
  try {
    await ElMessageBox.confirm(
      `确认核销兑换码 ${queryResult.value.exchangeCode}？`,
      '核销确认',
      { type: 'warning' }
    )
    
    verifying.value = true
    const res = await verifyExchangeCode(queryResult.value.exchangeCode)
    if (res.code === 200) {
      ElMessage.success('核销成功')
      // 添加到今日记录
      todayRecords.value.unshift({
        ...res.data,
        verifyTime: new Date().toLocaleString()
      })
      // 清空
      exchangeCode.value = ''
      queryResult.value = null
      searched.value = false
    } else {
      ElMessage.error(res.message || '核销失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '核销失败')
    }
  } finally {
    verifying.value = false
  }
}

onMounted(() => {
  // 可以加载今日核销记录
})
</script>

<style scoped>
.verify-card {
  max-width: 600px;
  margin: 0 auto 24px;
}

.verify-input-area {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.code-input {
  flex: 1;
}

.code-input :deep(.el-input__inner) {
  font-size: 24px;
  letter-spacing: 4px;
  text-transform: uppercase;
}

.result-area {
  margin-top: 24px;
}

.result-card {
  background: #f0f9eb;
  border-radius: 8px;
  padding: 24px;
}

.result-header {
  margin-bottom: 16px;
}

.result-info {
  margin-bottom: 24px;
}

.info-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px dashed #e0e0e0;
}

.info-row .label {
  width: 100px;
  color: #666;
}

.info-row .value {
  flex: 1;
  font-weight: 500;
}

.info-row .value.code {
  font-size: 20px;
  color: #f59e0b;
  letter-spacing: 2px;
}

.verify-btn {
  width: 100%;
  height: 48px;
  font-size: 18px;
}

.records-card {
  max-width: 800px;
  margin: 0 auto;
}
</style>
