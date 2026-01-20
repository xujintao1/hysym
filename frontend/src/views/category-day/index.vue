<template>
  <div class="category-day-container">
    <!-- 统计面板 -->
    <div class="stats-panel">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF">
              <i class="el-icon-s-data"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalActivities }}</div>
              <div class="stat-label">活动总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A">
              <i class="el-icon-shopping-cart-2"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥{{ stats.totalSales }}</div>
              <div class="stat-label">总销售额</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C">
              <i class="el-icon-view"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalViews }}</div>
              <div class="stat-label">总浏览量</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalOrders }}</div>
              <div class="stat-label">总订单数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <i class="el-icon-plus"></i> 新建活动
      </el-button>
      <el-button @click="handleExport">
        <i class="el-icon-download"></i> 导出数据
      </el-button>
      <el-button @click="loadStats">
        <i class="el-icon-refresh"></i> 刷新统计
      </el-button>
    </div>

    <!-- 筛选表单 -->
    <el-form inline class="filter-form">
      <el-form-item label="活动状态">
        <el-select v-model="queryParams.status" clearable @change="handleQuery">
          <el-option label="全部" :value="null"></el-option>
          <el-option label="未开始" :value="2"></el-option>
          <el-option label="进行中" :value="1"></el-option>
          <el-option label="已结束" :value="0"></el-option>
        </el-select>
      </el-form-item>
      
      <el-form-item label="品类">
        <el-select v-model="queryParams.categoryId" clearable @change="handleQuery">
          <el-option 
            v-for="cat in categories" 
            :key="cat.id"
            :label="cat.name" 
            :value="cat.id">
          </el-option>
        </el-select>
      </el-form-item>
      
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="queryParams.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleQuery">
        </el-date-picker>
      </el-form-item>
      
      <el-form-item label="关键词">
        <el-input 
          v-model="queryParams.keyword" 
          placeholder="活动名称/品类名称"
          clearable
          @keyup.enter="handleQuery">
        </el-input>
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 数据表格 -->
    <el-table 
      :data="tableData" 
      border
      v-loading="loading"
      @selection-change="handleSelectionChange" >
      
      <el-table-column type="selection" width="55" ></el-table-column>
      
      <!-- 活动信息 -->
      <el-table-column label="活动信息" width="300" >
        <template #default="{ row }">
          <div class="activity-cell">
            <el-image 
              :src="row.bannerImage" 
              :preview-src-list="[row.bannerImage]"
              style="width: 60px; height: 60px; margin-right: 10px"
              fit="cover">
              <div slot="error" class="image-slot">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
            <div>
              <div class="activity-name">{{ row.activityName }}</div>
              <el-tag size="small" type="info">{{ row.categoryName }}</el-tag>
            </div>
          </div>
        </template>
      </el-table-column>
      
      <!-- 数据统计 -->
      <el-table-column label="数据统计" width="200" >
        <template #default="{ row }">
          <div class="stats-cell">
            <div>浏览: {{ row.viewCount || 0 }}</div>
            <div>销售额: ¥{{ row.totalSales || 0 }}</div>
            <div>订单: {{ row.totalOrders || 0 }}</div>
          </div>
        </template>
      </el-table-column>
      
      <!-- 时间 -->
      <el-table-column label="活动时间" width="200" >
        <template #default="{ row }">
          <div>{{ formatDate(row.startTime) }}</div>
          <div style="color: #999; margin: 4px 0;">至</div>
          <div>{{ formatDate(row.endTime) }}</div>
        </template>
      </el-table-column>
      
      <!-- 状态 -->
      <el-table-column label="状态" width="100" >
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <!-- 排序 -->
      <el-table-column label="排序" width="80" prop="sortOrder" ></el-table-column>
      
      <!-- 操作 -->
      <el-table-column label="操作" width="280" fixed="right" >
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" @click="handleProducts(row)">商品管理</el-button>
          <el-dropdown @command="handleCommand($event, row)">
            <el-button size="small">
              更多<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="view">数据详情</el-dropdown-item>
              <el-dropdown-item command="copy">复制活动</el-dropdown-item>
              <el-dropdown-item command="export">导出数据</el-dropdown-item>
              <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="queryParams.current"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="queryParams.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>

    <!-- 编辑对话框 -->
    <category-day-edit
      :visible.sync="editVisible"
      :form-data="editFormData"
      @success="handleEditSuccess">
    </category-day-edit>

    <!-- 商品管理对话框 -->
    <category-day-products
      :visible.sync="productsVisible"
      :activity-id="currentActivityId"
      @success="handleProductsSuccess">
    </category-day-products>
  </div>
