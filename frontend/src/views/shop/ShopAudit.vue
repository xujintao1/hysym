<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>店铺审核</h2>
      <p class="header-desc">审核店铺信息变更，确保店铺信息准确</p>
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
              <div class="metric-value">{{ stats.pendingCount || 0 }}</div>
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
              <div class="metric-label">今日通过</div>
              <div class="metric-value">{{ stats.todayApprovedCount || 0 }}</div>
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
              <div class="metric-label">今日拒绝</div>
              <div class="metric-value">{{ stats.todayRejectedCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%)">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总审核数</div>
              <div class="metric-value">{{ stats.totalCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选和操作栏 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="审核类型">
          <el-select v-model="queryParams.auditType" placeholder="全部类型" clearable @change="handleQuery">
            <el-option label="全部" value="" />
            <el-option label="新建审核" value="CREATE" />
            <el-option label="资料变更" value="UPDATE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 待审核列表 -->
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="auditList"
        style="width: 100%"
        :height="tableHeight" border
      >
        <el-table-column prop="id" label="审核ID" width="80" />
        <el-table-column prop="shopName" label="店铺名称" min-width="150" >
          <template #default="{ row }">
            <div class="shop-name-cell">
              <el-tag v-if="row.auditType === 'CREATE'" type="info" size="small">新建</el-tag>
              <el-tag v-else type="warning" size="small">变更</el-tag>
              <span class="shop-name">{{ row.shopName || '未命名' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="changedFields" label="变更字段" min-width="180" >
          <template #default="{ row }">
            <el-tag v-if="row.changedFields" type="info" size="small">
              {{ formatChangedFields(row.changedFields) }}
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" >
          <template #default="{ row }">
            {{ formatDateTime(row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column label="审核状态" width="120" >
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.auditStatus === 2" type="danger">已拒绝</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitterName" label="提交人" width="120" >
          <template #default="{ row }">
            {{ row.submitterName || `用户${row.submitterId}` }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" >
          <template #default="{ row }">
            <el-button
              v-if="row.auditStatus === 0"
              type="primary"
              size="small"
              @click="handleViewDetail(row)"
            >
              审核
            </el-button>
            <el-button
              v-else
              type="info"
              size="small"
              @click="handleViewDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <!-- 审核详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="店铺资料审核"
      width="900px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <div v-loading="detailLoading" class="detail-content">
        <el-row :gutter="20">
          <!-- 当前生效资料 -->
          <el-col :span="12">
            <div class="info-section">
              <div class="section-header">
                <h3>当前生效资料</h3>
                <el-tag v-if="currentDetail.currentInfo?.auditStatus === 1" type="success" size="small">
                  已审核
                </el-tag>
              </div>
              <div class="info-list">
                <div class="info-item">
                  <span class="label">店铺名称：</span>
                  <span class="value">{{ currentDetail.currentInfo?.shopName }}</span>
                </div>
                <div class="info-item">
                  <span class="label">店铺Logo：</span>
                  <el-image
                    v-if="currentDetail.currentInfo?.shopLogo"
                    :src="currentDetail.currentInfo?.shopLogo"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[currentDetail.currentInfo?.shopLogo]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
                <div class="info-item">
                  <span class="label">店铺分类：</span>
                  <span class="value">{{ currentDetail.currentInfo?.category || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">店铺简介：</span>
                  <span class="value">{{ currentDetail.currentInfo?.shopDesc || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">负责人：</span>
                  <span class="value">{{ currentDetail.currentInfo?.contactName || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">联系电话：</span>
                  <span class="value">{{ currentDetail.currentInfo?.contactPhone }}</span>
                </div>
                <div class="info-item">
                  <span class="label">身份证号：</span>
                  <span class="value">{{ currentDetail.currentInfo?.idCard || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">楼层：</span>
                  <span class="value">{{ currentDetail.currentInfo?.floor || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">详细位置：</span>
                  <span class="value">{{ currentDetail.currentInfo?.location || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">店铺地址：</span>
                  <span class="value">{{ currentDetail.currentInfo?.address || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">营业时间：</span>
                  <span class="value">{{ currentDetail.currentInfo?.businessHours || '暂无' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">门头照片：</span>
                  <el-image
                    v-if="currentDetail.currentInfo?.storefrontImage"
                    :src="currentDetail.currentInfo?.storefrontImage"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[currentDetail.currentInfo?.storefrontImage]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
                <div class="info-item">
                  <span class="label">营业执照：</span>
                  <el-image
                    v-if="currentDetail.currentInfo?.businessLicense"
                    :src="currentDetail.currentInfo?.businessLicense"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[currentDetail.currentInfo?.businessLicense]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
              </div>
            </div>
          </el-col>

          <!-- 待审核的新资料 -->
          <el-col :span="12">
            <div class="info-section pending-section">
              <div class="section-header">
                <h3>待审核的新资料</h3>
                <el-tag type="warning" size="small">待审核</el-tag>
              </div>
              <div class="info-list">
                <div class="info-item" :class="{ highlight: isFieldChanged('shopName') }">
                  <span class="label">店铺名称：</span>
                  <span class="value">{{ getPendingValue('shopName') }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('shopLogo') }">
                  <span class="label">店铺Logo：</span>
                  <el-image
                    v-if="getPendingValue('shopLogo')"
                    :src="getPendingValue('shopLogo')"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[getPendingValue('shopLogo')]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('category') }">
                  <span class="label">店铺分类：</span>
                  <span class="value">{{ getPendingValue('category') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('shopDesc') }">
                  <span class="label">店铺简介：</span>
                  <span class="value">{{ getPendingValue('shopDesc') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('contactName') }">
                  <span class="label">负责人：</span>
                  <span class="value">{{ getPendingValue('contactName') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('contactPhone') }">
                  <span class="label">联系电话：</span>
                  <span class="value">{{ getPendingValue('contactPhone') }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('idCard') }">
                  <span class="label">身份证号：</span>
                  <span class="value">{{ getPendingValue('idCard') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('floor') }">
                  <span class="label">楼层：</span>
                  <span class="value">{{ getPendingValue('floor') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('location') }">
                  <span class="label">详细位置：</span>
                  <span class="value">{{ getPendingValue('location') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('address') }">
                  <span class="label">店铺地址：</span>
                  <span class="value">{{ getPendingValue('address') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('businessHours') }">
                  <span class="label">营业时间：</span>
                  <span class="value">{{ getPendingValue('businessHours') || '暂无' }}</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('storefrontImage') }">
                  <span class="label">门头照片：</span>
                  <el-image
                    v-if="getPendingValue('storefrontImage')"
                    :src="getPendingValue('storefrontImage')"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[getPendingValue('storefrontImage')]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
                <div class="info-item" :class="{ highlight: isFieldChanged('businessLicense') }">
                  <span class="label">营业执照：</span>
                  <el-image
                    v-if="getPendingValue('businessLicense')"
                    :src="getPendingValue('businessLicense')"
                    class="shop-logo"
                    fit="cover"
                    :preview-src-list="[getPendingValue('businessLicense')]"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                  <span v-else class="text-muted">暂无</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- 审核结果（已审核的记录才显示） -->
        <div v-if="currentAuditLog && currentAuditLog.auditStatus !== 0" class="audit-result">
          <el-alert
            :title="currentAuditLog.auditStatus === 1 ? '审核已通过' : '审核已拒绝'"
            :type="currentAuditLog.auditStatus === 1 ? 'success' : 'error'"
            :closable="false"
          >
            <template v-if="currentAuditLog.auditRemark">
              <p><strong>审核备注：</strong>{{ currentAuditLog.auditRemark }}</p>
            </template>
            <p><strong>审核人：</strong>{{ currentAuditLog.auditorName || '管理员' }}</p>
            <p><strong>审核时间：</strong>{{ currentAuditLog.auditTime }}</p>
          </el-alert>
        </div>

        <!-- 审核操作（待审核的记录才显示） -->
        <div v-if="currentAuditLog && currentAuditLog.auditStatus === 0" class="audit-actions">
          <el-form :model="auditForm" label-width="100px">
            <el-form-item label="审核备注">
              <el-input
                v-model="auditForm.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入审核备注（拒绝时必填）"
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">
            {{ currentAuditLog && currentAuditLog.auditStatus === 0 ? '取消' : '关闭' }}
          </el-button>
          <!-- 只有待审核的记录才显示审核按钮 -->
          <template v-if="currentAuditLog && currentAuditLog.auditStatus === 0">
            <el-button type="danger" @click="handleReject" :loading="auditing">
              <el-icon><Close /></el-icon>
              拒绝
            </el-button>
            <el-button type="success" @click="handleApprove" :loading="auditing">
              <el-icon><Check /></el-icon>
              通过
            </el-button>
          </template>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, CircleCheck, CircleClose, DataAnalysis, Search, Refresh, Check, Close } from '@element-plus/icons-vue'
import { getPendingAuditList, getShopDetail, auditShop, getAuditStats } from '@/api/shop'

// 统计数据
const stats = ref({
  pendingCount: 0,
  todayApprovedCount: 0,
  todayRejectedCount: 0,
  totalCount: 0
})

// 查询参数
const queryParams = reactive({
  auditType: '',
  page: 1,
  pageSize: 20
})

// 列表数据
const loading = ref(false)
const auditList = ref([])
const total = ref(0)

// 详情对话框
const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const currentDetail = ref({
  currentInfo: null,
  pendingChanges: null,
  hasPendingChanges: false
})
const currentAuditLog = ref(null)

// 审核表单
const auditForm = reactive({
  remark: ''
})
const auditing = ref(false)

// 表格高度
const tableHeight = computed(() => window.innerHeight - 400)

// 初始化
onMounted(() => {
  loadStats()
  loadList()
})

// 加载统计数据
const loadStats = async () => {
  try {
    // getAuditStats 经过全局request封装后，直接返回业务data（统计对象）
    const data = await getAuditStats()
    if (data) {
      stats.value = data
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 加载列表
const loadList = async () => {
  loading.value = true
  try {
    // getPendingAuditList 返回分页对象 Page<ShopAuditLog>
    const page = await getPendingAuditList(queryParams)
    auditList.value = page?.records || []
    total.value = page?.total || 0
  } catch (error) {
    console.error('加载列表失败', error)
    ElMessage.error('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  loadList()
}

// 重置
const resetQuery = () => {
  queryParams.auditType = ''
  queryParams.page = 1
  loadList()
}

// 查看详情
const handleViewDetail = async (row) => {
  currentAuditLog.value = row
  detailDialogVisible.value = true
  detailLoading.value = true

  try {
    // getShopDetail 返回 ShopInfoVO 对象
    const data = await getShopDetail(row.shopId)
    currentDetail.value = data
  } catch (error) {
    console.error('加载详情失败', error)
    ElMessage.error('加载详情失败')
  } finally {
    detailLoading.value = false
  }
}

// 格式化时间显示
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '-'
  // ISO 8601 格式转换为可读格式
  // 2025-12-04T15:46:28 -> 2025-12-04 15:46:28
  return dateTimeStr.replace('T', ' ').substring(0, 19)
}

// 格式化变更字段
const formatChangedFields = (fields) => {
  if (!fields) return '-'
  const fieldMap = {
    shopName: '店铺名称',
    shopLogo: '店铺Logo',
    category: '店铺分类',
    shopDesc: '店铺简介',
    contactName: '负责人',
    contactPhone: '联系电话',
    idCard: '身份证号',
    floor: '楼层',
    location: '详细位置',
    address: '店铺地址',
    businessHours: '营业时间',
    storefrontImage: '门头照片',
    businessLicense: '营业执照'
  }
  return fields.split(',').map(f => fieldMap[f] || f).join('、')
}

// 判断字段是否变更
const isFieldChanged = (field) => {
  if (!currentAuditLog.value?.changedFields) return false
  return currentAuditLog.value.changedFields.split(',').includes(field)
}

// 获取待审核的值
const getPendingValue = (field) => {
  if (currentDetail.value.pendingChanges && currentDetail.value.pendingChanges[field]) {
    return currentDetail.value.pendingChanges[field]
  }
  return currentDetail.value.currentInfo?.[field] || ''
}

// 审核通过
const handleApprove = async () => {
  await ElMessageBox.confirm('确认通过该店铺的资料审核？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  })

  await doAudit(true)
}

// 审核拒绝
const handleReject = async () => {
  if (!auditForm.remark.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  await ElMessageBox.confirm('确认拒绝该店铺的资料审核？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'error'
  })

  await doAudit(false)
}

// 执行审核
const doAudit = async (approved) => {
  auditing.value = true
  try {
    const params = {
      auditLogId: currentAuditLog.value.id,
      shopId: currentAuditLog.value.shopId,
      approved: approved,
      remark: auditForm.remark || (approved ? '审核通过' : '')
    }

    // auditShop 成功时只会返回data（字符串提示），失败时会抛异常
    await auditShop(params)
    ElMessage.success(approved ? '审核通过' : '已拒绝')
    detailDialogVisible.value = false
    loadList()
    loadStats()
  } catch (error) {
    console.error('审核失败', error)
    ElMessage.error('操作失败，请重试')
  } finally {
    auditing.value = false
  }
}

// 关闭对话框
const handleDialogClose = () => {
  auditForm.remark = ''
  currentDetail.value = {
    currentInfo: null,
    pendingChanges: null,
    hasPendingChanges: false
  }
  currentAuditLog.value = null
}
</script>

<style scoped lang="scss">
.shop-audit-container {
  padding: 20px;
}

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

.metric-icon :deep(.el-icon) {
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

.filter-card {
  margin-bottom: 20px;
}

.table-card {
  .shop-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;

    .shop-name {
      font-weight: bold;
    }
  }

  .text-muted {
    color: #909399;
  }

  .pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}

.detail-content {
  min-height: 400px;

  .info-section {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 20px;
    height: 100%;

    &.pending-section {
      background: #fdf6ec;
      border: 2px solid #e6a23c;
    }

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 15px;
      border-bottom: 2px solid #e4e7ed;

      h3 {
        margin: 0;
        font-size: 16px;
        font-weight: bold;
      }
    }

    .info-list {
      .info-item {
        padding: 12px 0;
        border-bottom: 1px solid #e4e7ed;
        transition: all 0.3s;

        &:last-child {
          border-bottom: none;
        }

        &.highlight {
          background: #fef0f0;
          border-left: 3px solid #f56c6c;
          padding-left: 10px;
          margin-left: -10px;
          border-radius: 4px;

          .value {
            color: #f56c6c;
            font-weight: bold;
          }
        }

        .label {
          display: inline-block;
          width: 100px;
          color: #606266;
          font-size: 14px;
        }

        .value {
          color: #303133;
          font-size: 14px;
          word-wrap: break-word;
        }

        .shop-logo {
          width: 80px;
          height: 80px;
          border-radius: 8px;
          border: 1px solid #e4e7ed;
        }

        .text-muted {
          color: #909399;
        }
      }
    }
  }

  .audit-result {
    margin-top: 30px;
    
    .el-alert {
      p {
        margin: 5px 0;
        line-height: 1.6;
        
        strong {
          color: #606266;
        }
      }
    }
  }

  .audit-actions {
    margin-top: 30px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
