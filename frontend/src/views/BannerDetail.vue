<template>
  <div class="banner-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Picture /></el-icon>
        <h2 class="page-title">{{ pageTitle }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <el-row :gutter="24">
        <!-- 左侧：表单区域 -->
        <el-col :span="16">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">基本信息</span>
            </template>
            
            <template v-if="isView">
              <!-- 查看模式 -->
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">轮播图标题</label>
                    <div class="info-value">{{ form.title || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">适用范围</label>
                    <div class="info-value">
                      <el-tag v-if="form.scopeType === 'global'" type="success">全局</el-tag>
                      <el-tag v-else type="primary">{{ form.shopName || '店铺专属' }}</el-tag>
                    </div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">跳转类型</label>
                    <div class="info-value">
                      <el-tag v-if="form.linkType === 'product'" type="success">商品详情</el-tag>
                      <el-tag v-else-if="form.linkType === 'shop'" type="primary">店铺详情</el-tag>
                      <el-tag v-else type="info">{{ form.linkType }}</el-tag>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">排序值</label>
                    <div class="info-value">{{ form.sortOrder }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">开始时间</label>
                    <div class="info-value">{{ formatDateTime(form.startTime) }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">结束时间</label>
                    <div class="info-value">{{ formatDateTime(form.endTime) }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">跳转目标</label>
                    <div class="info-value link-url">{{ targetDisplayName }}</div>
                  </div>
                </el-col>
              </el-row>
            </template>

            <template v-else>
              <!-- 编辑/新建模式 -->
              <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
                <el-form-item label="适用范围" prop="scopeType">
                  <el-radio-group v-model="form.scopeType" @change="handleScopeTypeChange">
                    <el-radio value="global">全局轮播图</el-radio>
                    <el-radio value="shop">店铺专属</el-radio>
                    <el-radio value="activity">活动专属</el-radio>
                  </el-radio-group>
                </el-form-item>

                <el-form-item v-if="form.scopeType === 'shop'" label="选择店铺" prop="shopId">
                  <el-select v-model="form.shopId" placeholder="请选择店铺" style="width: 100%" @change="handleShopChange">
                    <el-option
                      v-for="shop in shopList"
                      :key="shop.id"
                      :label="`${shop.shopName} - ${shop.address || ''}`"
                      :value="shop.id"
                    >
                      <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span>{{ shop.shopName }}</span>
                        <span style="color: #909399; font-size: 12px;">{{ shop.address }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <el-form-item v-if="form.scopeType === 'activity'" label="选择活动" prop="activityId">
                  <el-select v-model="form.activityId" placeholder="请选择活动" style="width: 100%" @change="handleActivityChange">
                    <el-option
                      v-for="activity in activityList"
                      :key="activity.id"
                      :label="activity.title"
                      :value="activity.id"
                    >
                      <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span>{{ activity.title }}</span>
                        <span style="color: #909399; font-size: 12px;">{{ activity.startTime?.substring(0, 10) }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <el-form-item label="轮播图标题" prop="title">
                  <el-input v-model="form.title" placeholder="请输入轮播图标题" />
                </el-form-item>

                <el-form-item label="轮播图片" prop="imageUrl">
                  <ImageUpload 
                    v-model="form.imageUrl" 
                    :tip="'建议尺寸：1380x760px（2倍图，宽横幅），支持jpg、png格式，大小不超2MB'"
                    :width="207"
                    :height="114"
                  />
                </el-form-item>

                <el-form-item label="跳转类型" prop="linkType">
                  <el-radio-group v-model="form.linkType" @change="handleLinkTypeChange">
                    <el-radio value="product">商品详情</el-radio>
                    <el-radio value="shop">店铺详情</el-radio>
                    <el-radio value="activity">活动详情</el-radio>
                  </el-radio-group>
                </el-form-item>

                <!-- 商品选择 -->
                <el-form-item v-if="form.linkType === 'product'" label="目标商品" prop="targetId">
                  <el-select 
                    v-model="form.targetId" 
                    placeholder="请选择商品" 
                    style="width: 100%"
                    filterable
                    remote
                    :remote-method="searchProducts"
                    :loading="productLoading"
                    @change="handleProductChange"
                  >
                    <el-option
                      v-for="product in productList"
                      :key="product.id"
                      :label="product.productName"
                      :value="product.id"
                    >
                      <div style="display: flex; align-items: center; gap: 8px;">
                        <el-image 
                          v-if="product.mainImage" 
                          :src="product.mainImage" 
                          style="width: 30px; height: 30px; border-radius: 4px;"
                          fit="cover"
                        />
                        <span>{{ product.productName }}</span>
                        <span style="color: #f56c6c; margin-left: auto;">¥{{ product.price }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <!-- 店铺选择 -->
                <el-form-item v-if="form.linkType === 'shop'" label="目标店铺" prop="targetId">
                  <el-select v-model="form.targetId" placeholder="请选择店铺" style="width: 100%" @change="handleTargetShopChange">
                    <el-option
                      v-for="shop in shopList"
                      :key="shop.id"
                      :label="`${shop.shopName} - ${shop.address || ''}`"
                      :value="shop.id"
                    >
                      <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span>{{ shop.shopName }}</span>
                        <span style="color: #909399; font-size: 12px;">{{ shop.address }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <!-- 活动选择 -->
                <el-form-item v-if="form.linkType === 'activity'" label="目标活动" prop="targetId">
                  <el-select v-model="form.targetId" placeholder="请选择活动" style="width: 100%" @change="handleTargetActivityChange">
                    <el-option
                      v-for="activity in activityList"
                      :key="activity.id"
                      :label="activity.title"
                      :value="activity.id"
                    >
                      <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span>{{ activity.title }}</span>
                        <span style="color: #909399; font-size: 12px;">{{ activity.startTime?.substring(0, 10) }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <!-- 自动生成的链接地址（只读） -->
                <el-form-item label="链接地址">
                  <el-input v-model="form.linkUrl" disabled placeholder="根据跳转类型自动生成">
                    <template #prefix>
                      <el-icon><Link /></el-icon>
                    </template>
                  </el-input>
                  <div class="form-tip">链接地址根据跳转类型自动生成，无需手动填写</div>
                </el-form-item>

                <el-form-item label="排序" prop="sortOrder">
                  <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
                  <span style="margin-left: 10px; color: #909399; font-size: 12px;">数字越小越靠前</span>
                </el-form-item>

                <el-form-item label="展示时间">
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-date-picker 
                        v-model="form.startTime" 
                        type="datetime" 
                        placeholder="开始时间" 
                        format="YYYY-MM-DD HH:mm:ss" 
                        value-format="YYYY-MM-DD HH:mm:ss" 
                        style="width: 100%;" 
                      />
                    </el-col>
                    <el-col :span="12">
                      <el-date-picker 
                        v-model="form.endTime" 
                        type="datetime" 
                        placeholder="结束时间" 
                        format="YYYY-MM-DD HH:mm:ss" 
                        value-format="YYYY-MM-DD HH:mm:ss" 
                        style="width: 100%;" 
                      />
                    </el-col>
                  </el-row>
                </el-form-item>

                <el-form-item label="状态" prop="status">
                  <el-radio-group v-model="form.status">
                    <el-radio :value="1">启用</el-radio>
                    <el-radio :value="0">停用</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </template>
          </el-card>

          <!-- 操作按钮 -->
          <div class="form-actions" v-if="!isView">
            <el-button @click="goBack">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              {{ isEdit ? '保存修改' : '创建轮播图' }}
            </el-button>
          </div>
        </el-col>

        <!-- 右侧：预览和状态 -->
        <el-col :span="8">
          <!-- 图片预览 -->
          <el-card class="preview-card" shadow="never">
            <template #header>
              <div class="preview-header">
                <el-icon class="preview-icon"><Picture /></el-icon>
                <span class="card-title">图片预览</span>
              </div>
            </template>
            <div class="image-preview-container">
              <template v-if="form.imageUrl">
                <el-image 
                  :src="form.imageUrl" 
                  fit="contain"
                  :preview-src-list="[form.imageUrl]"
                  :preview-teleported="true"
                  :hide-on-click-modal="true"
                  class="preview-image"
                >
                  <template #placeholder>
                    <div class="image-placeholder">
                      <el-icon class="loading-icon" :size="24"><Picture /></el-icon>
                      <span>加载中...</span>
                    </div>
                  </template>
                  <template #error>
                    <div class="image-placeholder error">
                      <el-icon :size="24"><Picture /></el-icon>
                      <span>加载失败</span>
                    </div>
                  </template>
                </el-image>
                <div class="preview-tip">
                  <el-icon :size="14"><ZoomIn /></el-icon>
                  <span>点击图片可放大预览</span>
                </div>
              </template>
              <el-empty v-else description="暂无图片" :image-size="60" />
            </div>
          </el-card>

          <!-- 状态信息 -->
          <el-card class="status-card" shadow="never" v-if="isView || isEdit">
            <template #header>
              <span class="card-title">状态信息</span>
            </template>
            <div class="status-item">
              <span class="status-label">当前状态</span>
              <el-tag :type="form.status === 1 ? 'success' : 'info'">
                {{ form.status === 1 ? '启用中' : '已停用' }}
              </el-tag>
            </div>
            <div class="status-item" v-if="form.createTime">
              <span class="status-label">创建时间</span>
              <span class="status-value">{{ formatDateTime(form.createTime) }}</span>
            </div>
            <div class="status-item" v-if="form.updateTime">
              <span class="status-label">更新时间</span>
              <span class="status-value">{{ formatDateTime(form.updateTime) }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Picture, Link, ZoomIn } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'
import { getAllShops } from '@/api/shop'
import request from '@/api/request'

// 后端基础URL（与其他组件一致）
const BASE_URL = import.meta.env.VITE_API_BASE_URL !== undefined ? import.meta.env.VITE_API_BASE_URL : ''

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const shopList = ref([])
const productList = ref([])
const activityList = ref([])
const productLoading = ref(false)

// 页面模式
const isView = computed(() => route.path.includes('/view'))
const isEdit = computed(() => route.path.includes('/edit'))
const isCreate = computed(() => route.path.includes('/add'))
const pageTitle = computed(() => {
  if (isCreate.value) return '新建轮播图'
  if (isEdit.value) return '编辑轮播图'
  return '轮播图详情'
})

// 跳转目标显示名称（优先使用已加载的targetName）
const targetDisplayName = computed(() => {
  // 如果已加载了目标名称，直接使用
  if (targetName.value && targetName.value !== '-') {
    return targetName.value
  }
  
  if (!form.linkUrl) return '-'
  
  // 从linkUrl中提取ID
  const match = form.linkUrl.match(/id=(\d+)/)
  const targetId = match ? parseInt(match[1]) : (form.targetId || null)
  
  if (form.linkType === 'product' && targetId) {
    const product = productList.value.find(p => p.id === targetId)
    return product ? product.productName : `商品ID: ${targetId}`
  } else if (form.linkType === 'shop' && targetId) {
    const shop = shopList.value.find(s => s.id === targetId)
    return shop ? shop.shopName : `店铺ID: ${targetId}`
  }
  
  return form.linkUrl
})

// 表单数据
const form = reactive({
  id: null,
  scopeType: 'global',
  shopId: null,
  shopName: '',
  activityId: null,
  activityName: '',
  title: '',
  imageUrl: '',
  linkType: 'product',
  targetId: null,
  linkUrl: '',
  sortOrder: 1,
  startTime: null,
  endTime: null,
  status: 1,
  createTime: null,
  updateTime: null
})

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '请输入轮播图标题', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传轮播图片', trigger: 'change' }],
  linkType: [{ required: true, message: '请选择跳转类型', trigger: 'change' }],
  targetId: [{ required: true, message: '请选择跳转目标', trigger: 'change' }]
}

const goBack = () => {
  router.push('/marketing/banner')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const response = await getAllShops()
    shopList.value = response || []
    console.log('店铺列表:', shopList.value)
    // 调试：检查第一个店铺的shopLogo字段
    if (shopList.value.length > 0) {
      console.log('第一个店铺完整数据:', shopList.value[0])
      console.log('shopLogo字段:', shopList.value[0].shopLogo)
    }
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 加载活动列表
const loadActivities = async () => {
  try {
    const res = await request.get('/api/activity/list', { params: { current: 1, size: 100, status: 1 } })
    console.log('活动列表原始响应:', res)
    // API返回的是分组对象，合并所有活动
    if (res && typeof res === 'object') {
      const allActivities = [
        ...(res.ongoingActivities || []),
        ...(res.previewActivities || []),
        ...(res.pastActivities || [])
      ]
      activityList.value = allActivities
    } else if (res && res.records) {
      activityList.value = res.records
    } else {
      activityList.value = res || []
    }
    console.log('加载活动列表:', activityList.value)
  } catch (error) {
    console.error('加载活动列表失败:', error)
  }
}

// 搜索商品（根据店铺筛选）
const searchProducts = async (query) => {
  productLoading.value = true
  try {
    const params = { current: 1, size: 50, status: 1 }
    if (query && query.trim()) {
      params.productName = query.trim()
    }
    // 如果选择了店铺，只加载该店铺的商品
    if (form.scopeType === 'shop' && form.shopId) {
      params.shopId = form.shopId
    }
    const res = await request.get('/api/product/list', { params })
    productList.value = res.records || []
  } catch (error) {
    console.error('搜索商品失败:', error)
  } finally {
    productLoading.value = false
  }
}

// 加载商品（根据店铺筛选）
const loadProducts = async (shopId = null) => {
  productLoading.value = true
  try {
    const params = { current: 1, size: 50, status: 1 }
    // 如果指定了店铺ID，只加载该店铺的商品
    if (shopId) {
      params.shopId = shopId
    } else if (form.scopeType === 'shop' && form.shopId) {
      params.shopId = form.shopId
    }
    const res = await request.get('/api/product/list', { params })
    productList.value = res.records || []
  } catch (error) {
    console.error('加载商品失败:', error)
  } finally {
    productLoading.value = false
  }
}

// 处理适用范围变化
const handleScopeTypeChange = (value) => {
  if (value === 'global') {
    form.shopId = null
    form.shopName = ''
    form.activityId = null
    form.activityName = ''
  } else if (value === 'shop') {
    form.activityId = null
    form.activityName = ''
  } else if (value === 'activity') {
    form.shopId = null
    form.shopName = ''
  }
}

// 处理活动变化（适用范围）
const handleActivityChange = (activityId) => {
  const activity = activityList.value.find(a => a.id === activityId)
  console.log('选择的活动:', activity)
  form.activityName = activity ? activity.title : ''
  
  // 如果跳转类型是活动详情，自动填充目标活动
  if (form.linkType === 'activity') {
    form.targetId = activityId
    form.linkUrl = `/pages/activity-detail/index?id=${activityId}`
    // 自动填充活动海报到轮播图片
    if (activity) {
      let activityImage = activity.bannerImage || activity.image || activity.coverImage
      console.log('活动图片:', activityImage)
      if (activityImage) {
        if (activityImage.startsWith('/')) {
          activityImage = BASE_URL + activityImage
        }
        form.imageUrl = activityImage
      }
    }
  }
}

// 处理目标活动选择变化
const handleTargetActivityChange = (activityId) => {
  if (activityId) {
    form.linkUrl = `/pages/activity-detail/index?id=${activityId}`
    
    // 自动填充活动海报到轮播图片
    const activity = activityList.value.find(a => a.id === activityId)
    console.log('选择的目标活动:', activity)
    if (activity) {
      let activityImage = activity.bannerImage || activity.image || activity.coverImage
      console.log('活动图片:', activityImage)
      if (activityImage) {
        if (activityImage.startsWith('/')) {
          activityImage = BASE_URL + activityImage
        }
        form.imageUrl = activityImage
      }
    }
  } else {
    form.linkUrl = ''
  }
}

// 处理店铺变化（适用范围）
const handleShopChange = async (shopId) => {
  const shop = shopList.value.find(s => s.id === shopId)
  console.log('适用范围-选择店铺:', shop)
  form.shopName = shop ? shop.shopName : ''
  
  // 重新加载该店铺的商品
  await loadProducts(shopId)
  
  // 如果跳转类型是店铺详情，自动填充目标店铺和图片
  if (form.linkType === 'shop') {
    form.targetId = shopId
    form.linkUrl = `/pages/shops/detail?id=${shopId}`
    // 自动填充店铺logo
    if (shop) {
      let shopImage = shop.shopLogo || shop.logo || shop.logoUrl || shop.imageUrl || shop.shopImage
      console.log('店铺图片:', shopImage)
      if (shopImage) {
        if (shopImage.startsWith('/')) {
          shopImage = BASE_URL + shopImage
        }
        form.imageUrl = shopImage
      }
    }
  } else {
    // 清空已选择的商品
    form.targetId = null
    form.linkUrl = ''
  }
}

// 处理跳转类型变化
const handleLinkTypeChange = async (linkType) => {
  form.targetId = null
  form.linkUrl = ''
  
  // 如果是店铺专属且跳转类型是店铺详情，自动填充目标店铺和图片
  if (linkType === 'shop' && form.scopeType === 'shop' && form.shopId) {
    form.targetId = form.shopId
    form.linkUrl = `/pages/shops/detail?id=${form.shopId}`
    // 自动填充店铺logo
    const shop = shopList.value.find(s => s.id === form.shopId)
    console.log('跳转类型变化-自动填充店铺:', shop)
    if (shop) {
      let shopImage = shop.shopLogo || shop.logo || shop.logoUrl || shop.imageUrl || shop.shopImage
      console.log('店铺图片:', shopImage)
      if (shopImage) {
        if (shopImage.startsWith('/')) {
          shopImage = BASE_URL + shopImage
        }
        form.imageUrl = shopImage
      }
    }
  }
  
  // 如果是活动专属且跳转类型是活动详情，自动填充目标活动和图片
  if (linkType === 'activity' && form.scopeType === 'activity' && form.activityId) {
    form.targetId = form.activityId
    form.linkUrl = `/pages/activity-detail/index?id=${form.activityId}`
    // 自动填充活动图片
    const activity = activityList.value.find(a => a.id === form.activityId)
    console.log('跳转类型变化-自动填充活动:', activity)
    if (activity) {
      let activityImage = activity.bannerImage || activity.image || activity.coverImage
      console.log('活动图片:', activityImage)
      if (activityImage) {
        if (activityImage.startsWith('/')) {
          activityImage = BASE_URL + activityImage
        }
        form.imageUrl = activityImage
      }
    }
  }
  
  // 如果是商品详情，重新加载商品列表
  if (linkType === 'product') {
    await loadProducts()
  }
}

// 处理商品选择变化 - 自动生成链接和填充图片
const handleProductChange = (productId) => {
  if (productId) {
    form.linkUrl = `/pages/product/detail?id=${productId}`
    
    // 自动填充商品轮播图到轮播图片字段
    const product = productList.value.find(p => p.id === productId)
    if (product) {
      // 优先使用商品轮播图，其次使用主图
      const productImage = product.bannerImages || product.mainImage || product.imageUrl
      if (productImage) {
        // 如果是数组，取第一张
        form.imageUrl = Array.isArray(productImage) ? productImage[0] : productImage
      }
    }
  } else {
    form.linkUrl = ''
  }
}

// 处理目标店铺选择变化 - 自动生成链接和填充图片
const handleTargetShopChange = (shopId) => {
  if (shopId) {
    form.linkUrl = `/pages/shops/detail?id=${shopId}`
    
    // 自动填充店铺logo到轮播图片字段
    const shop = shopList.value.find(s => s.id === shopId)
    console.log('选择的店铺:', shop)
    if (shop) {
      // 使用店铺logo或店铺图片
      let shopImage = shop.shopLogo || shop.logo || shop.logoUrl || shop.imageUrl || shop.shopImage
      console.log('店铺图片原始路径:', shopImage)
      if (shopImage) {
        // 如果是相对路径，添加BASE_URL
        if (shopImage.startsWith('/')) {
          shopImage = BASE_URL + shopImage
        }
        console.log('店铺图片完整路径:', shopImage)
        form.imageUrl = shopImage
      }
    }
  } else {
    form.linkUrl = ''
  }
}

// 目标名称（用于查看模式显示）
const targetName = ref('')

// 加载目标名称
const loadTargetName = async (linkType, targetId) => {
  if (!targetId) {
    targetName.value = '-'
    return
  }
  
  try {
    if (linkType === 'product' || linkType === 2) {
      // 先从已加载的列表中查找
      const product = productList.value.find(p => p.id === targetId)
      if (product) {
        targetName.value = product.productName
      } else {
        // 单独请求商品信息
        const res = await request.get(`/api/product/${targetId}`)
        targetName.value = res?.productName || `商品ID: ${targetId}`
      }
    } else if (linkType === 'shop' || linkType === 5) {
      const shop = shopList.value.find(s => s.id === targetId)
      targetName.value = shop ? shop.shopName : `店铺ID: ${targetId}`
    } else {
      targetName.value = '-'
    }
  } catch (error) {
    console.error('加载目标名称失败:', error)
    targetName.value = `ID: ${targetId}`
  }
}

// 加载轮播图详情
const loadBanner = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/banner/${id}`)
    if (res) {
      // 转换后端数据格式
      const linkTypeMap = { 1: 'url', 2: 'product', 3: 'category', 4: 'miniprogram', 5: 'shop', 6: 'activity' }
      const bannerData = { ...res }
      
      if (typeof bannerData.linkType === 'number') {
        bannerData.linkType = linkTypeMap[bannerData.linkType] || 'product'
      }
      
      // 根据链接地址自动识别类型（兼容处理）
      if (bannerData.linkUrl) {
        if (bannerData.linkUrl.includes('/activity')) {
          bannerData.linkType = 'activity'
        } else if (bannerData.linkUrl.includes('/shops/')) {
          bannerData.linkType = 'shop'
        } else if (bannerData.linkUrl.includes('/product/')) {
          bannerData.linkType = 'product'
        }
      }
      
      // 设置适用范围
      if (bannerData.shopId) {
        bannerData.scopeType = 'shop'
      } else if (bannerData.linkType === 'activity') {
        bannerData.scopeType = 'activity'
      } else {
        bannerData.scopeType = 'global'
      }
      
      // 解析链接地址获取targetId
      let parsedTargetId = null
      if (bannerData.linkUrl) {
        const match = bannerData.linkUrl.match(/id=(\d+)/)
        if (match) {
          parsedTargetId = parseInt(match[1])
          bannerData.targetId = parsedTargetId
        }
      }
      
      Object.assign(form, bannerData)
      
      // 如果是活动类型，设置activityId（用于编辑时显示已选活动）
      if (bannerData.scopeType === 'activity' || bannerData.linkType === 'activity') {
        form.activityId = parsedTargetId
      }
      
      // 加载目标名称（用于查看模式）
      if (parsedTargetId) {
        await loadTargetName(bannerData.linkType, parsedTargetId)
      }
    } else {
      ElMessage.error('轮播图不存在')
    }
  } catch (error) {
    console.error('加载轮播图详情失败:', error)
    ElMessage.error('加载轮播图详情失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请完善必填信息')
    return
  }

  submitting.value = true
  try {
    // 转换提交数据
    const submitData = { ...form }
    
    // linkType转换为数字
    const linkTypeMap = { 'url': 1, 'product': 2, 'category': 3, 'miniprogram': 4, 'shop': 5, 'activity': 6 }
    submitData.linkType = linkTypeMap[form.linkType] || 2
    
    // 清理不需要的字段
    delete submitData.scopeType
    delete submitData.targetId
    delete submitData.shopName
    delete submitData.activityId
    delete submitData.activityName
    
    // 根据适用范围设置shopId
    if (form.scopeType === 'global' || form.scopeType === 'activity') {
      submitData.shopId = null
    }
    
    console.log('提交的轮播图数据:', submitData)

    if (isCreate.value) {
      await request.post('/api/banner', submitData)
      ElMessage.success('创建成功')
    } else {
      await request.put('/api/banner', submitData)
      ElMessage.success('保存成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存轮播图失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadShops()
  await loadProducts()
  await loadActivities()
  if (route.params.id) {
    await loadBanner()
  }
})
</script>

<style scoped lang="scss">
.banner-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.detail-content {
  min-height: 400px;
}

.form-card, .preview-card, .status-card {
  margin-bottom: 16px;
  border-radius: 8px;
  
  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1d2c;
}

.info-item {
  margin-bottom: 20px;
}

.info-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.info-value {
  font-size: 14px;
  color: #303133;
  
  &.link-url {
    word-break: break-all;
    color: #409eff;
  }
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-top: 16px;
}

.preview-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.preview-icon {
  color: #667eea;
}

.image-preview-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  min-height: 180px;
}

.preview-image {
  width: 100%;
  max-height: 200px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  
  &:hover {
    transform: scale(1.02);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.image-placeholder {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 8px;
  width: 100%;
  height: 150px;
  color: #909399;
  font-size: 13px;
  background: #f0f2f5;
  border-radius: 8px;
  
  &.error {
    color: #f56c6c;
    background: #fef0f0;
  }
}

.loading-icon {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.preview-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.status-label {
  font-size: 13px;
  color: #909399;
}

.status-value {
  font-size: 13px;
  color: #303133;
}
</style>
