<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>分类管理</h2>
      <p class="header-desc">管理商品分类结构，支持多级分类体系</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><Folder /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">分类总数</div>
              <div class="admin-metric-value">{{ totalCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已启用</div>
              <div class="admin-metric-value metric-value-success">{{ enabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #9c27b0 0%, #673ab7 100%);">📂</div>
            <div class="stat-info">
              <div class="stat-value">{{ topLevelCount }}</div>
              <div class="stat-label">一级分类</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa8c16 0%, #f5a623 100%);">📄</div>
            <div class="stat-info">
              <div class="stat-value">{{ subLevelCount }}</div>
              <div class="stat-label">子分类</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主要内容区域 -->
    <el-card class="main-card" shadow="never">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input
            v-model="searchName"
            placeholder="搜索分类名称..."
            class="search-input"
            clearable
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="toolbar-right">
          <el-button type="warning" @click="showImportDialog = true">
            <el-icon><Upload /></el-icon> 导入分类
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增分类
          </el-button>
        </div>
      </div>

      <!-- 分类树形表格 -->
      <el-table
        v-loading="loading"
        :data="filteredTreeData"
        row-key="id"
        :tree-props="{ children: 'children' }"
        class="category-table"
        header-row-class-name="table-header"
        :indent="32" 
        border
      >
        <!-- 分类名称（核心列） -->
        <el-table-column label="分类结构" min-width="300" >
          <template #default="{ row }">
            <div class="category-cell" :class="{ 'is-child': row.parentId !== 0 }">
              <!-- 引导线 -->
              <div class="tree-line" v-if="row.parentId !== 0"></div>
              
              <!-- 图标 -->
              <div class="category-icon-box" :class="{ 'is-emoji': isEmoji(row.icon), 'is-root': row.parentId === 0 }">
                <span v-if="isEmoji(row.icon)">{{ row.icon }}</span>
                <el-icon v-else-if="!row.icon"><Folder /></el-icon>
                <img v-else :src="row.icon" alt="" />
              </div>
              
              <!-- 名称与标签 -->
              <div class="category-info">
                <span class="name" :class="{ 'root-name': row.parentId === 0 }">{{ row.name }}</span>
                <span class="id-badge">ID: {{ row.id }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="sortOrder" label="排序" width="100" align="center" >
          <template #default="{ row }">
            <span class="sort-text">{{ row.sortOrder }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100" align="center" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              size="small"
              style="--el-switch-on-color: #13ce66;"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" align="center" fixed="right" >
          <template #default="{ row }">
            <div class="actions-group">
              <el-tooltip content="添加子分类" placement="top" :show-after="500">
                <el-button 
                  v-if="row.parentId === 0" 
                  type="primary" 
                  circle 
                  size="small" 
                  plain
                  @click="handleAddChild(row)"
                >
                  <el-icon><Plus /></el-icon>
                </el-button>
              </el-tooltip>
              
              <el-tooltip content="编辑" placement="top" :show-after="500">
                <el-button type="warning" circle size="small" plain @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>

              <el-tooltip content="删除" placement="top" :show-after="500">
                <el-button type="danger" circle size="small" plain @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 导入对话框 -->
    <el-dialog v-model="showImportDialog" title="导入商品分类" width="800px" destroy-on-close @close="resetImport">
      <el-steps :active="importStep" align-center finish-status="success" style="margin-bottom: 24px;">
        <el-step title="上传文件" description="选择Excel或CSV文件" />
        <el-step title="数据预览" description="确认导入数据" />
        <el-step title="导入完成" description="查看导入结果" />
      </el-steps>
      
      <!-- 步骤1：上传文件 -->
      <div v-show="importStep === 0" class="step-content">
        <el-alert type="info" :closable="false" style="margin-bottom: 20px;">
          <template #title>
            <strong>文件要求：</strong>
            <ul style="margin: 8px 0 0 20px;">
              <li>支持 Excel(.xlsx/.xls) 和 CSV 文件</li>
              <li>第一行为表头：分类名称, 图标, 排序</li>
              <li>图标和排序可省略</li>
            </ul>
          </template>
        </el-alert>
        
        <div style="text-align: center; padding: 40px 0;">
          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :show-file-list="true"
            :limit="1"
            accept=".csv,.xlsx,.xls"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            style="width: 400px; margin: 0 auto;"
          >
            <el-icon style="font-size: 48px; color: #909399;"><Upload /></el-icon>
            <div style="margin-top: 10px; color: #606266;">将文件拖到此处，或 <em style="color: #409eff;">点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持 .xlsx, .xls, .csv 格式</div>
            </template>
          </el-upload>
          
          <el-button link type="primary" style="margin-top: 20px;" @click="downloadTemplate">
            <el-icon><Download /></el-icon> 下载导入模板
          </el-button>
        </div>
      </div>
      
      <!-- 步骤2：数据预览 -->
      <div v-show="importStep === 1" class="step-content">
        <div class="preview-settings">
          <div class="setting-item">
            <span class="setting-label">导入到分类：</span>
            <el-tree-select
              v-model="importParentId"
              :data="[{ id: 0, name: '顶级分类', children: treeData }]"
              :props="{ label: 'name', value: 'id', children: 'children' }"
              placeholder="顶级分类"
              clearable
              check-strictly
              style="width: 200px"
            />
          </div>
          <div class="setting-summary">
            <el-icon style="color: #67c23a;"><CircleCheck /></el-icon>
            已解析 <strong>{{ previewData.length }}</strong> 条数据
          </div>
        </div>
        
        <el-table :data="previewData" size="small" stripe max-height="280" style="width: 100%">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="分类名称" min-width="180" />
          <el-table-column prop="icon" label="图标" width="100" align="center">
            <template #default="{ row }">
              <span style="font-size: 20px;">{{ row.icon }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
        </el-table>
      </div>
      
      <!-- 步骤3：导入完成 -->
      <div v-show="importStep === 2" class="step-content">
        <div v-if="importLoading" style="text-align: center; padding: 60px 0;">
          <el-icon class="is-loading" style="font-size: 48px; color: #409eff;"><Loading /></el-icon>
          <div style="margin-top: 20px; color: #606266;">正在导入数据，请稍候...</div>
        </div>
        
        <div v-else-if="importResult" style="text-align: center; padding: 40px 0;">
          <el-result :icon="importResult.failCount === 0 ? 'success' : 'warning'" :title="importResult.failCount === 0 ? '导入成功' : '部分导入成功'">
            <template #sub-title>
              <p>成功导入 <strong style="color: #67c23a;">{{ importResult.successCount }}</strong> 条</p>
              <p v-if="importResult.failCount > 0">失败 <strong style="color: #f56c6c;">{{ importResult.failCount }}</strong> 条</p>
            </template>
          </el-result>
        </div>
      </div>
      
      <template #footer>
        <div style="display: flex; justify-content: space-between;">
          <div>
            <el-button v-if="importStep > 0 && importStep < 2" @click="importStep--">上一步</el-button>
          </div>
          <div>
            <el-button @click="showImportDialog = false">{{ importStep === 2 ? '完成' : '取消' }}</el-button>
            <el-button v-if="importStep === 0" type="primary" :disabled="previewData.length === 0" @click="importStep = 1">下一步</el-button>
            <el-button v-if="importStep === 1" type="primary" @click="handleImport" :loading="importLoading">开始导入 ({{ previewData.length }}条)</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, Plus, Edit, Delete, Folder, Picture, 
  Files, Check, Top, Document, Upload, Download, Loading, CircleCheck 
} from '@element-plus/icons-vue'
import {
  getCategoryTree,
  createCategory,
  updateCategory,
  deleteCategory,
  checkCategoryDelete,
  batchImportCategories
} from '@/api/category'
import * as XLSX from 'xlsx'

const router = useRouter()

// 常用Emoji
const commonEmojis = [
  '🔥', '⭐', '🎁', '💎', '🏷️',
  '👕', '👖', '👗', '👙', '👜', '👠', '👟', '🎩', '🧢', '🕶️',
  '📱', '💻', '🖥️', '🎧', '📷', '🎮', '🖱️', '⌨️', '🔌', '🔋',
  '🍔', '🍟', '🍕', '🌭', '🥪', '🍜', '🍝', '🍣', '🍱', '🥗',
  '🏠', '🛋️', '🛏️', '🚪', '🛁', '🧴', '🧹', '🧺', '🪴', '💐',
  '⚽', '🏀', '🏈', '⚾', '🎾', '🏐', '🏉', '🎱', '🏸', '🏓',
  '🚗', '🚕', '🚙', '🚌', '🚎', '🏎️', '🚓', '🚑', '🚒', '🚐'
]

// 状态管理
const loading = ref(false)
const treeData = ref([])
const searchName = ref('')

// 数据统计
const totalCount = computed(() => countNodes(treeData.value))
const enabledCount = computed(() => countNodes(treeData.value, n => n.status === 1))
const topLevelCount = computed(() => treeData.value.length)
const subLevelCount = computed(() => totalCount.value - topLevelCount.value)

// 搜索过滤
const filteredTreeData = computed(() => {
  if (!searchName.value) return treeData.value
  return filterTree(treeData.value, searchName.value.toLowerCase())
})

// 工具方法
function isEmoji(str) {
  if (!str) return false
  const regex = /(\u00a9|\u00ae|[\u2000-\u3300]|\ud83c[\ud000-\udfff]|\ud83d[\ud000-\udfff]|\ud83e[\ud000-\udfff])/
  return regex.test(str)
}

function countNodes(nodes, filter = () => true) {
  let count = 0
  nodes.forEach(node => {
    if (filter(node)) count++
    if (node.children) count += countNodes(node.children, filter)
  })
  return count
}

function filterTree(nodes, keyword) {
  const result = []
  nodes.forEach(node => {
    const match = node.name.toLowerCase().includes(keyword)
    const filteredChildren = node.children ? filterTree(node.children, keyword) : []
    if (match || filteredChildren.length > 0) {
      result.push({ ...node, children: filteredChildren.length > 0 ? filteredChildren : node.children })
    }
  })
  return result
}

// API 操作
async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    treeData.value = res || []
  } catch (e) {
    console.error(e)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  // 自动触发 computed 过滤
}

function handleAdd() {
  router.push('/product/category/edit')
}

function handleAddChild(parent) {
  // 跳转到编辑页，通过query参数传递父级ID
  router.push(`/product/category/edit?parentId=${parent.id}`)
}

function handleEdit(row) {
  router.push(`/product/category/edit/${row.id}`)
}

async function handleStatusChange(row) {
  try {
    await updateCategory({ id: row.id, status: row.status })
    ElMessage.success('状态已更新')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

async function handleDelete(row) {
  try {
    const check = await checkCategoryDelete(row.id)
    if (!check.canDelete) {
      let msg = '无法删除'
      if (check.hasChildren) msg += `包含 ${check.childCount} 个子分类`
      if (check.hasProducts) msg += `，关联 ${check.productCount} 个商品`
      ElMessage.warning(msg)
      return
    }
    await ElMessageBox.confirm(
      `确定要删除分类"${row.name}" 吗？此操作不可恢复。`,
      '删除确认',
      { 
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

// ========== 导入相关 ==========
const showImportDialog = ref(false)
const importStep = ref(0)
const importFile = ref(null)
const previewData = ref([])
const importParentId = ref(0)
const importLoading = ref(false)
const importResult = ref(null)
const uploadRef = ref(null)

function handleFileChange(uploadFile) {
  const fileName = uploadFile.name.toLowerCase()
  importFile.value = uploadFile.raw
  
  if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls')) {
    parseExcelFile(uploadFile.raw)
  } else {
    parseCsvFile(uploadFile.raw)
  }
}

function handleFileRemove() {
  importFile.value = null
  previewData.value = []
}

function parseExcelFile(file) {
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target.result)
      const workbook = XLSX.read(data, { type: 'array' })
      const firstSheetName = workbook.SheetNames[0]
      const worksheet = workbook.Sheets[firstSheetName]
      const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
      const dataRows = jsonData.slice(1)
      
      previewData.value = dataRows.map(row => ({
        name: String(row[0] || '').trim(),
        icon: String(row[1] || '📁').trim(),
        sortOrder: parseInt(row[2]) || 0
      })).filter(item => item.name)
      
      ElMessage.success(`已解析 ${previewData.value.length} 条数据`)
    } catch (error) {
      ElMessage.error('Excel解析失败，请检查文件格式')
    }
  }
  reader.readAsArrayBuffer(file)
}

function parseCsvFile(file) {
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const content = e.target.result
      const lines = content.split('\n').filter(line => line.trim())
      const dataLines = lines.slice(1)
      
      previewData.value = dataLines.map(line => {
        const parts = line.split(',').map(p => p.trim().replace(/^"|"$/g, ''))
        return {
          name: parts[0] || '',
          icon: parts[1] || '📁',
          sortOrder: parseInt(parts[2]) || 0
        }
      }).filter(item => item.name)
      
      ElMessage.success(`已解析 ${previewData.value.length} 条数据`)
    } catch (error) {
      ElMessage.error('CSV解析失败，请检查文件格式')
    }
  }
  reader.readAsText(file, 'UTF-8')
}

function resetImport() {
  previewData.value = []
  importResult.value = null
  importFile.value = null
  importParentId.value = 0
  importStep.value = 0
}

function downloadTemplate() {
  const header = '分类名称,图标,排序'
  const example = `女装,👗,1
男装,👔,2
鞋类,👟,3
箱包,👜,4
数码电器,📱,5
美妆护肤,💄,6`
  
  const content = header + '\n' + example
  const blob = new Blob(['\ufeff' + content], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '商品分类导入模板.csv'
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('模板下载成功')
}

async function handleImport() {
  if (previewData.value.length === 0) {
    ElMessage.warning('请先选择文件并解析数据')
    return
  }
  
  importStep.value = 2
  importLoading.value = true
  importResult.value = null
  
  try {
    const categories = previewData.value.map(item => ({
      ...item,
      parentId: importParentId.value || 0,
      status: 1
    }))
    
    const res = await batchImportCategories(categories)
    importResult.value = res.data || res
    
    if (importResult.value.successCount > 0) {
      loadData()
    }
  } catch (error) {
    importResult.value = {
      successCount: 0,
      failCount: previewData.value.length,
      errors: [error.message || '导入失败']
    }
  } finally {
    importLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.category-page {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 100px);
}

/* 页面标题 - 与商品列表页面统一 */
.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.page-description {
  font-size: 13px;
  color: #909399;
  margin: 8px 0 0 0;
}

/* 统计卡片 - 与商品列表页面统一 */
.stats-row {
  margin-bottom: 20px;
  
}

.stat-card {
  border-radius: 12px;
  border: none;
  :deep(.el-card__body) {
    padding: 16px 20px;
  }
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-info {
  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
  }
  .stat-label {
    font-size: 13px;
    color: #909399;
    margin-top: 4px;
  }
}

/* 主卡片 - 与商品列表页面统一 */
.main-card {
  border-radius: 12px;
  border: none;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.toolbar-left {
  display: flex;
  gap: 12px;
}

.toolbar-right {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 240px;
}

/* 表格样式优化 */
.category-table {
  :deep(.el-table__inner-wrapper::before) {
    display: none;
  }
  
  :deep(.table-header) th {
    background-color: #f8f9fb;
    color: #5e6d82;
    font-weight: 600;
    height: 48px;
    border-bottom: 1px solid #ebeef5;
  }

  :deep(.el-table__row) {
    --el-table-row-hover-bg-color: #f5f9ff;
    td {
      padding: 10px 0;
    }
  }

  .category-cell {
    display: flex;
    align-items: center;
    position: relative;
    height: 40px;

    /* 引导线 */
    .tree-line {
      position: absolute;
      left: -22px;
      top: -24px;
      bottom: 20px;
      width: 1px;
      background-color: #e4e7ed;
      
      &::after {
        content: '';
        position: absolute;
        left: 0;
        bottom: 0;
        width: 12px;
        height: 1px;
        background-color: #e4e7ed;
      }
    }

    .category-icon-box {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      background-color: #f2f3f5;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      color: #909399;
      margin-right: 12px;
      transition: all 0.2s;
      flex-shrink: 0;
      
      &.is-root {
        width: 40px;
        height: 40px;
        background-color: #ecf5ff;
        color: #409eff;
        font-size: 22px;
      }

      &.is-emoji {
        background: transparent;
        font-size: 24px;
        &.is-root { font-size: 28px; }
      }

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 8px;
      }
    }

    .category-info {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .name {
        font-size: 14px;
        color: #606266;
        transition: color 0.2s;
        
        &.root-name {
          font-size: 15px;
          font-weight: 600;
          color: #303133;
        }
      }
      
      .id-badge {
        font-size: 12px;
        color: #c0c4cc;
        background-color: #f4f4f5;
        padding: 1px 4px;
        border-radius: 4px;
        transform: scale(0.9);
      }
    }
  }

  .sort-text {
    font-family: monospace;
    color: #909399;
    background-color: #f4f4f5;
    padding: 2px 8px;
    border-radius: 10px;
    font-size: 12px;
  }

  .actions-group {
    display: flex;
    justify-content: center;
    gap: 4px;
    
    .el-button {
      border: 1px solid transparent;
      background: transparent;
      width: 32px;
      height: 32px;
      
      &:hover {
        background: #ecf5ff;
        color: #409eff;
        border-color: #c6e2ff;
      }
      &.el-button--warning:hover {
        background: #fdf6ec;
        color: #e6a23c;
        border-color: #f5dab1;
      }
      &.el-button--danger:hover {
        background: #fef0f0;
        color: #f56c6c;
        border-color: #fbc4c4;
      }
    }
  }
}

/* 弹窗样式 */
.custom-dialog {
  border-radius: 12px;
  overflow: hidden;

  :deep(.el-dialog__header) {
    margin: 0;
    padding: 20px 24px;
    border-bottom: 1px solid #f0f2f5;
    .el-dialog__title {
      font-weight: 600;
      font-size: 18px;
    }
  }

  :deep(.el-dialog__body) {
    padding: 24px 32px;
  }

  :deep(.el-dialog__footer) {
    padding: 16px 24px;
    background-color: #f9fafc;
    border-top: 1px solid #f0f2f5;
  }

  .icon-selector {
    display: flex;
    gap: 12px;
    .icon-input {
      flex: 1;
      :deep(.el-input__inner) { text-align: center; }
    }
  }
}

/* Emoji 选择器 */
.emoji-grid {
  padding: 8px;
  .emoji-category-title {
    font-size: 12px;
    color: #909399;
    margin-bottom: 8px;
    padding-left: 4px;
  }
  .emoji-list {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 4px;
    max-height: 200px;
    overflow-y: auto;
    
    .emoji-item {
      height: 36px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 22px;
      cursor: pointer;
      border-radius: 6px;
      transition: background 0.2s;
      
      &:hover {
        background-color: #f5f7fa;
        transform: scale(1.1);
      }
    }
  }
}
</style>
