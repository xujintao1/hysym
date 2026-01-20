<template>
  <div class="brand-edit-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Edit /></el-icon>
        <h2 class="page-title">{{ isEdit ? '编辑品牌' : '新增品牌' }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <el-card class="main-card" shadow="never" v-loading="loading">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px;"
      >
        <el-form-item label="品牌名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入品牌名称" />
        </el-form-item>

        <el-form-item label="品牌Logo" prop="logo">
          <ImageUpload v-model="form.logo" tip="建议尺寸: 200x200px, 支持jpg/png格式, 不超2MB" />
        </el-form-item>

        <el-form-item label="品牌描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入品牌描述"
          />
        </el-form-item>

        <el-form-item label="排序值" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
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
    </el-card>

    <!-- 底部操作按钮 -->
    <div class="action-footer">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEdit ? '保存修改' : '创建品牌' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Edit } from '@element-plus/icons-vue'
import { getBrandById, createBrand, updateBrand } from '@/api/brand'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null,
  name: '',
  logo: '',
  description: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入品牌名称', trigger: 'blur' }
  ]
}

// 返回列表
const goBack = () => {
  router.push('/product/brand')
}

// 加载品牌详情
const loadBrand = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getBrandById(id)
    if (res) {
      Object.assign(form, res)
    } else {
      ElMessage.error('品牌不存在')
      goBack()
    }
  } catch (error) {
    console.error('加载品牌详情失败:', error)
    ElMessage.error('加载品牌详情失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      if (isEdit.value) {
        await updateBrand(form.id, form)
        ElMessage.success('品牌更新成功')
      } else {
        await createBrand(form)
        ElMessage.success('品牌创建成功')
      }
      goBack()
    } catch (error) {
      console.error('保存品牌失败:', error)
      ElMessage.error('保存失败')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  if (isEdit.value) {
    loadBrand()
  }
})
</script>

<style scoped lang="scss">
.brand-edit-page {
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

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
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

.main-card {
  border-radius: 12px;
  padding: 20px;
}
</style>
