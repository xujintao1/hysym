<template>
  <div class="module-stats-card" :class="`type-${type}`">
    <div class="card-icon">
      <slot name="icon">{{ icon }}</slot>
    </div>
    <div class="card-content">
      <div class="card-title">{{ title }}</div>
      <div class="card-value">{{ value }}</div>
      <div class="card-desc" v-if="desc">{{ desc }}</div>
    </div>
    <div class="card-action" v-if="actionText" @click="handleClick">
      <span>{{ actionText }}</span>
      <el-icon><ArrowRight /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { ArrowRight } from '@element-plus/icons-vue'

defineProps({
  type: {
    type: String,
    default: 'default' // navigation, points, refund, logistics
  },
  icon: {
    type: String,
    default: '📊'
  },
  title: {
    type: String,
    required: true
  },
  value: {
    type: [String, Number],
    required: true
  },
  desc: {
    type: String,
    default: ''
  },
  actionText: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['click'])

const handleClick = () => {
  emit('click')
}
</script>

<style scoped lang="scss">
.module-stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  cursor: pointer;
  position: relative;
  overflow: hidden;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  }

  // 背景渐变
  &::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 100px;
    height: 100px;
    border-radius: 50%;
    opacity: 0.1;
    transition: all 0.3s;
  }

  &.type-navigation::before {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  &.type-points::before {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }

  &.type-refund::before {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  }

  &.type-logistics::before {
    background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  }

  &:hover::before {
    transform: scale(1.2);
    opacity: 0.15;
  }
}

.card-icon {
  font-size: 40px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  flex-shrink: 0;

  .type-navigation & {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  .type-points & {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }

  .type-refund & {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  }

  .type-logistics & {
    background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  }
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.card-desc {
  font-size: 12px;
  color: #909399;
}

.card-action {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #409EFF;
  font-size: 14px;
  flex-shrink: 0;

  &:hover {
    color: #66B1FF;
  }
}
</style>
