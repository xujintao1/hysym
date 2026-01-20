<template>
  <div class="specification-editor">
    <div class="spec-list">
      <div 
        v-for="(spec, index) in specList" 
        :key="index" 
        class="spec-item"
      >
        <div class="spec-header">
          <el-input
            v-model="spec.name"
            placeholder="规格名称（如：颜色、尺码）"
            class="spec-name-input"
            @input="updateValue"
          />
          <el-button 
            type="danger" 
            size="small" 
            icon="Delete"
            @click="removeSpec(index)"
          >
            删除规格
          </el-button>
        </div>
        
        <div class="spec-values">
          <el-tag
            v-for="(value, vIndex) in spec.values"
            :key="vIndex"
            closable
            @close="removeValue(index, vIndex)"
            class="spec-value-tag"
          >
            {{ value }}
          </el-tag>
          
          <el-input
            v-if="spec.inputVisible"
            ref="valueInput"
            v-model="spec.inputValue"
            class="value-input"
            size="small"
            @keyup.enter="confirmValue(index)"
            @blur="confirmValue(index)"
          />
          
          <el-button
            v-else
            size="small"
            @click="showValueInput(index)"
          >
            + 添加值
          </el-button>
        </div>
      </div>
    </div>
    
    <el-button 
      type="primary" 
      plain 
      icon="Plus"
      @click="addSpec"
      class="add-spec-btn"
    >
      添加规格项
    </el-button>
    
    <div v-if="tip" class="editor-tip">
      {{ tip }}
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  tip: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

// 规格列表
const specList = ref([])
const valueInput = ref(null)

// 初始化规格列表
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    try {
      const specs = JSON.parse(newVal)
      if (Array.isArray(specs)) {
        specList.value = specs.map(spec => ({
          name: spec.name || '',
          values: Array.isArray(spec.values) ? spec.values : [],
          inputVisible: false,
          inputValue: ''
        }))
      }
    } catch (e) {
      specList.value = []
    }
  } else {
    specList.value = []
  }
}, { immediate: true })

// 添加规格项
const addSpec = () => {
  specList.value.push({
    name: '',
    values: [],
    inputVisible: false,
    inputValue: ''
  })
  updateValue()
}

// 删除规格项
const removeSpec = (index) => {
  specList.value.splice(index, 1)
  updateValue()
}

// 显示值输入框
const showValueInput = (index) => {
  specList.value[index].inputVisible = true
  nextTick(() => {
    if (valueInput.value && valueInput.value[0]) {
      valueInput.value[0].focus()
    }
  })
}

// 确认添加值
const confirmValue = (index) => {
  const spec = specList.value[index]
  const value = spec.inputValue.trim()
  
  if (value) {
    if (spec.values.includes(value)) {
      ElMessage.warning('该值已存在')
    } else {
      spec.values.push(value)
      updateValue()
    }
  }
  
  spec.inputVisible = false
  spec.inputValue = ''
}

// 删除值
const removeValue = (specIndex, valueIndex) => {
  specList.value[specIndex].values.splice(valueIndex, 1)
  updateValue()
}

// 更新值
const updateValue = () => {
  const specs = specList.value
    .filter(spec => spec.name.trim())
    .map(spec => ({
      name: spec.name.trim(),
      values: spec.values.filter(v => v)
    }))
    .filter(spec => spec.values.length > 0)
  
  emit('update:modelValue', specs.length > 0 ? JSON.stringify(specs) : '')
}
</script>

<style scoped>
.specification-editor {
  width: 100%;
}

.spec-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.spec-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  background: #fafafa;
}

.spec-header {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 12px;
}

.spec-name-input {
  flex: 1;
}

.spec-values {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-height: 32px;
}

.spec-value-tag {
  margin: 0;
}

.value-input {
  width: 120px;
}

.add-spec-btn {
  margin-top: 16px;
  width: 100%;
}

.editor-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
