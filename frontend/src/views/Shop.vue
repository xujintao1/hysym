<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>店铺管理</h2>
      <p class="header-desc">管理商城店铺信息，支持新增、编辑店铺资料</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.shopName"
              placeholder="请输入店铺名称"
              clearable
            />
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.category"
              placeholder="选择分类"
              clearable
            >
              <el-option label="全部" value="" />
              <el-option 
                v-for="cat in categoryOptions" 
                :key="cat.id" 
                :label="cat.name" 
                :value="cat.name" 
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.floor"
              placeholder="选择楼层"
              clearable
            >
              <el-option label="全部" value="" />
              <el-option label="1F" value="1F" />
              <el-option label="2F" value="2F" />
              <el-option label="3F" value="3F" />
              <el-option label="4F" value="4F" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.status"
              placeholder="营业状态"
              clearable
            >
              <el-option label="营业中" :value="1" />
              <el-option label="停业" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">
              搜索
            </el-button>
            <el-button @click="handleReset" icon="Refresh">
              重置
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 操作栏 -->
      <div class="toolbar" style="margin-bottom: 16px;">
        <el-button type="primary" @click="handleAdd" icon="Plus">
          新增店铺
        </el-button>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="Logo" width="80" align="center" >
          <template #default="scope">
            <el-image
              v-if="scope.row.shopLogo"
              :src="scope.row.shopLogo"
              style="width: 50px; height: 50px; border-radius: 6px; cursor: pointer;"
              fit="cover"
              :preview-src-list="[scope.row.shopLogo]"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
            <el-icon v-else size="40" color="#ccc">
              <Shop />
            </el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="shopName" label="店铺名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contactName" label="负责人" min-width="90" align="center" />
        <el-table-column prop="category" label="分类" min-width="90" align="center" />
        <el-table-column prop="floor" label="楼层" min-width="70" align="center" />
        <el-table-column prop="location" label="区域" min-width="100" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
        <el-table-column label="状态" min-width="80" align="center" >
          <template #default="scope">
            <el-tag
              :type="scope.row.status === 1 ? 'success' : 'danger'"
              size="small"
            >
              {{ scope.row.status === 1 ? '营业' : '停业' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="150" align="center" />
        <el-table-column label="操作" width="280" fixed="right" >
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '停业' : '营业' }}
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑店铺' : '新增店铺'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="店铺名称" prop="shopName">
          <el-input v-model="form.shopName" />
        </el-form-item>
        
        <el-form-item label="店铺Logo" prop="shopLogo">
          <ImageUpload 
            v-model="form.shopLogo" 
            placeholder="上传店铺Logo"
            tip="建议尺寸: 200x200px, 支持jpg/png格式, 不超2MB"
            :max-size="2"
          />
        </el-form-item>
        
        <el-form-item label="门头照片">
          <ImageUpload 
            v-model="form.storefrontImage" 
            placeholder="上传门头照片"
            tip="建议尺寸: 800x600px, 支持jpg/png格式, 不超2MB"
          />
        </el-form-item>
        
        <el-form-item label="营业执照">
          <ImageUpload 
            v-model="form.businessLicense" 
            placeholder="上传营业执照"
            tip="请上传清晰的营业执照照片"
          />
        </el-form-item>
        
        <el-form-item label="负责人姓名" prop="contactName">
          <el-input v-model="form.contactName" placeholder="店铺负责人姓名" />
        </el-form-item>
        
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" placeholder="负责人身份证号" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        
        <el-form-item label="店铺地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        
        <el-form-item label="店铺分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="shopCategoryTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择店铺分类"
            clearable
            check-strictly
            style="width: 100%"
            @change="handleShopCategoryChange"
          />
          <div v-if="form.categoryId && selectedCategoryName" style="margin-top: 8px; font-size: 12px; color: #666;">
            <el-tag size="small" type="success">{{ selectedCategoryName }}</el-tag>
          </div>
        </el-form-item>
        
        <el-form-item label="楼层" prop="floor">
          <el-select v-model="form.floor" placeholder="请选择楼层">
            <el-option label="1F" value="1F" />
            <el-option label="2F" value="2F" />
            <el-option label="3F" value="3F" />
            <el-option label="4F" value="4F" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="区域">
          <el-input v-model="form.location" placeholder="如 A区" />
        </el-form-item>
        
        <el-form-item label="营业时间">
          <el-input v-model="form.businessHours" placeholder="如 09:00-22:00" />
        </el-form-item>
        
        <el-form-item label="经度">
          <el-input v-model="form.longitude" placeholder="如 120.1234" />
        </el-form-item>
        
        <el-form-item label="纬度">
          <el-input v-model="form.latitude" placeholder="如 30.1234" />
        </el-form-item>
        
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        
        <el-form-item label="店铺描述">
          <el-input v-model="form.shopDesc" type="textarea" :rows="3" />
        </el-form-item>
        
        <el-form-item label="营业状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">营业中</el-radio>
            <el-radio :value="0">停业</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="店铺详情"
      width="700px"
    >
      <el-descriptions :column="2" >
        <el-descriptions-item label="店铺ID">{{ viewData.id }}</el-descriptions-item>
        <el-descriptions-item label="店铺名称">{{ viewData.shopName }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ viewData.contactName || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ viewData.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ viewData.idCard ? viewData.idCard.replace(/^(.{6})(.*)(.{4})$/, '$1****$3') : '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="营业状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? '营业中' : '停业' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分类">{{ viewData.category || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ viewData.floor || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="区域">{{ viewData.location || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="店铺地址" :span="2">{{ viewData.address || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="营业时间" :span="2">{{ viewData.businessHours || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="坐标">经度: {{ viewData.longitude || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="">纬度: {{ viewData.latitude || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="店铺Logo">
          <el-image
            v-if="viewData.shopLogo"
            :src="viewData.shopLogo"
            style="width: 80px; height: 80px; cursor: pointer;"
            fit="cover"
            :preview-src-list="[viewData.shopLogo]"
            :z-index="3000"
            preview-teleported
            hide-on-click-modal
          />
          <span v-else>未上传</span>
        </el-descriptions-item>
        <el-descriptions-item label="门头照片">
          <el-image
            v-if="viewData.storefrontImage"
            :src="viewData.storefrontImage"
            style="width: 120px; height: 80px; cursor: pointer;"
            fit="cover"
            :preview-src-list="[viewData.storefrontImage]"
            :z-index="3000"
            preview-teleported
            hide-on-click-modal
          />
          <span v-else>未上传</span>
        </el-descriptions-item>
        <el-descriptions-item label="营业执照" :span="2">
          <el-image
            v-if="viewData.businessLicense"
            :src="viewData.businessLicense"
            style="width: 200px; height: 140px; cursor: pointer;"
            fit="cover"
            :preview-src-list="[viewData.businessLicense]"
            :z-index="3000"
            preview-teleported
            hide-on-click-modal
          />
          <span v-else>未上传</span>
        </el-descriptions-item>
        <el-descriptions-item label="店铺描述" :span="2">
          {{ viewData.shopDesc || '暂无描述' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ viewData.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEditFromView">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import request from '@/api/request'
import { getShopCategoryTree, getEnabledShopCategoryTree } from '@/api/shopCategory'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)
const viewData = ref({})

// 搜索表单
const searchForm = reactive({
  shopName: '',
  category: '',
  floor: '',
  status: null
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 分类选项（从 API 加载）
const categoryOptions = ref([])
const categoryTree = ref([])
const selectedCategoryPath = ref('')

// 店铺分类（使用店铺分类API）
const shopCategoryTree = ref([])
const selectedCategoryName = ref('')

// 编辑表单
const form = reactive({
  id: null,
  shopName: '',
  shopLogo: '',
  storefrontImage: '',
  businessLicense: '',
  contactName: '',
  idCard: '',
  shopDesc: '',
  contactPhone: '',
  address: '',
  businessHours: '',
  category: '',
  categoryId: null,
  floor: '1F',
  location: '',
  longitude: '',
  latitude: '',
  sortOrder: 0,
  status: 1
})

// 表单验证规则
const rules = {
  shopName: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入店铺地址', trigger: 'blur' }
  ]
}

// 级联选择器配置
const cascaderProps = {
  value: 'value',
  label: 'label',
  children: 'children',
  checkStrictly: true, // 可以选择任意级别
  emitPath: false // 只返回最后一级的值
}

// 加载分类树
const loadCategoryTree = async (parentId = 0) => {
  try {
    const result = await request.get('/api/category/children', { 
      params: { parentId } 
    })
    if (result) {
      const categories = result.map(cat => ({
        value: cat.id,
        label: cat.name,
        leaf: cat.level >= 2 // 假设最多2级，可根据实际调整
      }))
      
      // 递归加载子分类
      for (const cat of categories) {
        if (!cat.leaf) {
          const children = await loadCategoryTree(cat.value)
          if (children && children.length > 0) {
            cat.children = children
            cat.leaf = false
          } else {
            cat.leaf = true
          }
        }
      }
      
      return categories
    }
    return []
  } catch (error) {
    console.error('加载分类树失败', error)
    return []
  }
}

// 初始化分类树
const initCategoryTree = async () => {
  categoryTree.value = await loadCategoryTree(0)
}

// 加载分类选项（兼容旧代码）
const loadCategories = async () => {
  try {
    const result = await request.get('/api/category/first-level')
    categoryOptions.value = result || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载店铺分类
const loadShopCategories = async () => {
  try {
    const res = await getEnabledShopCategoryTree()
    shopCategoryTree.value = res.data || res || []
    // 同时更新搜索下拉的选项
    categoryOptions.value = flattenTree(shopCategoryTree.value)
  } catch (error) {
    console.error('加载店铺分类失败:', error)
  }
}

// 将树形结构扁平化（用于搜索下拉）
const flattenTree = (tree, result = []) => {
  tree.forEach(node => {
    result.push({ id: node.id, name: node.name })
    if (node.children && node.children.length) {
      flattenTree(node.children, result)
    }
  })
  return result
}

// 店铺分类选择变化
const handleShopCategoryChange = (value) => {
  if (value) {
    // 查找分类名称
    const findName = (tree, id) => {
      for (const node of tree) {
        if (node.id === id) return node.name
        if (node.children) {
          const name = findName(node.children, id)
          if (name) return name
        }
      }
      return null
    }
    selectedCategoryName.value = findName(shopCategoryTree.value, value) || ''
    form.category = selectedCategoryName.value // 同步更新category字段
  } else {
    selectedCategoryName.value = ''
    form.category = ''
  }
}

// 分类改变事件
const handleCategoryChange = (value) => {
  if (value) {
    // 根据选中的分类ID查找分类路径
    const findPath = (tree, targetId, path = []) => {
      for (const node of tree) {
        const newPath = [...path, node.label]
        if (node.value === targetId) {
          return newPath.join(' / ')
        }
        if (node.children) {
          const result = findPath(node.children, targetId, newPath)
          if (result) return result
        }
      }
      return null
    }
    
    selectedCategoryPath.value = findPath(categoryTree.value, value) || ''
    // 同时更新category字段为分类名称（兼容旧逻辑）
    form.category = selectedCategoryPath.value.split(' / ').pop()
  } else {
    selectedCategoryPath.value = ''
    form.category = ''
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      shopName: searchForm.shopName || undefined,
      category: searchForm.category || undefined,
      floor: searchForm.floor || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    
    const result = await request.get('/api/shops/list', { params })
    tableData.value = result.records || []
    pagination.total = result.total || 0
  } catch (error) {
    console.error('加载店铺列表失败:', error)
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
    shopName: '',
    category: '',
    floor: '',
    status: null
  })
  handleSearch()
}

// 新增 - 跳转到新增页面
const handleAdd = () => {
  router.push('/shop/info/add')
}

// 查看详情 - 跳转到详情页面
const handleView = (row) => {
  router.push(`/shop/info/detail/${row.id}`)
}

// 从详情页进入编辑
const handleEditFromView = () => {
  viewDialogVisible.value = false
  router.push(`/shop/info/edit/${viewData.value.id}`)
}

// 编辑 - 跳转到编辑页面
const handleEdit = (row) => {
  router.push(`/shop/info/edit/${row.id}`)
}

// 删除店铺（含安全检查）
const handleDelete = async (row) => {
  try {
    console.log('🔍 步骤1：开始删除前检查，店铺ID:', row.id, '店铺名称:', row.shopName)
    
    // 第一步：调用检查接口
    const checkResult = await request.get(`/api/shops/${row.id}/delete-check`)
    console.log('🔍 检查结果:', checkResult)
    
    const {
      canDelete,
      reason,
      merchantUserCount = 0,
      activeProductCount = 0,
      allProductCount = 0,
      pendingOrderCount = 0,
      allOrderCount = 0,
      couponCount = 0,
      activeCouponCount = 0
    } = checkResult
    
    // 第二步：如果不能删除，显示原因并终止
    if (!canDelete) {
      console.warn('❌ 无法删除：', reason)
      await ElMessageBox.alert(
        reason,
        '无法删除店铺',
        {
          type: 'error',
          confirmButtonText: '我知道了'
        }
      )
      return
    }
    
    // 第三步：显示确认对话框（含详细信息）
    const confirmMessage = `
<div style="text-align: left; line-height: 1.8;">
  <p><strong>确定要删除"${row.shopName}"吗？</strong></p>
  
  <p style="color: #67c23a; margin-top: 10px;">✅ 该店铺满足删除条件</p>
  
  <p style="color: #909399; margin-top: 10px;">📊 关联数据统计：</p>
  <ul style="color: #606266; padding-left: 20px; margin: 5px 0;">
    <li>关联商户：<span style="color: #67c23a; font-weight: bold;">${merchantUserCount}</span> 个 ✅</li>
    <li>上架商品：<span style="color: #67c23a; font-weight: bold;">${activeProductCount}</span> 个 ✅</li>
    <li>待处理订单：<span style="color: #67c23a; font-weight: bold;">${pendingOrderCount}</span> 个 ✅</li>
    <li>所有商品：<span style="color: #e6a23c; font-weight: bold;">${allProductCount}</span> 个（将保留）</li>
    <li>历史订单：<span style="color: #e6a23c; font-weight: bold;">${allOrderCount}</span> 个（将保留）</li>
    <li>优惠券：<span style="color: #e6a23c; font-weight: bold;">${couponCount}</span> 个，其中 <span style="font-weight: bold;">${activeCouponCount}</span> 个启用中${activeCouponCount > 0 ? '（将停用）' : ''}</li>
  </ul>
  
  <p style="color: #f56c6c; margin-top: 10px; font-weight: bold;">⚠️ 删除后的影响：</p>
  <ul style="color: #606266; padding-left: 20px; margin: 5px 0;">
    <li>店铺将被永久删除</li>
    <li>${activeCouponCount > 0 ? activeCouponCount + ' 个启用的优惠券将自动停用' : '没有启用的优惠券需要处理'}</li>
    <li>${allProductCount > 0 ? '已下架的商品将保留' : '没有需要保留的商品'}</li>
    <li>${allOrderCount > 0 ? '所有历史订单将保留' : '没有历史订单'}</li>
  </ul>
  
  <p style="color: #909399; margin-top: 10px; font-size: 12px;">⚠️ 此操作不可逆，请谨慎操作！</p>
</div>`
    
    console.log('📝 显示确认对话框')
    await ElMessageBox.confirm(
      confirmMessage,
      '确认删除店铺',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        confirmButtonClass: 'el-button--danger',
        dangerouslyUseHTMLString: true
      }
    )
    
    // 第四步：执行删除
    console.log('🗑️ 步骤2：用户已确认，开始执行删除')
    const deleteResult = await request.delete(`/api/shops/${row.id}`)
    console.log('✅ 删除结果:', deleteResult)
    
    // 第五步：显示删除结果
    const couponsDisabled = deleteResult.couponsDisabled || 0
    const ordersKept = deleteResult.historicalOrdersKept || allOrderCount
    
    let successMsg = '删除成功！'
    if (couponsDisabled > 0 || ordersKept > 0) {
      const details = []
      if (couponsDisabled > 0) details.push(`已停用${couponsDisabled}个优惠券`)
      if (ordersKept > 0) details.push(`保留${ordersKept}个历史订单`)
      successMsg += details.join('，')
    }
    
    ElMessage.success({
      message: successMsg,
      duration: 3000
    })
    
    // 刷新列表
    loadData()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('❌ 删除店铺失败:', error)
      ElMessage.error({
        message: error.message || error.msg || '删除失败',
        duration: 3000
      })
    } else {
      console.log('ℹ️ 用户取消了删除操作')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '停业' : '营业'
  const newStatus = row.status === 1 ? 0 : 1
  
  try {
    await ElMessageBox.confirm(`确认${action}该店铺吗？`, '提示', {
      type: 'warning'
    })
    
    await request.put('/api/shops', {
      ...row,
      status: newStatus
    })
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('切换店铺状态失败', error)
      ElMessage.error(`${action}失败`)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await request.put('/api/shops', form)
    } else {
      await request.post('/api/shops', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存店铺失败:', error)
    ElMessage.error('保存失败')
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
  loadShopCategories() // 加载店铺分类
  loadData()
})
</script>

<style scoped>
.shop-page {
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

.toolbar {
  margin-bottom: var(--spacing-lg, 20px);
  display: flex;
  gap: var(--spacing-sm, 12px);
}

.search-section {
  margin-bottom: var(--spacing-lg, 20px);
  padding: var(--spacing-lg, 20px);
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

.image-preview {
  border-radius: var(--radius-sm, 4px);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.image-preview:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
