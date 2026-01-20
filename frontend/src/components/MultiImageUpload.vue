<template>
  <div class="multi-image-upload">
    <div class="image-list">
      <draggable 
        v-model="imageList" 
        class="draggable-area"
        item-key="uid"
        @end="handleDragEnd"
      >
        <template #item="{ element, index }">
          <div class="image-item">
            <el-image
              :src="element.url"
              fit="cover"
              class="uploaded-image"
              :preview-src-list="imageList.map(img => img.url)"
              :initial-index="index"
            />
            <div class="image-actions">
              <el-icon class="action-icon" @click="handlePreview(index)">
                <ZoomIn />
              </el-icon>
              <el-icon class="action-icon" @click="handleRemove(index)">
                <Delete />
              </el-icon>
            </div>
            <div class="image-index">{{ index + 1 }}</div>
          </div>
        </template>
      </draggable>
      
      <el-upload
        v-if="imageList.length < maxCount"
        class="upload-box"
        :action="uploadUrl"
        :headers="uploadHeaders"
        :show-file-list="false"
        :before-upload="beforeUpload"
        :on-success="handleSuccess"
        :on-error="handleError"
        accept="image/*"
      >
        <div class="upload-trigger">
          <el-icon class="upload-icon"><Plus /></el-icon>
          <div class="upload-text">上传图片</div>
          <div class="upload-count">{{ imageList.length }}/{{ maxCount }}</div>
        </div>
      </el-upload>
    </div>
    
    <div v-if="tip" class="upload-tip">
      {{ tip }}
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete, ZoomIn } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'

const props = defineProps({
  modelValue: {
    type: [String, Array],
    default: () => []
  },
  maxCount: {
    type: Number,
    default: 5
  },
  maxSize: {
    type: Number,
    default: 2 * 1024 * 1024 // 2MB
  },
  placeholder: {
    type: String,
    default: '上传图片'
  },
  tip: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

// 上传配置
const uploadUrl = '/api/upload/image'  // 使用相对路径，由Vite代理转发
const uploadHeaders = ref({
  // 可以添加token等认证信息
})

// 图片列表
const imageList = ref([])

// 初始化图片列表
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    let urls = []
    // 支持数组或JSON字符串
    if (Array.isArray(newVal)) {
      urls = newVal
    } else if (typeof newVal === 'string') {
      try {
        urls = JSON.parse(newVal)
      } catch (e) {
        urls = []
      }
    }
    if (Array.isArray(urls)) {
      imageList.value = urls.map((url, index) => ({
        uid: Date.now() + index,
        url: url
      }))
    }
  } else {
    imageList.value = []
  }
}, { immediate: true })

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size < props.maxSize

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize / 1024 / 1024}MB！`)
    return false
  }
  return true
}

// 上传成功
const handleSuccess = (response) => {
  if (response.code === 200) {
    imageList.value.push({
      uid: Date.now(),
      url: response.data.url
    })
    updateValue()
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('上传失败，请重试')
}

// 预览图片
const handlePreview = (index) => {
  // el-image 组件已经处理了预览功能
}

// 删除图片
const handleRemove = (index) => {
  imageList.value.splice(index, 1)
  updateValue()
}

// 拖拽结束
const handleDragEnd = () => {
  updateValue()
}

// 更新值
const updateValue = () => {
  const urls = imageList.value.map(item => item.url)
  emit('update:modelValue', urls)
}
</script>

<style scoped>
.multi-image-upload {
  width: 100%;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.draggable-area {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-item {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  cursor: move;
  transition: all 0.3s ease;
}

.image-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
}

.uploaded-image {
  width: 100%;
  height: 100%;
}

.image-actions {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-item:hover .image-actions {
  opacity: 1;
}

.action-icon {
  font-size: 20px;
  color: #fff;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.action-icon:hover {
  transform: scale(1.2);
}

.image-index {
  position: absolute;
  top: 4px;
  left: 4px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.upload-box {
  width: 120px;
  height: 120px;
}

.upload-trigger {
  width: 120px;
  height: 120px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
}

.upload-trigger:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.upload-icon {
  font-size: 32px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.upload-count {
  font-size: 12px;
  color: #909399;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
