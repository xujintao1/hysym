<template>
  <div class="navigation-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">小程序导航</h2>
      <p class="page-description">管理小程序首页导航图标和跳转链接</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              📊
            </div>
            <div class="metric-info">
              <div class="metric-label">导航总数</div>
              <div class="metric-value">{{ tableData.length }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              ✅
            </div>
            <div class="metric-info">
              <div class="metric-label">启用数</div>
              <div class="metric-value">{{ enabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              👆
            </div>
            <div class="metric-info">
              <div class="metric-label">总点击量</div>
              <div class="metric-value">{{ totalClicks }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              📱
            </div>
            <div class="metric-info">
              <div class="metric-label">平均点击</div>
              <div class="metric-value">{{ avgClicks }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 3×5网格预览 -->
    <el-card class="preview-card">
      <template #header>
        <div class="preview-header">
          <span class="preview-title">📱 小程序预览效果</span>
          <el-button text @click="showPreview = !showPreview">
            {{ showPreview ? '收起' : '展开' }}
          </el-button>
        </div>
      </template>
      <div v-show="showPreview" class="nav-grid-preview">
        <div
          v-for="(item, index) in previewData"
          :key="item.id || index"
          class="nav-grid-item"
          :class="{ 'disabled': item.status === 0, 'empty': !item.id }"
        >
          <div class="grid-icon">
            <img v-if="item.icon" :src="item.icon" alt="" />
            <span v-else class="empty-icon">{{index + 1}}</span>
            <span v-if="item.badge" class="grid-badge" :style="{ background: item.badgeColor || '#ff4d4f' }">
              {{ item.badge }}
            </span>
          </div>
          <div class="grid-name">{{ item.name || `位置${index + 1}` }}</div>
        </div>
      </div>
    </el-card>

    <!-- 管理区域 -->
    <el-card>
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus" :disabled="tableData.length >= 15">新增导航</el-button>
        <el-button type="success" @click="toggleDragMode" :icon="dragMode ? 'Check' : 'Rank'">
          {{ dragMode ? '完成排序' : '拖拽排序' }}
        </el-button>
        <el-alert v-if="tableData.length >= 15" title="导航项已达上限（15个）" type="warning" :closable="false" style="margin-left: 20px; display: inline-block;" />
      </div>

      <!-- 拖拽排序模式 -->
      <div v-if="dragMode" class="drag-mode-tip">
        <el-alert title="拖拽排序模式" type="info" show-icon>
          <template #default>
            拖拽下方卡片即可调整导航顺序，完成后点击"完成排序"按钮保存
          </template>
        </el-alert>
      </div>

      <!-- 拖拽排序视图 -->
      <draggable
        v-if="dragMode"
        v-model="tableData"
        item-key="id"
        class="drag-list"
        handle=".drag-handle"
        animation="300"
      >
        <template #item="{ element, index }">
          <div class="drag-item">
            <div class="drag-handle">
              <el-icon><Rank /></el-icon>
              <span class="drag-number">{{ index + 1 }}</span>
            </div>
            <div class="drag-content">
              <img v-if="element.icon" :src="element.icon" class="drag-icon" />
              <div class="drag-info">
                <div class="drag-name">{{ element.name }}</div>
                <div class="drag-meta">
                  <el-tag size="small">{{ getTypeText(element.type) }}</el-tag>
                  <span class="drag-target">{{ element.target }}</span>
                </div>
              </div>
            </div>
            <div class="drag-status">
              <el-tag :type="element.status === 1 ? 'success' : 'info'" size="small">
                {{ element.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </div>
          </div>
        </template>
      </draggable>

      <!-- 表格视图 -->
      <el-table v-else v-loading="loading" :data="tableData" stripe >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图标" width="80" >
          <template #default="{ row }">
            <el-image v-if="row.icon" :src="row.icon" fit="cover" style="width: 40px; height: 40px; border-radius: 4px;" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="导航名称" width="120" />
        <el-table-column label="类型" width="100" >
          <template #default="{ row }">
            <el-tag v-if="row.type === 'page'">页面</el-tag>
            <el-tag v-else-if="row.type === 'category'" type="success">分类</el-tag>
            <el-tag v-else-if="row.type === 'external'" type="warning">外部链接</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="target" label="跳转目标" min-width="150" />
        <el-table-column prop="badge" label="角标" width="80" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="() => handleToggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)" icon="Edit">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)" icon="Delete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑导航' : '新增导航'" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="导航名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入导航名称" />
        </el-form-item>
        <el-form-item label="导航图标" prop="icon">
          <IconUploader v-model="form.icon" />
        </el-form-item>
        <el-form-item label="导航类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="page">页面</el-radio>
            <el-radio value="category">分类</el-radio>
            <el-radio value="external">外部链接</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="跳转目标" prop="target">
          <el-input v-model="form.target" placeholder="页面路径、分类ID或外部链接" />
        </el-form-item>
        <el-form-item label="角标文字" prop="badge">
          <el-input v-model="form.badge" placeholder="如：NEW、HOT" maxlength="10" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="1" :max="10" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1" value="1">启用</el-radio>
            <el-radio :value="0" value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import IconUploader from '@/components/IconUploader.vue'
import draggable from 'vuedraggable'
import { 
  getNavigationList,
  createNavigation,
  updateNavigation,
  deleteNavigation,
  toggleNavigationStatus,
  saveNavigationSort
} from '@/api/navigation'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  icon: '',
  type: 'page',
  target: '',
  badge: '',
  sortOrder: 1,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入导航名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择导航类型', trigger: 'change' }],
  target: [{ required: true, message: '请输入跳转目标', trigger: 'blur' }]
}

const dragMode = ref(false)
const showPreview = ref(true)

// 统计数据
const enabledCount = computed(() => tableData.value.filter(item => item.status === 1).length)
const totalClicks = computed(() => tableData.value.reduce((sum, item) => sum + (item.clickCount || 0), 0))
const avgClicks = computed(() => {
  const total = totalClicks.value
  const count = tableData.value.length
  return count > 0 ? Math.round(total / count) : 0
})

// 预览数据：确保15个位置
const previewData = computed(() => {
  const sorted = [...tableData.value].sort((a, b) => a.sortOrder - b.sortOrder)
  const result = []
  for (let i = 0; i < 15; i++) {
    result.push(sorted[i] || { id: null, name: '', icon: '', status: 0 })
  }
  return result
})

const loadData = async () => {
  loading.value = true
  try {
    const response = await getNavigationList()
    // request拦截器已经返回了data，response.records是导航列表
    if (response && response.records) {
      tableData.value = response.records.sort((a, b) => a.sortOrder - b.sortOrder)
    } else if (Array.isArray(response)) {
      // 兼容直接返回数组的情况
      tableData.value = response.sort((a, b) => a.sortOrder - b.sortOrder)
    }
  } catch (error) {
    console.error('加载导航数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const toggleDragMode = async () => {
  if (dragMode.value) {
    // 保存排序
    try {
      const sortData = tableData.value.map((item, index) => ({
        id: item.id,
        sortOrder: index + 1
      }))
      await saveNavigationSort(sortData)
      ElMessage.success('排序保存成功')
      dragMode.value = false
      loadData()
    } catch (error) {
      ElMessage.error('保存排序失败')
    }
  } else {
    dragMode.value = true
  }
}

const getTypeText = (type) => {
  const typeMap = {
    page: '页面',
    category: '分类',
    external: '外部链接'
  }
  return typeMap[type] || type
}

const handleAdd = () => {
  if (tableData.value.length >= 15) {
    ElMessage.warning('导航项数量已达上限')
    return
  }
  isEdit.value = false
  Object.assign(form, {
    id: null,
    name: '',
    icon: '',
    type: 'page',
    target: '',
    badge: '',
    sortOrder: tableData.value.length + 1,
    status: 1
  })
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

const handleEdit = async (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该导航吗？', '提示', { type: 'warning' })
    await deleteNavigation(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleToggleStatus = async (row) => {
  try {
    await toggleNavigationStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateNavigation(form.id, form)
        ElMessage.success('更新成功')
      } else {
        await createNavigation(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (error) {
      ElMessage.error('保存失败')
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.navigation-page {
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

/* 预览卡片样式 */
.preview-card {
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.preview-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.nav-grid-preview {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 12px;
}

.nav-grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 12px;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.nav-grid-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.nav-grid-item.disabled {
  opacity: 0.5;
  background: #f5f5f5;
}

.nav-grid-item.empty {
  background: #fafafa;
  border: 2px dashed #d9d9d9;
  cursor: default;
}

.nav-grid-item.empty:hover {
  transform: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.grid-icon {
  position: relative;
  width: 48px;
  height: 48px;
  margin-bottom: 8px;
}

.grid-icon img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.empty-icon {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
  color: #ccc;
  background: #f0f0f0;
  border-radius: 8px;
}

.grid-badge {
  position: absolute;
  top: -4px;
  right: -8px;
  padding: 2px 6px;
  font-size: 10px;
  color: white;
  border-radius: 8px;
  transform: scale(0.9);
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.grid-name {
  font-size: 13px;
  color: #333;
  text-align: center;
  font-weight: 500;
  line-height: 1.4;
}

.nav-grid-item.empty .grid-name {
  color: #999;
  font-weight: 400;
}

.actions-section {
  margin-bottom: var(--spacing-lg, 20px);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm, 12px);
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

.el-image {
  border-radius: var(--radius-sm, 4px);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.el-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 拖拽排序样式 */
.drag-mode-tip {
  margin-bottom: 20px;
}

.drag-list {
  display: grid;
  gap: 12px;
  margin-top: 20px;
}

.drag-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: move;
  transition: all 0.3s;
}

.drag-item:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.drag-handle {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-right: 20px;
  color: #909399;
  cursor: move;
}

.drag-handle .el-icon {
  font-size: 24px;
}

.drag-number {
  font-size: 18px;
  font-weight: 600;
  min-width: 30px;
  text-align: center;
}

.drag-content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
}

.drag-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
}

.drag-info {
  flex: 1;
}

.drag-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.drag-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #606266;
}

.drag-target {
  color: #909399;
}

.drag-status {
  margin-left: 20px;
}
</style>
