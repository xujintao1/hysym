<template>
  <div class="category-edit-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Folder /></el-icon>
        <h2 class="page-title">{{ isEdit ? '编辑分类' : '新增分类' }}</h2>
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
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>

        <el-form-item label="上级分类" prop="parentId">
          <el-cascader
            v-model="form.parentPath"
            :options="categoryTree"
            :props="{
              value: 'id',
              label: 'name',
              children: 'children',
              checkStrictly: true,
              emitPath: true
            }"
            placeholder="请选择上级分类（不选则为一级分类）"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="分类图标" prop="icon">
          <ImageUpload v-model="form.icon" tip="建议尺寸: 64x64px, 支持png/svg格式" />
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
        {{ isEdit ? '保存修改' : '创建分类' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Folder } from '@element-plus/icons-vue'
import { getCategoryTree, getCategoryById, createCategory, updateCategory } from '@/api/category'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const categoryTree = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null,
  name: '',
  parentId: null,
  parentPath: [],
  icon: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 返回列表
const goBack = () => {
  router.push('/product/category')
}

// 加载分类树
const loadCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res || []
  } catch (error) {
    console.error('加载分类树失败:', error)
  }
}

// 加载分类详情
const loadCategory = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getCategoryById(id)
    if (res) {
      form.id = res.id
      form.name = res.name
      form.parentId = res.parentId
      form.icon = res.icon || ''
      form.sortOrder = res.sortOrder || 0
      form.status = res.status
      
      // 设置父级路径
      if (res.parentId) {
        form.parentPath = findCategoryPath(categoryTree.value, res.parentId)
      }
    } else {
      ElMessage.error('分类不存在')
      goBack()
    }
  } catch (error) {
    console.error('加载分类详情失败:', error)
    ElMessage.error('加载分类详情失败')
  } finally {
    loading.value = false
  }
}

// 查找分类路径
const findCategoryPath = (tree, targetId, path = []) => {
  for (const node of tree) {
    const currentPath = [...path, node.id]
    if (node.id === targetId) {
      return currentPath
    }
    if (node.children && node.children.length > 0) {
      const result = findCategoryPath(node.children, targetId, currentPath)
      if (result.length > 0) {
        return result
      }
    }
  }
  return []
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
    // 获取父级ID
    const parentId = form.parentPath && form.parentPath.length > 0 
      ? form.parentPath[form.parentPath.length - 1] 
      : null
    
    const data = {
      name: form.name,
      parentId: parentId,
      icon: form.icon,
      sortOrder: form.sortOrder,
      status: form.status
    }
    
    if (isEdit.value) {
      // 更新时需要包含id
      await updateCategory({ id: form.id, ...data })
      ElMessage.success('分类更新成功')
    } else {
      await createCategory(data)
      ElMessage.success('分类创建成功')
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
  await loadCategoryTree()
  if (isEdit.value) {
    await loadCategory()
  } else {
    // 新增模式：检查是否有父级ID参数
    const parentId = route.query.parentId
    if (parentId) {
      form.parentPath = findCategoryPath(categoryTree.value, parseInt(parentId))
    }
  }
})
</script>

<style scoped lang="scss">
.category-edit-page {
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
