<template>
  <div class="image-upload" :style="containerStyle">
    <el-upload
      :action="uploadUrl"
      :headers="uploadHeaders"
      :show-file-list="false"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      :disabled="disabled"
      accept="image/*"
    >
      <div v-if="imageUrl" class="image-preview" :style="previewStyle">
        <el-image
          :src="imageUrl"
          fit="cover"
          style="width: 100%; height: 100%"
          :preview-src-list="[imageUrl]"
        />
        <div class="image-overlay">
          <el-icon class="icon-view" @click.stop="handlePreview">
            <ZoomIn />
          </el-icon>
          <el-icon class="icon-delete" @click.stop="handleRemove">
            <Delete />
          </el-icon>
        </div>
      </div>
      <div v-else class="upload-placeholder" :style="previewStyle">
        <el-icon class="upload-icon">
          <Plus />
        </el-icon>
        <div class="upload-text">{{ placeholder }}</div>
      </div>
    </el-upload>
    <div v-if="tip" class="upload-tip">{{ tip }}</div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, ZoomIn, Delete } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  },
  placeholder: {
    type: String,
    default: '上传图片'
  },
  tip: {
    type: String,
    default: ''
  },
  maxSize: {
    type: Number,
    default: 2 // MB
  },
  // 图片预览宽度
  width: {
    type: [Number, String],
    default: 148
  },
  // 图片预览高度
  height: {
    type: [Number, String],
    default: 148
  }
})

const emit = defineEmits(['update:modelValue'])

const imageUrl = ref(props.modelValue)
const uploadUrl = ref('/api/upload/image') // 图片上传接口
const uploadHeaders = ref({
  // 可以添加token等认证信息
})

// 计算样式
const getSize = (val) => typeof val === 'number' ? `${val}px` : val
const containerStyle = computed(() => ({
  '--upload-width': getSize(props.width),
  '--upload-height': getSize(props.height)
}))
const previewStyle = computed(() => ({
  width: getSize(props.width),
  height: getSize(props.height)
}))

watch(() => props.modelValue, (newVal) => {
  imageUrl.value = newVal
})

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < props.maxSize

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB!`)
    return false
  }
  return true
}

// 上传成功
const handleSuccess = (response) => {
  if (response.code === 200) {
    imageUrl.value = response.data.url
    emit('update:modelValue', response.data.url)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleError = () => {
  ElMessage.error('上传失败,请重试')
}

// 预览图片
const handlePreview = () => {
  // Element Plus的el-image组件已经支持预览
}

// 删除图片
const handleRemove = () => {
  imageUrl.value = ''
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

:deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  width: var(--upload-width, 148px);
  height: var(--upload-height, 148px);
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.el-upload:hover) {
  border-color: #409eff;
}

.image-preview {
  position: relative;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.icon-view,
.icon-delete {
  font-size: 20px;
  color: #fff;
  cursor: pointer;
  transition: transform 0.3s;
}

.icon-view:hover,
.icon-delete:hover {
  transform: scale(1.2);
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #8c939d;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
  line-height: 1.5;
}
</style>
