<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>店铺服务</h2>
      <p class="header-desc">管理店铺服务项目，预约流程等</p>
    </div>
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">{{ stat.icon }}</div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主卡片 -->
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span class="title"> 店铺服务列表</span>
          <div class="header-actions">
            <el-button type="success" @click="sortMode = !sortMode" v-if="!sortMode">
              <el-icon><Rank /></el-icon>拖拽排序
            </el-button>
            <el-button type="warning" @click="saveSortOrder" v-if="sortMode">
              <el-icon><Select /></el-icon>保存排序
            </el-button>
            <el-button @click="cancelSort" v-if="sortMode">取消</el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>添加服务
            </el-button>
          </div>
        </div>
      </template>

      <!-- 服务列表 -->
      <draggable
        v-model="serviceList"
        :disabled="!sortMode"
        item-key="id"
        class="service-grid"
        @end="onDragEnd"
      >
        <template #item="{ element: service }">
          <el-card class="service-card" :class="{ 'sort-mode': sortMode }">
            <div class="service-content" :style="{ background: service.bgColor }">
              <div class="service-icon">
                <img v-if="service.icon" :src="service.icon" alt="icon" />
                <span v-else></span>
              </div>
              <div class="service-tag">{{ service.tag }}</div>
              <div class="service-stats">
                <el-icon><View /></el-icon>
                <span>{{ service.clickCount || 0 }}</span>
              </div>
              <div class="service-status">
                <el-tag :type="service.status === 1 ? 'success' : 'info'" size="small">
                  {{ service.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </div>
            </div>
            <div class="service-footer">
              <div class="service-name">{{ service.name }}</div>
              <div class="service-actions" v-if="!sortMode">
                <el-button type="primary" size="small" text @click="handleEdit(service)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="success" size="small" text @click="handleToggleStatus(service)">
                  <el-icon><Switch /></el-icon>
                </el-button>
                <el-button type="danger" size="small" text @click="handleDelete(service.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <div class="drag-handle" v-if="sortMode">
                <el-icon><Rank /></el-icon>拖拽排序
              </div>
            </div>
          </el-card>
        </template>
      </draggable>

      <el-empty v-if="serviceList.length === 0" description="暂无服务" />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入服务名称" />
        </el-form-item>
        
        <el-form-item label="标签文字" prop="tag">
          <el-input v-model="form.tag" placeholder="请输入标签文字" />
        </el-form-item>

        <el-form-item label="图标URL" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标URL">
            <template #append>
              <el-button>上传</el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="背景渐变色" prop="bgColor">
          <el-select v-model="form.bgColor" placeholder="选择渐变色" style="width: 100%">
            <el-option
              v-for="color in gradientColors"
              :key="color.value"
              :label="color.label"
              :value="color.value"
            >
              <div style="display: flex; align-items: center; gap: 10px;">
                <div :style="{ width: '40px', height: '20px', background: color.value, borderRadius: '4px' }"></div>
                <span>{{ color.label }}</span>
              </div>
            </el-option>
          </el-select>
          <div class="color-preview" :style="{ background: form.bgColor }"></div>
        </el-form-item>

        <el-form-item label="跳转类型" prop="linkType">
          <el-radio-group v-model="form.linkType">
            <el-radio value="page">小程序页面</el-radio>
            <el-radio value="url">外部链接</el-radio>
            <el-radio value="miniprogram">关联小程序</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="跳转目标" prop="linkTarget">
          <el-input v-model="form.linkTarget" placeholder="请输入跳转地址" />
          <div class="form-tip">
            <span v-if="form.linkType === 'page'">示例: /pages/special/index</span>
            <span v-if="form.linkType === 'url'">示例: https://example.com</span>
            <span v-if="form.linkType === 'miniprogram'">示例: wx1234567890</span>
          </div>
        </el-form-item>

        <el-form-item label="服务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
          <span class="form-tip" style="margin-left: 10px;">数值越小越靠前</span>
        </el-form-item>

        <el-form-item label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Switch, Rank, Select, View } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import request from '@/api/request'

const stats = ref([
  { key: 'total', label: '服务总数', value: '0', icon: '🛠', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { key: 'active', label: '已启用', value: '0', icon: '✅', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { key: 'clicks', label: '总点击量', value: '0', icon: '👁', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { key: 'avg', label: '平均点击', value: '0', icon: '📊', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' }
])

const serviceList = ref([])
const sortMode = ref(false)
const originalList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  tag: '',
  icon: '',
  bgColor: '',
  linkType: 'page',
  linkTarget: '',
  description: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  tag: [{ required: true, message: '请输入标签文字', trigger: 'blur' }]
}

const gradientColors = [
  { label: '红色渐变', value: 'linear-gradient(135deg, #ff6b6b 0%, #ff8787 100%)' },
  { label: '绿色渐变', value: 'linear-gradient(135deg, #4ecdc4 0%, #63d471 100%)' },
  { label: '粉色渐变', value: 'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)' },
  { label: '暖色渐变', value: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)' },
  { label: '蓝紫渐变', value: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { label: '梦幻渐变', value: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { label: '蓝色渐变', value: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { label: '青绿渐变', value: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { label: '橙粉渐变', value: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { label: '清新渐变', value: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' }
]

const loadData = async () => {
  try {
    const data = await request.get('/api/store-service/list', {
      params: { current: 1, size: 100 }
    })
    if (data) {
      serviceList.value = data.records || []
      updateStats()
    }
  } catch (error) {
    ElMessage.error('加载服务列表失败')
  }
}

const updateStats = () => {
  stats.value[0].value = serviceList.value.length.toString()
  stats.value[1].value = serviceList.value.filter(s => s.status === 1).length.toString()
  const totalClicks = serviceList.value.reduce((sum, s) => sum + (s.clickCount || 0), 0)
  stats.value[2].value = totalClicks.toString()
  stats.value[3].value = serviceList.value.length > 0 ? Math.round(totalClicks / serviceList.value.length).toString() : '0'
}

const handleAdd = () => {
  dialogTitle.value = '新增服务'
  Object.assign(form, {
    id: null,
    name: '',
    tag: '',
    icon: '',
    bgColor: gradientColors[0].value,
    linkType: 'page',
    linkTarget: '',
    description: '',
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑服务'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  try {
    if (form.id) {
      await request.put(`/api/store-service/${form.id}`, form)
    } else {
      await request.post('/api/store-service', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await request.put(`/api/store-service/${row.id}/status`, null, {
      params: { status: newStatus }
    })
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该服务吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await request.delete(`/api/store-service/${id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const onDragEnd = () => {
  // 更新 sortOrder 顺序字段
  serviceList.value.forEach((item, index) => {
    item.sortOrder = index
  })
}

const saveSortOrder = async () => {
  try {
    const sortData = serviceList.value.map((item, index) => ({
      id: item.id,
      sortOrder: index
    }))
    
    await request.post('/api/store-service/sort', sortData)
    ElMessage.success('排序保存成功')
    sortMode.value = false
    loadData()
  } catch (error) {
    ElMessage.error('排序保存失败')
  }
}

const cancelSort = () => {
  serviceList.value = [...originalList.value]
  sortMode.value = false
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.store-service-page {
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

.store-service-page-container {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.service-card {
  transition: all 0.3s;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
}

.service-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.service-card.sort-mode {
  cursor: move;
}

.service-content {
  height: 150px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  color: white;
}

.service-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.service-icon img {
  width: 48px;
  height: 48px;
}

.service-tag {
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.service-stats {
  position: absolute;
  bottom: 10px;
  right: 10px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  background: rgba(0, 0, 0, 0.2);
  padding: 4px 8px;
  border-radius: 12px;
}

.service-status {
  position: absolute;
  top: 10px;
  right: 10px;
}

.service-footer {
  padding: 15px;
  background: white;
}

.service-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-actions {
  display: flex;
  justify-content: space-around;
}

.drag-handle {
  text-align: center;
  color: #409eff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.color-preview {
  width: 100%;
  height: 40px;
  border-radius: 8px;
  margin-top: 10px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

@media (max-width: 1400px) {
  .service-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1200px) {
  .service-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
