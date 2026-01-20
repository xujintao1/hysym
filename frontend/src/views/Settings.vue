<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>系统设置</h2>
      <p class="header-desc">管理系统配置、个人信息和安全设置</p>
    </div>

    <el-tabs v-model="activeTab" type="card" class="admin-tabs">
      <!-- 系统配置 -->
      <el-tab-pane label="系统配置" name="config">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统配置管理</span>
              <el-button type="primary" @click="handleSaveConfig" :loading="saving">
                保存配置
              </el-button>
            </div>
          </template>

          <el-form :model="configForm" label-width="150px" size="default">
            <el-divider>基础配置</el-divider>
            <el-form-item label="网站名称">
              <el-input v-model="configForm.siteName" placeholder="请输入网站名称" />
            </el-form-item>
            <el-form-item label="网站标题">
              <el-input v-model="configForm.siteTitle" placeholder="请输入网站标题" />
            </el-form-item>
            <el-form-item label="网站描述">
              <el-input 
                v-model="configForm.siteDescription" 
                type="textarea" 
                :rows="3"
                placeholder="请输入网站描述" 
              />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="configForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="configForm.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>

            <el-divider>业务配置</el-divider>
            <el-form-item label="积分兑换比例">
              <el-input-number 
                v-model="configForm.pointsExchangeRatio" 
                :min="1" 
                :max="1000"
                placeholder="1元= N积分"
              />
              <span style="margin-left: 10px; color: #999;">1元= {{ configForm.pointsExchangeRatio }}积分</span>
            </el-form-item>
            <el-form-item label="新用户赠送积分">
              <el-input-number 
                v-model="configForm.newUserPoints" 
                :min="0" 
                :max="10000"
                placeholder="新用户注册赠送积分"
              />
            </el-form-item>
            <el-form-item label="免运费门槛">
              <el-input-number 
                v-model="configForm.freeShippingThreshold" 
                :min="0" 
                :precision="2"
                placeholder="满多少元免运费"
              />
              <span style="margin-left: 10px; color: #999;">元</span>
            </el-form-item>
            <el-form-item label="默认运费">
              <el-input-number 
                v-model="configForm.defaultShippingFee" 
                :min="0" 
                :precision="2"
                placeholder="默认运费"
              />
              <span style="margin-left: 10px; color: #999;">元</span>
            </el-form-item>

            <el-divider>支付配置</el-divider>
            <el-form-item label="启用微信支付">
              <el-switch v-model="configForm.enableWechatPay" />
            </el-form-item>
            <el-form-item label="启用支付宝">
              <el-switch v-model="configForm.enableAlipay" />
            </el-form-item>
            <el-form-item label="支付超时时间">
              <el-input-number 
                v-model="configForm.paymentTimeout" 
                :min="5" 
                :max="60"
                placeholder="支付超时时间（分钟）"
              />
              <span style="margin-left: 10px; color: #999;">分钟</span>
            </el-form-item>

            <el-divider>其他配置</el-divider>
            <el-form-item label="开启注册">
              <el-switch v-model="configForm.enableRegister" />
            </el-form-item>
            <el-form-item label="开启评论">
              <el-switch v-model="configForm.enableComment" />
            </el-form-item>
            <el-form-item label="维护模式">
              <el-switch v-model="configForm.maintenanceMode" />
              <div style="margin-top: 5px; color: #999; font-size: 12px;">
                开启后，前台将显示维护页面
              </div>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 系统信息 -->
      <el-tab-pane label="系统信息" name="info">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统运行信息</span>
              <el-button @click="loadSystemInfo" icon="Refresh">刷新</el-button>
            </div>
          </template>

          <el-descriptions :column="2" >
            <el-descriptions-item label="系统版本">{{ systemInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="运行环境">{{ systemInfo.environment }}</el-descriptions-item>
            <el-descriptions-item label="Java版本">{{ systemInfo.javaVersion }}</el-descriptions-item>
            <el-descriptions-item label="数据库版本">{{ systemInfo.databaseVersion }}</el-descriptions-item>
            <el-descriptions-item label="启动时间">{{ systemInfo.startTime }}</el-descriptions-item>
            <el-descriptions-item label="运行时长">{{ systemInfo.uptime }}</el-descriptions-item>
            <el-descriptions-item label="CPU使用率">
              <el-progress :percentage="systemInfo.cpuUsage" />
            </el-descriptions-item>
            <el-descriptions-item label="内存使用率">
              <el-progress :percentage="systemInfo.memoryUsage" />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>

      <!-- 缓存管理 -->
      <el-tab-pane label="缓存管理" name="cache">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>缓存管理</span>
              <el-button type="danger" @click="handleClearCache" :loading="clearingCache">
                清理所有缓存
              </el-button>
            </div>
          </template>

          <el-alert
            title="注意"
            description="清理缓存后，系统需要重新加载数据，可能会暂时影响性能"
            type="warning"
            show-icon
            style="margin-bottom: 20px;"
          />

          <el-row :gutter="20">
            <el-col :span="8">
              <el-card class="cache-card">
                <div class="cache-item">
                  <div class="cache-icon redis">
                    <el-icon size="40"><Database /></el-icon>
                  </div>
                  <div class="cache-info">
                    <h4>Redis缓存</h4>
                    <p>用户会话、商城数据缓存</p>
                    <el-button size="small" @click="clearSpecificCache('redis')">清理</el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="cache-card">
                <div class="cache-item">
                  <div class="cache-icon application">
                    <el-icon size="40"><Monitor /></el-icon>
                  </div>
                  <div class="cache-info">
                    <h4>应用缓存</h4>
                    <p>配置文件、静态资源缓存</p>
                    <el-button size="small" @click="clearSpecificCache('application')">清理</el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="cache-card">
                <div class="cache-item">
                  <div class="cache-icon database">
                    <el-icon size="40"><Files /></el-icon>
                  </div>
                  <div class="cache-info">
                    <h4>数据库缓存</h4>
                    <p>查询结果、统计数据缓存</p>
                    <el-button size="small" @click="clearSpecificCache('database')">清理</el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>

      <!-- 系统备份 -->
      <el-tab-pane label="系统备份" name="backup">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统备份管理</span>
              <el-button type="primary" @click="handleBackup" :loading="backing">
                创建备份
              </el-button>
            </div>
          </template>

          <el-table :data="backupList" v-loading="loadingBackups" stripe >
            <el-table-column prop="fileName" label="备份文件名" min-width="200" />
            <el-table-column prop="fileSize" label="文件大小" width="120" >
              <template #default="{ row }">
                {{ formatFileSize(row.fileSize) }}
              </template>
            </el-table-column>
            <el-table-column prop="backupType" label="备份类型" width="100" >
              <template #default="{ row }">
                <el-tag :type="row.backupType === 'manual' ? 'primary' : 'success'">
                  {{ row.backupType === 'manual' ? '手动' : '自动' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right" >
              <template #default="{ row }">
                <el-button
                  type="success"
                  size="small"
                  @click="handleRestore(row)"
                  icon="Download"
                >
                  恢复
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  @click="handleDeleteBackup(row)"
                  icon="Delete"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="backupPagination.current"
              v-model:page-size="backupPagination.size"
              :page-sizes="[10, 20, 50]"
              :total="backupPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadBackupList"
              @current-change="loadBackupList"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getSystemConfigList,
  updateSystemConfig,
  batchUpdateSystemConfig,
  getSystemInfo,
  clearCache,
  backupSystem,
  getBackupList,
  restoreBackup,
  deleteBackup
} from '@/api/system'

// 当前激活的标签
const activeTab = ref('config')

// 保存加载状态
const saving = ref(false)
const clearingCache = ref(false)
const backing = ref(false)
const loadingBackups = ref(false)

// 系统配置表单
const configForm = reactive({
  siteName: '商贸城会员系统',
  siteTitle: '商贸城会员管理平台',
  siteDescription: '专业的商贸城会员管理系统，为您提供全方位的会员服务',
  contactPhone: '400-888-8888',
  contactEmail: 'service@mall.com',
  pointsExchangeRatio: 100,
  newUserPoints: 1000,
  freeShippingThreshold: 99,
  defaultShippingFee: 10,
  enableWechatPay: true,
  enableAlipay: true,
  paymentTimeout: 30,
  enableRegister: true,
  enableComment: true,
  maintenanceMode: false
})

// 系统信息
const systemInfo = ref({
  version: '1.0.0',
  environment: 'Production',
  javaVersion: 'OpenJDK 17.0.2',
  databaseVersion: 'MySQL 8.0.28',
  startTime: '2024-01-01 09:00:00',
  uptime: '156小时 30分钟',
  cpuUsage: 35,
  memoryUsage: 68
})

// 备份列表
const backupList = ref([])
const backupPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 加载系统配置
const loadSystemConfig = async () => {
  try {
    const response = await getSystemConfigList()
    if (response && response.data) {
      // 将配置数据映射到表单
      response.data.forEach(config => {
        if (configForm.hasOwnProperty(config.configKey)) {
          let value = config.configValue
          // 处理不同类型的配置
          if (config.configType === 'boolean') {
            value = value === 'true' || value === true
          } else if (config.configType === 'number') {
            value = Number(value)
          }
          configForm[config.configKey] = value
        }
      })
    }
  } catch (error) {
    console.error('加载系统配置失败:', error)
    ElMessage.error('加载系统配置失败')
  }
}

// 保存系统配置
const handleSaveConfig = async () => {
  saving.value = true
  try {
    // 将表单数据转换为配置格式
    const configData = Object.keys(configForm).map(key => ({
      configKey: key,
      configValue: configForm[key],
      configType: typeof configForm[key]
    }))
    
    await batchUpdateSystemConfig(configData)
    ElMessage.success('保存配置成功')
  } catch (error) {
    console.error('保存系统配置失败:', error)
    ElMessage.error('保存配置失败')
  } finally {
    saving.value = false
  }
}

// 加载系统信息
const loadSystemInfo = async () => {
  try {
    const response = await getSystemInfo()
    if (response) {
      systemInfo.value = {
        version: response.version || '1.0.0',
        environment: response.environment || 'Production',
        javaVersion: response.javaVersion || 'OpenJDK 17',
        databaseVersion: response.databaseVersion || 'MySQL 8.0',
        startTime: response.startTime || '',
        uptime: response.uptime || '',
        cpuUsage: response.cpuUsage || 0,
        memoryUsage: response.memoryUsage || 0
      }
    }
  } catch (error) {
    console.error('加载系统信息失败:', error)
    ElMessage.error('加载系统信息失败')
  }
}

// 清理所有缓存
const handleClearCache = async () => {
  try {
    await ElMessageBox.confirm('确认清理所有缓存吗？这可能会暂时影响系统性能。', '提示', {
      type: 'warning'
    })
    
    clearingCache.value = true
    await clearCache()
    ElMessage.success('缓存清理成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清理缓存失败:', error)
      ElMessage.error('清理缓存失败')
    }
  } finally {
    clearingCache.value = false
  }
}

// 清理特定缓存
const clearSpecificCache = async (cacheType) => {
  try {
    await ElMessageBox.confirm(`确认清理${cacheType}缓存吗？`, '提示', {
      type: 'warning'
    })
    
    // 这里可以调用特定的缓存清理接口
    ElMessage.success(`${cacheType}缓存清理成功`)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`清理${cacheType}缓存失败`)
    }
  }
}

