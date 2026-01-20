<template>
  <div class="page-header">
    <div class="header-left">
      <el-icon v-if="icon" class="title-icon" :size="22">
        <component :is="icon" />
      </el-icon>
      <h2 class="page-title">{{ title }}</h2>
    </div>
    <div class="header-right">
      <slot name="actions">
        <el-button @click="handleBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </slot>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Back } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  icon: {
    type: Object,
    default: null
  },
  backPath: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['back'])
const router = useRouter()

const handleBack = () => {
  if (props.backPath) {
    router.push(props.backPath)
  } else {
    router.back()
  }
  emit('back')
}
</script>

<style scoped>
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

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
