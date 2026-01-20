<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>优惠券管理</h2>
      <p class="header-desc">管理优惠券信息，支持新建、编辑、启用、停用等操作</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><Ticket /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">优惠券总数</div>
              <div class="admin-metric-value">{{ stats.totalCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已启用</div>
              <div class="admin-metric-value metric-value-success">{{ stats.enabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-blue">
              <el-icon><Download /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已领取数</div>
              <div class="admin-metric-value metric-value-primary">{{ stats.totalReceived }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><Check /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已使用数</div>
              <div class="admin-metric-value metric-value-warning">{{ stats.totalUsed }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="admin-table-card" shadow="hover">

      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-input
              v-model="searchForm.name"
              placeholder="请输入优惠券名称"
              clearable
            />
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.couponCategory"
              placeholder="券类型"
              clearable
            >
              <el-option label="全部" value="" />
              <el-option label="店铺券" value="SHOP" />
              <el-option label="品牌券" value="BRAND" />
              <el-option label="品类券" value="CATEGORY" />
              <el-option label="通用券" value="UNIVERSAL" />
            </el-select>
          </el-col>
          <el-col :span="3">
            <el-select
              v-model="searchForm.type"
              placeholder="类型"
              clearable
            >
              <el-option label="全部" value="" />
              <el-option label="折扣券" value="DISCOUNT" />
              <el-option label="现金券" value="CASH" />
            </el-select>
          </el-col>
          <el-col :span="3">
            <el-select
              v-model="searchForm.isShown"
              placeholder="展示状态"
              clearable
            >
              <el-option label="全部" :value="null" />
              <el-option label="已展示" :value="1" />
              <el-option label="未展示" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="3">
            <el-select
              v-model="searchForm.status"
              placeholder="状态"
              clearable
            >
              <el-option label="全部" :value="null" />
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">
              搜索
            </el-button>
            <el-button @click="handleReset" icon="Refresh">
              重置
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 操作按钮 -->
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">
          新建优惠券
        </el-button>
        <el-button type="danger" @click="handleBatchDelete" icon="Delete">
          批量删除
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="券类" min-width="80" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.couponCategory === 'SHOP'" type="warning" size="small">店铺</el-tag>
            <el-tag v-else-if="row.couponCategory === 'CATEGORY'" type="success" size="small">品类</el-tag>
            <el-tag v-else-if="row.couponCategory === 'BRAND'" type="primary" size="small">品牌</el-tag>
            <el-tag v-else type="info" size="small">通用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="couponCode" label="券码" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">
            <el-text size="small" type="info" style="font-family: monospace;">
              {{ row.couponCode || '-' }}
            </el-text>
          </template>
        </el-table-column>
        <el-table-column label="适用范围" min-width="150" >
          <template #default="{ row }">
            <div v-if="row.couponCategory === 'SHOP'">
              <el-tag type="warning" size="small">店铺</el-tag>
              <span style="margin-left: 5px;">{{ row.shopName || '未知' }}</span>
            </div>
            <div v-else-if="row.couponCategory === 'BRAND'">
              <el-tag type="primary" size="small">品牌</el-tag>
              <span style="margin-left: 5px;">{{ row.brandName || '未知' }}</span>
            </div>
            <div v-else-if="row.couponCategory === 'CATEGORY'">
              <el-tag type="success" size="small">品类</el-tag>
              <span style="margin-left: 5px;">{{ row.categoryName || '未知' }}</span>
            </div>
            <div v-else>
              <el-tag type="info" size="small">通用</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="店铺位置" min-width="120" show-overflow-tooltip >
          <template #default="{ row }">
            <span v-if="row.couponCategory === 'SHOP' && (row.shopAddress || row.address)">{{ row.shopAddress || row.address }}</span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" min-width="80" align="center" >
          <template #default="{ row }">
            <el-tag :type="row.type === 'DISCOUNT' ? 'warning' : 'success'" size="small">
              {{ row.type === 'DISCOUNT' ? '折扣' : '现金' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠" min-width="80" align="center" >
          <template #default="{ row }">
            <span v-if="row.type === 'DISCOUNT'" class="amount-text">{{ (row.amount * 10).toFixed(1) }}折</span>
            <span v-else class="amount-text">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="门槛" min-width="80" align="center" >
          <template #default="{ row }">
            <span v-if="row.minAmount > 0">满{{ row.minAmount }}</span>
            <span v-else style="color: #67c23a;">无门槛</span>
          </template>
        </el-table-column>
        <el-table-column label="已用/总数" min-width="90" align="center" >
          <template #default="{ row }">
            <span>{{ row.usedCount }}/{{ row.totalCount }}</span>
          </template>
        </el-table-column>
        <!-- 领取统计 -->
        <el-table-column label="领取" min-width="140" align="center" >
          <template #default="{ row }">
            <div>
              <span style="color: #409eff;">已领：{{ row.receivedCount || 0 }}</span>
              <span style="margin: 0 5px;">/</span>
              <span>总数：{{ row.totalCount || 0 }}</span>
            </div>
            <el-progress 
              :percentage="calcPercentage(row)" 
              :color="getProgressColor(row)"
              :show-text="false"
              style="margin-top: 5px;"
            />
            <div style="font-size: 12px; color: #999; margin-top: 3px;">
              已使用：{{ row.usedCount || 0 }}
            </div>
          </template>
        </el-table-column>
        
        <!-- 领券中心展示状态 -->
        <el-table-column label="领券中心" width="100" align="center" >
          <template #default="{ row }">
            <el-switch
              v-model="row.isShown"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleShow(row)"
            />
          </template>
        </el-table-column>
        
        <el-table-column label="剩余库存" width="100" >
          <template #default="{ row }">
            <el-tag :type="((row.totalCount || 0) - (row.receivedCount || 0)) > 0 ? 'success' : 'danger'">
              {{ (row.totalCount || 0) - (row.receivedCount || 0) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="有效期类型" width="110" >
          <template #default="{ row }">
            <el-tag v-if="row.validityType === 'FIXED'" type="warning" size="small">固定日期</el-tag>
            <el-tag v-else type="success" size="small">领取后{{ row.validDays }}天</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="有效期" min-width="200" >
          <template #default="{ row }">
            <div v-if="row.validityType === 'FIXED'" style="font-size: 12px;">
              <div>开始：{{ row.startTime || '未设置' }}</div>
              <div>结束：{{ row.endTime || '未设置' }}</div>
            </div>
            <div v-else style="font-size: 12px; color: #67c23a;">
              领取后 {{ row.validDays }} 天内有效
            </div>
          </template>
        </el-table-column>
        <el-table-column label="有效期状态" width="100" >
          <template #default="{ row }">
            <el-tag v-if="row.validityType !== 'FIXED'" type="success" size="small">动态期</el-tag>
            <el-tag v-else :type="getValidityStatusType(row)" size="small">
              {{ getValidityStatusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="() => handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" >
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" link type="primary" @click="handleView(row)">查看</el-button>
              <el-button size="small" link type="info" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑优惠券' : '新建优惠券'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="120px"
      >
        <!-- 券类型 -->
        <el-form-item label="券类型" prop="couponCategory" required>
          <el-radio-group v-model="form.couponCategory" @change="handleCategoryChange">
            <el-radio value="SHOP">店铺券</el-radio>
            <el-radio value="BRAND">品牌券</el-radio>
            <el-radio value="CATEGORY">品类券</el-radio>
            <el-radio value="UNIVERSAL">通用券</el-radio>
          </el-radio-group>
          <div class="form-tip">
            店铺券：只能在指定店铺使用 | 品牌券：适用于特定品牌商品 | 品类券：适用于特定品类商品 | 通用券：全场通用
          </div>
        </el-form-item>

        <!-- 店铺选择 -->
        <el-form-item 
          v-if="form.couponCategory === 'SHOP'" 
          label="选择店铺" 
          prop="shopId"
          required
        >
          <el-select 
            v-model="form.shopId" 
            filterable
            placeholder="请选择店铺"
            style="width: 100%;"
            @change="handleShopChange"
          >
            <el-option
              v-for="shop in shopList"
              :key="shop.id"
              :label="shop.shopName"
              :value="shop.id"
            >
              <div style="display: flex; align-items: center; gap: 10px;">
                <img v-if="shop.shopLogo" :src="shop.shopLogo" style="width: 24px; height: 24px; border-radius: 4px;" />
                <span>{{ shop.shopName }}</span>
                <el-tag v-if="shop.category" size="small" type="info">{{ shop.category }}</el-tag>
              </div>
            </el-option>
          </el-select>
          <div class="form-tip">选择优惠券适用的店铺</div>
        </el-form-item>

        <!-- 品牌选择 -->
        <el-form-item 
          v-if="form.couponCategory === 'BRAND'" 
          label="选择品牌" 
          prop="brandId"
          required
        >
          <el-select 
            v-model="form.brandId" 
            filterable
            placeholder="请选择品牌"
            style="width: 100%;"
            @change="handleBrandChange"
          >
            <el-option
              v-for="brand in brandList"
              :key="brand.id"
              :label="brand.name"
              :value="brand.id"
            >
              <div style="display: flex; align-items: center; gap: 10px;">
                <img v-if="brand.logo" :src="brand.logo" style="width: 24px; height: 24px; border-radius: 50%;" />
                <span>{{ brand.name }}</span>
              </div>
            </el-option>
          </el-select>
          <div class="form-tip">选择优惠券适用的品牌</div>
          
          <!-- 品牌Logo预览 -->
          <div v-if="form.brandLogo" style="margin-top: 10px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
            <div style="color: #606266; font-size: 12px; margin-bottom: 8px;">
              <i class="el-icon-picture-outline"></i> 品牌Logo（已自动获取）
            </div>
            <el-image 
              :src="form.brandLogo" 
              style="width: 60px; height: 60px; border-radius: 50%; border: 2px solid #dcdfe6;"
              fit="cover"
            >
              <template #error>
                <div style="width: 60px; height: 60px; display: flex; align-items: center; justify-content: center; background: #f5f7fa;">
                  <i class="el-icon-picture-outline" style="font-size: 24px; color: #c0c4cc;"></i>
                </div>
              </template>
            </el-image>
          </div>
        </el-form-item>

        <!-- 品类选择 -->
        <el-form-item 
          v-if="form.couponCategory === 'CATEGORY'" 
          label="选择品类" 
          prop="categoryId"
          required
        >
          <el-select 
            v-model="form.categoryId" 
            filterable
            placeholder="请选择品类"
            style="width: 100%;"
            @change="handleCategorySelectChange"
          >
            <el-option
              v-for="category in categoryList"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
          <div class="form-tip">选择优惠券适用的品类</div>
        </el-form-item>

        <el-divider content-position="left">优惠券信息</el-divider>

        <el-form-item label="优惠券名称" prop="name" required>
          <el-input v-model="form.name" placeholder="请输入优惠券名称" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="详细描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入优惠券详细描述"
            maxlength="200"
          />
        </el-form-item>
        
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="请输入封面图片URL">
            <template #append>
              <el-upload
                :action="uploadAction"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleCoverImageSuccess"
                :before-upload="beforeCoverImageUpload"
                accept="image/*"
              >
                <el-button icon="Upload">上传</el-button>
              </el-upload>
            </template>
          </el-input>
          <div class="form-tip">
            优惠券营销展示图片，建议尺寸：750x360px
            <el-button 
              v-if="form.brandLogo && !form.coverImage" 
              type="primary" 
              link 
              size="small"
              @click="form.coverImage = form.brandLogo"
              style="margin-left: 10px;"
            >
              <i class="el-icon-magic-stick"></i> 使用品牌Logo
            </el-button>
          </div>
          <el-image 
            v-if="form.coverImage" 
            :src="form.coverImage" 
            style="width: 200px; height: 120px; margin-top: 10px; border-radius: 4px;"
            fit="cover"
          >
            <template #error>
              <div style="width: 200px; height: 120px; display: flex; align-items: center; justify-content: center; background: #f5f7fa;">
                <i class="el-icon-picture-outline" style="font-size: 36px; color: #c0c4cc;"></i>
              </div>
            </template>
          </el-image>
        </el-form-item>
        
        <el-form-item label="优惠券类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="DISCOUNT">折扣券</el-radio>
            <el-radio value="CASH">现金券</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item 
          v-if="form.type === 'CASH'" 
          label="优惠金额" 
          prop="amount"
        >
          <el-input-number
            v-model="form.amount"
            :min="0.01"
            :step="1"
            :precision="2"
            placeholder="请输入优惠金额"
            style="width: 100%;"
          />
          <div class="form-tip">现金券的优惠金额，如：10元</div>
        </el-form-item>
        
        <el-form-item 
          v-if="form.type === 'DISCOUNT'" 
          label="折扣率" 
          prop="amount"
        >
          <el-input-number
            v-model="form.amount"
            :min="0.1"
            :max="0.9"
            :step="0.1"
            :precision="1"
            placeholder="请输入折扣率（0.1-0.9）"
            style="width: 100%;"
          />
          <div class="form-tip">折扣率，如：0.8表示8折</div>
        </el-form-item>
        
        <el-form-item label="使用门槛" prop="minAmount">
          <el-input-number
            v-model="form.minAmount"
            :min="0"
            :step="1"
            :precision="2"
            placeholder="满多少可用，0表示无门槛"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-divider content-position="left">领取设置</el-divider>

        <el-form-item label="发放数量" prop="totalCount" required>
          <el-input-number
            v-model="form.totalCount"
            :min="1"
            :step="10"
            placeholder="请输入优惠券名称"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="每人限领" prop="limitPerUser" required>
          <el-input-number
            v-model="form.limitPerUser"
            :min="1"
            :max="10"
            placeholder="请输入每人限领数量"
            style="width: 100%;"
          />
          <div class="form-tip">每个用户最多能领取的数量，建议1-3张</div>
        </el-form-item>
        
        <el-form-item label="优先级" prop="priority">
          <el-input-number
            v-model="form.priority"
            :min="0"
            :max="100"
            placeholder="请输入优先级"
            style="width: 100%;"
          />
          <div class="form-tip">数字越大优先级越高，小程序会优先展示</div>
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="form.sortOrder"
            :min="0"
            placeholder="请输入排序"
            style="width: 100%;"
          />
          <div class="form-tip">数字越小排序越靠前</div>
        </el-form-item>
        
        <el-divider content-position="left">有效期设置</el-divider>

        <el-form-item label="有效期类型" prop="validityType" required>
          <el-radio-group v-model="form.validityType" @change="handleValidityTypeChange">
            <el-radio value="FIXED">固定日期</el-radio>
            <el-radio value="RELATIVE">领取后生效</el-radio>
          </el-radio-group>
          <div class="form-tip">固定日期：设置确定的开始/结束时间；领取后生效：用户领取后N天内有效</div>
        </el-form-item>

        <!-- 固定日期模式 -->
        <el-form-item v-if="form.validityType === 'FIXED'" label="有效期">
          <el-row :gutter="10">
            <el-col :span="12">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="开始时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%;"
              />
            </el-col>
            <el-col :span="12">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="结束时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%;"
              />
            </el-col>
          </el-row>
        </el-form-item>

        <!-- 相对日期模式 -->
        <el-form-item v-if="form.validityType === 'RELATIVE'" label="有效天数" prop="validDays">
          <el-input-number
            v-model="form.validDays"
            :min="1"
            :max="365"
            placeholder="请输入有效天数"
            style="width: 100%;"
          />
          <div class="form-tip">用户领取后 {{ form.validDays || 0 }} 天内有效，建议7-30天</div>
        </el-form-item>

        <el-divider content-position="left">展示设置</el-divider>

        <el-form-item label="领券中心" prop="isShown">
          <el-switch
            v-model="form.isShown"
            :active-value="1"
            :inactive-value="0"
            active-text="在小程序领券中心展示"
            inactive-text="不展示"
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1" value="1">启用</el-radio>
            <el-radio :value="0" value="0">停用</el-radio>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/api/request'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 品牌、品类和店铺列表
const brandList = ref([])
const categoryList = ref([])
const shopList = ref([])

// 搜索表单
const searchForm = reactive({
  name: '',
  type: null,
  status: null,
  couponCategory: '',
  isShown: null
})

// 统计数据
const stats = reactive({
  totalCount: 0,
  enabledCount: 0,
  totalReceived: 0,
  totalUsed: 0
})

// 选中的优惠券IDs
const selectedIds = ref([])

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单数据
const form = reactive({
  id: null,
  name: '',
  couponCode: '',
  couponCategory: 'SHOP',
  shopId: null,
  shopName: '',
  brandId: null,
  brandName: '',
  categoryId: null,
  categoryName: '',
  description: '',
  brandLogo: '',
  coverImage: '',
  type: 'CASH',
  amount: 0,
  minAmount: 0,
  totalCount: 100,
  receivedCount: 0,
  usedCount: 0,
  limitPerUser: 1,
  validityType: 'RELATIVE',
  validDays: 7,
  startTime: null,
  endTime: null,
  priority: 50,
  sortOrder: 0,
  status: 1,
  isShown: 1
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入优惠券名称', trigger: 'blur' }
  ],
  couponCategory: [
    { required: true, message: '请选择券类型', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择优惠券类型', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入优惠金额', trigger: 'blur' }
  ],
  totalCount: [
    { required: true, message: '请输入发放数量', trigger: 'blur' }
  ],
  limitPerUser: [
    { required: true, message: '请输入每人限领数量', trigger: 'blur' }
  ],
  validityType: [
    { required: true, message: '请选择有效期类型', trigger: 'change' }
  ]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      name: searchForm.name || undefined,
      type: searchForm.type || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      couponCategory: searchForm.couponCategory || undefined,
      isShown: searchForm.isShown !== null ? searchForm.isShown : undefined
    }
    
    const data = await request.get('/api/coupon/list', { params })
    tableData.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载优惠券列表失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    name: '',
    type: null,
    status: null,
    couponCategory: '',
    isShown: null
  })
  handleSearch()
}

// 计算领取百分比
const calcPercentage = (row) => {
  if (!row.totalCount || row.totalCount === 0) return 0
  const receivedCount = row.receivedCount || 0
  const percentage = (receivedCount / row.totalCount) * 100
  return Math.min(100, Math.round(percentage))
}

// 获取进度条颜色
const getProgressColor = (row) => {
  const percentage = calcPercentage(row)
  if (percentage >= 90) return '#f56c6c'
  if (percentage >= 70) return '#e6a23c'
  return '#67c23a'
}

// 获取有效期状态文本
const getValidityStatusText = (row) => {
  if (row.validityType !== 'FIXED' || !row.startTime || !row.endTime) {
    return '未开始'
  }
  const now = new Date().getTime()
  const startTime = new Date(row.startTime).getTime()
  const endTime = new Date(row.endTime).getTime()
  
  if (now < startTime) {
    return '未开始'
  } else if (now > endTime) {
    return '已过期'
  } else {
    return '有效'
  }
}

// 获取有效期状态标签类型
const getValidityStatusType = (row) => {
  if (row.validityType !== 'FIXED' || !row.startTime || !row.endTime) {
    return 'success'
  }
  const now = new Date().getTime()
  const startTime = new Date(row.startTime).getTime()
  const endTime = new Date(row.endTime).getTime()
  
  if (now < startTime) {
    return 'info'
  } else if (now > endTime) {
    return 'danger'
  } else {
    return 'success'
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 切换展示状态
const handleToggleShow = async (row) => {
  try {
    await request.put(`/api/coupon/${row.id}`, {
      ...row,
      isShown: row.isShown
    })
    ElMessage.success(row.isShown ? '已在领券中心展示' : '已取消展示')
  } catch (error) {
    row.isShown = row.isShown === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的优惠券')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 张优惠券吗？`,
      '批量删除确认',
      { type: 'warning' }
    )
    
    // 逐个删除
    for (const id of selectedIds.value) {
      await request.delete(`/api/coupon/${id}`)
    }
    ElMessage.success(`已删除 ${selectedIds.value.length} 张优惠券`)
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await request.get('/api/coupon/stats')
    Object.assign(stats, data)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 新增
const handleAdd = () => {
  router.push('/marketing/coupon/edit')
}

// 券类型变化
const handleCategoryChange = (value) => {
  // 切换类型时清空相关字段
  if (value === 'SHOP') {
    form.brandId = null
    form.brandName = ''
    form.brandLogo = ''
    form.categoryId = null
    form.categoryName = ''
  } else if (value === 'BRAND') {
    form.shopId = null
    form.shopName = ''
    form.categoryId = null
    form.categoryName = ''
  } else if (value === 'CATEGORY') {
    form.shopId = null
    form.shopName = ''
    form.brandId = null
    form.brandName = ''
    form.brandLogo = ''
  } else if (value === 'UNIVERSAL') {
    form.shopId = null
    form.shopName = ''
    form.brandId = null
    form.brandName = ''
    form.brandLogo = ''
    form.categoryId = null
    form.categoryName = ''
  }
}

// 有效期类型变化
const handleValidityTypeChange = (value) => {
  // 切换有效期类型时清空相关字段
  if (value === 'FIXED') {
    form.validDays = null
  } else if (value === 'RELATIVE') {
    form.startTime = null
    form.endTime = null
    form.validDays = 7
  }
}

// 品牌选择变化
const handleBrandChange = (brandId) => {
  const brand = brandList.value.find(b => b.id === brandId)
  if (brand) {
    form.brandName = brand.name
    form.brandLogo = brand.logo || ''
    // 自动填充优惠券名称建议
    if (!form.name) {
      form.name = `【${brand.name}】优惠券`
    }
  }
}

// 品类选择变化
const handleCategorySelectChange = (categoryId) => {
  const category = categoryList.value.find(c => c.id === categoryId)
  if (category) {
    form.categoryName = category.name
    // 自动填充优惠券名称建议
    if (!form.name) {
      form.name = `【${category.name}】优惠券`
    }
  }
}

// 店铺选择变化
const handleShopChange = (shopId) => {
  const shop = shopList.value.find(s => s.id === shopId)
  if (shop) {
    form.shopName = shop.shopName
    // 自动填充优惠券名称建议
    if (!form.name) {
      form.name = `【${shop.shopName}】优惠券`
    }
  }
}

// 加载品牌列表
const loadBrandList = async () => {
  try {
    const data = await request.get('/api/brands/list', {
      params: { current: 1, size: 1000 }
    })
    brandList.value = data.records || []
  } catch (error) {
    console.error('加载品牌列表失败:', error)
  }
}

// 加载品类列表
const loadCategoryList = async () => {
  try {
    const data = await request.get('/api/product-categories/list', {
      params: { current: 1, size: 1000 }
    })
    categoryList.value = data.records || []
  } catch (error) {
    console.error('加载品类列表失败:', error)
  }
}

// 加载店铺列表
const loadShopList = async () => {
  try {
    const data = await request.get('/api/shops/list', {
      params: { current: 1, size: 1000, status: 1 }
    })
    shopList.value = data.records || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 图片上传配置
const uploadAction = computed(() => '/api/upload/image')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
}))

// 封面图片上传成功
const handleCoverImageSuccess = (response) => {
  if (response.code === 200) {
    form.coverImage = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 封面图片上传前验证
const beforeCoverImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 查看详情
const handleView = (row) => {
  router.push(`/marketing/coupon/detail/${row.id}`)
}

// 编辑
const handleEdit = (row) => {
  router.push(`/marketing/coupon/edit/${row.id}`)
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该优惠券吗？', '提示', {
      type: 'warning'
    })
    
    await request.delete(`/api/coupon/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除优惠券失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '启用' : '停用'
  try {
    await request.put(`/api/coupon/${row.id}/status`, null, {
      params: { status: row.status }
    })
    ElMessage.success(`${action}成功`)
  } catch (error) {
    console.error('切换优惠券状态失败:', error)
    ElMessage.error(`${action}失败`)
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// 自动生成优惠券码（类似卷码格式）
const generateCouponCode = () => {
  // 生成4组4位大写字母数字组合
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789' // 排除易混淆字符 I,O,0,1
  const generate4Chars = () => {
    let result = ''
    for (let i = 0; i < 4; i++) {
      result += chars.charAt(Math.floor(Math.random() * chars.length))
    }
    return result
  }
  
  // 格式：XXXX-XXXX-XXXX-XXXX（16位，分4段）
  return `${generate4Chars()}-${generate4Chars()}-${generate4Chars()}-${generate4Chars()}`
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    // 自动生成优惠券码
    if (!form.couponCode) {
      form.couponCode = generateCouponCode()
    }
    
    try {
      if (isEdit.value) {
        await request.put('/api/coupon', form)
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadData()
      } else {
        await request.post('/api/coupon', form)
        ElMessage.success('创建成功')
        dialogVisible.value = false
        loadData()
      }
    } catch (error) {
      console.error('保存优惠券失败:', error)
      ElMessage.error('保存失败')
    }
  })
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

onMounted(() => {
  loadData()
  loadStats()
  loadShopList()
  loadBrandList()
  loadCategoryList()
})
</script>

<style scoped>
.coupon-page {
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

.search-section {
  margin-bottom: var(--spacing-lg, 20px);
  padding: var(--spacing-lg, 20px);
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.actions-section {
  margin-bottom: var(--spacing-lg, 20px);
  display: flex;
  gap: var(--spacing-sm, 12px);
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.5;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

/* 操作按钮布局 */
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 8px;
  justify-content: center;
}

.action-buttons .el-button {
  margin: 0 !important;
  padding: 4px 0;
}
</style>
