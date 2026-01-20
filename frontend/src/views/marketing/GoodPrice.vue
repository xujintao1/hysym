<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>中恒好价</h2>
      <p class="header-desc">管理中恒好价活动，设置特价商品</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input v-model="searchForm.productName" placeholder="商品名称" clearable />
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.promotionType" placeholder="促销类型" clearable>
              <el-option label="全部" value="" />
              <el-option label="普通特价" value="normal" />
              <el-option label="秒杀价" value="flash" />
              <el-option label="限时折扣" value="discount" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.status" placeholder="状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">添加商品</el-button>
        <el-button type="success" @click="handleBatchOnline" icon="Upload" :disabled="selectedRows.length === 0">批量上架</el-button>
        <el-button type="warning" @click="handleBatchOffline" icon="Download" :disabled="selectedRows.length === 0">批量下架</el-button>
        <el-button type="danger" @click="handleBatchDelete" icon="Delete" :disabled="selectedRows.length === 0">批量删除</el-button>
      </div>

      <el-table 
        v-loading="loading" 
        :data="tableData" 
        stripe
        @selection-change="handleSelectionChange" border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100" >
          <template #default="{ row }">
            <el-image 
              v-if="row.productImage" 
              :src="row.productImage" 
              fit="cover" 
              style="width: 60px; height: 60px; border-radius: 4px;"
              :preview-src-list="[row.productImage]"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="shopName" label="店铺名称" width="120" />
        <el-table-column label="店铺位置" width="100">
          <template #default="{ row }">
            {{ row.shopAddress || row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="促销类型" width="100" >
          <template #default="{ row }">
            <el-tag :type="getPromotionTypeTag(row.promotionType)">
              {{ getPromotionTypeText(row.promotionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="150" >
          <template #default="{ row }">
            <div>
              <span style="color: #f56c6c; font-weight: bold;">¥{{ row.currentPrice }}</span>
              <span style="text-decoration: line-through; color: #999; margin-left: 8px; font-size: 12px;">¥{{ row.originalPrice }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="折扣" width="80" >
          <template #default="{ row }">
            <span style="color: #e6a23c; font-weight: bold;">{{ (row.discountRate * 10).toFixed(1) }}折</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="totalSold" label="已售" width="80" />
        <el-table-column label="标签" width="150" >
          <template #default="{ row }">
            <el-tag v-if="row.isRecommend === 1" size="small" type="success" style="margin-right: 4px;">推荐</el-tag>
            <el-tag v-if="row.isHot === 1" size="small" type="danger" style="margin-right: 4px;">热卖</el-tag>
            <el-tag v-if="row.isNew === 1" size="small" type="warning" style="margin-right: 4px;">新品</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动状态" width="100" >
          <template #default="{ row }">
            <el-tag :type="getActivityStatusType(row)" size="small">
              {{ getActivityStatusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" >
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" link type="primary" @click="handleView(row)">查看</el-button>
              <el-button size="small" link type="info" @click="handleEdit(row)">编辑</el-button>
              <el-button 
                size="small" 
                link
                :type="row.status === 1 ? 'warning' : 'success'" 
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button size="small" link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 商品选择弹窗 -->
    <el-dialog 
      v-model="productSelectVisible" 
      title="从商品库选择" 
      width="1100px"
      :close-on-click-modal="false"
    >
      <div class="product-select-content">
        <!-- 筛选条件 -->
        <div class="filter-section" style="margin-bottom: 16px;">
          <el-row :gutter="16">
            <el-col :span="6">
              <el-select 
                v-model="productFilter.shopId" 
                placeholder="选择店铺" 
                clearable 
                filterable
                style="width: 100%;"
                @change="loadProducts"
              >
                <el-option 
                  v-for="shop in shopList" 
                  :key="shop.id" 
                  :label="shop.shopName" 
                  :value="shop.id" 
                />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-select 
                v-model="productFilter.categoryId" 
                placeholder="选择分类" 
                clearable 
                filterable
                style="width: 100%;"
                @change="loadProducts"
              >
                <el-option 
                  v-for="cat in categoryList" 
                  :key="cat.id" 
                  :label="cat.categoryName" 
                  :value="cat.id" 
                />
              </el-select>
            </el-col>
            <el-col :span="8">
              <el-input 
                v-model="productFilter.productName" 
                placeholder="请输入商品名称" 
                clearable
                @keyup.enter="loadProducts"
              />
            </el-col>
            <el-col :span="4">
              <el-button type="primary" @click="loadProducts" icon="Search">搜索</el-button>
            </el-col>
          </el-row>
        </div>

        <!-- 商品列表 -->
        <el-table 
          v-loading="productLoading"
          :data="productList" 
          @selection-change="handleProductSelection"
          max-height="450" border
        >
          <el-table-column type="selection" width="50" />
          <el-table-column label="图片" width="80" >
            <template #default="{ row }">
              <el-image 
                :src="row.mainImage" 
                fit="cover" 
                style="width: 50px; height: 50px; border-radius: 4px;"
              />
            </template>
          </el-table-column>
          <el-table-column label="商品信息" min-width="200" >
            <template #default="{ row }">
              <div>
                <div style="font-weight: 500; margin-bottom: 4px;">{{ row.productName }}</div>
                <div style="font-size: 12px; color: #999;">
                  <span v-if="row.shopName">{{ row.shopName }}</span>
                  <span v-if="row.categoryName" style="margin-left: 8px;">{{ row.categoryName }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="原价" width="100" >
            <template #default="{ row }">
              <div style="color: #909399; text-decoration: line-through;">
                ¥{{ row.originalPrice || row.price }}
              </div>
            </template>
          </el-table-column>
          <el-table-column label="售价" width="100" >
            <template #default="{ row }">
              <div style="color: #f56c6c; font-weight: 500;">
                ¥{{ row.price }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" align="center" />
          <el-table-column prop="salesCount" label="已售" width="80" align="center" />
          <el-table-column label="状态" width="80" align="center" >
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '上架' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 16px; display: flex; justify-content: space-between; align-items: center;">
          <div style="color: #409eff;">
            已选择 {{ selectedProducts.length }} 个商品
          </div>
          <el-pagination
            v-model:current-page="productPagination.current"
            v-model:page-size="productPagination.size"
            :page-sizes="[10, 20, 50]"
            :total="productPagination.total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadProducts"
            @current-change="loadProducts"
          />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="productSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmProducts" :disabled="selectedProducts.length === 0">
          确认添加 {{ selectedProducts.length }} 个商品
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量配置对话框 -->
    <el-dialog 
      v-model="promotionSettingVisible" 
      title="批量设置促销信息" 
      width="700px"
      :close-on-click-modal="false"
    >
      <el-alert 
        type="info" 
        :closable="false" 
        style="margin-bottom: 20px;"
      >
        已选择 <strong>{{ selectedProducts.length }}</strong> 个商品，请批量设置促销信息
      </el-alert>

      <el-form :model="promotionForm" label-width="110px">
        <el-divider content-position="left">基础设置</el-divider>
        
        <el-form-item label="促销类型">
          <el-select v-model="promotionForm.promotionType" style="width: 100%;">
            <el-option label="普通特价" value="normal" />
            <el-option label="秒杀活动" value="flash" />
            <el-option label="限时折扣" value="discount" />
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 4px;">
            不同促销类型会在小程序端以不同样式展示，提高用户点击率
          </div>
        </el-form-item>

        <el-form-item label="促销标签">
          <el-input 
            v-model="promotionForm.promotionLabel" 
            placeholder="例如：限时好价、爆款推荐" 
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="折扣方式">
          <el-radio-group v-model="promotionForm.discountMode">
            <el-radio value="percent">按折扣比例</el-radio>
            <el-radio value="amount">按减价金额</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="promotionForm.discountMode === 'percent'" label="折扣比例">
          <el-slider 
            v-model="promotionForm.discountPercent" 
            :min="10" 
            :max="99" 
            :step="1"
            show-input
            :marks="{ 50: '5折', 70: '7折', 80: '8折', 90: '9折' }"
          />
          <div style="color: #999; font-size: 12px; margin-top: 8px;">
            示例：{{ promotionForm.discountPercent }}% = {{ (promotionForm.discountPercent / 10).toFixed(1) }}折
          </div>
        </el-form-item>

        <el-form-item v-if="promotionForm.discountMode === 'amount'" label="优惠金额">
          <el-input-number 
            v-model="promotionForm.discountAmount" 
            :min="1" 
            :step="10" 
            :precision="2"
            style="width: 200px;"
          />
          <span style="margin-left: 8px;">元</span>
          <div style="color: #999; font-size: 12px; margin-top: 8px;">
            示例：优惠 {{ promotionForm.discountAmount }} 元，原价 100 元，则折后约 {{ 100 - promotionForm.discountAmount }} 元
          </div>
        </el-form-item>

        <el-divider content-position="left">标签设置</el-divider>

        <el-form-item label="商品标签">
          <el-checkbox-group v-model="promotionForm.tags">
            <el-checkbox value="recommend">推荐</el-checkbox>
            <el-checkbox value="hot">热卖</el-checkbox>
            <el-checkbox value="new">新品</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-divider content-position="left">活动时间</el-divider>

        <el-form-item label="活动时间">
          <el-date-picker
            v-model="promotionForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="promotionForm.sortOrder" :min="0" style="width: 150px;" />
          <span style="color: #999; font-size: 12px; margin-left: 12px;">数字越小越靠前</span>
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="promotionForm.status">
            <el-radio :value="1">立即上架</el-radio>
            <el-radio :value="0">暂不上架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="promotionSettingVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPromotion" :loading="submitting">
          确认应用
        </el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑好价商品' : '新增好价商品'" width="600px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-divider content-position="left">选择商品</el-divider>
        
        <el-form-item label="商品" prop="productId">
          <el-button 
            @click="showProductSelector" 
            icon="Search" 
            style="width: 100%; justify-content: flex-start;"
            :type="selectedProduct.id ? 'success' : 'primary'"
          >
            {{ selectedProduct.productName || '请先选择商品' }}
          </el-button>
          
          <!-- 显示已选择的商品信息 -->
          <div v-if="selectedProduct.id" class="selected-product-info" style="margin-top: 12px; padding: 12px; border: 1px solid #e4e7ed; border-radius: 4px; background: #f8f9fa;">
            <div style="display: flex; align-items: center; gap: 12px;">
              <el-image 
                :src="selectedProduct.mainImage" 
                style="width: 60px; height: 60px; border-radius: 4px;"
                fit="cover"
              />
              <div style="flex: 1;">
                <div style="font-weight: 500; margin-bottom: 4px;">{{ selectedProduct.productName }}</div>
                <div style="color: #909399; font-size: 12px;">商品ID: {{ selectedProduct.id }}</div>
                <div style="color: #909399; font-size: 12px; text-decoration: line-through;">原价：¥{{ selectedProduct.originalPrice }}</div>
                <div style="color: #f56c6c; font-weight: 500;">售价：¥{{ selectedProduct.price }}</div>
              </div>
            </div>
          </div>
        </el-form-item>

        <el-divider content-position="left">活动价格</el-divider>
        
        <el-form-item label="活动价格" prop="currentPrice">
          <el-input-number 
            v-model="form.currentPrice" 
            :min="0.01" 
            :step="1" 
            :precision="2" 
            style="width: 100%;" 
            placeholder="请输入活动价格" 
          />
          <div v-if="selectedProduct.price" style="color: #909399; font-size: 12px; margin-top: 4px;">
            原价：¥{{ selectedProduct.price }}，折扣：{{ calculateDiscount() }}
          </div>
        </el-form-item>

        <el-divider content-position="left">促销设置</el-divider>
        
        <el-form-item label="促销类型" prop="promotionType">
          <el-select v-model="form.promotionType" placeholder="请选择促销类型" style="width: 100%;">
            <el-option label="普通特价" value="normal" />
            <el-option label="秒杀活动" value="flash" />
            <el-option label="限时折扣" value="discount" />
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 4px;">
            小程序端用户可以直接查看商品列表、选择商品并加入购物车
          </div>
        </el-form-item>
        
        <el-form-item label="促销标签">
          <el-input v-model="form.promotionLabel" placeholder="例如：限时好价、爆款推荐" maxlength="50" />
        </el-form-item>

        <el-divider content-position="left">库存与销量</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动库存">
              <el-input-number 
                v-model="selectedProduct.stock" 
                :min="0" 
                :step="1" 
                style="width: 100%;" 
                placeholder="请输入活动库存数量"
              />
              <div style="color: #909399; font-size: 12px; margin-top: 4px;">
                商品库存: {{ selectedProduct.productStock || 0 }}，请设置本次活动的库存数量
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="已售数量">
              <el-input-number 
                v-model="form.totalSold" 
                :min="0" 
                :step="1" 
                style="width: 100%;" 
                placeholder="请输入已售数量"
                :disabled="!isEdit"
              />
              <div style="color: #909399; font-size: 12px; margin-top: 4px;">
                {{ isEdit ? '编辑时可手动填写' : '创建时默认为 0' }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">展示设置</el-divider>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :step="1" style="width: 100%;" />
          <div style="color: #999; font-size: 12px; margin-top: 4px;">
            数字越小越靠前显示
          </div>
        </el-form-item>
        
        <el-form-item label="商品标签">
          <el-checkbox-group v-model="form.tags">
            <el-checkbox value="recommend">推荐</el-checkbox>
            <el-checkbox value="hot">热卖</el-checkbox>
            <el-checkbox value="new">新品</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-divider content-position="left">活动时间</el-divider>
        
        <el-form-item label="活动时间">
          <el-date-picker
            v-model="form.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>

        <el-divider content-position="left">状态</el-divider>
        
        <el-form-item label="商品状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 商品选择器对话框 -->
    <el-dialog v-model="productSelectorVisible" title="选择商品" width="800px" :close-on-click-modal="false">
      <div style="margin-bottom: 16px;">
        <el-input 
          v-model="productSearchKeyword" 
          placeholder="请输入商品名称" 
          clearable
          @keyup.enter="searchProducts"
          style="width: 300px; margin-right: 12px;"
        />
        <el-button type="primary" @click="searchProducts" icon="Search">搜索</el-button>
      </div>
      
      <el-table 
        v-loading="productSearchLoading"
        :data="productSearchList" 
        @row-click="selectProduct"
        style="cursor: pointer;"
        max-height="400"
        border
        :key="tableKey"
      >
        <el-table-column label="图片" width="80" >
          <template #default="{ row }">
            <el-image 
              :src="row.mainImage" 
              style="width: 50px; height: 50px; border-radius: 4px;"
              fit="cover"
            />
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="200" >
          <template #default="{ row }">
            <div>
              <div style="font-weight: 500; margin-bottom: 4px;">{{ row.productName }}</div>
              <div style="color: #909399; font-size: 12px;">ID: {{ row.id }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="原价" width="100" >
          <template #default="{ row }">
            <div style="color: #909399; text-decoration: line-through;">
              ¥{{ row.originalPrice || row.price }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="售价" width="100" >
          <template #default="{ row }">
            <div style="color: #f56c6c; font-weight: 500;">
              ¥{{ row.price }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="80" align="center" >
          <template #default="{ row }">
            <span :style="{ color: row.stock > 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div style="margin-top: 16px; text-align: center; color: #909399;">
        点击表格行即可选择商品
      </div>
      
      <template #footer>
        <el-button @click="productSelectorVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const API_BASE = '/api'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const selectedIds = ref([])
const selectedRows = ref([])

// 商品选择弹窗相关状态
const productSelectVisible = ref(false)
const productLoading = ref(false)
const productList = ref([])
const selectedProducts = ref([])
const shopList = ref([])
const categoryList = ref([])
const submitting = ref(false)

const productFilter = reactive({
  shopId: null,
  categoryId: null,
  productName: ''
})

const productPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 批量促销设置弹窗
const promotionSettingVisible = ref(false)
const promotionForm = reactive({
  promotionType: 'normal',
  promotionLabel: '限时好价',
  discountMode: 'percent',
  discountPercent: 70,
  discountAmount: 10,
  tags: [],
  dateRange: [],
  sortOrder: 0,
  status: 1
})

const searchForm = reactive({
  productName: '',
  promotionType: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  productId: null,
  currentPrice: 0,
  promotionType: 'normal',
  promotionLabel: '',
  totalSold: 0,
  sortOrder: 0,
  tags: [],
  dateRange: [],
  status: 1
})

// ѡ�е���Ʒ��Ϣ
const selectedProduct = reactive({
  id: null,
  productName: '',
  mainImage: '',
  price: 0,
  stock: 0
})

// 商品选择器状态
const productSelectorVisible = ref(false)
const productSearchKeyword = ref('')
const productSearchList = ref([])
const productSearchLoading = ref(false)
const tableKey = ref(Date.now())

const formRules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  currentPrice: [{ required: true, message: '请输入活动价格', trigger: 'blur' }],
  promotionType: [{ required: true, message: '请选择促销类型', trigger: 'change' }]
}

// 计算折扣文案
const calculateDiscount = () => {
  if (selectedProduct.price > 0 && form.currentPrice > 0) {
    const discount = (form.currentPrice / selectedProduct.price * 10).toFixed(1)
    return `${discount}折`
  }
  return '--'
}

// 打开商品选择器（单条编辑用）
const showProductSelector = () => {
  productSelectorVisible.value = true
  productSearchKeyword.value = ''
  searchProducts()
}

// 搜索商品列表（单条编辑）
const searchProducts = async () => {
  productSearchLoading.value = true
  try {
    const params = {
      current: 1,
      size: 50,
      status: 1, // 只显示已上架商品
      productName: productSearchKeyword.value
    }
    
    const data = await request.get(`${API_BASE}/product/list`, { params })
    productSearchList.value = data.records || []
  } catch (error) {
    console.error('搜索商品失败:', error)
    ElMessage.error('搜索商品失败')
  } finally {
    productSearchLoading.value = false
  }
}

// 选择商品（单条编辑）
const selectProduct = (product) => {
  // 原价优先使用originalPrice，如果没有则使用price
  const originalPrice = product.originalPrice || product.price
  // 售价使用price
  const salePrice = product.price
  
  Object.assign(selectedProduct, {
    id: product.id,
    productName: product.productName,
    mainImage: product.mainImage,
    originalPrice: originalPrice, // 商品原价
    price: salePrice, // 商品售价
    productStock: product.stock || 0, // 保存商品原始库存作为参考
    stock: '' // 留空，让用户手动输入活动库存
  })
  
  form.productId = product.id
  productSelectorVisible.value = false
  
  // 自动将活动价格设置为售价的 90%
  if (salePrice > 0) {
    form.currentPrice = (salePrice * 0.9).toFixed(2)
  }
}

// 获取促销类型对应的标签样式
const getPromotionTypeTag = (type) => {
  const map = {
    'normal': '',
    'flash': 'danger',
    'discount': 'warning'
  }
  return map[type] || ''
}

// 获取促销类型的展示文案
const getPromotionTypeText = (type) => {
  const map = {
    'normal': '普通特价',
    'flash': '秒杀活动',
    'discount': '限时折扣'
  }
  return map[type] || '未知'
}

// 获取活动时间状态文案
const getActivityStatusText = (row) => {
  if (!row.startTime || !row.endTime) {
    return '未配置'
  }
  const now = new Date().getTime()
  const startTime = new Date(row.startTime).getTime()
  const endTime = new Date(row.endTime).getTime()
  
  if (now < startTime) {
    return '未开始'
  } else if (now > endTime) {
    return '已结束'
  } else {
    return '进行中'
  }
}

// ��ȡ�״̬��ǩ����
const getActivityStatusType = (row) => {
  if (!row.startTime || !row.endTime) {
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

// 加载好价列表
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    
    const data = await request.get(`${API_BASE}/good-price/list`, { params })
    // 处理图片 URL
    tableData.value = (data.records || []).map(item => ({
      ...item,
      productImage: getImageUrl(item.productImage)
    }))
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载好价列表失败:', error)
    ElMessage.error('加载好价列表失败')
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
  searchForm.productName = ''
  searchForm.promotionType = ''
  searchForm.status = null
  pagination.current = 1
  loadData()
}

// 添加商品 - 跳转到详情页
const handleAdd = () => {
  router.push('/marketing/good-price/add')
}

// 查看 - 跳转到详情页
const handleView = (row) => {
  router.push(`/marketing/good-price/view/${row.id}`)
}

// 编辑单条好价 - 跳转到详情页
const handleEdit = (row) => {
  router.push(`/marketing/good-price/edit/${row.id}`)
}

// 删除单条好价
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该好价商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request.delete(`${API_BASE}/good-price/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 切换单条状态（上架/下架）
const handleToggleStatus = async (row) => {
  try {
    await request.put(`${API_BASE}/good-price/${row.id}/toggle-status`)
    ElMessage.success('状态切换成功')
    loadData()
  } catch (error) {
    console.error('状态切换失败:', error)
    ElMessage.error('状态切换失败')
  }
}

// 提交单条好价表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    // 组装提交数据，映射到后端字段格式
    // 原价使用商品原价（originalPrice），折扣率基于售价计算
    const submitData = {
      id: form.id,
      productId: form.productId,
      productName: selectedProduct.productName,
      productImage: selectedProduct.mainImage,
      originalPrice: selectedProduct.originalPrice, // 使用商品原价
      currentPrice: form.currentPrice,
      discountRate: selectedProduct.price > 0 ? (form.currentPrice / selectedProduct.price).toFixed(3) : 0,
      promotionType: form.promotionType,
      promotionLabel: form.promotionLabel,
      stock: selectedProduct.stock || 0,
      totalSold: form.totalSold || 0,
      sortOrder: form.sortOrder || 0,
      isRecommend: form.tags.includes('recommend') ? 1 : 0,
      isHot: form.tags.includes('hot') ? 1 : 0,
      isNew: form.tags.includes('new') ? 1 : 0,
      startTime: form.dateRange && form.dateRange[0] ? form.dateRange[0] : null,
      endTime: form.dateRange && form.dateRange[1] ? form.dateRange[1] : null,
      status: form.status
    }
    
    console.log('提交数据:', submitData)
    
    const url = isEdit.value 
      ? `${API_BASE}/good-price/${form.id}` 
      : `${API_BASE}/good-price`
    
    const method = isEdit.value ? 'put' : 'post'
    await request[method](url, submitData)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error(`提交失败: ${error.response?.data?.message || error.message}`)
    }
  }
}

// 重置单条表单
const resetForm = () => {
  Object.assign(form, {
    id: null,
    productId: null,
    currentPrice: 0,
    promotionType: 'normal',
    promotionLabel: '',
    totalSold: 0,
    sortOrder: 0,
    tags: [],
    dateRange: [],
    status: 1
  })
  
  // 清空已选择商品信息
  Object.assign(selectedProduct, {
    id: null,
    productName: '',
    mainImage: '',
    price: 0,
    stock: 0
  })
}

// 多选变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
  selectedRows.value = selection
}

// 批量上架
const handleBatchOnline = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要上架的商品')
    return
  }
  
  try {
    await request.put(`${API_BASE}/good-price/batch-online`, selectedIds.value)
    ElMessage.success('批量上架成功')
    loadData()
  } catch (error) {
    console.error('批量上架失败:', error)
    ElMessage.error('批量上架失败')
  }
}

// 批量下架
const handleBatchOffline = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要下架的商品')
    return
  }
  
  try {
    await request.put(`${API_BASE}/good-price/batch-offline`, selectedIds.value)
    ElMessage.success('批量下架成功')
    loadData()
  } catch (error) {
    console.error('批量下架失败:', error)
    ElMessage.error('批量下架失败')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 个好价商品吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await request.delete(`${API_BASE}/good-price/batch`, {
      data: selectedIds.value
    })
    ElMessage.success('批量删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// ========== 批量商品选择相关 ==========

// 打开批量选择商品弹窗
const handleSelectProducts = async () => {
  productSelectVisible.value = true
  selectedProducts.value = []
  productPagination.current = 1
  
  // 加载店铺、分类和商品列表
  await Promise.all([
    loadShops(),
    loadCategories(),
    loadProducts()
  ])
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const data = await request.get(`${API_BASE}/shops/list`, {
      params: { current: 1, size: 1000, status: 1 }
    })
    shopList.value = data.records || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const data = await request.get(`${API_BASE}/category/list`, {
      params: { current: 1, size: 1000 }
    })
    categoryList.value = data.records || []
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

// 加载商品列表（批量弹窗）
const loadProducts = async () => {
  productLoading.value = true
  try {
    const params = {
      current: productPagination.current,
      size: productPagination.size,
      status: 1,  // 只显示已上架商品
      ...productFilter
    }
    
    const data = await request.get(`${API_BASE}/product/list`, { params })
    productList.value = data.records || []
    productPagination.total = data.total || 0
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    productLoading.value = false
  }
}

// 商品多选变化
const handleProductSelection = (selection) => {
  selectedProducts.value = selection
}

// 确认选择的商品，进入批量配置步骤
const handleConfirmProducts = () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  // 重置批量促销表单
  productSelectVisible.value = false
  productPagination.current = 1
  
  promotionForm.promotionType = 'normal'
  promotionForm.promotionLabel = '限时好价'
  promotionForm.discountMode = 'percent'
  promotionForm.discountPercent = 70
  promotionForm.discountAmount = 10
  promotionForm.tags = []
  promotionForm.dateRange = []
  promotionForm.sortOrder = 0
  promotionForm.status = 1
}

// 提交批量促销配置
const handleSubmitPromotion = async () => {
  // 校验活动时间
  if (!promotionForm.dateRange || promotionForm.dateRange.length !== 2) {
    ElMessage.warning('请选择活动时间')
    return
  }
  
  submitting.value = true
  try {
    // 组装要批量新增的好价商品列表
    const goodPriceList = selectedProducts.value.map((product, index) => {
      // �����ۺ��
      let currentPrice
      let discountRate
      
      if (promotionForm.discountMode === 'percent') {
        // 按折扣比例计算
        currentPrice = product.price * (promotionForm.discountPercent / 100)
        discountRate = promotionForm.discountPercent / 100
      } else {
        // 按减价金额计算
        currentPrice = product.price - promotionForm.discountAmount
        discountRate = currentPrice / product.price
      }
      
      // 保留两位小数
      currentPrice = parseFloat(currentPrice.toFixed(2))
      discountRate = parseFloat(discountRate.toFixed(2))
      
      // 确保价格不为负数
      if (currentPrice < 0.01) {
        currentPrice = 0.01
        discountRate = 0.01 / product.price
      }
      
      return {
        productId: product.id,
        productName: product.productName,
        productImage: product.mainImage || product.images,
        originalPrice: product.originalPrice || product.price,
        currentPrice: currentPrice,
        discountRate: discountRate,
        promotionType: promotionForm.promotionType,
        promotionLabel: promotionForm.promotionLabel || '限时好价',
        stock: product.stock || 0,
        totalSold: 0,
        isRecommend: promotionForm.tags.includes('recommend') ? 1 : 0,
        isHot: promotionForm.tags.includes('hot') ? 1 : 0,
        isNew: promotionForm.tags.includes('new') ? 1 : 0,
        sortOrder: promotionForm.sortOrder + index,
        startTime: promotionForm.dateRange[0],
        endTime: promotionForm.dateRange[1],
        status: promotionForm.status
      }
    })
    
    // 调用批量新增接口
    await request.post(`${API_BASE}/good-price/batch-add`, goodPriceList)
    ElMessage.success(`成功为 ${goodPriceList.length} 个商品创建好价`)
    promotionSettingVisible.value = false
    selectedProducts.value = []
    loadData()
  } catch (error) {
    console.error('批量创建好价失败:', error)
    ElMessage.error('批量创建好价失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.good-price-page {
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

.good-price-page-inner {
  padding: 20px;
}

.actions-section {
  margin-bottom: 20px;
}

.search-section {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-divider {
  margin: 20px 0;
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