</template>

<script>
import CategoryDayEdit from './components/CategoryDayEdit.vue'
import CategoryDayProducts from './components/CategoryDayProducts.vue'
import { getCategoryDayList, getCategoryDayStats } from '@/api/categoryDay'
import { getCategoryTree } from '@/api/category'

export default {
  name: 'CategoryDayIndex',
  components: {
    CategoryDayEdit,
    CategoryDayProducts
  },
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      selectedRows: [],
      
      // 查询参数
      queryParams: {
        current: 1,
        size: 20,
        status: null,
        categoryId: null,
        dateRange: null,
        keyword: ''
      },
      
      // 统计数据
      stats: {
        totalActivities: 0,
        totalSales: 0,
        totalViews: 0,
        totalOrders: 0
      },
      
      // 分类列表
      categories: [],
      
      // 编辑相关
      editVisible: false,
      editFormData: null,
      
      // 商品管理相关
      productsVisible: false,
      currentActivityId: null
    }
  },
  
  created() {
    this.loadData()
    this.loadStats()
    this.loadCategories()
  },
  
  methods: {
    /**
     * 加载数据
     */
    async loadData() {
      this.loading = true
      try {
        const params = { ...this.queryParams }
        
        // 处理时间范围
        if (params.dateRange && params.dateRange.length === 2) {
          params.startTime = params.dateRange[0]
          params.endTime = params.dateRange[1]
          delete params.dateRange
        }
        
        const response = await getCategoryDayList(params)
        
        this.tableData = response.data?.records || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('加载数据失败:', error)
        this.$message.error('加载数据失败')
      } finally {
        this.loading = false
      }
    },
    
    /**
     * 加载统计数据
     */
    async loadStats() {
      try {
        const response = await getCategoryDayStats()
        this.stats = response.data || {
          totalActivities: 0,
          totalSales: 0,
          totalViews: 0,
          totalOrders: 0
        }
        console.log('统计数据:', this.stats)
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    },
    
    /**
     * 加载分类列表
     */
    async loadCategories() {
      try {
        const response = await getCategoryTree()
        // 将树形结构展开为平级列
        this.categories = this.flattenCategories(response || [])
        console.log('分类列表加载成功:', this.categories.length)
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    },
    
    /**
     * 展开分类
     */
    flattenCategories(tree) {
      const result = []
      const flatten = (nodes) => {
        nodes.forEach(node => {
          result.push({
            id: node.id,
            name: node.categoryName || node.name
          })
          if (node.children && node.children.length > 0) {
            flatten(node.children)
          }
        })
      }
      flatten(tree)
      return result
    },
    
    /**
     * 查询
     */
    handleQuery() {
      this.queryParams.current = 1
      this.loadData()
    },
    
    /**
     * 重置查询
     */
    resetQuery() {
      this.queryParams = {
        current: 1,
        size: 20,
        status: null,
        categoryId: null,
        dateRange: null,
        keyword: ''
      }
      this.loadData()
    },
    
    /**
     * 新建活动
     */
    handleAdd() {
      this.editFormData = null
      this.editVisible = true
    },
    
    /**
     * 编辑活动
     */
    handleEdit(row) {
      this.editFormData = { ...row }
      this.editVisible = true
    },
    
    /**
     * 商品管理
     */
    handleProducts(row) {
      this.currentActivityId = row.id
      this.productsVisible = true
    },
    
    /**
     * 更多操作
     */
    handleCommand(command, row) {
      switch (command) {
        case 'view':
          this.handleViewDetail(row)
          break
        case 'copy':
          this.handleCopy(row)
          break
        case 'export':
          this.handleExportSingle(row)
          break
        case 'delete':
          this.handleDelete(row)
          break
      }
    },
    
    /**
     * 查看详情
     */
    handleViewDetail(row) {
      this.$router.push(`/category-day/detail/${row.id}`)
    },
    
    /**
     * 复制活动
     */
    async handleCopy(row) {
      try {
        const copyData = {
          ...row,
          id: undefined,
          activityName: row.activityName + ' (复制)',
          status: 2 // 未开始
        }
        
        await this.$api.categoryDay.add(copyData)
        this.$message.success('复制成功')
        this.loadData()
      } catch (error) {
        this.$message.error('复制失败')
      }
    },
    
    /**
     * 删除活动
     */
    handleDelete(row) {
      this.$confirm('确认删除该活动吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$api.categoryDay.delete(row.id)
          this.$message.success('删除成功')
          this.loadData()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    
    /**
     * 导出数据
     */
    handleExport() {
      if (this.tableData.length === 0) {
        this.$message.warning('没有数据可导出')
        return
      }
      
      try {
        this.$message.info('正在导出数据...')
        
        // 构建CSV内容
        const headers = ['ID', '活动名称', '品类', '浏览量', '销售额', '订单数', '开始时间', '结束时间', '状态', '排序']
        const rows = this.tableData.map(row => [
          row.id,
          row.activityName,
          row.categoryName,
          row.viewCount || 0,
          row.totalSales || 0,
          row.totalOrders || 0,
          this.formatDate(row.startTime),
          this.formatDate(row.endTime),
          this.getStatusText(row.status),
          row.sortOrder || 0
        ])
        
        // 生成CSV
        const csvContent = [
          headers.join(','),
          ...rows.map(row => row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(','))
        ].join('\n')
        
        // 添加BOM以支持中文
        const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
        const url = URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `品类日活动数据_${new Date().toISOString().slice(0, 10)}.csv`
        
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)
        
        this.$message.success('导出成功')
      } catch (error) {
        console.error('导出失败:', error)
        this.$message.error('导出失败，请重试')
      }
    },
    
    /**
     * 选择变化
     */
    handleSelectionChange(selection) {
      this.selectedRows = selection
    },
    
    /**
     * 页面大小变化
     */
    handleSizeChange(size) {
      this.queryParams.size = size
      this.loadData()
    },
    
    /**
     * 当前页变化
     */
    handleCurrentChange(current) {
      this.queryParams.current = current
      this.loadData()
    },
    
    /**
     * 编辑成功
     */
    handleEditSuccess() {
      this.editVisible = false
      this.loadData()
      this.loadStats()
    },
    
    /**
     * 商品管理成功
     */
    handleProductsSuccess() {
      this.productsVisible = false
    },
    
    /**
     * 格式化日期
     */
    formatDate(date) {
      if (!date) return '-'
      return new Date(date).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    
    /**
     * 获取状态类型
     */
    getStatusType(status) {
      const typeMap = {
        0: 'info',    // 已结束
        1: 'success', // 进行中
        2: 'warning'  // 未开始
      }
      return typeMap[status] || 'info'
    },
    
    /**
     * 获取状态文本
     */
    getStatusText(status) {
      const textMap = {
        0: '已结束',
        1: '进行中',
        2: '未开始'
      }
      return textMap[status] || '未知'
    }
  }
}
</script>

<style scoped>
.category-day-container {
  padding: 20px;
}

/* 统计面板 */
.stats-panel {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon i {
  font-size: 24px;
  color: #fff;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 20px;
}

/* 筛选表单 */
.filter-form {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* 表格样式 */
.activity-cell {
  display: flex;
  align-items: center;
}

.activity-name {
  font-weight: bold;
  margin-bottom: 4px;
}

.stats-cell div {
  margin-bottom: 4px;
}

.stats-cell div:last-child {
  margin-bottom: 0;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  text-align: right;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 20px;
}
</style>
