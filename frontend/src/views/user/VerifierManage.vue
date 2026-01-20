<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>核销员管理</h2>
      <p class="header-desc">管理活动核销员权限，核销员可在小程序工作台扫码核销活动报名</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input v-model="searchForm.keyword" placeholder="用户ID/昵称/手机号" clearable />
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.role" placeholder="角色筛选" clearable>
              <el-option label="全部用户" value="" />
              <el-option label="核销员" value="verifier" />
              <el-option label="普通用户" value="user" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 数据表格 -->
      <el-table v-loading="loading" :data="userList" stripe border style="width: 100%">
        <el-table-column prop="id" label="用户ID" width="100" align="center" />
        <el-table-column prop="nickname" label="昵称" min-width="180">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :src="row.avatarUrl" :size="32" />
              <span>{{ row.nickname || '未设置' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column label="当前角色" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'verifier'" type="success">核销员</el-tag>
            <el-tag v-else-if="row.role === 'admin'" type="danger">管理员</el-tag>
            <el-tag v-else type="info">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="150" align="center">
          <template #default="{ row }">
            <el-button 
              v-if="row.role !== 'verifier'" 
              type="success" 
              link 
              @click="setAsVerifier(row)"
            >
              设为核销员
            </el-button>
            <el-button 
              v-else 
              type="warning" 
              link 
              @click="removeVerifier(row)"
            >
              取消核销员
            </el-button>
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
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 核销员列表统计卡片 -->
    <el-card class="stats-card" shadow="hover" style="margin-top: 20px;">
      <template #header>
        <span>当前核销员列表</span>
      </template>
      <div class="verifier-list">
        <div v-if="verifierList.length === 0" class="empty-tip">
          暂无核销员，请在上方列表中设置
        </div>
        <el-tag 
          v-for="verifier in verifierList" 
          :key="verifier.id"
          size="large"
          closable
          @close="removeVerifier(verifier)"
          style="margin: 4px;"
        >
          {{ verifier.nickname || verifier.phone || `用户${verifier.id}` }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const userList = ref([])
const allUsers = ref([])

const searchForm = reactive({
  keyword: '',
  role: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 计算核销员列表
const verifierList = computed(() => {
  return allUsers.value.filter(u => u.role === 'verifier')
})

// 加载用户列表
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      role: searchForm.role || undefined
    }
    const res = await request.get('/api/user/page', { params })
    if (res) {
      userList.value = res.records || []
      pagination.total = res.total || 0
    }
    
    // 同时获取所有核销员
    const allRes = await request.get('/api/user/page', { params: { size: 1000, role: 'verifier' } })
    if (allRes && allRes.records) {
      allUsers.value = allRes.records
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.role = ''
  handleSearch()
}

// 设为核销员
const setAsVerifier = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定将用户"${user.nickname || user.phone || user.id}"设为核销员吗？\n设置后该用户可在小程序工作台进行活动核销。`,
      '设置核销员',
      { type: 'warning' }
    )
    
    await request.put(`/api/user/${user.id}/role`, null, { params: { role: 'verifier' } })
    ElMessage.success('设置成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('设置失败')
    }
  }
}

// 取消核销员
const removeVerifier = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定取消用户"${user.nickname || user.phone || user.id}"的核销员权限吗？`,
      '取消核销员',
      { type: 'warning' }
    )
    
    await request.put(`/api/user/${user.id}/role`, null, { params: { role: 'user' } })
    ElMessage.success('已取消核销员权限')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.stats-card {
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
}

.verifier-list {
  min-height: 60px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.empty-tip {
  color: #909399;
  font-size: 14px;
}
</style>
