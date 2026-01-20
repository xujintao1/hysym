<template>
  <div class="tags-view-container">
    <div class="tags-view-wrapper">
      <router-link
        v-for="tag in visitedViews"
        :key="tag.path"
        :to="{ path: tag.path, query: tag.query }"
        :class="['tags-view-item', { active: isActive(tag) }]"
        @click.middle="!isAffix(tag) && closeSelectedTag(tag)"
        @contextmenu.prevent="openContextMenu(tag, $event)"
      >
        <span class="tag-title">{{ tag.meta?.title || tag.name }}</span>
        <el-icon
          v-if="!isAffix(tag)"
          class="tag-close"
          @click.prevent.stop="closeSelectedTag(tag)"
        >
          <Close />
        </el-icon>
      </router-link>
    </div>
    
    <!-- 右侧操作下拉菜单 -->
    <el-dropdown class="tags-dropdown" @command="handleDropdownCommand">
      <el-button type="primary" size="small">
        <el-icon><ArrowDown /></el-icon>
      </el-button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="refresh">
            <el-icon><Refresh /></el-icon>
            刷新当前
          </el-dropdown-item>
          <el-dropdown-item command="closeCurrent" divided>
            <el-icon><Close /></el-icon>
            关闭当前
          </el-dropdown-item>
          <el-dropdown-item command="closeOthers">
            <el-icon><CircleClose /></el-icon>
            关闭其他
          </el-dropdown-item>
          <el-dropdown-item command="closeLeft">
            <el-icon><Back /></el-icon>
            关闭左侧
          </el-dropdown-item>
          <el-dropdown-item command="closeRight">
            <el-icon><Right /></el-icon>
            关闭右侧
          </el-dropdown-item>
          <el-dropdown-item command="closeAll" divided>
            <el-icon><FolderDelete /></el-icon>
            关闭全部
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
    
    <!-- 右键菜单 -->
    <ul
      v-show="contextMenuVisible"
      :style="{ left: contextMenuLeft + 'px', top: contextMenuTop + 'px' }"
      class="context-menu"
    >
      <li @click="refreshSelectedTag(selectedTag)">
        <el-icon><Refresh /></el-icon>
        刷新页面
      </li>
      <li v-if="!isAffix(selectedTag)" @click="closeSelectedTag(selectedTag)">
        <el-icon><Close /></el-icon>
        关闭当前
      </li>
      <li @click="closeOthersTags">
        <el-icon><CircleClose /></el-icon>
        关闭其他
      </li>
      <li @click="closeLeftTags">
        <el-icon><Back /></el-icon>
        关闭左侧
      </li>
      <li @click="closeRightTags">
        <el-icon><Right /></el-icon>
        关闭右侧
      </li>
      <li @click="closeAllTags">
        <el-icon><FolderDelete /></el-icon>
        关闭全部
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Close, Refresh, CircleClose, Back, Right, FolderDelete, ArrowDown } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// 已访问的标签页
const visitedViews = ref([])

// 右键菜单
const contextMenuVisible = ref(false)
const contextMenuLeft = ref(0)
const contextMenuTop = ref(0)
const selectedTag = ref({})

// 固定的首页标签
const affixTags = [
  { path: '/dashboard', name: 'Dashboard', meta: { title: '数据概览', affix: true } }
]

// 判断是否为当前激活的标签
const isActive = (tag) => {
  return tag.path === route.path
}

// 判断是否为固定标签
const isAffix = (tag) => {
  return tag.meta?.affix
}

// 添加标签
const addTag = () => {
  const { name, path, meta, query } = route
  if (path && path !== '/login' && path !== '/404') {
    // 检查是否已存在
    const exists = visitedViews.value.some(v => v.path === path)
    if (!exists) {
      visitedViews.value.push({
        name,
        path,
        meta: { ...meta },
        query
      })
      saveTagsToStorage()
    }
  }
}

// 关闭选中的标签
const closeSelectedTag = (tag) => {
  const index = visitedViews.value.findIndex(v => v.path === tag.path)
  if (index > -1) {
    visitedViews.value.splice(index, 1)
    saveTagsToStorage()
    
    // 如果关闭的是当前页面，则跳转到最后一个标签
    if (isActive(tag)) {
      toLastView()
    }
  }
}

// 刷新选中的标签
const refreshSelectedTag = (tag) => {
  contextMenuVisible.value = false
  router.go(0)
}

// 关闭其他标签
const closeOthersTags = () => {
  contextMenuVisible.value = false
  visitedViews.value = visitedViews.value.filter(
    v => v.path === selectedTag.value.path || isAffix(v)
  )
  saveTagsToStorage()
  
  // 跳转到选中的标签
  if (selectedTag.value.path !== route.path) {
    router.push(selectedTag.value.path)
  }
}

