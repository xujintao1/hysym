<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2 class="page-title">商品列表</h2>
      <p class="header-desc">管理商品信息，包括商品审核、上下架、编辑等操作</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">商品总数</div>
              <div class="admin-metric-value">{{ pagination.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><Top /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已上架</div>
              <div class="admin-metric-value metric-value-success">{{ onShelfCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-gray">
              <el-icon><Bottom /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已下架</div>
              <div class="admin-metric-value metric-value-info">{{ offShelfCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">待审核</div>
              <div class="admin-metric-value metric-value-warning">{{ pendingAuditCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab分类 -->
    <el-tabs v-model="activeTab" class="admin-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部商品" name="all">
        <template #label>
          <span class="tab-label">
            <el-icon><List /></el-icon>
            全部
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="pending">
        <template #label>
          <span class="tab-label">
            <el-icon><Clock /></el-icon>
            待审核
            <el-badge v-if="pendingAuditCount" :value="pendingAuditCount" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="已上架" name="online">
        <template #label>
          <span class="tab-label">
            <el-icon><Select /></el-icon>
            已上架
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="已下架" name="offline">
        <template #label>
          <span class="tab-label">
            <el-icon><Remove /></el-icon>
            已下架
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="已拒绝" name="rejected">
        <template #label>
          <span class="tab-label">
            <el-icon><CloseBold /></el-icon>
            已拒绝
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="search-area">
          <el-select v-model="searchForm.shopId" placeholder="所属店铺" clearable style="width: 130px">
            <el-option v-for="shop in shopList" :key="shop.id" :label="shop.shopName" :value="shop.id" />
          </el-select>
          <el-select v-model="searchForm.categoryId" placeholder="商品分类" clearable filterable style="width: 130px">
            <el-option v-for="category in categoryList" :key="category.id" :label="category.displayName" :value="category.id" />
          </el-select>
          <el-select v-model="searchForm.brandId" placeholder="所属品牌" clearable style="width: 120px">
            <el-option v-for="brand in brandList" :key="brand.id" :label="brand.name" :value="brand.id" />
          </el-select>
          <el-input v-model="searchForm.productName" placeholder="商品名称" clearable style="width: 140px" />
          <el-select v-model="searchForm.auditStatus" placeholder="审核状态" clearable style="width: 110px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="上架状态" clearable style="width: 110px">
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch" :icon="Search">查询</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
        </div>
        <div class="action-area">
          <!-- 待审核Tab显示批量审核按钮 -->
          <template v-if="activeTab === 'pending'">
            <el-button type="success" @click="handleBatchAudit(1)" :disabled="!selectedIds.length">
              <el-icon><Select /></el-icon>
              批量通过{{ selectedIds.length ? `(${selectedIds.length})` : '' }}
            </el-button>
            <el-button type="danger" @click="handleBatchAudit(2)" :disabled="!selectedIds.length">
              <el-icon><CloseBold /></el-icon>
              批量拒绝{{ selectedIds.length ? `(${selectedIds.length})` : '' }}
            </el-button>
          </template>
          <!-- 其他Tab显示常规按钮 -->
          <template v-else>
            <el-button type="success" @click="handleAdd" :icon="Plus">新增商品</el-button>
          </template>
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="主图" width="80" align="center" >
          <template #default="scope">
            <el-image
              :src="scope.row.mainImage"
              style="width: 50px; height: 50px; border-radius: 6px; cursor: pointer;"
              fit="cover"
              :preview-src-list="[scope.row.mainImage]"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
          </template>
        </el-table-column>
        <el-table-column label="轮播图" width="90" align="center" >
          <template #default="scope">
            <el-tooltip 
              v-if="getCarouselCount(scope.row.images) > 0" 
              :content="`${getCarouselCount(scope.row.images)}张轮播图`" 
              placement="top"
            >
              <el-tag type="success" size="small">
                {{ getCarouselCount(scope.row.images) }}张
              </el-tag>
            </el-tooltip>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="shopName" label="店铺" min-width="120" show-overflow-tooltip />
        <el-table-column prop="shopAddress" label="店铺地址" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.shopAddress || scope.row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="brandName" label="品牌" min-width="100" align="center" >
          <template #default="scope">
            <span v-if="scope.row.brandName">{{ scope.row.brandName }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="售价" min-width="90" align="right" >
          <template #default="scope">
            <span class="amount-text">￥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" min-width="90" align="right" >
          <template #default="scope">
            <span v-if="scope.row.originalPrice" style="text-decoration: line-through; color: #999;">￥{{ scope.row.originalPrice }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" min-width="70" align="center" />
        <el-table-column prop="salesCount" label="销量" min-width="70" align="center" />
        <el-table-column label="审核状态" min-width="90" align="center" >
          <template #default="scope">
            <el-tag
              :type="getAuditStatusType(scope.row.auditStatus)"
              size="small"
            >
              {{ getAuditStatusText(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上架状态" min-width="90" align="center" >
          <template #default="scope">
            <!-- 只有审核通过的商品才显示上架状态 -->
            <el-tag
              v-if="scope.row.auditStatus === 1"
              :type="scope.row.status === 1 ? 'success' : 'info'"
              size="small"
            >
              {{ scope.row.status === 1 ? '已上架' : '已下架' }}
            </el-tag>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="中恒好价" min-width="110" align="center" >
          <template #default="scope">
            <el-tag
              v-if="scope.row.goodPriceStatus === 1"
              type="success"
              size="small"
              effect="dark"
            >
              促销中
            </el-tag>
            <el-tag
              v-else-if="scope.row.goodPriceStatus === 2"
              type="warning"
              size="small"
            >
              待生效
            </el-tag>
            <el-tag
              v-else-if="scope.row.goodPriceStatus === 3"
              type="info"
              size="small"
            >
              已结束
            </el-tag>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="推荐" min-width="60" align="center" >
          <template #default="scope">
            <el-tag
              v-if="scope.row.isRecommend === 1"
              type="warning"
              size="small"
            >
              ⭐
            </el-tag>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="150" align="center" >
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right" >
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleView(scope.row)">
              查看
            </el-button>
            
            <!-- 待审核状态：显示审核按钮 -->
            <template v-if="scope.row.auditStatus === 0">
              <el-button size="small" type="success" @click="handleAudit(scope.row, 1)">
                通过
              </el-button>
              <el-button size="small" type="danger" @click="handleAudit(scope.row, 2)">
                拒绝
              </el-button>
            </template>
            
            <!-- 已通过审核：显示编辑、上下架 -->
            <template v-else-if="scope.row.auditStatus === 1">
              <el-button size="small" @click="handleEdit(scope.row)">
                编辑
              </el-button>
              <el-button
                size="small"
                :type="scope.row.status === 1 ? 'warning' : 'success'"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '下架' : '上架' }}
              </el-button>
            </template>
            
            <!-- 已拒绝：显示重新审核 -->
            <template v-else-if="scope.row.auditStatus === 2">
              <el-button size="small" type="success" @click="handleAudit(scope.row, 1)">
                重新通过
              </el-button>
              <el-button size="small" type="warning" @click="handleAudit(scope.row, 0)">
                重置待审
              </el-button>
            </template>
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

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '新增商品'"
      width="800px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属店铺" prop="shopId">
              <el-select v-model="form.shopId" placeholder="请选择店铺" style="width: 100%">
                <el-option
                  v-for="shop in shopList"
                  :key="shop.id"
                  :label="shop.shopName"
                  :value="shop.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="form.productName" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="productCode">
              <el-input v-model="form.productCode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属品牌" prop="brandId">
              <el-select v-model="form.brandId" placeholder="请选择品牌" clearable style="width: 100%">
                <el-option
                  v-for="brand in brandList"
                  :key="brand.id"
                  :label="brand.name"
                  :value="brand.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryPath">
              <el-cascader
                v-model="form.categoryPath"
                :options="categoryTreeData"
                :props="{
                  value: 'id',
                  label: 'name',
                  children: 'children',
                  checkStrictly: false,
                  emitPath: true
                }"
                placeholder="请选择分类（父子类）"
                clearable
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="售价" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="销量">
              <el-input-number v-model="form.salesCount" :min="0" style="width: 100%" :disabled="!isEdit" />
              <div v-if="!isEdit" style="color: #999; font-size: 12px;">新增商品销量默认为0</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="主图" prop="mainImage">
          <ImageUpload 
            v-model="form.mainImage" 
            placeholder="上传商品主图"
            tip="建议尺寸: 800x800px, 支持jpg/png格式, 不超2MB"
          />
        </el-form-item>
        
        <el-form-item label="轮播图" prop="images">
          <MultiImageUpload 
            v-model="form.images" 
            :max-count="5"
            placeholder="上传商品轮播图（最多5张）"
            tip="建议尺寸: 750x750px, 支持jpg/png格式, 单张不超2MB"
          />
          <div style="color: #999; font-size: 12px; margin-top: 8px;">
            ℹ️ 轮播图用于小程序商品详情页显示，如不上传则使用主图
          </div>
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>

        <el-form-item label="商品规格">
          <SpecificationEditor 
            v-model="form.specifications" 
            tip="配置商品规格（如颜色、尺码），用户在小程序购买时需要选择规格。不配置规格则视为无规格商品"
          />
          <div style="color: #999; font-size: 12px; margin-top: 8px;">
            ℹ️ 示例：添加"颜色"规格，值为"黑色、白色、红色"；添加"尺码"规格，值为"S、M、L、XL"
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1" value="1">上架</el-radio>
                <el-radio :value="0" value="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否推荐">
              <el-radio-group v-model="form.isRecommend">
                <el-radio :value="1" value="1">是</el-radio>
                <el-radio :value="0" value="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看商品详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="商品详情" width="800px">
      <div class="product-detail" v-if="viewProduct">
        <el-row :gutter="20">
          <el-col :span="10">
            <div class="product-images">
              <!-- 主图 -->
              <el-image
                v-if="viewProduct.mainImage"
                :src="viewProduct.mainImage"
                fit="cover"
                style="width: 100%; height: 300px; border-radius: 8px; cursor: pointer;"
                :preview-src-list="getPreviewImages(viewProduct)"
                :z-index="3000"
                preview-teleported
                hide-on-click-modal
              />
              <div v-else class="no-image">暂无图片</div>
              
              <!-- 轮播图缩略图 -->
              <div class="carousel-thumbnails" v-if="parseCarouselImages(viewProduct.images).length > 0">
                <div class="thumbnail-label">轮播图 ({{ parseCarouselImages(viewProduct.images).length }}张)</div>
                <div class="thumbnail-list">
                  <el-image
                    v-for="(img, idx) in parseCarouselImages(viewProduct.images)"
                    :key="idx"
                    :src="img"
                    fit="cover"
                    class="thumbnail-item"
                    :preview-src-list="getPreviewImages(viewProduct)"
                    :initial-index="idx + 1"
                    :z-index="3000"
                    preview-teleported
                    hide-on-click-modal
                  />
                </div>
              </div>
              <div v-else class="no-carousel">
                <span style="color: #999; font-size: 12px;">暂无轮播图</span>
              </div>
            </div>
          </el-col>
          <el-col :span="14">
            <div class="product-info">
              <h2 class="product-name">{{ viewProduct.productName }}</h2>
              <div class="info-row">
                <span class="label">商品编码：</span>
                <span class="value">{{ viewProduct.productCode || '-' }}</span>
              </div>
              <div class="info-row">
                <span class="label">所属店铺：</span>
                <span class="value">{{ viewProduct.shopName || getShopName(viewProduct.shopId) }}</span>
              </div>
              <div class="info-row">
                <span class="label">所属分类：</span>
                <span class="value">{{ viewProduct.categoryName || getCategoryName(viewProduct.categoryId) }}</span>
              </div>
              <div class="info-row">
                <span class="label">所属品牌：</span>
                <span class="value">{{ viewProduct.brandName || getBrandName(viewProduct.brandId) }}</span>
              </div>
              <div class="info-row price-row">
                <span class="label">售价：</span>
                <span class="price">¥{{ viewProduct.price }}</span>
                <span v-if="viewProduct.originalPrice" class="original-price">¥{{ viewProduct.originalPrice }}</span>
              </div>
              <div class="info-row">
                <span class="label">库存：</span>
                <span class="value">{{ viewProduct.stock }} 件</span>
              </div>
              <div class="info-row">
                <span class="label">销量：</span>
                <span class="value">{{ viewProduct.salesCount || 0 }} 件</span>
              </div>
              <div class="info-row">
                <span class="label">状态：</span>
                <el-tag :type="viewProduct.status === 1 ? 'success' : 'danger'" size="small">
                  {{ viewProduct.status === 1 ? '上架' : '下架' }}
                </el-tag>
                <el-tag v-if="viewProduct.isRecommend === 1" type="warning" size="small" style="margin-left: 8px">推荐</el-tag>
              </div>
              <div class="info-row">
                <span class="label">创建时间：</span>
                <span class="value">{{ formatDateTime(viewProduct.createTime) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-divider />
        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ viewProduct.description || '暂无描述' }}</p>
        </div>
        <el-divider v-if="viewProduct.specifications" />
        <div class="product-specs" v-if="viewProduct.specifications">
          <h3>商品规格</h3>
          <div class="specs-list">
            <template v-for="(spec, index) in parseSpecifications(viewProduct.specifications)" :key="index">
              <div class="spec-item">
                <span class="spec-name">{{ spec.name }}：</span>
                <el-tag v-for="(value, vIndex) in spec.values" :key="vIndex" size="small" style="margin-right: 8px; margin-bottom: 8px">
                  {{ value }}
                </el-tag>
              </div>
            </template>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button v-if="viewProduct && viewProduct.auditStatus === 1" type="primary" @click="handleEdit(viewProduct); viewDialogVisible = false">编辑</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="填写拒绝原因" width="500px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" required>
          <el-input 
            v-model="rejectForm.remark" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入拒绝原因，将通知商户"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, List, Clock, Select, Remove, CloseBold, Goods, Top, Bottom } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'
import MultiImageUpload from '@/components/MultiImageUpload.vue'
import SpecificationEditor from '@/components/SpecificationEditor.vue'
import { 
  getProductList, 
  getProductById,
  createProduct, 
  updateProduct, 
  deleteProduct, 
  onlineProduct, 
  offlineProduct,
  auditProduct
} from '@/api/product'
import { getAllShops } from '@/api/shop'
import { getCategoryTree } from '@/api/category'
import { getActiveBrands } from '@/api/brand'
import { processProductList, getImageUrl } from '@/utils/image'
import request from '@/utils/request'

// 路由
const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const selectedIds = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const viewDialogVisible = ref(false)
const viewProduct = ref(null)
const rejectDialogVisible = ref(false)
const activeTab = ref('all')  // Tab当前选中项

// 统计数据（从后端API获取，不再从当前页数据计算）
const productStats = ref({
  onShelfCount: 0,
  offShelfCount: 0,
  pendingAuditCount: 0
})
const onShelfCount = computed(() => productStats.value.onShelfCount)
const offShelfCount = computed(() => productStats.value.offShelfCount)
const pendingAuditCount = computed(() => productStats.value.pendingAuditCount)
const formRef = ref(null)
const shopList = ref([])
const categoryList = ref([])
const categoryTreeData = ref([])  // 分类树形数据
const brandList = ref([])

// 搜索表单
const searchForm = reactive({
  shopId: null,
  categoryId: null,
  brandId: null,
  productName: '',
  auditStatus: null,  // 审核状态
  status: null
})

// 拒绝表单
const rejectForm = reactive({
  productId: null,
  remark: ''
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 编辑表单
const form = reactive({
  id: null,
  shopId: null,
  brandId: null,
  categoryId: null,
  categoryPath: [],  // 级联选择器的[父分类ID, 子分类ID]
  productName: '',
  productCode: '',
  mainImage: '',
  images: '',  // 商品图片（多图，JSON字符串）
  price: 0,
  originalPrice: null,
  stock: 0,
  description: '',
  specifications: '',  // 商品规格（JSON字符串）
  status: 1,
  isRecommend: 0
})

// 表单验证规则
const rules = {
  shopId: [
    { required: true, message: '请选择所属店铺', trigger: 'change' }
  ],
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  mainImage: [
    { required: true, message: '请上传商品主图', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ]
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const response = await getAllShops()
    shopList.value = response || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 加载分类列表（平铺，用于搜索）
const loadCategories = async () => {
  try {
    const tree = await getCategoryTree()
    // 转换为平铺列表用于搜索下拉框
    const flatList = []
    const flatten = (nodes, parentName = '') => {
      nodes.forEach(node => {
        const displayName = parentName ? `${parentName} / ${node.name}` : node.name
        flatList.push({
          id: node.id,
          name: node.name,
          displayName: displayName
        })
        if (node.children && node.children.length > 0) {
          flatten(node.children, displayName)
        }
      })
    }
    flatten(tree)
    categoryList.value = flatList
    categoryTreeData.value = tree  // 保存树形数据供级联选择器使用
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

// 加载品牌列表
const loadBrands = async () => {
  try {
    const response = await getActiveBrands()
    brandList.value = response || []
  } catch (error) {
    console.error('加载品牌列表失败:', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      shopId: searchForm.shopId || undefined,
      brandId: searchForm.brandId || undefined,
      productName: searchForm.productName || undefined,
      auditStatus: searchForm.auditStatus !== null ? searchForm.auditStatus : undefined,  // 审核状态
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    
    const response = await getProductList(params)
    // 处理图片URL
    tableData.value = processProductList(response.records || [])
    pagination.total = response.total || 0
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载商品统计数据
const loadProductStats = async () => {
  try {
    const response = await request.get('/api/product/statistics')
    if (response) {
      productStats.value = {
        onShelfCount: response.onShelfCount || 0,
        offShelfCount: response.offShelfCount || 0,
        pendingAuditCount: response.pendingCount || 0
      }
    }
  } catch (error) {
    console.error('加载商品统计失败:', error)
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
    shopId: null,
    categoryId: null,
    brandId: null,
    productName: '',
    auditStatus: null,
    status: null
  })
  activeTab.value = 'all'
  handleSearch()
}

// Tab切换
const handleTabChange = (tabName) => {
  // 根据Tab自动设置筛选条件
  switch (tabName) {
    case 'pending':
      searchForm.auditStatus = 0
      searchForm.status = null
      break
    case 'online':
      searchForm.auditStatus = 1
      searchForm.status = 1
      break
    case 'offline':
      searchForm.auditStatus = 1
      searchForm.status = 0
      break
    case 'rejected':
      searchForm.auditStatus = 2
      searchForm.status = null
      break
    default:  // all
      searchForm.auditStatus = null
      searchForm.status = null
  }
  pagination.current = 1
  loadData()
}

// 审核状态文本
const getAuditStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

// 审核状态类型
const getAuditStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 审核商品
const handleAudit = async (product, auditStatus) => {
  // 如果是拒绝，显示拒绝原因对话框
  if (auditStatus === 2) {
    rejectForm.productId = product.id
    rejectForm.remark = ''
    rejectDialogVisible.value = true
    return
  }
  
  const actionText = auditStatus === 1 ? '通过审核' : '重置为待审核'
  
  try {
    await ElMessageBox.confirm(`确定${actionText}该商品吗？`, '确认操作', {
      type: 'warning'
    })
    
    await auditProduct(product.id, { auditStatus, auditRemark: '' })
    ElMessage.success(`${actionText}成功`)
    loadData()
    loadProductStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 确认拒绝
const confirmReject = async () => {
  if (!rejectForm.remark.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    // 判断是单个还是批量
    if (Array.isArray(rejectForm.productId)) {
      // 批量拒绝
      const promises = rejectForm.productId.map(id => 
        auditProduct(id, { auditStatus: 2, auditRemark: rejectForm.remark })
      )
      await Promise.all(promises)
      ElMessage.success(`已批量拒绝 ${rejectForm.productId.length} 个商品`)
      selectedIds.value = []
    } else {
      // 单个拒绝
      await auditProduct(rejectForm.productId, { 
        auditStatus: 2, 
        auditRemark: rejectForm.remark 
      })
      ElMessage.success('已拒绝该商品')
    }
    
    rejectDialogVisible.value = false
    loadData()
    loadProductStats()
  } catch (error) {
    console.error('拒绝操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 批量审核
const handleBatchAudit = async (auditStatus) => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要审核的商品')
    return
  }
  
  // 如果是批量拒绝，显示拒绝原因对话框
  if (auditStatus === 2) {
    rejectForm.productId = selectedIds.value  // 存储批量 ID
    rejectForm.remark = ''
    rejectDialogVisible.value = true
    return
  }
  
  const actionText = auditStatus === 1 ? '通过' : '重置'
  
  try {
    await ElMessageBox.confirm(
      `确定批量${actionText}选中的 ${selectedIds.value.length} 个商品吗？`, 
      '确认操作', 
      { type: 'warning' }
    )
    
    // 逐个审核
    const promises = selectedIds.value.map(id => 
      auditProduct(id, { auditStatus, auditRemark: '' })
    )
    await Promise.all(promises)
    
    ElMessage.success(`批量${actionText}成功`)
    selectedIds.value = []
    loadData()
    loadProductStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 查看商品详情 - 跳转到详情页面
const handleView = (row) => {
  router.push(`/product/detail/${row.id}`)
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  // 处理ISO格式的日期时间（带T的格式）
  const date = new Date(dateTime)
  if (isNaN(date.getTime())) return dateTime
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 解析商品规格
const parseSpecifications = (specifications) => {
  if (!specifications) return []
  try {
    const specs = typeof specifications === 'string' ? JSON.parse(specifications) : specifications
    if (Array.isArray(specs)) return specs
    return []
  } catch (e) {
    console.error('解析规格失败:', e)
    return []
  }
}

// 获取店铺名称
const getShopName = (shopId) => {
  const shop = shopList.value.find(s => s.id === shopId)
  return shop ? shop.shopName : '-'
}

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(c => c.id === categoryId)
  return category ? category.displayName : '-'
}

// 获取品牌名称
const getBrandName = (brandId) => {
  const brand = brandList.value.find(b => b.id === brandId)
  return brand ? brand.name : '-'
}

// 获取轮播图数量
const getCarouselCount = (images) => {
  if (!images) return 0
  try {
    const arr = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(arr) ? arr.length : 0
  } catch (e) {
    return 0
  }
}

// 解析轮播图数组
const parseCarouselImages = (images) => {
  if (!images) return []
  try {
    const arr = typeof images === 'string' ? JSON.parse(images) : images
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return []
  }
}

// 获取预览图片列表（主图+轮播图）
const getPreviewImages = (product) => {
  const images = []
  if (product.mainImage) {
    images.push(product.mainImage)
  }
  const carouselImages = parseCarouselImages(product.images)
  return [...images, ...carouselImages]
}

// 新增 - 跳转到新增商品页面
const handleAdd = () => {
  router.push('/product/add')
}

// 编辑 - 跳转到编辑页面
const handleEdit = (row) => {
  router.push(`/product/edit/${row.id}`)
}

// 构建分类路径（从子分类ID反向查找父分类）
const buildCategoryPath = (categoryId, tree) => {
  const path = []
  const findPath = (nodes, targetId, currentPath) => {
    for (const node of nodes) {
      const newPath = [...currentPath, node.id]
      if (node.id === targetId) {
        return newPath
      }
      if (node.children && node.children.length > 0) {
        const result = findPath(node.children, targetId, newPath)
        if (result) return result
      }
    }
    return null
  }
  return findPath(tree, categoryId, []) || []
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该商品吗？', '提示', {
      type: 'warning'
    })
    
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
    loadProductStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除商品失败:', error)
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个商品吗？`, '提示', {
      type: 'warning'
    })
    
    // 调用批量删除API
    await request.delete('/api/product/batch', {
      data: { ids: selectedIds.value }
    })
    
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadData()
    loadProductStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确认${action}该商品吗？`, '提示', {
      type: 'warning'
    })
    
    if (row.status === 1) {
      await offlineProduct(row.id)
    } else {
      await onlineProduct(row.id)
    }
    
    ElMessage.success(`${action}成功`)
    loadData()
    loadProductStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('切换商品状态失败', error)
    }
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 从级联路径中取最后一个ID作为分类ID
        const submitData = { ...form }
        if (submitData.categoryPath && submitData.categoryPath.length > 0) {
          submitData.categoryId = submitData.categoryPath[submitData.categoryPath.length - 1]
        }
        delete submitData.categoryPath  // 删除临时字段
        
        if (isEdit.value) {
          await updateProduct(submitData)
          ElMessage.success('更新成功')
        } else {
          await createProduct(submitData)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('保存商品失败:', error)
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      }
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
  loadShops()
  loadCategories()
  loadBrands()
  loadData()
  loadProductStats()
})
</script>

<style scoped>
.product-page {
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

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  transition: all 0.3s;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: #999;
}

.main-card {
  border-radius: 8px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.search-area {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 表格字体统一 */
:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th .cell) {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

:deep(.el-table td .cell) {
  font-size: 14px;
  color: #333;
}

:deep(.el-table .amount-text) {
  font-size: 14px;
  font-weight: 500;
  color: #f56c6c;
}

.el-image {
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.el-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 商品详情样式 */
.product-detail {
  padding: 10px;
}

.product-images .no-image {
  width: 100%;
  height: 300px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
}

/* 轮播图缩略图样式 */
.carousel-thumbnails {
  margin-top: 12px;
}

.carousel-thumbnails .thumbnail-label {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.carousel-thumbnails .thumbnail-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.carousel-thumbnails .thumbnail-item {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  border: 1px solid #eee;
  cursor: pointer;
}

.carousel-thumbnails .thumbnail-item:hover {
  border-color: #409eff;
}

.no-carousel {
  margin-top: 12px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  text-align: center;
}

.product-info .product-name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px 0;
}

.product-info .info-row {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.product-info .label {
  color: #909399;
  width: 80px;
  flex-shrink: 0;
}

.product-info .value {
  color: #333;
}

.product-info .price-row .price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.product-info .price-row .original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  margin-left: 10px;
}

.product-description h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
}

.product-description p {
  color: #666;
  line-height: 1.6;
}

.product-specs h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
}

.specs-list .spec-item {
  margin-bottom: 12px;
}

.specs-list .spec-name {
  color: #666;
  font-weight: 500;
}

/* Tab样式 */
.status-tabs {
  margin-bottom: 20px;
}

.status-tabs :deep(.el-tabs__header) {
  margin: 0;
  background: #fff;
  border-radius: 12px;
  padding: 8px;
}

.status-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.status-tabs :deep(.el-tabs__item) {
  padding: 12px 32px;
  height: auto;
  border-radius: 8px;
  transition: all 0.3s;
  font-size: 14px;
  min-width: 100px;
  text-align: center;
}

.status-tabs :deep(.el-tabs__item.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.tab-badge {
  margin-left: 4px;
}

.amount-text {
  color: #f56c6c;
  font-weight: 600;
}
</style>
