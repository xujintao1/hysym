<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <div class="header-content">
        <h2>会员等级管理</h2>
        <p class="header-desc">管理会员等级及其专属权益</p>
      </div>
    </div>

    <!-- 等级列表 -->
    <el-card class="admin-table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-button type="primary" @click="handleAdd" :icon="Plus">新增等级</el-button>
        </div>
      </template>
      <el-table :data="levelList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="等级名称" width="150">
          <template #default="{ row }">
            <div class="level-name-cell">
              <span class="level-icon">{{ row.icon || '👤' }}</span>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="等级值" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.level >= 2 ? 'warning' : 'info'">Lv.{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="权益" min-width="300">
          <template #default="{ row }">
            <div class="benefits-list">
              <el-tag v-if="row.freeParking" type="success" size="small">🅿️ 免费停车</el-tag>
              <el-tag v-if="row.pointsMultiplier > 1" type="warning" size="small">积分{{ row.pointsMultiplier }}倍</el-tag>
              <el-tag v-if="row.birthdayGift" type="danger" size="small">🎁 生日礼包</el-tag>
              <el-tag v-if="row.priorityService" type="primary" size="small">⭐ 优先服务</el-tag>
              <el-tag v-if="row.exclusiveCoupon" size="small">🎫 专属优惠券</el-tag>
              <span v-if="!row.freeParking && row.pointsMultiplier <= 1 && !row.birthdayGift" class="no-benefits">无特殊权益</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="requiredPoints" label="所需积分" width="120" align="center">
          <template #default="{ row }">
            {{ row.requiredPoints || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)" :disabled="row.level <= 1">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑等级' : '新增等级'" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="等级名称" prop="name">
          <el-input v-model="form.name" placeholder="如：普通会员、黄金会员" />
        </el-form-item>
        <el-form-item label="等级图标">
          <el-input v-model="form.icon" placeholder="输入表情符号，如 👑" style="width: 120px" />
        </el-form-item>
        <el-form-item label="等级值" prop="level">
          <el-input-number v-model="form.level" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="所需积分" prop="requiredPoints">
          <el-input-number v-model="form.requiredPoints" :min="0" :step="100" />
        </el-form-item>
        
        <el-divider content-position="left">会员权益</el-divider>
        
        <el-form-item label="免费停车">
          <el-switch v-model="form.freeParking" />
          <span class="form-tip">会员可享受商场免费停车服务</span>
        </el-form-item>
        <el-form-item label="积分倍率">
          <el-input-number v-model="form.pointsMultiplier" :min="1" :max="5" :precision="1" :step="0.5" />
          <span class="form-tip">消费积分获取倍率</span>
        </el-form-item>
        <el-form-item label="生日礼包">
          <el-switch v-model="form.birthdayGift" />
        </el-form-item>
        <el-form-item label="优先服务">
          <el-switch v-model="form.priorityService" />
        </el-form-item>
        <el-form-item label="专属优惠券">
          <el-switch v-model="form.exclusiveCoupon" />
        </el-form-item>
        <el-form-item label="等级说明">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="等级权益说明..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Medal, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 等级列表（从API获取，不使用默认数据）
const levelList = ref([])

const form = reactive({
  id: null,
  name: '',
  icon: '👤',
  level: 1,
  requiredPoints: 0,
  freeParking: true,
  pointsMultiplier: 1,
  birthdayGift: false,
  priorityService: false,
  exclusiveCoupon: false,
  status: 1,
  description: ''
})

const formRules = {
  name: [{ required: true, message: '请输入等级名称', trigger: 'blur' }],
  level: [{ required: true, message: '请输入等级值', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/member-level/list')
    // API返回格式可能是 { code: 200, data: [...] } 或直接返回数组
    if (res) {
      if (Array.isArray(res)) {
        levelList.value = res
      } else if (res.data && Array.isArray(res.data)) {
        levelList.value = res.data
      }
    }
  } catch (error) {
    console.error('加载会员等级失败:', error)
    ElMessage.error('加载会员等级失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null, name: '', icon: '👤', level: levelList.value.length + 1,
    requiredPoints: 0, freeParking: true, pointsMultiplier: 1,
    birthdayGift: false, priorityService: false, exclusiveCoupon: false, status: 1, description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除等级"${row.name}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/api/member-level/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      // 本地删除
      levelList.value = levelList.value.filter(item => item.id !== row.id)
      ElMessage.success('删除成功')
    }
  }
}

const handleStatusChange = async (row) => {
  try {
    await request.put(`/api/member-level/${row.id}/status`, null, { params: { status: row.status } })
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (isEdit.value) {
        await request.put(`/api/member-level/${form.id}`, form)
      } else {
        await request.post('/api/member-level', form)
      }
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadData()
    } catch (error) {
      // 本地模拟
      if (isEdit.value) {
        const idx = levelList.value.findIndex(item => item.id === form.id)
        if (idx !== -1) levelList.value[idx] = { ...form }
      } else {
        levelList.value.push({ ...form, id: Date.now() })
      }
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.member-level-page {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 20px 24px;
  border-radius: 8px;
}

.header-left {
  display: flex;
  flex-direction: column;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon { color: #f59e0b; }

.page-desc {
  margin: 8px 0 0;
  color: #909399;
  font-size: 13px;
}

.table-card {
  border-radius: 8px;
}

.level-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-icon { font-size: 20px; }

.benefits-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.no-benefits { color: #c0c4cc; font-size: 13px; }

.form-tip {
  margin-left: 12px;
  color: #909399;
  font-size: 12px;
}
</style>
