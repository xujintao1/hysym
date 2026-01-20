<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'

// 全局给所有el-table添加border类（启用列宽拖拽）
onMounted(() => {
  // 使用MutationObserver监听DOM变化
  const observer = new MutationObserver(() => {
    document.querySelectorAll('.el-table:not(.el-table--border)').forEach(table => {
      table.classList.add('el-table--border')
    })
  })
  
  observer.observe(document.body, {
    childList: true,
    subtree: true
  })
  
  // 初始化时也执行一次
  document.querySelectorAll('.el-table:not(.el-table--border)').forEach(table => {
    table.classList.add('el-table--border')
  })
})
</script>

<style>
@import './styles/variables.css';
@import './styles/common.css';

/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  overflow: hidden;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  height: 100%;
  background: var(--bg-color);
}

/* Element Plus 全局样式优化 */
.el-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.el-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.el-button {
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s;
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #5568d3 0%, #6a3f8f 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th {
  background: #fafafa;
  color: #333;
  font-weight: 600;
}

/* 分页组件全局居中样式 */
.el-pagination {
  margin-top: 20px;
  justify-content: center !important;
  display: flex !important;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 10px 0;
}

.el-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #d9d9d9;
  border-radius: 4px;
  transition: all 0.3s;
}

::-webkit-scrollbar-thumb:hover {
  background: #bfbfbf;
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in {
  animation: fadeIn 0.5s ease-out;
}
</style>
