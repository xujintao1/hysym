<template>
  <div class="shop-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Shop /></el-icon>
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
      <template v-if="shop || isEdit">
        <el-row :gutter="24">
          <!-- 左侧：基本信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">基本信息</span>
              </template>
              
              <template v-if="isEdit">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
                  <el-form-item label="店铺名称" prop="shopName">
                    <el-input v-model="form.shopName" placeholder="请输入店铺名称" />
                  </el-form-item>

                  <el-form-item label="负责人" prop="contactName">
                    <el-input v-model="form.contactName" placeholder="请输入负责人姓名" />
                  </el-form-item>

                  <el-form-item label="身份证号">
                    <el-input v-model="form.idCard" placeholder="负责人身份证号" />
                  </el-form-item>

                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
                  </el-form-item>

                  <el-form-item label="店铺分类" prop="categoryId">
                    <el-tree-select
                      v-model="form.categoryId"
                      :data="categoryTree"
                      :props="{ label: 'name', children: 'children' }"
                      node-key="id"
                      value-key="id"
                      placeholder="请选择店铺分类"
                      clearable
                      check-strictly
                      style="width: 100%"
                    />
                  </el-form-item>

                  <el-form-item label="楼层" prop="floor">
                    <el-select v-model="form.floor" placeholder="请选择楼层" style="width: 100%">
                      <el-option label="1F" value="1F" />
                      <el-option label="2F" value="2F" />
                      <el-option label="3F" value="3F" />
                      <el-option label="4F" value="4F" />
                    </el-select>
                  </el-form-item>

                  <el-form-item label="区域">
                    <el-input v-model="form.location" placeholder="如 A区" />
                  </el-form-item>

                  <el-form-item label="店铺地址">
                    <el-input v-model="form.address" placeholder="详细地址" />
                  </el-form-item>

                  <el-form-item label="营业时间">
                    <el-input v-model="form.businessHours" placeholder="如 09:00-22:00" />
                  </el-form-item>

                  <el-form-item label="店铺描述">
                    <el-input v-model="form.shopDesc" type="textarea" :rows="3" placeholder="店铺简介" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">店铺名称</label>
                      <div class="info-value">{{ shop.shopName || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">负责人</label>
                      <div class="info-value">{{ shop.contactName || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">联系电话</label>
                      <div class="info-value">{{ shop.contactPhone || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">店铺分类</label>
                      <div class="info-value">{{ shop.category || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">楼层</label>
                      <div class="info-value">{{ shop.floor || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">区域</label>
                      <div class="info-value">{{ shop.location || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">营业时间</label>
                      <div class="info-value">{{ shop.businessHours || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">创建时间</label>
                      <div class="info-value">{{ formatDateTime(shop.createTime) }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">店铺描述</label>
                      <div class="info-value description">{{ shop.shopDesc || '暂无描述' }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>

            <!-- 证件图片 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">证件资料</span>
              </template>
              
              <template v-if="isEdit">
                <div class="images-edit-section">
                  <div class="image-upload-item">
                    <label class="info-label">店铺Logo</label>
                    <ImageUpload v-model="form.shopLogo" placeholder="上传Logo" tip="建议尺寸: 240x240px（正方形）" :width="120" :height="120" />
                  </div>
                  <div class="image-upload-item">
                    <label class="info-label">门头照片</label>
                    <ImageUpload v-model="form.storefrontImage" placeholder="上传门头照片" tip="建议尺寸: 1500x800px（宽横幅）, 支持jpg/png格式, 不超2MB" :width="200" :height="106" />
                  </div>
                  <div class="image-upload-item">
                    <label class="info-label">营业执照</label>
                    <ImageUpload v-model="form.businessLicense" placeholder="上传营业执照" tip="请上传清晰的营业执照照片, 支持jpg/png格式, 不超2MB" />
                  </div>
                </div>
              </template>
              <template v-else>
                <div class="images-section">
                  <div class="image-item">
                    <label class="info-label">店铺Logo</label>
                    <el-image v-if="shop.shopLogo" :src="shop.shopLogo" :preview-src-list="[shop.shopLogo]" :preview-teleported="true" :hide-on-click-modal="true" fit="cover" class="preview-image logo" />
                    <div v-else class="no-image small">暂无Logo</div>
                  </div>
                  <div class="image-item">
                    <label class="info-label">门头照片</label>
                    <el-image v-if="shop.storefrontImage" :src="shop.storefrontImage" :preview-src-list="[shop.storefrontImage]" :preview-teleported="true" :hide-on-click-modal="true" fit="cover" class="preview-image" />
                    <div v-else class="no-image">暂无图片</div>
                  </div>
                  <div class="image-item">
                    <label class="info-label">营业执照</label>
                    <el-image v-if="shop.businessLicense" :src="shop.businessLicense" :preview-src-list="[shop.businessLicense]" :preview-teleported="true" :hide-on-click-modal="true" fit="cover" class="preview-image" />
                    <div v-else class="no-image">暂无图片</div>
                  </div>
                </div>
              </template>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">营业状态</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="80px">
                  <el-form-item label="营业状态">
                    <el-radio-group v-model="form.status">
                      <el-radio :value="1">营业中</el-radio>
                      <el-radio :value="0">停业</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="排序">
                    <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <div class="status-display">
                  <el-tag :type="shop.status === 1 ? 'success' : 'danger'" size="large">
                    {{ shop.status === 1 ? '营业中' : '停业' }}
                  </el-tag>
                </div>
              </template>
            </el-card>

            <!-- 位置信息 -->
            <el-card v-if="isEdit" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">位置信息</span>
              </template>
              <el-form :model="form" label-width="60px">
                <el-form-item label="经度">
                  <el-input v-model="form.longitude" placeholder="如 120.1234" />
                </el-form-item>
                <el-form-item label="纬度">
                  <el-input v-model="form.latitude" placeholder="如 30.1234" />
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>

        <!-- 编辑模式下的操作按钮 -->
        <div v-if="isEdit" class="action-footer">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="店铺不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Shop } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const shop = ref(null)
const formRef = ref(null)
const categoryTree = ref([])

const isEdit = computed(() => route.path.includes('/edit') || route.path.includes('/add'))
const isCreate = computed(() => route.path.includes('/add'))
const pageTitle = computed(() => {
  if (isCreate.value) return '新增店铺'
  if (isEdit.value) return '编辑店铺'
  return '店铺详情'
})

const form = reactive({
  shopName: '',
  shopLogo: '',
  storefrontImage: '',
  businessLicense: '',
  contactName: '',
  idCard: '',
  contactPhone: '',
  address: '',
  categoryId: null,
  category: '',
  floor: '',
  location: '',
  businessHours: '',
  longitude: '',
  latitude: '',
  sortOrder: 0,
  shopDesc: '',
  status: 1
})

const rules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入负责人姓名', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const goBack = () => {
  router.push('/shop/info')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadShop = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/shops/${id}`)
    console.log('店铺数据:', res, 'categoryId:', res?.categoryId, 'category:', res?.category)
    if (res) {
      shop.value = res
      if (isEdit.value) {
        Object.assign(form, res)
        // 确保categoryId正确赋值（后端可能返回数值，前端需要匹配）
        if (res.categoryId) {
          form.categoryId = Number(res.categoryId)
        } else if (res.category && categoryTree.value.length > 0) {
          // 如果categoryId为空但有分类名称，根据名称匹配ID
          const matchedCategory = findCategoryByName(categoryTree.value, res.category)
          if (matchedCategory) {
            form.categoryId = matchedCategory.id
            console.log('通过分类名称匹配到ID:', matchedCategory.id)
          }
        }
        console.log('表单categoryId:', form.categoryId)
      }
    } else {
      ElMessage.error('店铺不存在')
    }
  } catch (error) {
    console.error('加载店铺详情失败:', error)
    ElMessage.error('加载店铺详情失败')
  } finally {
    loading.value = false
  }
}

// 根据分类名称在树形结构中查找分类
const findCategoryByName = (categories, name) => {
  for (const cat of categories) {
    if (cat.name === name) {
      return cat
    }
    if (cat.children && cat.children.length > 0) {
      const found = findCategoryByName(cat.children, name)
      if (found) return found
    }
  }
  return null
}

const loadCategories = async () => {
  try {
    const res = await request.get('/api/shop-categories/tree')
    console.log('分类API原始返回:', res)
    // 确保返回的是数组
    if (Array.isArray(res)) {
      categoryTree.value = res
    } else if (res && Array.isArray(res.data)) {
      categoryTree.value = res.data
    } else {
      categoryTree.value = []
    }
    console.log('分类树数据:', categoryTree.value)
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const handleSubmit = async () => {
  if (formRef.value) {
    try {
      await formRef.value.validate()
    } catch {
      ElMessage.warning('请完善必填信息')
      return
    }
  }

  submitting.value = true
  try {
    const data = { ...form }
    
    if (isCreate.value) {
      await request.post('/api/shops', data)
      ElMessage.success('店铺创建成功')
    } else {
      await request.put('/api/shops', { id: route.params.id, ...data })
      ElMessage.success('店铺更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存店铺失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  if (route.params.id) {
    await loadShop()
  }
})
</script>

<style scoped lang="scss">
.shop-detail-page {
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

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

.info-item {
  margin-bottom: 16px;
  
  .info-label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  .info-value {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

.images-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  
  .image-item {
    background: #fafbfc;
    border: 1px solid #ebeef5;
    border-radius: 12px;
    padding: 16px;
    text-align: center;
    transition: all 0.3s ease;
    
    &:hover {
      border-color: #667eea;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
    }
    
    .info-label {
      display: block;
      margin-bottom: 12px;
      font-weight: 500;
      color: #606266;
    }
    
    .preview-image {
      width: 200px;
      height: 106px;  /* 宽横幅比例 1.875:1 */
      border-radius: 8px;
      cursor: pointer;
      object-fit: cover;
      border: 1px solid #e4e7ed;
      
      &.logo {
        width: 120px;
        height: 120px;
        border-radius: 12px;  /* 与小程序一致 */
      }
    }
    
    .no-image {
      width: 200px;
      height: 106px;  /* 门头照片比例 */
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f0f2f5;
      border-radius: 8px;
      color: #c0c4cc;
      font-size: 13px;
      margin: 0 auto;
      border: 1px dashed #dcdfe6;
      
      &.small {
        width: 120px;
        height: 120px;  /* Logo正方形 */
      }
    }
  }
}

.images-edit-section {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  
  .image-upload-item {
    .info-label {
      margin-bottom: 8px;
    }
  }
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.action-footer {
  margin-top: 16px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}
</style>
