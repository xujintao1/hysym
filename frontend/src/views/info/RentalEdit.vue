<template>
  <div class="rental-edit-container">
    <div class="page-header">
      <div class="header-left">
        <h2>{{ isEdit ? '编辑招租' : '发布招租' }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
      </div>
    </div>

    <el-card v-loading="loading" shadow="never" class="form-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="类型" prop="rentalType">
              <el-select v-model="form.rentalType" placeholder="请选择类型" style="width: 100%">
                <el-option label="商铺" value="商铺" />
                <el-option label="柜台" value="柜台" />
                <el-option label="仓库" value="仓库" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼层">
              <el-input v-model="form.floor" placeholder="如：1楼、B1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面积(㎡)">
              <el-input-number v-model="form.area" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租金">
              <el-input v-model="form.price" placeholder="租金金额">
                <template #append>
                  <el-select v-model="form.priceUnit" style="width: 80px">
                    <el-option label="月" value="月" />
                    <el-option label="年" value="年" />
                  </el-select>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="具体位置">
          <el-input v-model="form.address" placeholder="请输入具体位置" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="配套设施">
          <el-input v-model="form.facilities" placeholder="如：水电、空调、网络等" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入详细描述" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload :file-list="imageList" action="/api/upload/image" list-type="picture-card" :limit="6" :headers="uploadHeaders" :before-upload="beforeUpload" :on-success="handleUploadSuccess" :on-remove="handleUploadRemove" accept="image/*">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
          <span class="form-tip">数值越大越靠前</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">{{ isEdit ? '保存' : '发布' }}</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const imageList = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null, title: '', rentalType: '商铺', floor: '', area: null,
  price: '', priceUnit: '月', address: '', contactName: '', contactPhone: '',
  facilities: '', description: '', images: '', sortOrder: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  rentalType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const loadDetail = async () => {
  if (!route.params.id) return
  loading.value = true
  try {
    const res = await request.get(`/api/admin/rental/${route.params.id}`)
    Object.assign(form, res)
    if (res.images) {
      try {
        const imgs = JSON.parse(res.images)
        imageList.value = imgs.map((url, i) => ({ name: `img_${i}`, url }))
      } catch { imageList.value = [] }
    }
  } catch { ElMessage.error('加载详情失败') }
  finally { loading.value = false }
}

const goBack = () => router.push('/info/rental')

// 上传请求头
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response, file, fileList) => {
  console.log('✅ 上传成功回调:', response, file, fileList)
  if (response.code === 200) {
    // ✅ 上传成功后手动添加到列表
    imageList.value = fileList
    updateImages()
  }
}

const handleUploadRemove = (file, fileList) => {
  console.log('🗑️ 删除图片回调:', file, fileList)
  imageList.value = fileList
  updateImages()
}

const updateImages = () => {
  console.log('📦 当前imageList:', imageList.value)
  const urls = imageList.value.map(item => {
    // ✅ 修复：优先从response获取服务器返回的URL，避免使用blob临时URL
    if (item.response?.data?.url) return item.response.data.url  // 新上传的，从响应获取
    if (item.url && !item.url.startsWith('blob:')) return item.url  // 已有的，但排除blob
    console.warn('⚠️ 无法获取有效URL:', item)
    return null
  })
  form.images = JSON.stringify(urls.filter(Boolean))
  console.log('📸 [编辑页] 更新图片列表:', form.images)
}

const handleSubmit = async () => {
  await formRef.value.validate()
  updateImages()
  
  console.log('📤 提交的表单数据:', form)
  console.log('🖼️ 提交的images字段:', form.images)
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await request.put(`/api/admin/rental/${form.id}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/api/admin/rental', form)
      ElMessage.success('发布成功')
    }
    router.push('/info/rental')
  } catch { ElMessage.error('操作失败') }
  finally { submitting.value = false }
}

onMounted(() => loadDetail())
</script>

<style scoped>
.rental-edit-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: none;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.form-card {
  border-radius: 12px;
  border: none;
  box-shadow: none;
}

.form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
