<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>积分明细</h2>
      <p class="header-desc">查看会员积分获取和消耗记录</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              📈
            </div>
            <div class="metric-info">
              <div class="metric-label">今日发放</div>
              <div class="metric-value add">+{{ statistics.todayAdd }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              📉
            </div>
            <div class="metric-info">
              <div class="metric-label">今日消耗</div>
              <div class="metric-value reduce">-{{ statistics.todayReduce }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              💰
            </div>
            <div class="metric-info">
              <div class="metric-label">当前总额</div>
              <div class="metric-value">{{ statistics.totalBalance }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              👥
            </div>
            <div class="metric-info">
              <div class="metric-label">积分用户</div>
              <div class="metric-value">{{ statistics.userCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区 -->
    <el-card class="filter-section">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input
            v-model="searchForm.keyword"
            placeholder="用户ID/手机号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-select
            v-model="searchForm.type"
            placeholder="积分类型"
            clearable
            style="width: 150px"
          >
            <el-option label="签到" value="SIGN_IN" />
            <el-option label="消费" value="CONSUME" />
            <el-option label="分享" value="SHARE" />
            <el-option label="评价" value="REVIEW" />
            <el-option label="邀请" value="INVITE" />
            <el-option label="手动调整" value="MANUAL" />
            <el-option label="兑换" value="EXCHANGE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select
            v-model="searchForm.changeType"
            placeholder="变动类型"
            clearable
            style="width: 120px"
          >
            <el-option label="增加" :value="1" />
            <el-option label="减少" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
          <el-button type="warning" @click="handleExport" :icon="Download">导出</el-button>
          <el-button type="success" @click="showAdjustDialog" :icon="Plus">手动调整</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 手动调整积分对话框 -->
    <el-dialog v-model="adjustDialogVisible" title="手动调整积分" width="500px">
      <el-form :model="adjustForm" :rules="adjustRules" ref="adjustFormRef" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model.number="adjustForm.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="调整类型" prop="type">
          <el-radio-group v-model="adjustForm.type">
            <el-radio :value="1">增加积分</el-radio>
            <el-radio :value="2">减少积分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数量" prop="points">
          <el-input-number v-model="adjustForm.points" :min="1" :max="100000" style="width: 200px" />
        </el-form-item>
        <el-form-item label="调整原因" prop="reason">
          <el-input v-model="adjustForm.reason" type="textarea" :rows="3" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjust" :loading="adjusting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 明细列表 -->
    <el-card>
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe border
      >
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column label="用户信息" width="180" >
          <template #default="{ row }">
            <div class="user-info">
              <div>{{ row.nickname || '-' }}</div>
              <div class="user-phone">{{ row.phone || '-' }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="积分变动" width="120" align="right" >
          <template #default="{ row }">
            <span :class="row.points > 0 ? 'points-add' : 'points-reduce'">
              {{ row.points > 0 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="变动类型" width="120" >
          <template #default="{ row }">
            <el-tag size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="变动原因" min-width="200" show-overflow-tooltip />
        <el-table-column label="当前余额" width="120" align="right" >
          <template #default="{ row }">
            <span class="balance">{{ row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="160" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadRecords"
          @current-change="loadRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Plus } from '@element-plus/icons-vue'
import {
  getPointsRecords,
  getPointsStatistics,
  exportPointsRecords,
  adjustPoints
} from '@/api/points'

// 响应式数据
const loading = ref(false)
const tableData = ref([])

const statistics = ref({
  todayAdd: 0,
  todayReduce: 0,
  totalBalance: 0,
  userCount: 0
})

const searchForm = reactive({
  keyword: '',
  type: '',
  changeType: null,
  dateRange: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 类型文本映射
const getTypeText = (type) => {
  const typeMap = {
    SIGN_IN: '签到',
    CONSUME: '消费',
    SHARE: '分享',
    REVIEW: '评价',
    INVITE: '邀请',
    MANUAL: '手动调整',
    EXCHANGE: '兑换',
    BIRTHDAY: '生日',
    REGISTER: '注册'
  }
  return typeMap[type] || type
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await getPointsStatistics()
    // request拦截器已经返回了data
    if (response) {
      statistics.value = response
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载明细列表
const loadRecords = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      type: searchForm.type || undefined,
      changeType: searchForm.changeType !== null ? searchForm.changeType : undefined,
      startDate: searchForm.dateRange?.[0],
      endDate: searchForm.dateRange?.[1]
    }

    const response = await getPointsRecords(params)
    // request拦截器已经返回了data，所以response就是分页数据对象
    tableData.value = response.records || []
    pagination.total = response.total || 0
  } catch (error) {
    console.error('加载明细失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadRecords()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    keyword: '',
    type: '',
    changeType: null,
    dateRange: null
  })
  handleSearch()
}

// 导出
const handleExport = async () => {
  try {
    const params = {
      keyword: searchForm.keyword || undefined,
      type: searchForm.type || undefined,
      changeType: searchForm.changeType !== null ? searchForm.changeType : undefined,
      startDate: searchForm.dateRange?.[0],
      endDate: searchForm.dateRange?.[1]
    }

    const blob = await exportPointsRecords(params)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `积分明细_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 手动调整积分相关
const adjustDialogVisible = ref(false)
const adjusting = ref(false)
const adjustFormRef = ref(null)
const adjustForm = reactive({
  userId: null,
  type: 1,
  points: 100,
  reason: ''
})

const adjustRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  type: [{ required: true, message: '请选择调整类型', trigger: 'change' }],
  points: [{ required: true, message: '请输入积分数量', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入调整原因', trigger: 'blur' }]
}

const showAdjustDialog = () => {
  Object.assign(adjustForm, {
    userId: null,
    type: 1,
    points: 100,
    reason: ''
  })
  adjustDialogVisible.value = true
}

const handleAdjust = async () => {
  if (!adjustFormRef.value) return
  
  await adjustFormRef.value.validate(async (valid) => {
    if (valid) {
      adjusting.value = true
      try {
        await adjustPoints(adjustForm)
        ElMessage.success(adjustForm.type === 1 ? '积分增加成功' : '积分减少成功')
        adjustDialogVisible.value = false
        loadStatistics()
        loadRecords()
      } catch (error) {
        console.error('调整积分失败:', error)
        ElMessage.error(error.message || '调整失败')
      } finally {
        adjusting.value = false
      }
    }
  })
}

onMounted(() => {
  loadStatistics()
  loadRecords()
})
</script>

<style scoped>
.points-records-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

/* 统计卡片 - 统一标准样式 */
.metrics-row {
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metric-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.metric-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 32px;
}

.metric-info {
  flex: 1;
}

.metric-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
}

.metric-value.add {
  color: #67C23A;
}

.metric-value.reduce {
  color: #F56C6C;
}

/* 筛选区 */
.filter-section {
  margin-bottom: 20px;
}

/* 用户信息 */
.user-info {
  line-height: 1.5;
}

.user-phone {
  font-size: 12px;
  color: #909399;
}

/* 积分变动 */
.points-add {
  color: #67C23A;
  font-weight: 600;
  font-size: 16px;
}

.points-reduce {
  color: #F56C6C;
  font-weight: 600;
  font-size: 16px;
}

.balance {
  color: #409EFF;
  font-weight: 600;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
