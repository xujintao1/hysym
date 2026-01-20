<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>商户入驻审核</h2>
      <p class="header-desc">审核新商户的入驻申请，通过后将自动创建店铺</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">待审核</div>
              <div class="metric-value">{{ stats.pending }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已通过</div>
              <div class="metric-value">{{ stats.approved }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已拒绝</div>
              <div class="metric-value">{{ stats.rejected }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #909399 0%, #606266 100%)">
              <el-icon><Remove /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已解除</div>
              <div class="metric-value">{{ stats.removed || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable @change="loadData">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已解除" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="店铺名称">
          <el-input v-model="queryParams.shopName" placeholder="搜索店铺名称" clearable @input="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData" icon="Search">查询</el-button>
          <el-button @click="resetQuery" icon="Refresh">重置</el-button>
        </el-form-item>
        <el-form-item style="float: right;">
          <el-button type="warning" @click="showImportDialog = true" icon="Upload">
            导入商户
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 申请列表 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="applyList" style="width: 100%" >
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column label="店铺信息" min-width="200" >
          <template #default="{ row }">
            <div class="shop-info-cell">
              <div class="shop-name">{{ row.shopName }}</div>
              <div class="shop-meta">
                <span>{{ row.category }}</span>
                <span class="divider">|</span>
                <span>{{ row.address || row.location }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="负责人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="申请状态" width="100" >
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 2" type="danger">已拒绝</el-tag>
            <el-tag v-else-if="row.status === 3" type="info">已解除</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" >
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" >
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">查看</el-button>
            <template v-if="row.status === 0">
              <el-button link type="success" @click="handleApprove(row)">通过</el-button>
              <el-button link type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="申请详情" width="700px" destroy-on-close>
      <div class="apply-detail" v-if="currentApply">
        <el-descriptions :column="2" >
          <el-descriptions-item label="店铺名称">{{ currentApply.shopName }}</el-descriptions-item>
          <el-descriptions-item label="店铺分类">{{ currentApply.category }}</el-descriptions-item>
          <el-descriptions-item label="店铺地址">{{ currentApply.address || currentApply.location }}</el-descriptions-item>
          <el-descriptions-item label="营业时间">{{ currentApply.businessHours || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentApply.phone }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ currentApply.contactName }}</el-descriptions-item>
          <el-descriptions-item label="身份证号" :span="2">{{ currentApply.idCard }}</el-descriptions-item>
          <el-descriptions-item label="店铺简介" :span="2">{{ currentApply.description || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="image-section">
          <div class="image-item logo-item">
            <div class="image-label">店铺Logo</div>
            <el-image 
              v-if="currentApply.shopLogo" 
              :src="currentApply.shopLogo" 
              :preview-src-list="[currentApply.shopLogo]"
              fit="cover"
              class="logo-image"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
            <div v-else class="no-image small">暂无Logo</div>
          </div>
          <div class="image-item">
            <div class="image-label">营业执照</div>
            <el-image 
              v-if="currentApply.businessLicense" 
              :src="currentApply.businessLicense" 
              :preview-src-list="[currentApply.businessLicense]"
              fit="cover"
              class="license-image"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
            <div v-else class="no-image">暂无图片</div>
          </div>
          <div class="image-item">
            <div class="image-label">门头照片</div>
            <el-image 
              v-if="currentApply.storefrontImage" 
              :src="currentApply.storefrontImage" 
              :preview-src-list="[currentApply.storefrontImage]"
              fit="cover"
              class="storefront-image"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
            <div v-else class="no-image">暂无图片</div>
          </div>
        </div>

        <div class="audit-result" v-if="currentApply.status !== 0">
          <el-alert 
            :title="currentApply.status === 1 ? '审核已通过' : currentApply.status === 2 ? '审核已拒绝' : '已解除'" 
            :type="currentApply.status === 1 ? 'success' : currentApply.status === 2 ? 'error' : 'info'"
            :description="currentApply.status === 2 ? ('拒绝原因：' + currentApply.rejectReason) : currentApply.status === 3 ? '该商户已被解除，用户可重新申请入驻' : ''"
            show-icon
          />
        </div>
      </div>
      
      <template #footer v-if="currentApply && currentApply.status === 0">
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject(currentApply)">拒绝</el-button>
        <el-button type="success" @click="handleApprove(currentApply)">通过</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝申请" width="500px">
      <el-form label-width="100px">
        <el-form-item label="拒绝原因" required>
          <el-input 
            v-model="rejectReason" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入拒绝原因，将通知申请人"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject" :loading="submitting">确认拒绝</el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editVisible" title="编辑申请信息" width="700px" destroy-on-close>
      <el-form :model="editForm" label-width="100px" v-if="editForm">
        <el-form-item label="店铺名称" required>
          <el-input v-model="editForm.shopName" placeholder="请输入店铺名称" />
        </el-form-item>
        <el-form-item label="店铺分类">
          <el-input v-model="editForm.category" placeholder="请输入店铺分类" />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input v-model="editForm.floor" placeholder="如：1F" />
        </el-form-item>
        <el-form-item label="详细位置">
          <el-input v-model="editForm.detailLocation" placeholder="如：A23号" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="editForm.businessHours" placeholder="如：09:00-21:00" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="editForm.contactName" placeholder="请输入负责人姓名" />
        </el-form-item>
        <el-form-item label="店铺简介">
          <el-input 
            v-model="editForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入店铺简介"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 导入商户对话框 -->
    <el-dialog
      v-model="showImportDialog"
      title="批量导入商户"
      width="900px"
      destroy-on-close
      @close="resetImport"
      class="import-dialog"
    >
      <!-- 步骤条 - 可点击 -->
      <el-steps :active="importStep" align-center finish-status="success" class="import-steps">
        <el-step title="上传文件" description="选择Excel或CSV文件" @click.native="handleStepClick(0)" :class="{ clickable: importStep > 0 }" />
        <el-step title="数据预览" description="确认导入数据" @click.native="handleStepClick(1)" :class="{ clickable: importStep > 1 }" />
        <el-step title="导入完成" description="查看导入结果" />
      </el-steps>
      
      <!-- 步骤1：上传文件 -->
      <div v-show="importStep === 0" class="step-content">
        <el-alert type="info" :closable="false" class="import-tips">
          <template #title>
            <div class="tips-title">导入说明</div>
          </template>
          <template #default>
            <ul class="tips-list">
              <li><strong>文件格式：</strong>支持 Excel(.xlsx/.xls) 和 CSV 文件</li>
              <li><strong>必填字段：</strong>店铺名称、联系电话、负责人</li>
              <li><strong>导入流程：</strong>导入 → 商户认领 → 补充图片资料 → 管理员审核 → 店铺上线</li>
            </ul>
          </template>
        </el-alert>
        
        <div style="text-align: center; padding: 30px 0;">
          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :show-file-list="true"
            :limit="1"
            accept=".csv,.xlsx,.xls"
            :on-change="handleImportFileChange"
            :on-remove="handleImportFileRemove"
            style="width: 400px; margin: 0 auto;"
          >
            <el-icon style="font-size: 40px; color: #909399;"><Upload /></el-icon>
            <div style="margin-top: 10px;">将文件拖到此处，或 <em style="color: #409eff;">点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持 .xlsx, .xls, .csv 格式</div>
            </template>
          </el-upload>
          
          <el-button link type="primary" style="margin-top: 20px;" @click="downloadImportTemplate">
            下载导入模板
          </el-button>
        </div>
      </div>
      
      <!-- 步骤2：数据预览 -->
      <div v-show="importStep === 1" class="step-content">
        <div class="preview-header">
          <span>共解析 <strong>{{ importPreviewData.length }}</strong> 条数据</span>
          <el-tag type="info" size="small">左右滑动查看更多</el-tag>
        </div>
        
        <div class="preview-table-wrapper">
          <el-table :data="importPreviewData" size="small" stripe max-height="350" border>
            <el-table-column type="index" label="#" width="50" align="center" fixed="left" />
            <el-table-column prop="shopName" label="店铺名称" min-width="130" fixed="left" />
            <el-table-column prop="contactName" label="负责人" width="90" />
            <el-table-column prop="idCard" label="身份证号" width="160" show-overflow-tooltip />
            <el-table-column prop="contactPhone" label="联系电话" width="120" />
            <el-table-column prop="category" label="分类" width="80" />
            <el-table-column prop="floor" label="楼层" width="60" align="center" />
            <el-table-column prop="detailLocation" label="区域" width="80" />
            <el-table-column prop="address" label="地址" min-width="120" show-overflow-tooltip />
            <el-table-column prop="businessHours" label="营业时间" width="110" />
            <el-table-column prop="description" label="店铺简介" min-width="150" show-overflow-tooltip />
          </el-table>
        </div>
      </div>
      
      <!-- 步骤3：导入完成 -->
      <div v-show="importStep === 2" class="step-content">
        <div v-if="importLoading" style="text-align: center; padding: 50px 0;">
          <el-icon class="is-loading" style="font-size: 40px; color: #409eff;"><Loading /></el-icon>
          <div style="margin-top: 16px;">正在导入，请稍候...</div>
        </div>
        
        <el-result 
          v-else-if="importResult"
          :icon="importResult.failCount === 0 ? 'success' : 'warning'"
          :title="importResult.failCount === 0 ? '导入成功' : '部分导入成功'"
        >
          <template #sub-title>
            <p>成功 <strong style="color: #67c23a;">{{ importResult.successCount }}</strong> 条</p>
            <p v-if="importResult.failCount > 0">失败 <strong style="color: #f56c6c;">{{ importResult.failCount }}</strong> 条</p>
          </template>
          <template #extra v-if="importResult.errors && importResult.errors.length > 0">
            <el-collapse style="max-width: 500px; text-align: left;">
              <el-collapse-item title="查看失败详情">
                <ul style="margin: 0; padding-left: 20px; color: #f56c6c; font-size: 12px;">
                  <li v-for="(err, idx) in importResult.errors.slice(0, 10)" :key="idx">{{ err }}</li>
                </ul>
              </el-collapse-item>
            </el-collapse>
          </template>
        </el-result>
      </div>
      
      <template #footer>
        <div style="display: flex; justify-content: space-between;">
          <div>
            <el-button v-if="importStep === 1" @click="importStep = 0">上一步</el-button>
          </div>
          <div>
            <el-button @click="showImportDialog = false">{{ importStep === 2 ? '完成' : '取消' }}</el-button>
            <el-button v-if="importStep === 0" type="primary" :disabled="importPreviewData.length === 0" @click="importStep = 1">
              下一步
            </el-button>
            <el-button v-if="importStep === 1" type="primary" @click="handleImport" :loading="importLoading">
              开始导入 ({{ importPreviewData.length }}条)
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DocumentChecked, Clock, CircleCheck, CircleClose, Remove, Search, Refresh, Upload, Loading } from '@element-plus/icons-vue'
import request from '@/api/request'
import { batchImportShops } from '@/api/shop'
import * as XLSX from 'xlsx'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const applyList = ref([])
const detailVisible = ref(false)
const rejectVisible = ref(false)
const editVisible = ref(false)
const currentApply = ref(null)
const rejectReason = ref('')
const editForm = ref(null)

// 导入相关
const showImportDialog = ref(false)
const importStep = ref(0)
const importLoading = ref(false)
const importPreviewData = ref([])
const importResult = ref(null)
const uploadRef = ref(null)

const stats = reactive({
  pending: 0,
  approved: 0,
  rejected: 0
})

const queryParams = reactive({
  status: '',
  shopName: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.current,
      pageSize: pagination.size,
      status: queryParams.status !== '' ? queryParams.status : undefined,
      shopName: queryParams.shopName || undefined
    }
    
    const res = await request.get('/api/admin/shop-apply/list', { params })
    const data = res.data || res
    
    applyList.value = data.records || data.list || []
    pagination.total = data.total || 0
    
    // 更新统计
    loadStats()
  } catch (error) {
    console.error('加载数据失败:', error)
    // 模拟数据
    applyList.value = []
  } finally {
    loading.value = false
  }
}

// 加载统计
const loadStats = async () => {
  try {
    const res = await request.get('/api/admin/shop-apply/stats')
    const data = res.data || res
    stats.pending = data.pending || 0
    stats.approved = data.approved || 0
    stats.rejected = data.rejected || 0
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.status = ''
  queryParams.shopName = ''
  pagination.current = 1
  loadData()
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 查看详情 - 跳转到详情页
const viewDetail = (row) => {
  router.push(`/shop/apply-audit/detail/${row.id}`)
}

// 审核通过
const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认通过【${row.shopName}】的入驻申请？通过后将自动创建店铺。`,
      '审核确认',
      { type: 'success', confirmButtonText: '确认通过', cancelButtonText: '取消' }
    )
    
    submitting.value = true
    await request.post(`/api/admin/shop-apply/${row.id}/approve`)
    
    ElMessage.success('审核通过，店铺已创建')
    detailVisible.value = false
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

// 拒绝申请
const handleReject = (row) => {
  currentApply.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

// 确认拒绝
const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  submitting.value = true
  try {
    await request.post(`/api/admin/shop-apply/${currentApply.value.id}/reject`, {
      reason: rejectReason.value
    })
    
    ElMessage.success('已拒绝申请')
    rejectVisible.value = false
    detailVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

// 编辑申请
const handleEdit = (row) => {
  editForm.value = { ...row }
  editVisible.value = true
}

// 确认编辑
const confirmEdit = async () => {
  if (!editForm.value.shopName?.trim()) {
    ElMessage.warning('请输入店铺名称')
    return
  }
  
  submitting.value = true
  try {
    await request.put(`/api/admin/shop-apply/${editForm.value.id}`, editForm.value)
    
    ElMessage.success('修改成功')
    editVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    submitting.value = false
  }
}

// 删除申请
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认删除【${row.shopName}】的申请？删除后无法恢复。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    
    await request.delete(`/api/admin/shop-apply/${row.id}`)
    
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// ========== 导入相关方法 ==========

// 处理文件选择
function handleImportFileChange(uploadFile) {
  const fileName = uploadFile.name.toLowerCase()
  
  if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls')) {
    parseExcelFile(uploadFile.raw)
  } else {
    parseCsvFile(uploadFile.raw)
  }
}

// 处理文件移除
function handleImportFileRemove() {
  importPreviewData.value = []
}

// 解析Excel文件
function parseExcelFile(file) {
  const reader = new FileReader()
  
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target.result)
      const workbook = XLSX.read(data, { type: 'array' })
      const firstSheetName = workbook.SheetNames[0]
      const worksheet = workbook.Sheets[firstSheetName]
      const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
      
      // 跳过表头
      const dataRows = jsonData.slice(1)
      
      importPreviewData.value = dataRows.map(row => ({
        shopName: String(row[0] || '').trim(),
        contactName: String(row[1] || '').trim(),
        idCard: String(row[2] || '').trim(),
        contactPhone: String(row[3] || '').trim(),
        category: String(row[4] || '').trim(),
        floor: String(row[5] || '').trim(),
        detailLocation: String(row[6] || '').trim(),
        address: String(row[7] || '').trim(),
        businessHours: String(row[8] || '').trim(),
        description: String(row[9] || '').trim()
      })).filter(item => item.shopName)
      
      ElMessage.success(`已解析 ${importPreviewData.value.length} 条数据`)
    } catch (error) {
      console.error('解析Excel失败:', error)
      ElMessage.error('Excel解析失败')
    }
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
      const dataLines = lines.slice(1)
      
      importPreviewData.value = dataLines.map(line => {
        const parts = line.split(',').map(p => p.trim().replace(/^"|"$/g, ''))
        return {
          shopName: parts[0] || '',
          contactName: parts[1] || '',
          idCard: parts[2] || '',
          contactPhone: parts[3] || '',
          category: parts[4] || '',
          floor: parts[5] || '',
          detailLocation: parts[6] || '',
          address: parts[7] || '',
          businessHours: parts[8] || '',
          description: parts[9] || ''
        }
      }).filter(item => item.shopName)
      
      ElMessage.success(`已解析 ${importPreviewData.value.length} 条数据`)
    } catch (error) {
      console.error('解析CSV失败:', error)
      ElMessage.error('CSV解析失败')
    }
  }
  
  reader.readAsText(file, 'UTF-8')
}

// 下载导入模板
function downloadImportTemplate() {
  const header = '店铺名称,负责人,身份证号,联系电话,分类,楼层,区域,店铺地址,营业时间,店铺简介'
  const example = `示例店铺,张三,320123199001011234,13800138000,餐饮,1F,A区,3街3-321,09:00-21:00,这是一家示例店铺`
  
  const content = header + '\n' + example
  const blob = new Blob(['\ufeff' + content], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '商户导入模板.csv'
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('模板下载成功')
}

// 步骤条点击事件
function handleStepClick(step) {
  // 只能点击已完成的步骤
  if (step < importStep.value && importStep.value < 2) {
    importStep.value = step
  }
}

// 重置导入状态
function resetImport() {
  importStep.value = 0
  importPreviewData.value = []
  importResult.value = null
  importLoading.value = false
}

// 执行导入
async function handleImport() {
  if (importPreviewData.value.length === 0) {
    ElMessage.warning('没有可导入的数据')
    return
  }
  
  importStep.value = 2
  importLoading.value = true
  importResult.value = null
  
  try {
    const res = await batchImportShops(importPreviewData.value)
    importResult.value = res.data || res
    
    if (importResult.value.successCount > 0) {
      loadData()  // 刷新列表
    }
  } catch (error) {
    console.error('导入失败:', error)
    importResult.value = {
      successCount: 0,
      failCount: importPreviewData.value.length,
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
.shop-apply-audit {
  padding: 24px;
  background: #f6f8fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);
}

.title-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: #ecfdf5;
  border-radius: 10px;
  color: #059669;
  margin-right: 12px;
  font-size: 20px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
  padding-left: 48px;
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
}

.metric-icon .el-icon {
  font-size: 32px;
  color: white;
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

/* 筛选卡片 */
.filter-card {
  border-radius: 16px;
  margin-bottom: 24px;
  border: none;
}

/* 表格卡片 */
.table-card {
  border-radius: 16px;
  border: none;
}

.shop-info-cell {
  line-height: 1.5;
}

.shop-name {
  font-weight: 600;
  color: #111827;
}

.shop-meta {
  font-size: 12px;
  color: #6b7280;
}

.shop-meta .divider {
  margin: 0 8px;
  color: #d1d5db;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情对话框 */
.image-section {
  display: flex;
  gap: 24px;
  margin-top: 24px;
}

.image-item {
  flex: 1;
}

.image-label {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 8px;
}

.logo-item {
  flex: 0 0 120px;
}

.logo-image {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.license-image,
.storefront-image {
  width: 100%;
  height: 200px;
  border-radius: 8px;
}

.no-image {
  width: 100%;
  height: 200px;
  background: #f3f4f6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}

.no-image.small {
  width: 100px;
  height: 100px;
  font-size: 12px;
}

.audit-result {
  margin-top: 24px;
}

/* 导入对话框样式 */
.import-steps {
  margin-bottom: 32px;
  padding: 0 20px;
}

.import-steps :deep(.el-step__head) {
  cursor: default;
}

.import-steps :deep(.el-step.clickable .el-step__head) {
  cursor: pointer;
}

.import-steps :deep(.el-step.clickable:hover .el-step__icon) {
  transform: scale(1.1);
  transition: transform 0.2s;
}

.step-content {
  min-height: 300px;
  padding: 0 10px;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 8px;
}

.preview-header span {
  font-size: 14px;
  color: #374151;
}

.preview-header strong {
  color: #3b82f6;
  font-size: 18px;
}

.preview-table-wrapper {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
}

.preview-table-wrapper :deep(.el-table) {
  border-radius: 8px;
}

.preview-table-wrapper :deep(.el-table th) {
  background: #f8fafc !important;
  font-weight: 600;
}

.import-tips {
  border-radius: 8px;
  margin-bottom: 24px;
}

.import-tips .tips-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e40af;
}

.import-tips .tips-list {
  margin: 12px 0 0 0;
  padding-left: 20px;
  line-height: 2;
}

.import-tips .tips-list li {
  color: #374151;
  font-size: 13px;
}

.import-tips .tips-list li strong {
  color: #1e40af;
}
</style>