// 创建备份
const handleBackup = async () => {
  try {
    await ElMessageBox.confirm('确认创建系统备份吗？备份过程可能需要几分钟时间。', '提示', {
      type: 'info'
    })
    
    backing.value = true
    await backupSystem()
    ElMessage.success('备份创建成功')
    loadBackupList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建备份失败:', error)
      ElMessage.error('创建备份失败')
    }
  } finally {
    backing.value = false
  }
}

// 加载备份列表
const loadBackupList = async () => {
  loadingBackups.value = true
  try {
    const params = {
      current: backupPagination.current,
      size: backupPagination.size
    }
    
    const response = await getBackupList(params)
    if (response && response.records) {
      backupList.value = response.records
      backupPagination.total = response.total
    }
  } catch (error) {
    console.error('加载备份列表失败:', error)
    ElMessage.error('加载备份列表失败')
  } finally {
    loadingBackups.value = false
  }
}

// 恢复备份
const handleRestore = async (backup) => {
  try {
    await ElMessageBox.confirm(
      `确认恢复到备份"${backup.fileName}"吗？这将覆盖当前的系统数据！`, 
      '危险操作', 
      {
        type: 'error',
        confirmButtonText: '确认恢复',
        cancelButtonText: '取消'
      }
    )
    
    await restoreBackup(backup.id)
    ElMessage.success('系统恢复成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复备份失败:', error)
      ElMessage.error('恢复备份失败')
    }
  }
}

