<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>店铺分类管理</h2>
      <p class="header-desc">管理店铺分类，用于店铺归类和筛选展示</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">🏪</div>
            <div class="metric-info">
              <div class="metric-label">分类总数</div>
              <div class="metric-value">{{ totalCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">✅</div>
            <div class="metric-info">
              <div class="metric-label">已启用</div>
              <div class="metric-value">{{ enabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">📁</div>
            <div class="metric-info">
              <div class="metric-label">一级分类</div>
              <div class="metric-value">{{ topLevelCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">📂</div>
            <div class="metric-info">
              <div class="metric-label">子分类</div>
              <div class="metric-value">{{ subLevelCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="main-card">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="search-area">
          <el-input 
            v-model="searchName" 
            placeholder="搜索分类名称" 
            clearable 
            style="width: 200px"
            @keyup.enter="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </div>
        <div class="action-area">
          <el-button type="warning" @click="showImportDialog = true">
            <el-icon><Upload /></el-icon>导入分类
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增分类
          </el-button>
        </div>
      </div>

      <!-- 分类树形表格 -->
      <el-table
        v-loading="loading"
        :data="filteredTreeData"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        border
        stripe
      >
        <el-table-column prop="name" label="分类名称" min-width="200" >
          <template #default="{ row }">
            <div class="category-name">
              <span class="category-icon">{{ row.icon || '📁' }}</span>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="shopCount" label="店铺数" width="100" align="center" >
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.shopCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAddChild(row)">
              <el-icon><Plus /></el-icon>添加子分类
            </el-button>
            <el-button type="warning" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="选择上级分类（不选则为一级分类）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类图标" prop="icon">
          <el-input v-model="form.icon" placeholder="输入Emoji或留空">
            <template #append>
              <el-popover placement="bottom" :width="300" trigger="click">
                <template #reference>
                  <el-button>选择</el-button>
                </template>
                <div class="emoji-picker">
                  <span 
                    v-for="emoji in commonEmojis" 
                    :key="emoji" 
                    class="emoji-item"
                    @click="form.icon = emoji"
                  >{{ emoji }}</span>
                </div>
              </el-popover>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 - 步骤条版本 -->
    <el-dialog
      v-model="showImportDialog"
      title="导入店铺分类"
      width="800px"
      destroy-on-close
      @close="resetImport"
    >
      <!-- 步骤条 - 支持点击切换 -->
      <el-steps :active="importStep" align-center finish-status="success" style="margin-bottom: 24px;">
        <el-step 
          title="上传文件" 
          description="选择Excel或CSV文件" 
          :class="{ 'clickable-step': importStep > 0 && importStep < 2 }"
          @click="goToStep(0)"
        />
        <el-step 
          title="数据预览" 
          description="确认导入数据" 
          :class="{ 'clickable-step': previewData.length > 0 && importStep < 2 }"
          @click="goToStep(1)"
        />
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
        <!-- 设置卡片 -->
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
        
        <!-- 数据预览表格 -->
        <div class="preview-table-wrapper">
          <el-table 
            :data="previewData" 
            size="small" 
            stripe 
            max-height="280" 
            style="width: 100%"
            :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 600 }"
          >
            <el-table-column type="index" label="#" width="60" align="center" />
            <el-table-column prop="name" label="分类名称" min-width="180">
              <template #default="{ row }">
                <span style="font-weight: 500;">{{ row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="icon" label="图标" width="100" align="center">
              <template #default="{ row }">
                <span style="font-size: 20px;">{{ row.icon }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="100" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.sortOrder }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      
      <!-- 步骤3：导入完成 -->
      <div v-show="importStep === 2" class="step-content">
        <div v-if="importLoading" style="text-align: center; padding: 60px 0;">
          <el-icon class="is-loading" style="font-size: 48px; color: #409eff;"><Loading /></el-icon>
          <div style="margin-top: 20px; color: #606266;">正在导入数据，请稍候...</div>
        </div>
        
        <div v-else-if="importResult" style="text-align: center; padding: 40px 0;">
          <el-result 
            :icon="importResult.failCount === 0 ? 'success' : 'warning'"
            :title="importResult.failCount === 0 ? '导入成功' : '部分导入成功'"
          >
            <template #sub-title>
              <p>成功导入 <strong style="color: #67c23a;">{{ importResult.successCount }}</strong> 条</p>
              <p v-if="importResult.failCount > 0">失败 <strong style="color: #f56c6c;">{{ importResult.failCount }}</strong> 条</p>
            </template>
            <template #extra>
              <div v-if="importResult.errors && importResult.errors.length > 0" style="text-align: left; max-width: 400px; margin: 0 auto;">
                <el-collapse>
                  <el-collapse-item title="查看失败详情">
                    <ul style="margin: 0; padding-left: 20px; color: #f56c6c; font-size: 13px;">
                      <li v-for="(err, idx) in importResult.errors.slice(0, 10)" :key="idx">{{ err }}</li>
                    </ul>
                    <p v-if="importResult.errors.length > 10" style="color: #909399; font-size: 12px;">
                      还有 {{ importResult.errors.length - 10 }} 条错误...
                    </p>
                  </el-collapse-item>
                </el-collapse>
              </div>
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
            <el-button v-if="importStep === 0" type="primary" :disabled="previewData.length === 0" @click="importStep = 1">
              下一步
            </el-button>
            <el-button v-if="importStep === 1" type="primary" @click="handleImport" :loading="importLoading">
              开始导入 ({{ previewData.length }}条)
            </el-button>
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
import { Search, Refresh, Plus, Edit, Delete, Upload, Download, Loading, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()
import { 
  getShopCategoryTree, 
  createShopCategory, 
  updateShopCategory, 
  deleteShopCategory,
  checkShopCategoryDelete,
  batchImportCategories
} from '@/api/shopCategory'
import * as XLSX from 'xlsx'

// 常用Emoji
const commonEmojis = ['🏪', '👗', '👟', '🍔', '☕', '💄', '📱', '💻', '🎮', '📚', '🏠', '🚗', '💰', '🎁', '🛒', '🍞', '🥤', '🍜', '🍰', '🎂']

// 数据
const loading = ref(false)
const submitLoading = ref(false)
const treeData = ref([])
const searchName = ref('')
const dialogVisible = ref(false)
const formRef = ref(null)

// 导入相关
const showImportDialog = ref(false)
const importLoading = ref(false)
const importParentId = ref(0)
const importResult = ref(null)
const previewData = ref([])
const uploadRef = ref(null)
const importFile = ref(null)
const importStep = ref(0)  // 导入步骤：0-上传文件, 1-数据预览, 2-导入完成

// 表单数据
const form = reactive({
  id: null,
  name: '',
  parentId: null,
  icon: '',
  sortOrder: 0,
  status: 1
})

// 表单验证
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => form.id ? '编辑分类' : '新增分类')

const parentOptions = computed(() => {
  // 编辑时排除自己及子分类
  if (form.id) {
    return filterSelfAndChildren(treeData.value, form.id)
  }
  return [{ id: 0, name: '顶级分类', children: treeData.value }]
})

const filteredTreeData = computed(() => {
  if (!searchName.value) return treeData.value
  return filterTree(treeData.value, searchName.value)
})

// 统计数据
const totalCount = computed(() => countNodes(treeData.value))
const enabledCount = computed(() => countNodes(treeData.value, node => node.status === 1))
const topLevelCount = computed(() => treeData.value.length)
const subLevelCount = computed(() => totalCount.value - topLevelCount.value)

// 方法
function countNodes(nodes, filter = () => true) {
  let count = 0
  nodes.forEach(node => {
    if (filter(node)) count++
    if (node.children) count += countNodes(node.children, filter)
  })
  return count
}

function filterTree(nodes, keyword) {
  return nodes.filter(node => {
    const match = node.name.includes(keyword)
    if (node.children) {
      node.children = filterTree(node.children, keyword)
      return match || node.children.length > 0
    }
    return match
  })
}

function filterSelfAndChildren(nodes, excludeId) {
  return nodes.filter(node => node.id !== excludeId).map(node => ({
    ...node,
    children: node.children ? filterSelfAndChildren(node.children, excludeId) : []
  }))
}

async function loadData() {
  loading.value = true
  try {
    const res = await getShopCategoryTree()
    if (res.code === 200) {
      treeData.value = res.data || []
    } else {
      treeData.value = res || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.error('加载分类数据失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  // 搜索通过计算属性filteredTreeData 实现
}

function handleReset() {
  searchName.value = ''
}

function resetForm() {
  form.id = null
  form.name = ''
  form.parentId = null
  form.icon = ''
  form.sortOrder = 0
  form.status = 1
}

function handleAdd() {
  router.push('/shop/category/add')
}

function handleAddChild(row) {
  router.push(`/shop/category/add?parentId=${row.id}`)
}

function handleEdit(row) {
  router.push(`/shop/category/edit/${row.id}`)
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const data = {
        ...form,
        parentId: form.parentId || 0
      }
      
      if (form.id) {
        await updateShopCategory(data)
        ElMessage.success('更新成功')
      } else {
        await createShopCategory(data)
        ElMessage.success('创建成功')
      }
      
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('保存失败:', error)
      ElMessage.error('保存失败')
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleStatusChange(row) {
  try {
    await updateShopCategory({ id: row.id, status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    // 回滚状态
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('状态更新失败')
  }
}

async function handleDelete(row) {
  try {
    // 先检查是否可以删除
    const check = await checkShopCategoryDelete(row.id)
    const checkData = check.data || check
    
    if (!checkData.canDelete) {
      let msg = '无法删除该分类：'
      if (checkData.hasChildren) {
        msg += `存在${checkData.childCount}个子分类；`
      }
      if (checkData.hasShops) {
        msg += `关联${checkData.shopCount}个店铺`
      }
      ElMessage.warning(msg)
      return
    }
    
    await ElMessageBox.confirm(
      `确定要删除分类"${row.name}"吗？`,
      '删除确认',
      { type: 'warning' }
    )
    
    await deleteShopCategory(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 处理文件选择
function handleFileChange(uploadFile) {
  const fileName = uploadFile.name.toLowerCase()
  importFile.value = uploadFile.raw
  
  // 根据文件类型选择解析方式
  if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls')) {
    parseExcelFile(uploadFile.raw)
  } else {
    parseCsvFile(uploadFile.raw)
  }
}

// 处理文件移除
function handleFileRemove() {
  importFile.value = null
  previewData.value = []
}

// 解析Excel文件
function parseExcelFile(file) {
  const reader = new FileReader()
  
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target.result)
      const workbook = XLSX.read(data, { type: 'array' })
      
      // 获取第一个工作表
      const firstSheetName = workbook.SheetNames[0]
      const worksheet = workbook.Sheets[firstSheetName]
      
      // 转换为JSON，跳过表头
      const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
      
      // 跳过第一行（表头），解析数据
      const dataRows = jsonData.slice(1)
      
      previewData.value = dataRows.map(row => ({
        name: String(row[0] || '').trim(),
        icon: String(row[1] || '📁').trim(),
        sortOrder: parseInt(row[2]) || 0
      })).filter(item => item.name)
      
      ElMessage.success(`已解析 ${previewData.value.length} 条数据`)
    } catch (error) {
      console.error('解析Excel失败:', error)
      ElMessage.error('Excel解析失败，请检查文件格式')
    }
  }
  
  reader.onerror = () => {
    ElMessage.error('读取文件失败')
  }
  
  reader.readAsArrayBuffer(file)
}

// 解析CSV文件
function parseCsvFile(file) {
  const reader = new FileReader()
  
  reader.onload = (e) => {
    try {
      const content = e.target.result
      const lines = content.split('\n').filter(line => line.trim())
      
      // 跳过表头（第一行）
      const dataLines = lines.slice(1)
      
      previewData.value = dataLines.map(line => {
        // 处理CSV格式（可能包含引号）
        const parts = line.split(',').map(p => p.trim().replace(/^"|"$/g, ''))
        return {
          name: parts[0] || '',
          icon: parts[1] || '📁',
          sortOrder: parseInt(parts[2]) || 0
        }
      }).filter(item => item.name)
      
      ElMessage.success(`已解析 ${previewData.value.length} 条数据`)
    } catch (error) {
      console.error('解析CSV失败:', error)
      ElMessage.error('CSV解析失败，请检查文件格式')
    }
  }
  
  reader.onerror = () => {
    ElMessage.error('读取文件失败')
  }
  
  reader.readAsText(file, 'UTF-8')
}

// 重置导入状态
function resetImport() {
  previewData.value = []
  importResult.value = null
  importFile.value = null
  importParentId.value = 0
  importStep.value = 0
}

// 点击步骤切换
function goToStep(step) {
  // 导入完成后不允许返回
  if (importStep.value === 2) return
  
  // 步骤2需要有数据才能进入
  if (step === 1 && previewData.value.length === 0) {
    ElMessage.warning('请先上传文件')
    return
  }
  
  importStep.value = step
}

// 下载导入模板
function downloadTemplate() {
  const header = '分类名称,图标,排序'
  const example = `餐饮美食,🍔,1
服装服饰,👗,2
数码电器,📱,3
美妆护肤,💄,4
生活服务,🏠,5
休闲娱乐,🎮,6`
  
  const content = header + '\n' + example
  const blob = new Blob(['\ufeff' + content], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '店铺分类导入模板.csv'
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('模板下载成功')
}

// 处理导入
async function handleImport() {
  if (previewData.value.length === 0) {
    ElMessage.warning('请先选择文件并解析数据')
    return
  }
  
  // 切换到步骤3（导入完成页面）显示加载状态
  importStep.value = 2
  importLoading.value = true
  importResult.value = null
  
  try {
    // 添加上级分类ID
    const categories = previewData.value.map(item => ({
      ...item,
      parentId: importParentId.value || 0,
      status: 1
    }))
    
    const res = await batchImportCategories(categories)
    importResult.value = res.data || res
    
    if (importResult.value.successCount > 0) {
      loadData()  // 刷新列表
    }
  } catch (error) {
    console.error('导入失败:', error)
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

<style scoped>
.shop-category-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 22px;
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

.main-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-area {
  display: flex;
  gap: 10px;
}

.category-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-icon {
  font-size: 18px;
}

.emoji-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.emoji-item {
  font-size: 24px;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.emoji-item:hover {
  background-color: #f5f7fa;
}

/* 导入对话框步骤条样式 */
.clickable-step {
  cursor: pointer;
}

.clickable-step:hover :deep(.el-step__head) {
  color: #409eff;
}

.clickable-step:hover :deep(.el-step__title) {
  color: #409eff;
}

/* 步骤内容区域 */
.step-content {
  min-height: 280px;
  padding: 0 20px;
}

/* 拖拽上传区域优化 */
:deep(.el-upload-dragger) {
  padding: 40px 20px;
  border-radius: 8px;
}

:deep(.el-upload-dragger:hover) {
  border-color: #409eff;
}

/* 导入结果样式 */
.import-result {
  margin-top: 20px;
}

/* 步骤2预览设置 */
.preview-settings {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  border-radius: 8px;
  margin-bottom: 20px;
}

.setting-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.setting-label {
  color: #606266;
  font-size: 14px;
}

.setting-summary {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
}

.setting-summary strong {
  color: #409eff;
  font-size: 18px;
}

/* 预览表格包装 */
.preview-table-wrapper {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.preview-table-wrapper :deep(.el-table) {
  border: none;
}

.preview-table-wrapper :deep(.el-table th) {
  border-bottom: 2px solid #e4e7ed;
}
</style>
