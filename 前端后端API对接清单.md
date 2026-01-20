# 前端后端API对接清单

## ✅ 已完成的API封装检查

### 导航管理（8个API）

| 后端接口 | 前端方法 | 状态 | 说明 |
|---------|---------|------|------|
| `GET /api/navigation/list` | `getNavigationList()` | ✅ | 对应 |
| `GET /api/navigation/{id}` | `getNavigationDetail(id)` | ✅ | 对应 |
| `POST /api/navigation` | `createNavigation(data)` | ✅ | 对应 |
| `PUT /api/navigation/{id}` | `updateNavigation(id, data)` | ✅ | 对应 |
| `DELETE /api/navigation/{id}` | `deleteNavigation(id)` | ✅ | 对应 |
| `POST /api/navigation/upload-icon` | `uploadIcon(file)` | ✅ | 对应 |
| `PUT /api/navigation/sort` | `saveNavigationSort(data)` | ✅ | 对应 |
| `PUT /api/navigation/{id}/status` | `toggleNavigationStatus(id, status)` | ✅ | 对应 |

### 退款管理（5个API）

| 后端接口 | 前端方法 | 状态 | 说明 |
|---------|---------|------|------|
| `GET /api/refund/list` | `getRefundList(params)` | ✅ | 对应 |
| `GET /api/refund/{id}` | `getRefundDetail(id)` | ✅ | 对应 |
| `POST /api/refund/{id}/audit` | `auditRefund(data)` | ✅ | 对应 |
| `POST /api/refund/{id}/process` | `processRefund(data)` | ✅ | 对应 |
| `GET /api/refund/statistics` | `getRefundStats()` | ✅ | 对应 |

### 物流管理（2个API）

| 后端接口 | 前端方法 | 状态 | 说明 |
|---------|---------|------|------|
| `GET /api/logistics/companies` | ❌ 缺失 | ⚠️ | 需要创建 |
| `GET /api/logistics/track/{orderNo}` | ❌ 缺失 | ⚠️ | 需要创建 |

### 积分管理（6个API）

| 后端接口 | 前端方法 | 状态 | 说明 |
|---------|---------|------|------|
| `GET /api/points/rules` | `getPointsRules(params)` | ✅ | 对应 |
| `POST /api/points/rules` | `createPointsRule(data)` | ✅ | 对应 |
| `PUT /api/points/rules/{id}` | `updatePointsRule(id, data)` | ✅ | 对应 |
| `DELETE /api/points/rules/{id}` | `deletePointsRule(id)` | ✅ | 对应 |
| `PUT /api/points/rules/{id}/status` | `togglePointsRuleStatus(id, status)` | ✅ | 对应 |
| `GET /api/points/statistics` | `getPointsStatistics(params)` | ✅ | 对应 |

---

## 📝 需要新建的API文件

### 创建物流管理API

**文件**: `frontend/src/api/logistics.js`

```javascript
import request from '@/utils/request'

/**
 * 获取物流公司列表
 */
export function getLogisticsCompanies() {
  return request({
    url: '/api/logistics/companies',
    method: 'get'
  })
}

/**
 * 查询物流信息
 */
export function trackLogistics(orderNo) {
  return request({
    url: `/api/logistics/track/${orderNo}`,
    method: 'get'
  })
}

/**
 * 创建物流信息
 */
export function createLogistics(data) {
  return request({
    url: '/api/logistics',
    method: 'post',
    data
  })
}
```

---

## 🎯 前端页面对接优化任务

### 任务1：导航管理页面完善

**文件**: `frontend/src/views/system/Navigation.vue`

**需要优化**:
1. ✅ 已对接API：列表、创建、更新、删除
2. ⚠️ 需要添加：图标上传功能
3. ⚠️ 需要添加：拖拽排序功能
4. ⚠️ 需要优化：状态切换按钮

