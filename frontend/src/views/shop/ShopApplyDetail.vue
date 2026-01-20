<template>
  <div class="apply-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><DocumentChecked /></el-icon>
        <h2 class="page-title">入驻申请详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="apply">
        <el-row :gutter="24">
          <!-- 左侧：店铺信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">店铺信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺名称</label>
                    <div class="info-value">{{ apply.shopName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺分类</label>
                    <div class="info-value">{{ apply.category || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺位置</label>
                    <div class="info-value">{{ apply.address || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">营业时间</label>
                    <div class="info-value">{{ apply.businessHours || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">联系电话</label>
                    <div class="info-value">{{ apply.phone || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">负责人</label>
                    <div class="info-value">{{ apply.contactName || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">身份证号</label>
                    <div class="info-value">{{ apply.idCard || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">店铺简介</label>
                    <div class="info-value description">{{ apply.description || '暂无简介' }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 证件图片 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">证件资料</span>
              </template>
              
              <div class="images-section">
                <div class="image-item">
                  <label class="info-label">店铺Logo</label>
                  <el-image 
                    v-if="apply.shopLogo" 
                    :src="apply.shopLogo" 
                    :preview-src-list="[apply.shopLogo]"
                    fit="cover"
                    class="preview-image logo"
                  />
                  <div v-else class="no-image">暂无Logo</div>
                </div>
                
                <div class="image-item">
                  <label class="info-label">营业执照</label>
                  <el-image 
                    v-if="apply.businessLicense" 
                    :src="apply.businessLicense" 
                    :preview-src-list="[apply.businessLicense]"
                    fit="cover"
                    class="preview-image"
                  />
                  <div v-else class="no-image">暂无图片</div>
                </div>
                
                <div class="image-item">
                  <label class="info-label">门头照片</label>
                  <el-image 
                    v-if="apply.storefrontImage" 
                    :src="apply.storefrontImage" 
                    :preview-src-list="[apply.storefrontImage]"
                    fit="cover"
                    class="preview-image"
                  />
                  <div v-else class="no-image">暂无图片</div>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">审核状态</span>
              </template>
              
              <div class="status-display">
                <el-tag v-if="apply.status === 0" type="warning" size="large">待审核</el-tag>
                <el-tag v-else-if="apply.status === 1" type="success" size="large">已通过</el-tag>
                <el-tag v-else-if="apply.status === 2" type="danger" size="large">已拒绝</el-tag>
              </div>

              <!-- 拒绝原因 -->
              <div v-if="apply.status === 2 && apply.rejectReason" class="reject-reason">
                <label class="info-label">拒绝原因</label>
                <div class="reason-text">{{ apply.rejectReason }}</div>
              </div>

              <!-- 待审核状态显示操作按钮 -->
              <div v-if="apply.status === 0" class="action-buttons">
                <el-button type="success" @click="handleApprove">
                  <el-icon><Check /></el-icon>
                  通过
                </el-button>
                <el-button type="danger" @click="handleReject">
                  <el-icon><Close /></el-icon>
                  拒绝
                </el-button>
              </div>
            </el-card>

            <!-- 申请时间 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">申请信息</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">申请时间</label>
                <div class="info-value">{{ formatDateTime(apply.createTime) }}</div>
              </div>
              
              <div v-if="apply.auditTime" class="info-item">
                <label class="info-label">审核时间</label>
                <div class="info-value">{{ formatDateTime(apply.auditTime) }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <el-empty v-else-if="!loading" description="申请记录不存在" />
    </div>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝申请" width="500px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因" required>
          <el-input v-model="rejectForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="submitReject">确定拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, DocumentChecked, Check, Close } from '@element-plus/icons-vue'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const apply = ref(null)
const rejectDialogVisible = ref(false)
const rejectForm = reactive({
  reason: ''
})

const goBack = () => {
  router.push('/shop/apply-audit')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadApply = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/admin/shop-apply/${id}`)
    if (res) {
      apply.value = res
    } else {
      ElMessage.error('申请记录不存在')
    }
  } catch (error) {
    console.error('加载申请详情失败:', error)
    ElMessage.error('加载申请详情失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async () => {
  try {
    await ElMessageBox.confirm('确认通过该商户的入驻申请？', '确认通过', {
      type: 'success'
    })
    
    submitting.value = true
    await request.post(`/api/admin/shop-apply/${apply.value.id}/approve`)
    ElMessage.success('审核通过')
    await loadApply()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
  } finally {
    submitting.value = false
  }
}

const handleReject = () => {
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  if (!rejectForm.reason.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  submitting.value = true
  try {
    await request.post(`/api/admin/shop-apply/${apply.value.id}/reject`, {
      reason: rejectForm.reason
    })
    ElMessage.success('已拒绝申请')
    rejectDialogVisible.value = false
    await loadApply()
  } catch (error) {
    console.error('拒绝失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadApply()
})
</script>

<style scoped lang="scss">
.apply-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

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

.detail-content {
  min-height: 400px;
}

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

.info-item {
  margin-bottom: 16px;
  
  .info-label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  .info-value {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

.images-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  
  .image-item {
    background: #fafbfc;
    border: 1px solid #ebeef5;
    border-radius: 12px;
    padding: 16px;
    text-align: center;
    transition: all 0.3s ease;
    
    &:hover {
      border-color: #667eea;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
    }
    
    .info-label {
      display: block;
      margin-bottom: 12px;
      font-weight: 500;
      color: #606266;
    }
    
    .preview-image {
      width: 120px;
      height: 120px;
      border-radius: 8px;
      cursor: pointer;
      object-fit: cover;
      border: 1px solid #e4e7ed;
      
      &.logo {
        width: 80px;
        height: 80px;
        border-radius: 50%;
      }
    }
    
    .no-image {
      width: 120px;
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f0f2f5;
      border-radius: 8px;
      color: #c0c4cc;
      font-size: 13px;
      margin: 0 auto;
      border: 1px dashed #dcdfe6;
    }
  }
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.reject-reason {
  margin-top: 16px;
  padding: 12px;
  background: #fef0f0;
  border-radius: 6px;
  
  .reason-text {
    color: #f56c6c;
    font-size: 14px;
    margin-top: 6px;
  }
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
}
</style>
