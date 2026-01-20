<template>
  <div class="icon-uploader">
    <el-upload
      class="icon-upload"
      :action="uploadUrl"
      :show-file-list="false"
      :on-success="handleSuccess"
      :before-upload="beforeUpload"
      :headers="uploadHeaders"
      drag
    >
      <div v-if="imageUrl" class="icon-preview">
        <img :src="imageUrl" alt="icon" />
        <div class="icon-preview-cover">
          <el-icon><Edit /></el-icon>
          <span>更换图标</span>
        </div>
      </div>
      <div v-else class="icon-upload-placeholder">
        <el-icon class="icon-upload-icon"><Upload /></el-icon>
        <div class="el-upload__text">
          拖拽图标到这里或<em>点击上传</em>
        </div>
        <div class="el-upload__tip">
          支持SVG/PNG格式，大小不超过500KB
        </div>
      </div>
    </el-upload>

    <!-- 或从图标库选择 -->
    <el-divider>或</el-divider>
    
    <el-button type="primary" plain @click="showIconLibrary">
      <el-icon><Folder /></el-icon>
      从图标库选择
    </el-button>

    <!-- 图标库对话框 -->
    <el-dialog
      v-model="iconLibraryVisible"
      title="图标库"
      width="800px"
    >
      <div class="icon-library">
        <el-row :gutter="10">
          <el-col
            v-for="icon in iconLibrary"
            :key="icon.id"
            :span="3"
          >
            <div
              class="icon-item"
              :class="{ active: selectedIcon === icon.url }"
              @click="selectIcon(icon.url)"
            >
              <img :src="icon.url" :alt="icon.name" />
              <div class="icon-name">{{ icon.name }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <el-button @click="iconLibraryVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSelectIcon">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Edit, Folder } from '@element-plus/icons-vue'
import { uploadIcon, getIconLibrary } from '@/api/navigation'

// Props
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

// Emits
const emit = defineEmits(['update:modelValue'])

// Reactive Data
const imageUrl = ref(props.modelValue)
const iconLibraryVisible = ref(false)
const iconLibrary = ref([])
const selectedIcon = ref('')

// Computed
const uploadUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL + '/api/navigation/upload-icon'
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    Authorization: `Bearer ${token}`
  }
})

// Methods
const beforeUpload = (file) => {
  const isImage = file.type === 'image/svg+xml' || file.type === 'image/png'
  const isLt500K = file.size / 1024 < 500

  if (!isImage) {
    ElMessage.error('只能上传 SVG/PNG 格式的图标！')
    return false
  }
  if (!isLt500K) {
    ElMessage.error('图标大小不能超过 500KB！')
    return false
  }
  return true
}

const handleSuccess = (response) => {
  if (response.code === 200) {
    imageUrl.value = response.data.url
    emit('update:modelValue', response.data.url)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const showIconLibrary = async () => {
  try {
    const response = await getIconLibrary()
    iconLibrary.value = response.data || []
    selectedIcon.value = imageUrl.value
    iconLibraryVisible.value = true
  } catch (error) {
    ElMessage.error('加载图标库失败')
  }
}

const selectIcon = (url) => {
  selectedIcon.value = url
}

const confirmSelectIcon = () => {
  if (selectedIcon.value) {
    imageUrl.value = selectedIcon.value
    emit('update:modelValue', selectedIcon.value)
    iconLibraryVisible.value = false
    ElMessage.success('选择成功')
  }
}
</script>

<style scoped>
.icon-uploader {
  width: 100%;
}

.icon-upload {
  width: 100%;
}

:deep(.el-upload) {
  width: 100%;
}

:deep(.el-upload-dragger) {
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-preview {
  position: relative;
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-preview img {
  max-width: 120px;
  max-height: 120px;
}

.icon-preview-cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
}

.icon-preview:hover .icon-preview-cover {
  opacity: 1;
}

.icon-preview-cover .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.icon-upload-placeholder {
  text-align: center;
}

.icon-upload-icon {
  font-size: 48px;
  color: #8c939d;
  margin-bottom: 16px;
}

.el-upload__text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.el-upload__text em {
  color: #409EFF;
  font-style: normal;
}

.el-upload__tip {
  font-size: 12px;
  color: #909399;
}

.el-divider {
  margin: 20px 0;
}

/* 图标库 */
.icon-library {
  max-height: 400px;
  overflow-y: auto;
}

.icon-item {
  padding: 10px;
  border: 2px solid #DCDFE6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 10px;
  text-align: center;
}

.icon-item:hover {
  border-color: #409EFF;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.icon-item.active {
  border-color: #409EFF;
  background: #ecf5ff;
}

.icon-item img {
  width: 40px;
  height: 40px;
  display: block;
  margin: 0 auto 8px;
}

.icon-name {
  font-size: 12px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