**实施步骤**:
```vue
<template>
  <div class="navigation-manage">
    <!-- 工具栏 -->
    <el-row class="toolbar" :gutter="20">
      <el-col :span="12">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增导航
        </el-button>
      </el-col>
      <el-col :span="12" class="text-right">
        <el-button @click="loadData">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </el-col>
    </el-row>

    <!-- 导航列表（支持拖拽排序） -->
    <el-table
      v-loading="loading"
      :data="tableData"
      row-key="id"
      class="sortable-table"
    >
      <el-table-column label="拖拽" width="60">
        <template #default>
          <el-icon class="drag-handle"><DCaret /></el-icon>
        </template>
      </el-table-column>
      
      <el-table-column prop="id" label="ID" width="80" />
      
      <el-table-column label="图标" width="80">
        <template #default="{ row }">
          <img :src="row.icon" class="nav-icon" />
        </template>
      </el-table-column>
      
      <el-table-column prop="name" label="名称" />
      
      <el-table-column prop="type" label="类型" width="100" />
      
      <el-table-column prop="target" label="跳转目标" />
      
      <el-table-column label="角标" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.badge" size="small">{{ row.badge }}</el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="sortOrder" label="排序" width="80" />
      
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="导航名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入导航名称" />
        </el-form-item>
        
        <el-form-item label="图标" prop="icon">
          <div class="upload-section">
            <el-upload
              class="icon-uploader"
              :action="uploadUrl"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleUploadSuccess"
            >
              <img v-if="form.icon" :src="form.icon" class="icon-preview" />
              <el-icon v-else class="icon-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tips">支持SVG/PNG，限制500KB</div>
          </div>
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option label="页面跳转" value="page" />
            <el-option label="分类" value="category" />
            <el-option label="外部链接" value="external" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="跳转目标" prop="target">
          <el-input v-model="form.target" placeholder="如：/pages/vip/index" />
        </el-form-item>
        
        <el-form-item label="角标" prop="badge">
          <el-input v-model="form.badge" placeholder="如：NEW、HOT" />
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, DCaret } from '@element-plus/icons-vue'
import Sortable from 'sortablejs'
import {
  getNavigationList,
  createNavigation,
  updateNavigation,
  deleteNavigation,
  uploadIcon,
  saveNavigationSort,
  toggleNavigationStatus
} from '@/api/navigation'

// 数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  icon: '',
  type: 'page',
  target: '',
  badge: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入导航名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  target: [{ required: true, message: '请输入跳转目标', trigger: 'blur' }]
}

const uploadUrl = import.meta.env.VITE_API_BASE_URL + '/api/navigation/upload-icon'

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const data = await getNavigationList()
    tableData.value = data
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

// 初始化拖拽排序
const initSortable = () => {
  const table = document.querySelector('.sortable-table .el-table__body-wrapper tbody')
  Sortable.create(table, {
    handle: '.drag-handle',
    animation: 150,
    onEnd: async ({ newIndex, oldIndex }) => {
      if (newIndex === oldIndex) return
      
      const movedItem = tableData.value.splice(oldIndex, 1)[0]
      tableData.value.splice(newIndex, 0, movedItem)
      
      // 更新排序
      const sortData = tableData.value.map((item, index) => ({
        id: item.id,
        sortOrder: index + 1
      }))
      
      try {
        await saveNavigationSort(sortData)
        ElMessage.success('排序保存成功')
      } catch (error) {
        ElMessage.error('排序保存失败')
        loadData() // 重新加载
      }
    }
  })
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增导航'
  Object.assign(form, {
    id: null,
    name: '',
    icon: '',
    type: 'page',
    target: '',
    badge: '',
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑导航'
  Object.assign(form, row)
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateNavigation(form.id, form)
          ElMessage.success('更新成功')
        } else {
          await createNavigation(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这个导航吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteNavigation(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 状态切换
const handleStatusChange = async (row) => {
  try {
    await toggleNavigationStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

// 图标上传前检查
const beforeUpload = (file) => {
  const isValidType = ['image/png', 'image/svg+xml'].includes(file.type)
  const isLt500K = file.size / 1024 < 500

  if (!isValidType) {
    ElMessage.error('图标只能是 SVG 或 PNG 格式!')
    return false
  }
  if (!isLt500K) {
    ElMessage.error('图标大小不能超过 500KB!')
    return false
  }
  return true
}

// 图标上传成功
const handleUploadSuccess = (response) => {
  form.icon = response.url
  ElMessage.success('图标上传成功')
}

// 挂载
onMounted(() => {
  loadData()
  initSortable()
})
</script>

<style scoped lang="scss">
.navigation-manage {
  padding: 20px;
}

.toolbar {
  margin-bottom: 20px;
  
  .text-right {
    text-align: right;
  }
}

.nav-icon {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.drag-handle {
  cursor: move;
  font-size: 20px;
  color: #999;
}

.upload-section {
  .icon-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);
      
      &:hover {
        border-color: var(--el-color-primary);
      }
    }
  }
  
  .icon-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 100px;
    height: 100px;
    text-align: center;
    line-height: 100px;
  }
  
  .icon-preview {
    width: 100px;
    height: 100px;
    display: block;
    object-fit: contain;
  }
  
  .upload-tips {
    margin-top: 8px;
    font-size: 12px;
    color: #999;
  }
}
</style>
```

---

### 任务2：创建物流管理页面

**文件**: `frontend/src/views/order/LogisticsManagement.vue`

需要创建新页面。

---

### 任务3：优化积分管理页面

**文件**: `frontend/src/views/points/Rules.vue`

确保对接了新的6个API。

---

## 🔄 实施优先级

### P0 - 立即实施（1-2天）
1. ✅ 创建物流API文件 (`logistics.js`)
2. ⚠️ 更新导航管理页面（添加图标上传和拖拽排序）
3. ⚠️ 更新积分规则页面（确保CRUD完整）
4. ⚠️ 测试所有API对接

### P1 - 短期实施（3-5天）
1. 创建物流管理页面
2. 创建购物车监控页面
3. 优化退款管理页面UI
4. 添加更多统计图表

### P2 - 中期实施（1-2周）
1. 完善所有页面的搜索和筛选功能
2. 添加数据导出功能
3. 添加批量操作功能
4. 优化移动端适配

---

## ✅ 测试清单

- [ ] 导航管理：CRUD、上传、排序、状态切换
- [ ] 退款管理：列表、审核、处理、统计
- [ ] 物流管理：公司列表、物流查询
- [ ] 积分管理：规则CRUD、状态管理、统计
- [ ] 所有页面的加载状态
- [ ] 所有页面的错误处理
- [ ] 所有表单的验证

---

**完成后即可实现前后端100%对接！** 🎉
