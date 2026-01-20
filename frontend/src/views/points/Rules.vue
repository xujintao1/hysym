<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>积分规则</h2>
      <p class="header-desc">管理积分获取和消耗规则设置</p>
    </div>

    <!-- 搜索筛选区 -->
    <el-card class="admin-filter-card" shadow="hover">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input
            v-model="searchForm.ruleName"
            placeholder="规则名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-select
            v-model="searchForm.ruleType"
            placeholder="规则类型"
            clearable
            style="width: 150px"
          >
            <el-option label="签到积分" value="SIGN_IN" />
            <el-option label="订单消费积分" value="ORDER_CONSUME" />
            <el-option label="消费积分" value="CONSUME" />
            <el-option label="分享积分" value="SHARE" />
            <el-option label="评价积分" value="REVIEW" />
            <el-option label="邀请积分" value="INVITE" />
            <el-option label="生日积分" value="BIRTHDAY" />
            <el-option label="注册积分" value="REGISTER" />
            <el-option label="开卡积分" value="OPEN_CARD" />
            <el-option label="完善基础信息" value="PROFILE_BASIC" />
            <el-option label="完善生日信息" value="PROFILE_BIRTHDAY" />
            <el-option label="完善地区信息" value="PROFILE_LOCATION" />
            <el-option label="完善兴趣标签" value="PROFILE_INTERESTS" />
            <el-option label="授权位置信息" value="PROFILE_GPS" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
          <el-button type="success" @click="handleCreate" :icon="Plus">新增规则</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 规则列表 -->
    <el-card>
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe border
      >
        <el-table-column prop="ruleName" label="规则名称" width="200" />
        <el-table-column label="规则类型" width="120" >
          <template #default="{ row }">
            <el-tag>{{ getRuleTypeText(row.ruleType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分数量" width="100" align="right" >
          <template #default="{ row }">
            <span class="points-number">+{{ row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column label="积分规则" width="150" align="center" >
          <template #default="{ row }">
            <span v-if="row.ruleType === 'ORDER_CONSUME' || row.ruleType === 'CONSUME'">
              <el-tag type="success">1元 = {{ row.points }}积分</el-tag>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="100" >
          <template #default="{ row }">
            {{ row.validDays === 0 ? '永久' : row.validDays + '天' }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="规则说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" >
          <template #default="{ row }">
            <el-button size="small" type="info" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadRules"
          @current-change="loadRules"
        />
      </div>
    </el-card>

    <!-- 规则编辑对话框 -->
    <PointsRuleDialog
      v-model="ruleDialogVisible"
      :rule-data="currentRule"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getPointsRules,
  deletePointsRule,
  togglePointsRuleStatus
} from '@/api/points'
import PointsRuleDialog from '@/components/PointsRuleDialog.vue'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const ruleDialogVisible = ref(false)
const currentRule = ref({})

const searchForm = reactive({
  ruleName: '',
  ruleType: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 规则类型文本映射
const getRuleTypeText = (type) => {
  const typeMap = {
    SIGN_IN: '签到积分',
    ORDER_CONSUME: '订单消费积分',
    CONSUME: '消费积分',
    SHARE: '分享积分',
    REVIEW: '评价积分',
    INVITE: '邀请积分',
    BIRTHDAY: '生日积分',
    REGISTER: '注册积分',
    OPEN_CARD: '开卡积分',
    PROFILE_BASIC: '完善基础信息',
    PROFILE_BIRTHDAY: '完善生日信息',
    PROFILE_LOCATION: '完善地区信息',
    PROFILE_INTERESTS: '完善兴趣标签',
    PROFILE_GPS: '授权位置信息'
  }
  return typeMap[type] || type
}

// 加载规则列表
const loadRules = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ruleName: searchForm.ruleName || undefined,
      ruleType: searchForm.ruleType || undefined
    }

    const response = await getPointsRules(params)
    if (response && response.records) {
      tableData.value = response.records
      pagination.total = response.total
    }
  } catch (error) {
    console.error('加载规则失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadRules()
}

// 重置
const handleReset = () => {
  searchForm.ruleName = ''
  searchForm.ruleType = ''
  handleSearch()
}

// 新增
const handleCreate = () => {
  router.push('/points/rules/edit')
}

// 查看详情
const handleView = (row) => {
  router.push(`/points/rules/detail/${row.id}`)
}

// 编辑
const handleEdit = (row) => {
  router.push(`/points/rules/edit/${row.id}`)
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该规则吗？', '提示', {
      type: 'warning'
    })

    await deletePointsRule(row.id)
    ElMessage.success('删除成功')
    loadRules()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  try {
    await togglePointsRuleStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    console.error('状态切换失败:', error)
    row.status = row.status === 1 ? 0 : 1 // 回滚
    ElMessage.error('操作失败')
  }
}

// 操作成功回调
const handleSuccess = () => {
  ruleDialogVisible.value = false
  loadRules()
}

onMounted(() => {
  loadRules()
})
</script>

<style scoped>
.points-rules-page {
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

.search-section {
  margin-bottom: 20px;
}

.points-number {
  color: #67C23A;
  font-weight: 600;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