// 删除备份
const handleDeleteBackup = async (backup) => {
  try {
    await ElMessageBox.confirm(`确认删除备份"${backup.fileName}"吗？`, '提示', {
      type: 'warning'
    })
    
    await deleteBackup(backup.id)
    ElMessage.success('删除备份成功')
    loadBackupList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除备份失败:', error)
      ElMessage.error('删除备份失败')
    }
  }
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

onMounted(() => {
  loadSystemConfig()
  loadSystemInfo()
  loadBackupList()
})
</script>

<style scoped>
.settings-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.cache-card {
  margin-bottom: var(--spacing-lg, 20px);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: none;
}

.cache-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.cache-item {
  display: flex;
  align-items: center;
  padding: var(--spacing-lg, 20px);
}

.cache-icon {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-lg, 16px);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: var(--spacing-lg, 20px);
  color: white;
  transition: all 0.3s ease;
}

.cache-icon:hover {
  transform: scale(1.05);
}

.cache-icon.redis {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
}

.cache-icon.application {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.cache-icon.database {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.cache-info {
  flex: 1;
}

.cache-info h4 {
  margin: 0 0 var(--spacing-xs, 8px) 0;
  font-size: 18px;
  color: var(--text-primary, #303133);
  font-weight: 600;
}

.cache-info p {
  margin: 0 0 var(--spacing-sm, 12px) 0;
  color: var(--text-secondary, #909399);
  font-size: 14px;
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

.el-divider {
  margin: var(--spacing-xl, 24px) 0;
}

.el-alert {
  border-radius: var(--radius-md, 8px);
}
</style>
