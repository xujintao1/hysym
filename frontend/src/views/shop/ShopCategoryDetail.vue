<template>
  <div class="category-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Folder /></el-icon>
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
        <el-col :span="16">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">分类信息</span>
            </template>
            
            <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
              <el-form-item label="分类名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入分类名称" />
              </el-form-item>

              <el-form-item label="上级分类">
                <el-tree-select
                  v-model="form.parentId"
                  :data="parentOptions"
                  :props="{ label: 'name', value: 'id', children: 'children' }"
                  placeholder="选择上级分类（不选则为一级分类）"
                  clearable
                  check-strictly
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item label="分类图标">
                <el-input v-model="form.icon" placeholder="输入Emoji图标">
                  <template #append>
                    <span style="font-size: 20px;">{{ form.icon || '📁' }}</span>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="排序">
                <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
              </el-form-item>

              <el-form-item label="分类描述">
                <el-input v-model="form.description" type="textarea" :rows="3" placeholder="分类描述（选填）" />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">状态设置</span>
            </template>
            
            <el-form :model="form" label-width="80px">
              <el-form-item label="启用状态">
                <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>

      <div class="action-footer">
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Folder } from '@element-plus/icons-vue'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const parentOptions = ref([])

const isCreate = computed(() => !route.params.id)
const pageTitle = computed(() => isCreate.value ? '新增分类' : '编辑分类')

const form = reactive({
  name: '',
  parentId: null,
  icon: '',
  sortOrder: 0,
  description: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const goBack = () => {
  router.push('/shop/category')
}

const loadCategory = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/shop-categories/${id}`)
    if (res) {
      Object.assign(form, res)
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.error('加载分类失败')
  } finally {
    loading.value = false
  }
}

const loadParentOptions = async () => {
  try {
    const res = await request.get('/api/shop-categories/tree')
    parentOptions.value = res || []
  } catch (error) {
    console.error('加载上级分类失败:', error)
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
      await request.post('/api/shop-categories', data)
      ElMessage.success('分类创建成功')
    } else {
      await request.put('/api/shop-categories', { id: route.params.id, ...data })
      ElMessage.success('分类更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存分类失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadParentOptions()
  if (route.params.id) {
    await loadCategory()
  }
  // 处理添加子分类的parentId
  if (route.query.parentId) {
    form.parentId = parseInt(route.query.parentId)
  }
})
</script>

<style scoped lang="scss">
.category-detail-page {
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

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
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