// 关闭左侧标签
const closeLeftTags = () => {
  contextMenuVisible.value = false
  const index = visitedViews.value.findIndex(v => v.path === selectedTag.value.path)
  if (index > -1) {
    visitedViews.value = visitedViews.value.filter(
      (v, i) => i >= index || isAffix(v)
    )
    saveTagsToStorage()
  }
  
  // 如果当前页面被关闭，跳转到选中的标签
  if (!visitedViews.value.some(v => v.path === route.path)) {
    router.push(selectedTag.value.path)
  }
}

// 关闭右侧标签
const closeRightTags = () => {
  contextMenuVisible.value = false
  const index = visitedViews.value.findIndex(v => v.path === selectedTag.value.path)
  if (index > -1) {
    visitedViews.value = visitedViews.value.filter(
      (v, i) => i <= index || isAffix(v)
    )
    saveTagsToStorage()
  }
  
  // 如果当前页面被关闭，跳转到选中的标签
  if (!visitedViews.value.some(v => v.path === route.path)) {
    router.push(selectedTag.value.path)
  }
}

// 关闭全部标签
const closeAllTags = () => {
  contextMenuVisible.value = false
  visitedViews.value = visitedViews.value.filter(v => isAffix(v))
  saveTagsToStorage()
  toLastView()
}

// 处理下拉菜单命令
const handleDropdownCommand = (command) => {
  // 设置当前路由为选中的标签
  const currentTag = visitedViews.value.find(v => v.path === route.path)
  if (currentTag) {
    selectedTag.value = currentTag
  }
  
  switch (command) {
    case 'refresh':
      router.go(0)
      break
    case 'closeCurrent':
      if (currentTag && !isAffix(currentTag)) {
        closeSelectedTag(currentTag)
      }
      break
    case 'closeOthers':
      closeOthersTags()
      break
    case 'closeLeft':
      closeLeftTags()
      break
    case 'closeRight':
      closeRightTags()
      break
    case 'closeAll':
      closeAllTags()
      break
  }
}

// 跳转到最后一个标签
const toLastView = () => {
  const latestView = visitedViews.value[visitedViews.value.length - 1]
  if (latestView) {
    router.push(latestView.path)
  } else {
    router.push('/dashboard')
  }
}

// 打开右键菜单
const openContextMenu = (tag, e) => {
  selectedTag.value = tag
  contextMenuLeft.value = e.clientX
  contextMenuTop.value = e.clientY
  contextMenuVisible.value = true
}

// 关闭右键菜单
const closeContextMenu = () => {
  contextMenuVisible.value = false
}

// 保存标签到本地存储
const saveTagsToStorage = () => {
  const tagsToSave = visitedViews.value.filter(v => !isAffix(v))
  localStorage.setItem('tagsView', JSON.stringify(tagsToSave))
}

// 从本地存储加载标签
const loadTagsFromStorage = () => {
  const saved = localStorage.getItem('tagsView')
  if (saved) {
    try {
      const tags = JSON.parse(saved)
      visitedViews.value = [...affixTags, ...tags]
    } catch (e) {
      visitedViews.value = [...affixTags]
    }
  } else {
    visitedViews.value = [...affixTags]
  }
}

// 监听路由变化
watch(
  () => route.path,
  () => {
    addTag()
  },
  { immediate: true }
)

// 点击其他地方关闭右键菜单
onMounted(() => {
  loadTagsFromStorage()
  document.addEventListener('click', closeContextMenu)
})
</script>

<style scoped>
.tags-view-container {
  height: 34px;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  position: relative;
  display: flex;
  align-items: center;
}

.tags-view-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 12px;
  overflow-x: auto;
  white-space: nowrap;
}

.tags-dropdown {
  margin-right: 12px;
}

.tags-view-wrapper::-webkit-scrollbar {
  height: 4px;
}

.tags-view-wrapper::-webkit-scrollbar-thumb {
  background: #d9d9d9;
  border-radius: 2px;
}

.tags-view-item {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 10px;
  margin-right: 6px;
  font-size: 12px;
  color: #666;
  background: #f5f7fa;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s;
}

.tags-view-item:hover {
  background: #e6f7ff;
  border-color: #91d5ff;
  color: #1890ff;
}

.tags-view-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: #fff;
}

.tags-view-item.active .tag-close {
  color: rgba(255, 255, 255, 0.8);
}

.tags-view-item.active .tag-close:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
}

.tag-title {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tag-close {
  margin-left: 6px;
  font-size: 12px;
  border-radius: 50%;
  padding: 2px;
  transition: all 0.2s;
}

.tag-close:hover {
  background: rgba(0, 0, 0, 0.1);
}

/* 右键菜单 */
.context-menu {
  position: fixed;
  z-index: 3000;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 6px 0;
  margin: 0;
  list-style: none;
  min-width: 140px;
}

.context-menu li {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s;
}

.context-menu li:hover {
  background: #f5f7fa;
  color: #667eea;
}

.context-menu li .el-icon {
  margin-right: 8px;
  font-size: 14px;
}
</style>
