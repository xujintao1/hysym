<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>新人礼包</h2>
      <p class="header-desc">管理新用户注册赠送礼包配置</p>
    </div>
    <!-- 头部统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              {{ stat.icon }}
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主内容卡片 -->
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title">新人礼包配置列表</span>
            <el-tag type="info" size="small" style="margin-left: 10px;">
              共 {{ total }} 个礼包
            </el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="handleAdd" class="add-btn">
              <el-icon><Plus /></el-icon>
              <span>新建礼包</span>
            </el-button>
          </div>
        </div>
      </template>

      <!-- 筛选栏 -->
      <el-row :gutter="20" class="filter-row">
        <el-col :span="6">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索礼包名称"
            clearable
            @clear="loadData"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select v-model="searchForm.status" placeholder="状态" clearable @change="loadData">
            <el-option label="全部" :value="null" />
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>查询
          </el-button>
        </el-col>
      </el-row>

      <!-- 礼包卡片列表 -->
      <el-row :gutter="20" class="package-list">
        <el-col :span="8" v-for="pkg in packageList" :key="pkg.id">
          <el-card class="package-card" :body-style="{ padding: '0' }">
            <div class="package-cover">
              <img :src="pkg.coverImage || defaultCover" alt="礼包封面" />
              <div class="package-status">
                <el-tag :type="pkg.status === 1 ? 'success' : 'info'" size="small">
                  {{ pkg.status === 1 ? '进行中' : '已结束' }}
                </el-tag>
              </div>
            </div>
            <div class="package-info">
              <h3 class="package-name">{{ pkg.name }}</h3>
              <p class="package-desc">{{ pkg.description || '暂无描述' }}</p>
              <div class="package-stats">
                <div class="stat-item">
                  <span class="label">包含券数:</span>
                  <span class="value">{{ getCouponCount(pkg.couponIds) }}张</span>
                </div>
                <div class="stat-item">
                  <span class="label">已领取:</span>
                  <span class="value highlight">{{ pkg.receiveCount }}次</span>
                </div>
                <div class="stat-item">
                  <span class="label">有效期:</span>
                  <span class="value">{{ pkg.validDays }}天</span>
                </div>
              </div>
              <div class="package-actions">
                <el-button size="small" type="primary" text @click="handleEdit(pkg)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button size="small" type="success" text @click="handleToggleStatus(pkg)">
                  <el-icon><Switch /></el-icon>
                  {{ pkg.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button size="small" type="danger" text @click="handleDelete(pkg.id)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[6, 12, 24, 48]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="礼包名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入礼包名称" />
        </el-form-item>
        
        <el-form-item label="礼包描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入礼包描述"
          />
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="请输入图片URL">
            <template #append>
              <el-button>上传</el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="优惠券" prop="couponIds">
          <el-input v-model="form.couponIds" placeholder="请输入优惠券ID，逗号分隔" />
          <div class="form-tip">示例: 1,2,3</div>
        </el-form-item>

        <el-form-item label="有效天数" prop="validDays">
          <el-input-number v-model="form.validDays" :min="1" :max="365" />
          <span class="form-tip" style="margin-left: 10px;">天</span>
        </el-form-item>

        <el-form-item label="领取条件" prop="receiveCondition">
          <el-radio-group v-model="form.receiveCondition">
            <el-radio value="new_user">新用户注册</el-radio>
            <el-radio value="first_login">首次登录</el-radio>
            <el-radio value="vip_user">会员专享</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="总数量限制" prop="totalLimit">
          <el-input-number v-model="form.totalLimit" :min="0" :max="999999" />
          <div class="form-tip">0表示不限制</div>
        </el-form-item>

        <el-form-item label="每人限领" prop="userLimit">
          <el-input-number v-model="form.userLimit" :min="1" :max="10" />
          <span class="form-tip" style="margin-left: 10px;">次</span>
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
          <div class="form-tip">数值越大越靠前</div>
        </el-form-item>

        <el-form-item label="状态" prop="status">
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
import { Plus, Search, Edit, Delete, Switch } from '@element-plus/icons-vue'
import request from '@/api/request'

const defaultCover = 'https://via.placeholder.com/400x200/667eea/ffffff?text=新人礼包'

// 统计数据
const stats = ref([
  { key: 'total', label: '礼包总数', value: '0', icon: '', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { key: 'active', label: '进行中', value: '0', icon: '', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { key: 'received', label: '累计领取', value: '0', icon: '', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { key: 'used', label: '累计使用', value: '0', icon: '', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' }
])

// 搜索条件
const searchForm = reactive({
  keyword: '',
  status: null
})

// 分页
const pagination = reactive({
  current: 1,
  size: 6
})

const total = ref(0)
const packageList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新建礼包')
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  description: '',
  coverImage: '',
  couponIds: '',
  validDays: 7,
  receiveCondition: 'new_user',
  totalLimit: 0,
  userLimit: 1,
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入礼包名称', trigger: 'blur' }],
  couponIds: [{ required: true, message: '请输入优惠券ID', trigger: 'blur' }]
}

// 获取优惠券数量
const getCouponCount = (couponIds) => {
  if (!couponIds) return 0
  return couponIds.split(',').filter(id => id.trim()).length
}

// 加载数据
const loadData = async () => {
  try {
    const data = await request.get('/api/newbie-package/list', {
      params: {
        current: pagination.current,
        size: pagination.size,
        status: searchForm.status
      }
    })
    
    packageList.value = data.records || []
    total.value = data.total || 0
    
    // 更新统计数据
    updateStats()
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  }
}

// 更新统计数据
const updateStats = () => {
  stats.value[0].value = total.value.toString()
  stats.value[1].value = packageList.value.filter(p => p.status === 1).length.toString()
  stats.value[2].value = packageList.value.reduce((sum, p) => sum + (p.receiveCount || 0), 0).toString()
  stats.value[3].value = packageList.value.reduce((sum, p) => sum + (p.useCount || 0), 0).toString()
}

// 新建
const handleAdd = () => {
  dialogTitle.value = '新建礼包'
  Object.assign(form, {
    id: null,
    name: '',
    description: '',
    coverImage: '',
    couponIds: '',
    validDays: 7,
    receiveCondition: 'new_user',
    totalLimit: 0,
    userLimit: 1,
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑礼包'
  Object.assign(form, row)
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  await formRef.value.validate()
  
  try {
    const url = form.id ? `/api/newbie-package/${form.id}` : '/api/newbie-package'
    const method = form.id ? 'put' : 'post'
    
    await request[method](url, form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
    console.error(error)
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  
  try {
    await request.put(`/api/newbie-package/${row.id}/status`, null, {
      params: { status: newStatus }
    })
    
    row.status = newStatus
    ElMessage.success(`已${newStatus === 1 ? '启用' : '禁用'}`)
    updateStats()
  } catch (error) {
    ElMessage.error('状态切换失败')
    console.error(error)
  }
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该礼包吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/api/newbie-package/${id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.newbie-package-page {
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

.newbie-package-container {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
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

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.main-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.filter-row {
  margin-bottom: 20px;
}

.package-list {
  margin-top: 20px;
  min-height: 400px;
}

.package-card {
  margin-bottom: 20px;
  transition: all 0.3s;
  overflow: hidden;
  border-radius: 12px;
}

.package-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.package-cover {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.package-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.package-card:hover .package-cover img {
  transform: scale(1.1);
}

.package-status {
  position: absolute;
  top: 10px;
  right: 10px;
}

.package-info {
  padding: 20px;
}

.package-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.package-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 15px 0;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.package-stats {
  display: flex;
  justify-content: space-between;
  padding: 15px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 15px;
}

.stat-item {
  text-align: center;
}

.stat-item .label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.stat-item .value {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.stat-item .value.highlight {
  color: #f56c6c;
}

.package-actions {
  display: flex;
  justify-content: space-around;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
