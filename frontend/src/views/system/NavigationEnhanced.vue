<template>
  <div class="navigation-enhanced-container">
    <el-row :gutter="20">
      <!-- 左侧：树形结构 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>导航树形结构</span>
              <el-button type="primary" size="small" @click="handleAdd">
                <el-icon><Plus /></el-icon>
                新增导航
              </el-button>
            </div>
          </template>

          <el-tree
            :data="treeData"
            :props="treeProps"
            :expand-on-click-node="false"
            node-key="id"
            draggable
            @node-drop="handleDrop"
            default-expand-all
          >
            <template #default="{ node, data }">
              <div class="custom-tree-node">
                <div class="node-content">
                  <el-icon v-if="data.icon">
                    <component :is="data.icon" />
                  </el-icon>
                  <span class="node-label">{{ data.name }}</span>
                  <el-tag v-if="data.status === 0" type="info" size="small">禁用</el-tag>
                  <el-tag v-else type="success" size="small">启用</el-tag>
                </div>
                <div class="node-actions">
                  <el-button link type="primary" size="small" @click.stop="handleEdit(data)">
                    编辑
                  </el-button>
                  <el-button link type="success" size="small" @click.stop="handleAddChild(data)">
                    添加子级
                  </el-button>
                  <el-button link type="danger" size="small" @click.stop="handleDelete(data)">
                    删除
                  </el-button>
                </div>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 右侧：点击统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>点击统计分析</span>
              <el-button size="small" @click="loadStatistics">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <!-- 时间范围选择 -->
          <el-form :inline="true" style="margin-bottom: 20px;">
            <el-form-item label="统计时间">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                @change="loadStatistics"
                style="width: 280px;"
              />
            </el-form-item>
          </el-form>

          <!-- 热门导航排行 -->
          <div class="hot-navigation">
            <h4>热门导航 TOP 10</h4>
            <el-table :data="hotList" >
              <el-table-column label="排名" width="80" align="center" >
                <template #default="{ $index }">
                  <el-tag v-if="$index < 3" :type="$index === 0 ? 'danger' : $index === 1 ? 'warning' : 'success'">
                    {{ $index + 1 }}
                  </el-tag>
                  <span v-else>{{ $index + 1 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="导航名称" />
              <el-table-column prop="clickCount" label="点击次数" width="120" align="center" >
                <template #default="{ row }">
                  <el-tag type="danger">{{ row.clickCount }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="uv" label="独立访客" width="120" align="center" />
            </el-table>
          </div>

          <!-- 点击趋势图 -->
          <div class="chart-container" style="margin-top: 30px;">
            <div ref="trendChartRef" style="height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="上级导航">
          <el-tree-select
            v-model="form.parentId"
            :data="treeData"
            :props="treeProps"
            check-strictly
            placeholder="选择上级导航（不选则为顶级）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="导航名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入导航名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="图标名称，如：Menu" />
        </el-form-item>
        <el-form-item label="跳转类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="小程序页面" value="miniapp" />
            <el-option label="外部链接" value="webview" />
            <el-option label="无跳转" value="none" />
          </el-select>
        </el-form-item>
        <el-form-item label="跳转地址" v-if="form.type !== 'none'">
          <el-input v-model="form.url" placeholder="/pages/index/index https://..." />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const treeData = ref([])
const treeProps = {
  label: 'name',
  children: 'children'
}

const dateRange = ref([])
const hotList = ref([])
const trendChartRef = ref(null)
let trendChart = null

const dialogVisible = ref(false)
const dialogTitle = ref('新增导航')
const formRef = ref(null)

const form = reactive({
  id: null,
  parentId: null,
  name: '',
  icon: '',
  type: 'miniapp',
  url: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入导航名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择跳转类型', trigger: 'change' }]
}

// 加载树形数据
const loadTreeData = async () => {
  const res = await request({
    url: '/navigation/tree',
    method: 'get'
  })
  if (res.code === 200) {
    treeData.value = res.data
  }
}

// 拖拽排序
const handleDrop = async (draggingNode, dropNode, dropType) => {
  // 收集新的排序数据
  const sortData = collectSortData(treeData.value)
  
  const res = await request({
    url: '/navigation/batch-sort',
    method: 'post',
    data: sortData
  })
  
  if (res.code === 200) {
    ElMessage.success('排序保存成功')
    loadTreeData()
  }
}

// 收集排序数据
const collectSortData = (nodes, parentId = null) => {
  const result = []
  nodes.forEach((node, index) => {
    result.push({
      id: node.id,
      parentId: parentId,
      sortOrder: index
    })
    if (node.children && node.children.length > 0) {
      result.push(...collectSortData(node.children, node.id))
    }
  })
  return result
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增导航'
  resetForm()
  dialogVisible.value = true
}

// 添加子级
const handleAddChild = (data) => {
  dialogTitle.value = '新增子导航'
  resetForm()
  form.parentId = data.id
  dialogVisible.value = true
}

// 编辑
const handleEdit = (data) => {
  dialogTitle.value = '编辑导航'
  Object.assign(form, { ...data })
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    const url = form.id ? `/navigation/${form.id}` : '/navigation'
    const method = form.id ? 'put' : 'post'
    
    const res = await request({ url, method, data: form })
    if (res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      loadTreeData()
    }
  })
}

// 删除
const handleDelete = (data) => {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('请先删除子级导航')
    return
  }
  
  ElMessageBox.confirm('确定删除该导航吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request({
        url: `/navigation/${data.id}`,
        method: 'delete'
      })
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTreeData()
      }
    })
}

// 加载统计数据
const loadStatistics = async () => {
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }

  const res = await request({
    url: '/navigation/statistics',
    method: 'get',
    params
  })
  
  if (res.code === 200) {
    hotList.value = res.data.hotList || []
    renderTrendChart(res.data.trendData || [])
  }
}

// 渲染趋势图
const renderTrendChart = (trendData) => {
  if (!trendChartRef.value) return

  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  const option = {
    title: { text: '导航点击趋势' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['总点击量', '独立访客'] },
    xAxis: {
      type: 'category',
      data: trendData.map(item => item.date)
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '总点击量',
        type: 'line',
        data: trendData.map(item => item.pv),
        smooth: true
      },
      {
        name: '独立访客',
        type: 'line',
        data: trendData.map(item => item.uv),
        smooth: true
      }
    ]
  }

  trendChart.setOption(option)
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    parentId: null,
    name: '',
    icon: '',
    type: 'miniapp',
    url: '',
    sortOrder: 0,
    status: 1
  })
  formRef.value?.clearValidate()
}

onMounted(() => {
  loadTreeData()
  loadStatistics()
  
  // 设置默认时间范围为最近7天
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 7)
  dateRange.value = [start, end]
})
</script>

<style scoped>
.navigation-enhanced-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 0;
}

.node-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.node-label {
  font-size: 14px;
}

.node-actions {
  display: flex;
  gap: 5px;
}

.hot-navigation h4 {
  margin-bottom: 15px;
  color: #303133;
}

.chart-container {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
