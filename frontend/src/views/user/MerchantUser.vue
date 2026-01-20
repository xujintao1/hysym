<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <div class="header-content">
        <h2>商户用户</h2>
        <p class="header-desc">管理已入驻的商户用户，查看关联店铺信息</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="32"><Shop /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">商户总数</div>
              <div class="metric-value">{{ pagination.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="32"><SuccessFilled /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">正常商户</div>
              <div class="metric-value">{{ normalCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="32"><CircleCloseFilled /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">禁用商户</div>
              <div class="metric-value">{{ disabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon :size="32"><Cellphone /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">微信绑定</div>
              <div class="metric-value">{{ wechatCount }}</div>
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
            v-model="searchForm.nickname"
            placeholder="商户昵称"
            clearable
            style="width: 140px"
          />
          <el-input
            v-model="searchForm.phone"
            placeholder="手机号"
            clearable
            style="width: 140px"
          />
          <el-select
            v-model="searchForm.status"
            placeholder="状态"
            clearable
            style="width: 100px"
          >
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </div>
      </div>

      <!-- 数据表格（可展开显示员工） -->
      <el-table :data="tableData" v-loading="loading" stripe row-key="id" @expand-change="handleExpandChange">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-content" style="padding: 10px 20px; background: #f5f7fa;">
              <div style="font-weight: 600; margin-bottom: 10px; color: #409eff;">
                <el-icon><User /></el-icon> 店铺员工 ({{ row.staffList?.length || 0 }}人)
              </div>
              <el-table v-if="row.staffList?.length" :data="row.staffList" size="small" border>
                <el-table-column prop="userId" label="用户ID" width="80" align="center" />
                <el-table-column label="头像" width="60" align="center">
                  <template #default="scope">
                    <el-avatar :src="scope.row.userInfo?.avatarUrl" :size="30">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                  </template>
                </el-table-column>
                <el-table-column label="昵称" min-width="100">
                  <template #default="scope">
                    {{ scope.row.userInfo?.nickname || scope.row.nickname || '未设置' }}
                  </template>
                </el-table-column>
                <el-table-column label="手机号" width="120">
                  <template #default="scope">
                    {{ scope.row.userInfo?.phone || scope.row.phone || '-' }}
                  </template>
                </el-table-column>
                <el-table-column label="角色" width="80" align="center">
                  <template #default="scope">
                    <el-tag :type="scope.row.role === 'owner' ? 'danger' : scope.row.role === 'manager' ? 'warning' : 'info'" size="small">
                      {{ scope.row.role === 'owner' ? '店主' : scope.row.role === 'manager' ? '管理员' : '店员' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="加入时间" width="140">
                  <template #default="scope">
                    {{ formatDateTime(scope.row.joinedAt) }}
                  </template>
                </el-table-column>
              </el-table>
              <div v-else style="text-align: center; color: #909399; padding: 20px;">
                暂无员工记录（仅店主）
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="scope">
            <el-avatar :src="scope.row.avatarUrl" :size="40">
              <el-icon><User /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="负责人" min-width="100" align="center">
          <template #default="scope">
            {{ scope.row.shopInfo?.contactName || scope.row.nickname }}
          </template>
        </el-table-column>
        <el-table-column label="联系电话" min-width="120" align="center">
          <template #default="scope">
            {{ scope.row.shopInfo?.contactPhone || scope.row.phone || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="身份证号" min-width="140" align="center">
          <template #default="scope">
            <span v-if="scope.row.shopInfo?.idCard">
              {{ scope.row.shopInfo.idCard.replace(/^(.{6})(.*)(.{4})$/, '$1****$3') }}
            </span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="关联店铺" min-width="160">
          <template #default="scope">
            <div v-if="scope.row.shopId && scope.row.shopInfo">
              <div style="font-weight: 500;">{{ scope.row.shopInfo.shopName }}</div>
              <div style="font-size: 12px; color: #909399;">
                {{ scope.row.shopInfo.category }} · {{ scope.row.shopInfo.floor }}
              </div>
            </div>
            <el-tag v-else-if="scope.row.shopId" type="warning" size="small">
              店铺ID: {{ scope.row.shopId }}
            </el-tag>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="店铺状态" min-width="80" align="center">
          <template #default="scope">
            <el-tag 
              v-if="scope.row.shopInfo" 
              :type="scope.row.shopInfo.status === 1 ? 'success' : 'danger'"
              size="small"
            >
              {{ scope.row.shopInfo.status === 1 ? '营业' : '停业' }}
            </el-tag>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="会员" min-width="70" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.hasCard === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.hasCard === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" min-width="70" align="center" />
        <el-table-column label="余额" min-width="80" align="center">
          <template #default="scope">
            ¥{{ scope.row.balance || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="70" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="140" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button size="small" link type="primary" @click="viewShop(scope.row)">
                <el-icon><View /></el-icon>店铺
              </el-button>
              <el-button size="small" link type="info" @click="handleEdit(scope.row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button 
                size="small" 
                link
                :type="scope.row.status === 1 ? 'danger' : 'success'" 
                @click="toggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button 
                v-if="scope.row.shopId"
                size="small" 
                link
                type="warning" 
                @click="handleRemoveMerchant(scope.row)"
              >
                解除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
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

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑商户信息" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="积分">
          <el-input-number v-model="editForm.points" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="余额">
          <el-input-number v-model="editForm.balance" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="editForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="正常"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, Refresh, User, Shop, View, Edit,
  SuccessFilled, CircleCloseFilled, Cellphone
} from '@element-plus/icons-vue'
import { getMemberList, updateMember, deleteMember, getMerchantDataStats, getMerchantStatistics } from '@/api/user'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])

// 编辑弹窗
const editDialogVisible = ref(false)
const editLoading = ref(false)
const editForm = reactive({
  id: null,
  nickname: '',
  phone: '',
  points: 0,
  balance: 0,
  status: 1
})

// 搜索表单
const searchForm = reactive({
  nickname: '',
  phone: '',
  status: null
})

// 统计数据
const statistics = reactive({
  totalCount: 0,
  normalCount: 0,
  disabledCount: 0,
  wechatCount: 0
})

const normalCount = computed(() => statistics.normalCount)
const disabledCount = computed(() => statistics.disabledCount)
const wechatCount = computed(() => statistics.wechatCount)

// 加载统计数据
const loadStatistics = async () => {
  try {
    const data = await getMerchantStatistics()
    if (data) {
      Object.assign(statistics, data)
    }
  } catch (error) {
    console.error('加载商户统计数据失败:', error)
  }
}

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 格式化时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取会员等级类型
const getMemberLevelType = (level) => {
  const types = { 1: 'info', 2: '', 3: 'warning', 4: 'danger' }
  return types[level] || 'info'
}

// 获取会员等级文本
const getMemberLevelText = (level) => {
  const texts = { 1: '普通', 2: '银卡', 3: '金卡', 4: '钻石' }
  return texts[level] || '普通'
}

// 加载商户列表数据（只显示商户用户，shop_id不为空）
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      nickname: searchForm.nickname || undefined,
      phone: searchForm.phone || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      userType: 'merchant'  // 只查询商户用户
    }
    
    const response = await getMemberList(params)
    if (response && response.records) {
      tableData.value = response.records
      pagination.total = response.total
    }
  } catch (error) {
    console.error('加载商户数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 展开行时加载员工列表
const handleExpandChange = async (row, expandedRows) => {
  // 只在展开时加载，收起时不处理
  if (!expandedRows.includes(row)) return
  
  // 如果已有员工数据，不重复加载
  if (row.staffList) return
  
  try {
    const shopId = row.shopId
    if (!shopId) return
    
    const staffRes = await request.get(`/api/admin/shops/${shopId}/staff`)
    // 找到对应行并更新staffList
    const index = tableData.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      tableData.value[index].staffList = staffRes || []
    }
  } catch (error) {
    console.error('加载员工列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.nickname = ''
  searchForm.phone = ''
  searchForm.status = null
  pagination.current = 1
  loadData()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

// 页码变化
const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

// 查看店铺（跳转到店铺详情页）
const viewShop = (row) => {
  if (row.shopId) {
    router.push(`/shop/info/detail/${row.shopId}`)
  } else {
    ElMessage.warning('该商户暂无关联店铺')
  }
}

// 切换状态
const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(`确定${action}该商户吗？`, '提示', {
      type: 'warning'
    })
    
    await updateMember({ ...row, status: newStatus })
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 编辑商户
const handleEdit = (row) => {
  editForm.id = row.id
  editForm.nickname = row.nickname || ''
  editForm.phone = row.phone || ''
  editForm.points = row.points || 0
  editForm.balance = row.balance || 0
  editForm.status = row.status
  editDialogVisible.value = true
}

// 提交编辑
const submitEdit = async () => {
  editLoading.value = true
  try {
    await updateMember(editForm)
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    editLoading.value = false
  }
}

// 解除商户身份
const handleRemoveMerchant = async (row) => {
  console.log('🔴 [解除商户] 开始 - 用户数据:', JSON.stringify(row, null, 2))
  console.log('🔴 [解除商户] 用户ID:', row.id, '店铺ID:', row.shopId)
  
  if (!row.shopId) {
    console.log('🔴 [解除商户] 终止 - 该用户没有shopId')
    ElMessage.warning('该用户不是商户')
    return
  }
  
  try {
    // 先获取数据统计
    console.log('🔴 [解除商户] 步骤1: 获取商户数据统计...')
    const statsRes = await getMerchantDataStats(row.id)
    console.log('🔴 [解除商户] 统计API返回:', JSON.stringify(statsRes, null, 2))
    const stats = statsRes.data || statsRes
    console.log('🔴 [解除商户] 解析后的统计数据:', JSON.stringify(stats, null, 2))
    
    // 检查是否有未完成订单
    if (stats.pendingOrderCount > 0) {
      console.log('🔴 [解除商户] 终止 - 有未完成订单:', stats.pendingOrderCount)
      ElMessage.error(`该商户还${stats.pendingOrderCount} 个未完成订单，请先处理完订单后再解除`)
      return
    }
    
    // 构建确认信息
    const confirmMessage = `
<div style="text-align: left; line-height: 1.8;">
  <p><strong>确定要解除"${row.nickname || row.shopInfo?.shopName || row.id}"的商户身份吗？</strong></p>
  <p style="color: #909399; margin-top: 10px;">📊 将处理以下数据：</p>
  <ul style="color: #606266; padding-left: 20px; margin: 5px 0;">
    <li>商品：<span style="color: #e6a23c; font-weight: bold;">${stats.productCount || 0}</span> 个（将下架）</li>
    <li>优惠券：<span style="color: #e6a23c; font-weight: bold;">${stats.couponCount || 0}</span> 个（将停用）</li>
    <li>中恒好价：<span style="color: #e6a23c; font-weight: bold;">${stats.goodPriceCount || 0}</span> 个（将停用）</li>
    <li>历史订单：<span style="color: #67c23a; font-weight: bold;">${stats.orderCount || 0}</span> 个（保留不变）</li>
  </ul>
  <p style="color: #67c23a; margin-top: 10px;">解除后：</p>
  <ul style="color: #606266; padding-left: 20px; margin: 5px 0;">
    <li>用户账号保留，可以继续登录</li>
    <li>商户权限清除，商券等停用</li>
    <li>用户可以重新申请入驻</li>
  </ul>
</div>`
    
    console.log('🔴 [解除商户] 步骤2: 显示确认对话框...')
    await ElMessageBox.confirm(
      confirmMessage, 
      '解除商户身份', 
      {
        type: 'warning',
        confirmButtonText: '确定解除',
        cancelButtonText: '取消',
        confirmButtonClass: 'el-button--danger',
        dangerouslyUseHTMLString: true
      }
    )
    
    // 执行解除
    console.log('🔴 [解除商户] 步骤3: 用户已确认，开始调用删除API... userId:', row.id)
    const result = await deleteMember(row.id)
    console.log('🔴 [解除商户] 删除API返回:', JSON.stringify(result, null, 2))
    const data = result.data || result
    console.log('🔴 [解除商户] 解析后的结果:', JSON.stringify(data, null, 2))
    
    // 显示详细结果
    console.log('🔴 [解除商户] 操作成功!')
    ElMessage.success({
      message: `已解除商户身份！处理数据：商品${data.productsDeleted || 0}个、优惠券${data.couponsDeleted || 0}个`,
      duration: 3000
    })
    // 同时刷新统计卡片和表格数据
    loadStatistics()
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('🔴 [解除商户] 操作失败:', error)
      console.error('🔴 [解除商户] 错误详情:', error.response?.data || error.message)
      ElMessage.error(error.message || '操作失败')
    } else {
      console.log('🔴 [解除商户] 用户取消了操作')
    }
  }
}

// 初始化
onMounted(() => {
  loadStatistics()
  loadData()
})
</script>

<style scoped>
.merchant-user-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-left {
  flex: 1;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  color: #f093fb;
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
  color: #fff;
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
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.search-area {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 操作按钮布局 */
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 8px;
  justify-content: center;
}

.action-buttons .el-button {
  margin: 0 !important;
  padding: 4px 0;
}
</style>
