<template>
  <div class="audit-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">商品审核</h2>
      <p class="page-description">审核商户提交的商品，审核通过后商品可在用户端展示</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">⏳</div>
            <div class="metric-info">
              <div class="metric-label">待审核</div>
              <div class="metric-value">{{ pendingCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">✅</div>
            <div class="metric-info">
              <div class="metric-label">已通过</div>
              <div class="metric-value">{{ approvedCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">❌</div>
            <div class="metric-info">
              <div class="metric-label">已拒绝</div>
              <div class="metric-value">{{ rejectedCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">📦</div>
            <div class="metric-info">
              <div class="metric-label">商品总数</div>
              <div class="metric-value">{{ pagination.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="main-card">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="search-area">
          <el-select v-model="searchForm.auditStatus" placeholder="审核状态" clearable style="width: 120px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
          <el-select v-model="searchForm.shopId" placeholder="所属店铺" clearable style="width: 150px">
            <el-option v-for="shop in shopList" :key="shop.id" :label="shop.shopName" :value="shop.id" />
          </el-select>
          <el-input v-model="searchForm.productName" placeholder="商品名称" clearable style="width: 150px" />
          <el-button type="primary" @click="handleSearch" :icon="Search">查询</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
        </div>
        <div class="action-area">
          <el-button type="success" @click="handleBatchAudit(1)" :disabled="!selectedIds.length">
            批量通过 {{ selectedIds.length ? `(${selectedIds.length})` : '' }}
          </el-button>
          <el-button type="danger" @click="handleBatchAudit(2)" :disabled="!selectedIds.length">
            批量拒绝 {{ selectedIds.length ? `(${selectedIds.length})` : '' }}
          </el-button>
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table v-loading="loading" :data="tableData" stripe @selection-change="handleSelectionChange" >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100" >
          <template #default="scope">
            <el-image
              :src="scope.row.mainImage"
              style="width: 60px; height: 60px"
              fit="cover"
              :preview-src-list="[scope.row.mainImage]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="shopName" label="所属店铺" width="150" />
        <el-table-column prop="price" label="售价" width="100" >
          <template #default="scope">
            ￥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="审核状态" width="120" >
          <template #default="scope">
            <el-tag
              :type="getAuditStatusType(scope.row.auditStatus)"
              size="default"
            >
              {{ getAuditStatusText(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审核备注" width="150" >
          <template #default="scope">
            <span v-if="scope.row.auditRemark" style="color: #f56c6c;">{{ scope.row.auditRemark }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" >
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" >
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleView(scope.row)">
              查看
            </el-button>
            <!-- 待审核(0)：显示通过和拒绝 -->
            <template v-if="scope.row.auditStatus == 0">
              <el-button size="small" type="success" @click="handleAudit(scope.row, 1)">
                通过
              </el-button>
              <el-button size="small" type="danger" @click="handleAudit(scope.row, 2)">
                拒绝
              </el-button>
            </template>
            <!-- 已通过(1)：显示撤销 -->
            <template v-else-if="scope.row.auditStatus == 1">
              <el-button size="small" type="warning" @click="handleAudit(scope.row, 0)">
                撤销审核
              </el-button>
            </template>
            <!-- 已拒绝(2)：显示重新审核 -->
            <template v-else-if="scope.row.auditStatus == 2">
              <el-button size="small" type="success" @click="handleAudit(scope.row, 1)">
                重新通过
              </el-button>
              <el-button size="small" type="warning" @click="handleAudit(scope.row, 0)">
                重置为待审核
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 查看商品详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="商品详情审核" width="800px">
      <div class="product-detail" v-if="viewProduct">
        <!-- 审核状态显示 -->
        <el-alert
          v-if="viewProduct.auditStatus === 0"
          title="该商品待审核"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />
        <el-alert
          v-else-if="viewProduct.auditStatus === 1"
          title="该商品已通过审核"
          type="success"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />
        <el-alert
          v-else-if="viewProduct.auditStatus === 2"
          :title="'审核拒绝：' + (viewProduct.auditRemark || '未填写原因')"
          type="error"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />

        <el-row :gutter="20">
          <el-col :span="10">
            <div class="product-images">
              <el-image
                v-if="viewProduct.mainImage"
                :src="viewProduct.mainImage"
                fit="cover"
                style="width: 100%; height: 300px; border-radius: 8px"
                :preview-src-list="[viewProduct.mainImage]"
              />
              <div v-else class="no-image">暂无图片</div>
            </div>
          </el-col>
          <el-col :span="14">
            <div class="product-info">
              <h2 class="product-name">{{ viewProduct.productName }}</h2>
              <div class="info-row">
                <span class="label">商品编码：</span>
                <span class="value">{{ viewProduct.productCode || '-' }}</span>
              </div>
              <div class="info-row">
                <span class="label">所属店铺：</span>
                <span class="value">{{ viewProduct.shopName || '-' }}</span>
              </div>
              <div class="info-row">
                <span class="label">商品分类：</span>
                <span class="value">{{ viewProduct.categoryName || '-' }}</span>
              </div>
              <div class="info-row">
                <span class="label">商品品牌：</span>
                <span class="value">{{ viewProduct.brandName || '-' }}</span>
              </div>
              <div class="info-row price-row">
                <span class="label">售价：</span>
                <span class="price">¥{{ viewProduct.price }}</span>
                <span v-if="viewProduct.originalPrice" class="original-price">¥{{ viewProduct.originalPrice }}</span>
              </div>
              <div class="info-row">
                <span class="label">库存：</span>
                <span class="value">{{ viewProduct.stock }} 件</span>
              </div>
              <div class="info-row">
                <span class="label">销量：</span>
                <span class="value">{{ viewProduct.salesCount || 0 }} 件</span>
              </div>
              <div class="info-row">
                <span class="label">提交时间：</span>
                <span class="value">{{ formatDateTime(viewProduct.createTime) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-divider />
        
        <!-- 商品规格 -->
        <div class="product-specs" v-if="viewProduct.specifications">
          <h3>商品规格</h3>
          <div class="specs-content">
            <template v-if="typeof viewProduct.specifications === 'string'">
              <div v-for="(spec, index) in parseSpecs(viewProduct.specifications)" :key="index" class="spec-item">
                <span class="spec-name">{{ spec.name }}：</span>
                <el-tag v-for="(value, idx) in spec.values" :key="idx" size="small" style="margin-right: 8px">
                  {{ value }}
                </el-tag>
              </div>
            </template>
            <div v-else class="no-spec">暂无规格</div>
          </div>
        </div>
        
        <el-divider />
        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ viewProduct.description || '暂无描述' }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button v-if="viewProduct && viewProduct.auditStatus !== 1" type="success" @click="handleAudit(viewProduct, 1); viewDialogVisible = false">
          通过审核
        </el-button>
        <el-button v-if="viewProduct && viewProduct.auditStatus !== 2" type="danger" @click="showRejectDialog(viewProduct)">
          拒绝审核
        </el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="填写拒绝原因" width="500px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" required>
          <el-input 
            v-model="rejectForm.remark" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入拒绝原因，将通知商户"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getProductList, auditProduct } from '@/api/product'
import { getAllShops } from '@/api/shop'
import { processProductList } from '@/utils/image'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const selectedIds = ref([])
const viewDialogVisible = ref(false)
const viewProduct = ref(null)
const rejectDialogVisible = ref(false)
const shopList = ref([])

// 拒绝表单
const rejectForm = reactive({
  productId: null,
  remark: ''
})

// 统计数据
const pendingCount = computed(() => tableData.value.filter(item => item.auditStatus === 0).length)
const approvedCount = computed(() => tableData.value.filter(item => item.auditStatus === 1).length)
const rejectedCount = computed(() => tableData.value.filter(item => item.auditStatus === 2).length)

// 搜索表单
const searchForm = reactive({
  auditStatus: null,
  shopId: null,
  productName: ''
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 审核状态文本
const getAuditStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

// 审核状态类型
const getAuditStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  if (isNaN(date.getTime())) return dateTime
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 解析商品规格
const parseSpecs = (specsString) => {
  try {
    return JSON.parse(specsString)
  } catch {
    return []
  }
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const response = await getAllShops()
    shopList.value = response || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      auditStatus: searchForm.auditStatus !== null ? searchForm.auditStatus : undefined,
      shopId: searchForm.shopId || undefined,
      productName: searchForm.productName || undefined
    }
    
    const response = await getProductList(params)
    // 处理图片URL
    tableData.value = processProductList(response.records || [])
    pagination.total = response.total || 0
  } catch (error) {
    console.error('加载商品列表失败:', error)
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
  Object.assign(searchForm, {
    auditStatus: null,
    shopId: null,
    productName: ''
  })
  handleSearch()
}

// 查看详情
const handleView = (row) => {
  viewProduct.value = row
  viewDialogVisible.value = true
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 审核商品
const handleAudit = async (product, auditStatus) => {
  if (auditStatus === 2) {
    showRejectDialog(product)
    return
  }
  
  const actionText = auditStatus === 1 ? '通过' : '重置为待审核'
  
  try {
    await ElMessageBox.confirm(`确定${actionText}该商品吗？`, '确认操作', {
      type: 'warning'
    })
    
    await auditProduct(product.id, { auditStatus, auditRemark: '' })
    ElMessage.success(`${actionText}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 显示拒绝对话框
const showRejectDialog = (product) => {
  rejectForm.productId = product.id
  rejectForm.remark = ''
  viewDialogVisible.value = false
  rejectDialogVisible.value = true
}

// 确认拒绝
const confirmReject = async () => {
  if (!rejectForm.remark.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    await auditProduct(rejectForm.productId, { 
      auditStatus: 2, 
      auditRemark: rejectForm.remark 
    })
    ElMessage.success('已拒绝该商品')
    rejectDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('拒绝操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 批量审核
const handleBatchAudit = async (auditStatus) => {
  const actionText = auditStatus === 1 ? '通过' : '拒绝'
  
  if (auditStatus === 2) {
    ElMessage.warning('批量拒绝请单独操作，需要填写拒绝原因')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量${actionText}选中的${selectedIds.value.length} 个商品吗？`, '确认操作', {
      type: 'warning'
    })
    
    // 逐个审核
    for (const id of selectedIds.value) {
      await auditProduct(id, { auditStatus, auditRemark: '' })
    }
    
    ElMessage.success(`批量${actionText}成功`)
    selectedIds.value = []
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

onMounted(() => {
  loadShops()
  loadData()
})
</script>

<style scoped>
.audit-page {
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

.main-card {
  border-radius: 8px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.search-area {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 商品详情样式 */
.product-detail {
  padding: 10px;
}

.product-images .no-image {
  width: 100%;
  height: 300px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
}

.product-info .product-name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px 0;
}

.product-info .info-row {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.product-info .label {
  color: #909399;
  width: 80px;
  flex-shrink: 0;
}

.product-info .value {
  color: #333;
}

.product-info .price-row .price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.product-info .price-row .original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  margin-left: 10px;
}

.product-description h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
}

.product-description p {
  color: #666;
  line-height: 1.6;
}

/* 商品规格样式 */
.product-specs h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
}

.product-specs .specs-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-specs .spec-item {
  display: flex;
  align-items: center;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 6px;
}

.product-specs .spec-name {
  font-weight: 600;
  color: #606266;
  margin-right: 12px;
  min-width: 80px;
}

.product-specs .no-spec {
  padding: 20px;
  text-align: center;
  color: #999;
  background: #f5f7fa;
  border-radius: 6px;
}
</style>

