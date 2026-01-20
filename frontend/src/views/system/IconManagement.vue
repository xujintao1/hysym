<template>
  <div class="icon-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>图标管理</h2>
      <p class="subtitle">管理小程序中各个位置的图标，支持上传SVG/PNG格式。修改后自动生效，无需发版！</p>
    </div>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="management-tabs">
      <el-tab-pane label="图标资源库" name="resources">
      </el-tab-pane>
      <el-tab-pane label="页面图标配置" name="icons">
      </el-tab-pane>
      <el-tab-pane label="版本历史" name="versions">
      </el-tab-pane>
      <el-tab-pane label="操作日志" name="logs">
      </el-tab-pane>
    </el-tabs>

    <!-- 图标资源库Tab -->
    <div v-show="activeTab === 'resources'" class="resource-library">
      <!-- 顶部操作栏 -->
      <div class="resource-toolbar">
        <div class="toolbar-left">
          <el-select v-model="resourceCategory" placeholder="全部分类" clearable @change="loadResources" style="width: 150px">
            <el-option v-for="cat in resourceCategories" :key="cat.key" :label="cat.name" :value="cat.key" />
          </el-select>
          <el-input v-model="resourceKeyword" placeholder="搜索图标名称/标签" clearable @keyup.enter="loadResources" style="width: 200px; margin-left: 10px" />
          <el-button type="primary" @click="loadResources" style="margin-left: 10px">搜索</el-button>
        </div>
        <div class="toolbar-right">
          <el-button type="success" @click="openResourceUpload">
            <el-icon><Plus /></el-icon> 上传图标
          </el-button>
        </div>
      </div>

      <!-- 统计信息 -->
      <div class="resource-stats">
        <span>共 <strong>{{ resourceStats.total || 0 }}</strong> 个图标</span>
        <span style="margin-left: 20px">已启用 <strong>{{ resourceStats.enabled || 0 }}</strong></span>
        <span style="margin-left: 20px">未启用 <strong>{{ resourceStats.disabled || 0 }}</strong></span>
      </div>

      <!-- 资源列表 -->
      <div class="resource-grid">
        <div class="resource-card" v-for="res in resourceList" :key="res.id" :class="{ 'enabled': res.status === 1 }">
          <div class="resource-preview">
            <img :src="baseUrl + res.fileUrl" :alt="res.iconName" />
          </div>
          <div class="resource-info">
            <div class="resource-name">{{ res.iconName }}</div>
            <div class="resource-meta">
              <el-tag size="small">{{ getCategoryName(res.category) }}</el-tag>
              <el-tag v-if="res.status === 1" type="success" size="small">已启用</el-tag>
              <el-tag v-else type="info" size="small">未启用</el-tag>
            </div>
            <div class="resource-tags" v-if="res.tags">{{ res.tags }}</div>
          </div>
          <div class="resource-actions">
            <el-button size="small" type="primary" @click="applyResource(res)">应用</el-button>
            <el-button size="small" @click="editResource(res)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteResourceItem(res)" :disabled="res.status === 1">删除</el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-if="resourceTotal > 0"
        class="pagination"
        :current-page="resourcePage"
        :page-size="resourceSize"
        :total="resourceTotal"
        layout="total, prev, pager, next"
        @current-change="handleResourcePageChange"
      />
    </div>

    <!-- 资源上传对话框 -->
    <el-dialog v-model="resourceUploadVisible" title="上传图标到资源库" width="550px" :close-on-click-modal="false">
      <el-form :model="resourceForm" label-width="100px">
        <el-form-item label="图标名称" required>
          <el-input v-model="resourceForm.iconName" placeholder="如：首页-秒杀图标" />
        </el-form-item>
        <el-form-item label="所属分类" required>
          <el-select v-model="resourceForm.category" placeholder="选择分类" style="width: 100%">
            <el-option v-for="cat in resourceCategories" :key="cat.key" :label="cat.name" :value="cat.key" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标文件" required>
          <el-upload
            ref="resourceUploadRef"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleResourceFileChange"
            accept=".svg,.png"
          >
            <div class="upload-area" v-if="!resourcePreviewUrl">
              <el-icon class="upload-icon"><Plus /></el-icon>
              <div class="upload-text">点击选择图标文件</div>
              <div class="upload-hint">支持 SVG、PNG 格式，≤20KB</div>
            </div>
            <div class="preview-area" v-else>
              <img :src="resourcePreviewUrl" alt="预览" style="max-width: 80px; max-height: 80px" />
              <el-button size="small" @click.stop="clearResourcePreview" style="margin-top: 10px">重新选择</el-button>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="resourceForm.tags" placeholder="多个标签用逗号分隔，如：秒杀,促销" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="resourceForm.remark" type="textarea" placeholder="如：2026春节版秒杀图标" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resourceUploadVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmResourceUpload" :loading="resourceUploading">上传</el-button>
      </template>
    </el-dialog>

    <!-- 资源选择对话框 -->
    <el-dialog v-model="selectResourceVisible" title="从资源库选择图标" width="700px">
      <div class="select-resource-header" v-if="selectingIcon">
        正在为 <strong>{{ selectingIcon.iconName }}</strong> 选择新图标
      </div>
      
      <!-- 筛选区域 -->
      <div class="select-resource-filter">
        <el-input
          v-model="resourceSearchKeyword"
          placeholder="搜索图标名称..."
          clearable
          prefix-icon="Search"
          style="width: 300px; margin-right: 12px;"
        />
        <el-select
          v-model="resourceCategoryFilter"
          placeholder="按分类筛选"
          clearable
          style="width: 200px;"
        >
          <el-option label="全部分类" value="" />
          <el-option 
            v-for="cat in resourceCategories" 
            :key="cat.key" 
            :label="cat.name" 
            :value="cat.key" 
          />
        </el-select>
      </div>
      
      <div class="select-resource-grid">
        <div 
          class="select-resource-item" 
          v-for="res in filteredSelectResourceList" 
          :key="res.id"
          @click="selectAsResource(res)"
        >
          <div class="select-preview">
            <img :src="baseUrl + res.fileUrl" :alt="res.iconName" />
          </div>
          <div class="select-name">{{ res.iconName }}</div>
          <div class="select-category">{{ getCategoryLabel(res.category) }}</div>
        </div>
      </div>
      <el-empty v-if="filteredSelectResourceList.length === 0" description="未找到匹配的图标" />
    </el-dialog>

    <!-- 资源编辑对话框 -->
    <el-dialog v-model="resourceEditVisible" title="编辑图标资源" width="550px" :close-on-click-modal="false">
      <el-form :model="editResourceForm" label-width="80px" v-if="editingResource">
        <el-form-item label="当前图标">
          <div class="edit-icon-section">
            <div class="edit-preview">
              <img :src="editPreviewUrl || (baseUrl + editingResource.fileUrl)" :alt="editingResource.iconName" />
            </div>
            <div class="edit-upload">
              <el-upload
                ref="editUploadRef"
                :auto-upload="false"
                :show-file-list="false"
                accept=".svg,.png"
                :on-change="handleEditFileChange"
              >
                <el-button type="primary" size="small">更换图标</el-button>
              </el-upload>
              <div class="upload-tip">支持 SVG/PNG，≤20KB</div>
              <div v-if="editFile" class="new-file-info">
                <el-tag type="success" size="small">新文件: {{ editFile.name }}</el-tag>
                <el-button type="text" size="small" @click="clearEditFile">取消</el-button>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="图标名称" required>
          <el-input v-model="editResourceForm.iconName" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="editResourceForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in resourceCategories" :key="cat.key" :label="cat.name" :value="cat.key" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="editResourceForm.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editResourceForm.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resourceEditVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEditResource" :loading="resourceEditing">保存</el-button>
      </template>
    </el-dialog>

    <!-- 图标配置Tab内容 -->
    <div v-show="activeTab === 'icons'">
    
    <!-- 发布栏 -->
    <div class="publish-bar">
      <div class="draft-info">
        <span v-if="draftStats.draftCount > 0" class="has-draft">
          <el-icon><Warning /></el-icon>
          有 <strong>{{ draftStats.draftCount }}</strong> 个图标待发布
        </span>
        <span v-else class="no-draft">暂无待发布的修改</span>
      </div>
      <div class="publish-actions">
        <el-button type="success" :disabled="!draftStats.hasDraft" @click="openPublishDialog">
          <el-icon><Check /></el-icon> 发布新版本
        </el-button>
      </div>
    </div>

    <!-- 主内容区：左边管理，右边预览 -->
    <div class="main-content">
      <!-- 左侧：图标管理区 -->
      <div class="management-area">
        <!-- 分组筛选 -->
        <div class="filter-bar">
          <el-radio-group v-model="currentGroup" @change="handleGroupChange">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button 
              v-for="group in iconGroups" 
              :key="group.key" 
              :label="group.key"
            >
              {{ group.name }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- 分组说明 -->
        <div class="group-info" v-if="currentGroupInfo">
          <el-alert :title="currentGroupInfo.description" type="info" :closable="false" />
        </div>

        <!-- 图标列表 -->
    <div class="icon-grid">
      <div 
        class="icon-card" 
        v-for="icon in iconList" 
        :key="icon.id"
        :class="{ 
          'disabled': icon.isActive === 0, 
          'has-draft': icon.hasDraft === 1,
          'header-card': icon.iconGroup === 'header'
        }"
      >
        <!-- 草稿标记 -->
        <div class="draft-badge" v-if="icon.hasDraft === 1">
          <el-tag type="warning" size="small">待发布</el-tag>
        </div>

        <!-- Header背景图预览（大尺寸横幅） -->
        <div v-if="icon.iconGroup === 'header'" class="header-preview">
          <div class="header-preview-box" @click="openSelectResource(icon)">
            <img v-if="hasIcon(icon)" :src="getIconUrl(icon)" :alt="icon.iconName" />
            <div v-else class="header-placeholder">
              <el-icon><Plus /></el-icon>
              <span>点击选择背景图</span>
              <span class="size-hint">建议尺寸: 750×200px</span>
            </div>
          </div>
          <div v-if="icon.hasDraft === 1" class="header-draft-preview">
            <div class="preview-label">草稿预览</div>
            <img :src="baseUrl + icon.draftIconUrl" :alt="icon.iconName" />
          </div>
        </div>

        <!-- 普通图标预览（当前 vs 草稿） -->
        <div v-else class="icon-preview-compare">
          <div class="preview-current">
            <div class="preview-label">当前</div>
            <div class="preview-box" @click="openSelectResource(icon)">
              <img v-if="hasIcon(icon)" :src="getIconUrl(icon)" :alt="icon.iconName" />
              <div v-else class="icon-placeholder"><span>{{ icon.iconName.charAt(0) }}</span></div>
            </div>
          </div>
          <div class="preview-arrow" v-if="icon.hasDraft === 1">→</div>
          <div class="preview-draft" v-if="icon.hasDraft === 1">
            <div class="preview-label">草稿</div>
            <div class="preview-box draft">
              <img :src="baseUrl + icon.draftIconUrl" :alt="icon.iconName" />
            </div>
          </div>
        </div>

        <!-- 图标信息 -->
        <div class="icon-info">
          <div class="icon-name">{{ icon.iconName }}</div>
          <div class="icon-key">{{ icon.iconKey }}</div>
        </div>

        <!-- 操作按钮 -->
        <div class="icon-actions">
          <el-button size="small" type="primary" @click="openSelectResource(icon)">
            {{ icon.iconGroup === 'header' ? '选择背景图' : '选择图标' }}
          </el-button>
          <el-button size="small" type="warning" @click="cancelDraft(icon)" v-if="icon.hasDraft === 1">
            取消草稿
          </el-button>
        </div>
      </div>
    </div>

        <!-- 空状态 -->
        <el-empty v-if="iconList.length === 0 && !loading" description="暂无图标数据" />

        <!-- 加载状态 -->
        <div class="loading-mask" v-if="loading">
          <el-icon class="is-loading"><Loading /></el-icon>
        </div>
      </div>

      <!-- 右侧：手机模拟预览区 -->
      <div class="phone-preview-area">
        <!-- 页面切换按钮 -->
        <div class="phone-page-switch">
          <el-radio-group v-model="previewPage" size="small">
            <el-radio-button label="home">首页</el-radio-button>
            <el-radio-button label="mine">我的</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="phone-frame">
          <div class="phone-header">
            <span class="phone-time">18:00</span>
            <span class="phone-title">{{ previewPage === 'home' ? '商贸城会员' : '我的' }}</span>
            <span class="phone-signal">📶</span>
          </div>
          
          <!-- 首页预览 -->
          <template v-if="previewPage === 'home'">
            <!-- Header背景图预览 - 模拟小程序实际布局 -->
            <div class="phone-header-bg" v-if="headerIcon">
              <img v-if="hasIcon(headerIcon)" :src="getIconUrl(headerIcon)" alt="Header背景" class="header-bg-img" />
              <div class="header-overlay">
                <div class="header-search-row">
                  <div class="header-search-bar">🔍 搜索商贸城好货</div>
                  <div class="header-voucher">🎫<span>卡券包</span></div>
                </div>
              </div>
            </div>
            
            <!-- 模拟首页金刚区 -->
            <div class="phone-content">
              <div class="preview-section">
                <div class="section-title">首页导航预览</div>
                <div class="nav-preview">
                  <div 
                    class="nav-item" 
                    v-for="icon in navIcons" 
                    :key="icon.id"
                    :class="{ 'inactive': icon.isActive === 0 }"
                  >
                    <div class="nav-icon-wrapper">
                      <img v-if="hasIcon(icon)" :src="getIconUrl(icon)" :alt="icon.iconName" />
                      <span v-else class="nav-icon-placeholder">{{ icon.iconName.charAt(0) }}</span>
                    </div>
                    <span class="nav-text">{{ icon.iconName }}</span>
                  </div>
                </div>
              </div>

              <div class="preview-tips">
                <el-icon><InfoFilled /></el-icon>
                <span>上方为小程序首页金刚区预览效果</span>
              </div>
            </div>
          </template>
          
          <!-- 我的页面预览 -->
          <template v-else>
            <div class="phone-content mine-page">
              <!-- 用户卡片模拟 -->
              <div class="mine-user-card">
                <div class="user-avatar">👤</div>
                <div class="user-info">
                  <div class="user-name">微信用户</div>
                  <div class="user-tag">商贸城会员</div>
                </div>
              </div>
              
              <!-- 我的订单 -->
              <div class="preview-section">
                <div class="section-title">我的订单</div>
                <div class="order-status-preview">
                  <div 
                    class="order-status-item" 
                    v-for="icon in mineOrderIcons" 
                    :key="icon.id"
                  >
                    <div class="status-icon-wrapper">
                      <img v-if="hasIcon(icon)" :src="getIconUrl(icon)" :alt="icon.iconName" />
                      <span v-else class="status-icon-placeholder">{{ icon.iconName.charAt(0) }}</span>
                    </div>
                    <span class="status-text">{{ icon.iconName }}</span>
                  </div>
                </div>
              </div>
              
              <!-- 快捷服务 -->
              <div class="preview-section">
                <div class="section-title">快捷服务</div>
                <div class="service-preview">
                  <div 
                    class="service-item" 
                    v-for="icon in mineMenuIcons" 
                    :key="icon.id"
                  >
                    <div class="service-icon-wrapper">
                      <img v-if="hasIcon(icon)" :src="getIconUrl(icon)" :alt="icon.iconName" />
                      <span v-else class="service-icon-placeholder">{{ icon.iconName.charAt(0) }}</span>
                    </div>
                    <span class="service-text">{{ icon.iconName }}</span>
                  </div>
                </div>
              </div>
              
              <div class="preview-tips">
                <el-icon><InfoFilled /></el-icon>
                <span>上方为小程序"我的"页面预览效果</span>
              </div>
            </div>
          </template>
        </div>
      </div>
    </div>
    </div>

    <!-- 版本历史Tab内容 -->
    <div v-show="activeTab === 'versions'" class="version-history">
      <!-- 当前版本信息 -->
      <div class="current-version-bar">
        <div class="version-info">
          <span class="label">当前生效版本：</span>
          <el-tag type="success" size="large">{{ currentVersionInfo.version || 'v1.0.0' }}</el-tag>
          <span class="update-time">更新于 {{ formatTime(currentVersionInfo.updateTime) }}</span>
        </div>
        <div class="version-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>回退后小程序将在下次刷新时加载新版本图标</span>
        </div>
      </div>

      <el-table :data="versionList" v-loading="versionLoading" stripe>
        <el-table-column prop="version" label="版本号" width="120">
          <template #default="{ row }">
            <span :class="{ 'current-version': row.isCurrent === 1 }">{{ row.version }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.operationType === 'rollback' ? 'warning' : 'success'" size="small">
              {{ row.operationType === 'rollback' ? '回退' : '更新' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateContent" label="更新内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="isCurrent" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent === 1" type="primary" size="small">当前生效</el-tag>
            <span v-else class="text-gray">历史版本</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewVersionDetail(row)">
              查看详情
            </el-button>
            <el-button 
              v-if="row.isCurrent !== 1"
              type="warning" 
              size="small" 
              @click="handleRollback(row)"
              :disabled="!row.iconSnapshot"
            >
              回退
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="versionTotal > 0"
        class="pagination"
        :current-page="versionPage"
        :page-size="versionSize"
        :total="versionTotal"
        layout="total, prev, pager, next"
        @current-change="handleVersionPageChange"
      />
    </div>

    <!-- 版本详情对话框 -->
    <el-dialog v-model="versionDetailVisible" title="版本详情" width="700px">
      <div class="version-detail" v-if="viewingVersion">
        <div class="detail-header">
          <div class="detail-item">
            <span class="label">版本号：</span>
            <el-tag>{{ viewingVersion.version }}</el-tag>
          </div>
          <div class="detail-item">
            <span class="label">操作类型：</span>
            <el-tag :type="viewingVersion.operationType === 'rollback' ? 'warning' : 'success'">
              {{ viewingVersion.operationType === 'rollback' ? '回退' : '更新' }}
            </el-tag>
          </div>
          <div class="detail-item">
            <span class="label">操作人：</span>
            <span>{{ viewingVersion.operator }}</span>
          </div>
          <div class="detail-item">
            <span class="label">更新时间：</span>
            <span>{{ formatTime(viewingVersion.createTime) }}</span>
          </div>
        </div>
        <div class="detail-content">
          <span class="label">更新说明：</span>
          <p>{{ viewingVersion.updateContent }}</p>
        </div>
        <div class="detail-snapshot" v-if="versionSnapshot.length > 0">
          <span class="label">图标配置快照：</span>
          <div class="snapshot-grid">
            <div class="snapshot-item" v-for="icon in versionSnapshot" :key="icon.id">
              <div class="snapshot-icon">
                <img v-if="icon.iconUrl" :src="baseUrl + icon.iconUrl" :alt="icon.iconName" />
                <span v-else class="no-icon">无</span>
              </div>
              <div class="snapshot-name">{{ icon.iconName }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="versionDetailVisible = false">关闭</el-button>
        <el-button 
          type="warning" 
          @click="handleRollback(viewingVersion)"
          v-if="viewingVersion && viewingVersion.isCurrent !== 1"
        >
          回退到此版本
        </el-button>
      </template>
    </el-dialog>

    <!-- 操作日志Tab内容 -->
    <div v-show="activeTab === 'logs'" class="operation-logs">
      <el-table :data="logList" v-loading="logLoading" stripe>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getLogTagType(row.operationType)" size="small">
              {{ getLogTypeName(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="iconName" label="图标名称" width="120" />
        <el-table-column prop="versionBefore" label="版本变更" width="150">
          <template #default="{ row }">
            <span v-if="row.versionBefore && row.versionAfter">
              {{ row.versionBefore }} → {{ row.versionAfter }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="操作详情" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="operatorIp" label="IP地址" width="130" />
        <el-table-column prop="createTime" label="操作时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="logTotal > 0"
        class="pagination"
        :current-page="logPage"
        :page-size="logSize"
        :total="logTotal"
        layout="total, prev, pager, next"
        @current-change="handleLogPageChange"
      />
    </div>

    <!-- 上传对话框 -->
    <el-dialog 
      v-model="uploadDialogVisible" 
      title="上传图标" 
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="upload-dialog-content" v-if="selectedIcon">
        <div class="current-icon">
          <div class="label">当前图标</div>
          <div class="preview">
            <img v-if="hasIcon(selectedIcon)" :src="getIconUrl(selectedIcon)" :alt="selectedIcon.iconName" />
            <div v-else class="preview-placeholder">未上传</div>
          </div>
          <div class="info">
            <p><strong>名称：</strong>{{ selectedIcon.iconName }}</p>
            <p><strong>标识：</strong>{{ selectedIcon.iconKey }}</p>
            <p><strong>位置：</strong>{{ selectedIcon.pageLocation }}</p>
          </div>
        </div>

        <el-divider>上传新图标</el-divider>

        <el-upload
          ref="uploadRef"
          class="icon-uploader"
          :auto-upload="false"
          :show-file-list="false"
          :on-change="handleFileChange"
          accept=".svg,.png"
        >
          <div class="upload-area" v-if="!previewUrl">
            <el-icon class="upload-icon"><Plus /></el-icon>
            <div class="upload-text">点击选择图标文件</div>
            <div class="upload-hint">支持 SVG、PNG 格式</div>
          </div>
          <div class="preview-area" v-else>
            <img :src="previewUrl" alt="预览" />
            <div class="preview-actions">
              <el-button size="small" @click.stop="clearPreview">重新选择</el-button>
            </div>
          </div>
        </el-upload>
      </div>

      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUpload" :loading="uploading" :disabled="!selectedFile">
          确认上传
        </el-button>
      </template>
    </el-dialog>

    <!-- 属性编辑对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      title="编辑图标属性" 
      width="550px"
      :close-on-click-modal="false"
    >
      <div class="edit-dialog-content" v-if="editForm">
        <el-form :model="editForm" label-width="100px">
          <el-form-item label="图标名称">
            <el-input v-model="editForm.iconName" placeholder="显示在图标下方的名称" />
          </el-form-item>
          
          <el-form-item label="跳转链接">
            <el-input v-model="editForm.linkUrl" placeholder="如：/pages/member/index" />
          </el-form-item>
          
          <el-form-item label="链接类型">
            <el-select v-model="editForm.linkType" style="width: 100%">
              <el-option label="小程序页面" value="page" />
              <el-option label="H5页面" value="webview" />
              <el-option label="其他小程序" value="miniprogram" />
            </el-select>
          </el-form-item>

          <el-divider>图标样式</el-divider>
          
          <el-form-item label="图标大小">
            <el-slider v-model="editForm.size" :min="24" :max="96" :step="4" show-input />
          </el-form-item>
          
          <el-form-item label="圆角大小">
            <el-slider v-model="editForm.radius" :min="0" :max="24" show-input />
          </el-form-item>
          
          <el-form-item label="启用状态">
            <el-switch v-model="editForm.isActive" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Plus, Loading, InfoFilled, Warning, Check } from '@element-plus/icons-vue'
import { getIcons, getIconGroups, updateIcon, uploadIcon, resetIcon, updateIconAttributes } from '@/api/systemIcon'
import { getIconVersions, rollbackIconVersion, getIconLogs, getResourceCategories, getIconResources, uploadIconResource, updateIconResource, updateIconResourceWithFile, deleteIconResource as deleteResource, getResourceStats, saveIconDraft, cancelIconDraft, getDraftStats, publishDrafts } from '@/api/system'

// 后端基础URL
const baseUrl = import.meta.env.VITE_API_BASE_URL || ''

// Tab状态
const activeTab = ref('resources')

// 手机预览页面切换
const previewPage = ref('home')  // 'home' 或 'mine'

// 状态
const loading = ref(false)
const iconList = ref([])       // 当前分组的图标（用于列表显示）
const allIcons = ref([])       // 所有图标（用于手机预览区）
const iconGroups = ref([])
const currentGroup = ref('')

// 版本历史
const versionLoading = ref(false)
const versionList = ref([])
const versionPage = ref(1)
const versionSize = ref(20)
const versionTotal = ref(0)

// 操作日志
const logLoading = ref(false)
const logList = ref([])
const logPage = ref(1)
const logSize = ref(20)
const logTotal = ref(0)

// 图标资源库
const resourceCategories = ref([])
const resourceList = ref([])
const resourceCategory = ref('')
const resourceKeyword = ref('')
const resourcePage = ref(1)
const resourceSize = ref(20)
const resourceTotal = ref(0)
const resourceStats = ref({ total: 0, enabled: 0, disabled: 0 })
const resourceUploadVisible = ref(false)
const resourceForm = ref({ iconName: '', category: '', tags: '', remark: '' })
const resourceFile = ref(null)
const resourcePreviewUrl = ref('')
const resourceUploading = ref(false)
const resourceUploadRef = ref(null)

// 资源编辑
const resourceEditVisible = ref(false)
const editingResource = ref(null)
const editResourceForm = ref({ iconName: '', category: '', tags: '', remark: '' })
const resourceEditing = ref(false)
const editFile = ref(null)
const editPreviewUrl = ref('')
const editUploadRef = ref(null)

// 草稿与发布
const draftStats = ref({ draftCount: 0, hasDraft: false })
const selectResourceVisible = ref(false)
const selectingIcon = ref(null)
const selectResourceList = ref([])
const resourceSearchKeyword = ref('')  // 资源搜索关键词
const resourceCategoryFilter = ref('')  // 资源分类筛选

// 版本详情
const currentVersionInfo = ref({ version: 'v1.0.0', updateTime: null })
const versionDetailVisible = ref(false)
const viewingVersion = ref(null)
const versionSnapshot = ref([])

// 上传对话框
const uploadDialogVisible = ref(false)
const selectedIcon = ref(null)
const selectedFile = ref(null)
const previewUrl = ref('')
const uploading = ref(false)
const uploadRef = ref(null)

// 编辑对话框
const editDialogVisible = ref(false)
const editForm = ref(null)
const saving = ref(false)

// 计算当前分组信息
const currentGroupInfo = computed(() => {
  if (!currentGroup.value) return null
  return iconGroups.value.find(g => g.key === currentGroup.value)
})

// 计算首页导航图标（用于预览，使用allIcons确保不受分组筛选影响）
const navIcons = computed(() => {
  return allIcons.value.filter(icon => icon.iconGroup === 'home_nav')
})

// 计算"我的"页面订单状态图标
const mineOrderIcons = computed(() => {
  return allIcons.value.filter(icon => icon.iconGroup === 'mine_order')
})

// 计算"我的"页面快捷服务图标
const mineMenuIcons = computed(() => {
  return allIcons.value.filter(icon => icon.iconGroup === 'mine_menu')
})

// 计算Header背景图（用于预览）
const headerIcon = computed(() => {
  return allIcons.value.find(icon => icon.iconGroup === 'header')
})

// 筛选后的资源列表
const filteredSelectResourceList = computed(() => {
  let list = selectResourceList.value || []
  
  // 按分类筛选
  if (resourceCategoryFilter.value) {
    list = list.filter(res => res.category === resourceCategoryFilter.value)
  }
  
  // 按关键词搜索
  if (resourceSearchKeyword.value) {
    const keyword = resourceSearchKeyword.value.toLowerCase()
    list = list.filter(res => 
      res.iconName?.toLowerCase().includes(keyword) ||
      res.tags?.toLowerCase().includes(keyword)
    )
  }
  
  return list
})

// 获取分类标签
const getCategoryLabel = (category) => {
  const cat = resourceCategories.value.find(c => c.key === category)
  return cat ? cat.name : category || '未分类'
}

// 获取图标URL（优先显示草稿，实现实时预览）
const getIconUrl = (icon) => {
  // 优先显示草稿图标（实时预览未发布的修改）
  if (icon.hasDraft === 1 && icon.draftIconUrl) {
    return baseUrl + icon.draftIconUrl
  }
  // 显示已发布的图标
  if (icon.iconUrl) {
    return baseUrl + icon.iconUrl
  }
  // 没有上传图标时返回空（使用占位显示）
  return ''
}

// 检查是否有图标（包含草稿）
const hasIcon = (icon) => {
  return icon && (icon.iconUrl || (icon.hasDraft === 1 && icon.draftIconUrl))
}

// 获取图标样式（用于预览）
const getIconStyle = (icon) => {
  let attrs = { size: 48, radius: 8 }
  if (icon.attributes) {
    try {
      attrs = typeof icon.attributes === 'string' ? JSON.parse(icon.attributes) : icon.attributes
    } catch (e) {
      // 使用默认值
    }
  }
  return {
    width: `${attrs.size || 48}px`,
    height: `${attrs.size || 48}px`,
    borderRadius: `${attrs.radius || 8}px`
  }
}

// 加载图标分组
const loadIconGroups = async () => {
  try {
    const res = await getIconGroups()
    iconGroups.value = res || []
  } catch (error) {
    console.error('加载分组失败:', error)
  }
}

// 加载所有图标（用于手机预览区）
const loadAllIcons = async () => {
  try {
    const res = await getIcons({ current: 1, size: 100 })
    allIcons.value = res?.records || []
    console.log('📌 所有图标加载完成:', allIcons.value.length, '个')
  } catch (error) {
    console.error('加载所有图标失败:', error)
  }
}

// 加载图标列表（当前分组）
const loadIcons = async () => {
  loading.value = true
  try {
    const params = {
      current: 1,
      size: 100
    }
    if (currentGroup.value) {
      params.group = currentGroup.value
    }
    const res = await getIcons(params)
    iconList.value = res?.records || []
    
    // 如果没有分组筛选，同步更新allIcons
    if (!currentGroup.value) {
      allIcons.value = iconList.value
    }
  } catch (error) {
    console.error('加载图标失败:', error)
    ElMessage.error('加载图标失败')
  } finally {
    loading.value = false
  }
}

// 切换分组
const handleGroupChange = () => {
  loadIcons()
}

// 打开上传对话框
const openUploadDialog = (icon) => {
  selectedIcon.value = icon
  selectedFile.value = null
  previewUrl.value = ''
  uploadDialogVisible.value = true
}

// 文件选择变化
const handleFileChange = (file) => {
  const rawFile = file.raw
  
  // 验证文件类型
  const validTypes = ['image/svg+xml', 'image/png']
  if (!validTypes.includes(rawFile.type)) {
    ElMessage.error('只支持SVG和PNG格式')
    return
  }

  // 验证文件大小（2MB）
  if (rawFile.size > 2 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过2MB')
    return
  }

  selectedFile.value = rawFile
  previewUrl.value = URL.createObjectURL(rawFile)
}

// 清除预览
const clearPreview = () => {
  selectedFile.value = null
  previewUrl.value = ''
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

// 确认上传
const confirmUpload = async () => {
  if (!selectedFile.value || !selectedIcon.value) return

  uploading.value = true
  try {
    const res = await uploadIcon(selectedFile.value, selectedIcon.value.iconKey)
    ElMessage.success('上传成功')
    uploadDialogVisible.value = false
    
    // 更新列表中的图标URL
    const index = iconList.value.findIndex(i => i.id === selectedIcon.value.id)
    if (index !== -1) {
      iconList.value[index].iconUrl = res.url
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

// 重置为默认图标
const resetToDefault = async (icon) => {
  try {
    await ElMessageBox.confirm('确定要重置为默认图标吗？', '提示', {
      type: 'warning'
    })
    
    await resetIcon(icon.id)
    ElMessage.success('已重置为默认图标')
    
    // 更新列表
    const index = iconList.value.findIndex(i => i.id === icon.id)
    if (index !== -1) {
      iconList.value[index].iconUrl = null
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置失败:', error)
      ElMessage.error('重置失败')
    }
  }
}

// 打开编辑对话框
const openEditDialog = (icon) => {
  // 解析attributes
  let attrs = { size: 48, color: '#333333', radius: 8 }
  if (icon.attributes) {
    try {
      attrs = typeof icon.attributes === 'string' ? JSON.parse(icon.attributes) : icon.attributes
    } catch (e) {
      console.error('解析属性失败:', e)
    }
  }
  
  editForm.value = {
    id: icon.id,
    iconName: icon.iconName,
    linkUrl: icon.linkUrl || '',
    linkType: icon.linkType || 'page',
    size: attrs.size || 48,
    radius: attrs.radius || 8,
    isActive: icon.isActive
  }
  editDialogVisible.value = true
}

// 确认编辑
const confirmEdit = async () => {
  if (!editForm.value) return
  
  saving.value = true
  try {
    // 构建属性JSON
    const attributes = JSON.stringify({
      size: editForm.value.size,
      radius: editForm.value.radius
    })
    
    // 调用API更新
    await updateIconAttributes(editForm.value.id, {
      iconName: editForm.value.iconName,
      linkUrl: editForm.value.linkUrl,
      linkType: editForm.value.linkType,
      attributes: attributes
    })
    
    // 更新启用状态（如果变了）
    const icon = iconList.value.find(i => i.id === editForm.value.id)
    if (icon && icon.isActive !== editForm.value.isActive) {
      await updateIcon(editForm.value.id, { isActive: editForm.value.isActive })
    }
    
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    
    // 刷新列表
    loadIcons()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// ==================== 图标资源库相关方法 ====================

// 加载资源库分类
const loadResourceCategories = async () => {
  try {
    const res = await getResourceCategories()
    resourceCategories.value = res || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载资源库列表
const loadResources = async () => {
  try {
    const params = {
      page: resourcePage.value,
      size: resourceSize.value
    }
    if (resourceCategory.value) params.category = resourceCategory.value
    if (resourceKeyword.value) params.keyword = resourceKeyword.value
    
    const res = await getIconResources(params)
    resourceList.value = res?.records || []
    resourceTotal.value = res?.total || 0
    
    // 同时加载统计
    loadResourceStats()
  } catch (error) {
    console.error('加载资源库失败:', error)
    ElMessage.error('加载资源库失败')
  }
}

// 加载资源统计
const loadResourceStats = async () => {
  try {
    const res = await getResourceStats()
    resourceStats.value = res || { total: 0, enabled: 0, disabled: 0 }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 处理资源分页
const handleResourcePageChange = (page) => {
  resourcePage.value = page
  loadResources()
}

// 打开资源上传对话框
const openResourceUpload = () => {
  resourceForm.value = { iconName: '', category: '', tags: '', remark: '' }
  resourceFile.value = null
  resourcePreviewUrl.value = ''
  resourceUploadVisible.value = true
}

// 处理资源文件选择
const handleResourceFileChange = (file) => {
  // 文件大小校验
  if (file.size > 20 * 1024) {
    ElMessage.error('文件大小不能超过20KB')
    return
  }
  resourceFile.value = file.raw
  resourcePreviewUrl.value = URL.createObjectURL(file.raw)
}

// 清除资源预览
const clearResourcePreview = () => {
  resourceFile.value = null
  resourcePreviewUrl.value = ''
}

// 确认上传资源
const confirmResourceUpload = async () => {
  if (!resourceForm.value.iconName) {
    ElMessage.error('请输入图标名称')
    return
  }
  if (!resourceForm.value.category) {
    ElMessage.error('请选择所属分类')
    return
  }
  if (!resourceFile.value) {
    ElMessage.error('请选择图标文件')
    return
  }
  
  resourceUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', resourceFile.value)
    formData.append('iconName', resourceForm.value.iconName)
    formData.append('category', resourceForm.value.category)
    if (resourceForm.value.tags) formData.append('tags', resourceForm.value.tags)
    if (resourceForm.value.remark) formData.append('remark', resourceForm.value.remark)
    
    await uploadIconResource(formData)
    ElMessage.success('上传成功')
    resourceUploadVisible.value = false
    loadResources()
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败')
  } finally {
    resourceUploading.value = false
  }
}

// 获取分类名称
const getCategoryName = (key) => {
  const cat = resourceCategories.value.find(c => c.key === key)
  return cat?.name || key
}

// 应用资源
const applyResource = (res) => {
  ElMessage.info('请在"页面图标配置"中选择要应用到的位置')
}

// 编辑资源
const editResource = (res) => {
  editingResource.value = res
  editResourceForm.value = {
    iconName: res.iconName || '',
    category: res.category || '',
    tags: res.tags || '',
    remark: res.remark || ''
  }
  editFile.value = null
  editPreviewUrl.value = ''
  resourceEditVisible.value = true
}

// 处理编辑时文件选择
const handleEditFileChange = (file) => {
  const rawFile = file.raw || file
  
  // 校验文件类型
  const allowedTypes = ['image/svg+xml', 'image/png']
  if (!allowedTypes.includes(rawFile.type)) {
    ElMessage.error('只支持 SVG 和 PNG 格式')
    return
  }
  
  // 校验文件大小
  if (rawFile.size > 20 * 1024) {
    ElMessage.error('文件大小不能超过 20KB')
    return
  }
  
  editFile.value = rawFile
  editPreviewUrl.value = URL.createObjectURL(rawFile)
}

// 清除编辑文件
const clearEditFile = () => {
  editFile.value = null
  editPreviewUrl.value = ''
}

// 确认编辑资源
const confirmEditResource = async () => {
  if (!editResourceForm.value.iconName) {
    ElMessage.warning('请输入图标名称')
    return
  }
  if (!editResourceForm.value.category) {
    ElMessage.warning('请选择分类')
    return
  }
  
  resourceEditing.value = true
  try {
    // 如果有新文件，使用FormData上传
    if (editFile.value) {
      const formData = new FormData()
      formData.append('file', editFile.value)
      formData.append('iconName', editResourceForm.value.iconName)
      formData.append('category', editResourceForm.value.category)
      formData.append('tags', editResourceForm.value.tags || '')
      formData.append('remark', editResourceForm.value.remark || '')
      
      await updateIconResourceWithFile(editingResource.value.id, formData)
    } else {
      // 只更新元数据
      await updateIconResource(editingResource.value.id, editResourceForm.value)
    }
    
    ElMessage.success('更新成功')
    resourceEditVisible.value = false
    loadResources()
  } catch (error) {
    console.error('更新失败:', error)
    ElMessage.error('更新失败')
  } finally {
    resourceEditing.value = false
  }
}

// 删除资源
const deleteResourceItem = async (res) => {
  try {
    await ElMessageBox.confirm(`确定要删除图标"${res.iconName}"吗？`, '删除确认', { type: 'warning' })
    await deleteResource(res.id)
    ElMessage.success('删除成功')
    loadResources()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// ==================== 草稿与发布相关方法 ====================

// 加载草稿统计
const loadDraftStats = async () => {
  try {
    const res = await getDraftStats()
    draftStats.value = res || { draftCount: 0, hasDraft: false }
  } catch (error) {
    console.error('加载草稿统计失败:', error)
  }
}


// ==================== 资源选择 ====================

// 打开资源选择对话框
const openSelectResource = async (icon) => {
  selectingIcon.value = icon
  // 清空筛选条件
  resourceSearchKeyword.value = ''
  resourceCategoryFilter.value = ''
  // 加载资源库列表（加载所有资源用于选择）
  try {
    const res = await getIconResources({ page: 1, size: 200 })
    selectResourceList.value = res?.records || []
    selectResourceVisible.value = true
  } catch (error) {
    ElMessage.error('加载资源库失败')
  }
}

// 选择资源作为草稿
const selectAsResource = async (res) => {
  if (!selectingIcon.value) return
  
  try {
    await saveIconDraft(selectingIcon.value.id, res.fileUrl)
    ElMessage.success('已保存为草稿')
    selectResourceVisible.value = false
    loadIcons()
    loadAllIcons()  // 刷新预览区数据
    loadDraftStats()
  } catch (error) {
    ElMessage.error('保存草稿失败')
  }
}

// 取消草稿
const cancelDraft = async (icon) => {
  try {
    await ElMessageBox.confirm('确定要取消这个草稿吗？', '取消确认', { type: 'warning' })
    await cancelIconDraft(icon.id)
    ElMessage.success('已取消草稿')
    loadIcons()
    loadAllIcons()  // 刷新预览区数据
    loadDraftStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

// 打开发布对话框
const openPublishDialog = async () => {
  try {
    const { value } = await ElMessageBox.prompt(
      '请输入版本更新说明（必填）',
      '发布新版本',
      {
        confirmButtonText: '发布',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '请输入更新说明',
        inputPlaceholder: '如：替换首页图标为春节版'
      }
    )
    
    await publishDrafts(value)
    ElMessage.success('发布成功！')
    loadIcons()
    loadAllIcons()  // 刷新预览区数据
    loadDraftStats()
    loadVersions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发布失败')
    }
  }
}

// ==================== 版本历史相关方法 ====================

// 加载版本历史
const loadVersions = async () => {
  versionLoading.value = true
  try {
    const res = await getIconVersions({
      page: versionPage.value,
      size: versionSize.value
    })
    versionList.value = res?.records || []
    versionTotal.value = res?.total || 0
    
    // 更新当前版本信息
    const current = versionList.value.find(v => v.isCurrent === 1)
    if (current) {
      currentVersionInfo.value = {
        version: current.version,
        updateTime: current.createTime
      }
    }
  } catch (error) {
    console.error('加载版本历史失败:', error)
    ElMessage.error('加载版本历史失败')
  } finally {
    versionLoading.value = false
  }
}

// 处理版本翻页
const handleVersionPageChange = (page) => {
  versionPage.value = page
  loadVersions()
}

// 查看版本详情
const viewVersionDetail = (row) => {
  viewingVersion.value = row
  // 解析快照
  if (row.iconSnapshot) {
    try {
      versionSnapshot.value = JSON.parse(row.iconSnapshot)
    } catch (e) {
      versionSnapshot.value = []
    }
  } else {
    versionSnapshot.value = []
  }
  versionDetailVisible.value = true
}

// 回退到指定版本
const handleRollback = async (row) => {
  // 先关闭详情对话框
  versionDetailVisible.value = false
  
  try {
    await ElMessageBox.prompt(
      `确定要回退到版本 ${row.version} 吗？\n\n⚠️ 回退后：\n• 当前图标配置将被替换\n• 小程序用户刷新后生效\n\n请输入回退原因：`,
      '快速回退',
      {
        confirmButtonText: '确认回退',
        cancelButtonText: '取消',
        type: 'warning',
        inputPattern: /.+/,
        inputErrorMessage: '请输入回退原因'
      }
    ).then(async ({ value }) => {
      try {
        await rollbackIconVersion(row.id, { reason: value })
        ElMessage.success(`✅ 已回退到版本 ${row.version}，小程序用户刷新后生效`)
        loadVersions()
        loadIcons()
      } catch (error) {
        console.error('回退失败:', error)
        ElMessage.error('回退失败')
      }
    })
  } catch (error) {
    // 用户取消
  }
}

// ==================== 操作日志相关方法 ====================

// 加载操作日志
const loadLogs = async () => {
  logLoading.value = true
  try {
    const res = await getIconLogs({
      page: logPage.value,
      size: logSize.value
    })
    logList.value = res?.records || []
    logTotal.value = res?.total || 0
  } catch (error) {
    console.error('加载操作日志失败:', error)
    ElMessage.error('加载操作日志失败')
  } finally {
    logLoading.value = false
  }
}

// 处理日志翻页
const handleLogPageChange = (page) => {
  logPage.value = page
  loadLogs()
}

// 获取日志类型标签颜色
const getLogTagType = (type) => {
  const typeMap = {
    'upload': 'success',
    'update': 'primary',
    'delete': 'danger',
    'rollback': 'warning',
    'publish': 'info'
  }
  return typeMap[type] || 'info'
}

// 获取日志类型名称
const getLogTypeName = (type) => {
  const nameMap = {
    'upload': '上传',
    'update': '更新',
    'delete': '删除',
    'rollback': '回退',
    'publish': '发布'
  }
  return nameMap[type] || type
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 监听Tab切换，加载对应数据
watch(activeTab, (newTab) => {
  if (newTab === 'resources' && resourceList.value.length === 0) {
    loadResources()
  } else if (newTab === 'icons') {
    if (iconList.value.length === 0) loadIcons()
    loadDraftStats()
  } else if (newTab === 'versions' && versionList.value.length === 0) {
    loadVersions()
  } else if (newTab === 'logs' && logList.value.length === 0) {
    loadLogs()
  }
})

// 初始化
onMounted(() => {
  loadResourceCategories()
  loadIconGroups()
  loadAllIcons()  // 加载所有图标用于手机预览区
  // 默认加载资源库
  loadResources()
})
</script>

<style scoped>
.icon-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #303133;
}

.page-header .subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 主内容区域 - 左右两栏布局 */
.main-content {
  display: flex;
  gap: 24px;
}

.management-area {
  flex: 1;
  min-width: 0;
}

/* 手机预览区域 */
.phone-preview-area {
  width: 320px;
  flex-shrink: 0;
  position: sticky;
  top: 20px;
  height: fit-content;
}

.phone-frame {
  background: #1a1a1a;
  border-radius: 40px;
  padding: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.3);
  width: 296px;  /* 内部宽度 */
  margin: 0 auto;
}

.phone-header {
  background: #f5f5f5;
  border-radius: 28px 28px 0 0;
  padding: 8px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #333;
}

.phone-title {
  font-weight: 600;
}

.phone-content {
  background: #fff;
  border-radius: 0 0 28px 28px;
  min-height: 300px;
  padding: 12px;
}

.preview-section {
  margin-bottom: 12px;
}

.section-title {
  font-size: 11px;
  color: #909399;
  margin-bottom: 8px;
  padding-left: 4px;
}

/* 导航预览区 - 模拟小程序实际2行布局 */
.nav-preview {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 4px 0;
  padding: 12px 8px;
  background: #fff;
  border-radius: 12px;
  margin: 8px;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  gap: 4px;
  cursor: pointer;
  transition: opacity 0.3s;
  padding: 4px 0;
  min-height: 50px;
}

.nav-item.inactive {
  opacity: 0.3;
}

.nav-icon-wrapper {
  width: 32px;
  height: 32px;
  background: transparent;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
}

.nav-icon-wrapper img {
  width: 28px !important;
  height: 28px !important;
  max-width: none !important;
  max-height: none !important;
  object-fit: contain !important;
  margin: 0 !important;
}

.nav-icon-placeholder {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: #fff;
}

.nav-text {
  font-size: 9px;
  color: #333;
  text-align: center;
  max-width: 45px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.2;
}

.preview-tips {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #c0c4cc;
  justify-content: center;
  margin-top: 20px;
}

.preview-tips .el-icon {
  font-size: 14px;
}

.filter-bar {
  margin-bottom: 16px;
}

.group-info {
  margin-bottom: 16px;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.icon-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
}

.icon-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.icon-card.disabled {
  opacity: 0.5;
  background: #f5f7fa;
}

.icon-preview {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
}

.icon-preview img {
  max-width: 60px;
  max-height: 60px;
  object-fit: contain;
}

.icon-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 12px;
}

.icon-placeholder .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.icon-placeholder span {
  font-size: 20px;
  font-weight: bold;
  color: #909399;
}

.upload-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.3s;
}

.icon-preview:hover .upload-overlay {
  opacity: 1;
}

.upload-overlay .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.icon-info {
  text-align: center;
  margin-bottom: 12px;
}

.icon-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.icon-key {
  font-size: 12px;
  color: #909399;
  font-family: monospace;
  margin-bottom: 4px;
}

.icon-location {
  font-size: 11px;
  color: #c0c4cc;
}

.icon-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.icon-actions .el-button {
  padding: 5px 10px;
  font-size: 12px;
}

.loading-mask {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.loading-mask .el-icon {
  font-size: 32px;
  color: #409eff;
}

/* 上传对话框 */
.upload-dialog-content {
  padding: 0 20px;
}

.current-icon {
  text-align: center;
}

.current-icon .label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 12px;
}

.current-icon .preview {
  width: 100px;
  height: 100px;
  margin: 0 auto 16px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.current-icon .preview img {
  max-width: 80px;
  max-height: 80px;
}

.preview-placeholder {
  color: #c0c4cc;
  font-size: 14px;
}

.current-icon .info {
  text-align: left;
  background: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  font-size: 13px;
}

.current-icon .info p {
  margin: 4px 0;
  color: #606266;
}

.icon-uploader {
  width: 100%;
}

.upload-area {
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #409eff;
}

.upload-icon {
  font-size: 40px;
  color: #c0c4cc;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin: 8px 0 4px;
}

.upload-hint {
  font-size: 12px;
  color: #909399;
}

/* 上传对话框中的预览区域（不是手机预览区域） */
.icon-uploader .preview-area {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
}

.icon-uploader .preview-area img {
  max-width: 100px;
  max-height: 100px;
  margin-bottom: 12px;
}

/* Tab样式 */
.management-tabs {
  margin-bottom: 20px;
}

/* 版本历史 */
.version-history {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.version-history .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.text-gray {
  color: #909399;
  font-size: 12px;
}

/* 操作日志 */
.operation-logs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.operation-logs .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 图标资源库 */
.resource-library {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.resource-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.toolbar-left {
  display: flex;
  align-items: center;
}

.resource-stats {
  color: #606266;
  font-size: 14px;
  margin-bottom: 16px;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.resource-stats strong {
  color: #409eff;
}

.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.resource-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
}

.resource-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.resource-card.enabled {
  border-color: #67c23a;
}

.resource-preview {
  width: 80px;
  height: 80px;
  margin: 0 auto 12px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.resource-preview img {
  max-width: 60px;
  max-height: 60px;
  object-fit: contain;
}

.resource-info {
  text-align: center;
  margin-bottom: 12px;
}

.resource-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.resource-meta {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 6px;
}

.resource-tags {
  font-size: 12px;
  color: #909399;
}

.resource-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}

/* 发布栏 */
.publish-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.draft-info .has-draft {
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 6px;
}

.draft-info .has-draft strong {
  color: #f56c6c;
}

.draft-info .no-draft {
  color: #909399;
}

/* 图标卡片草稿状态 */
.icon-card.has-draft {
  border: 2px solid #e6a23c;
}

.draft-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

.icon-preview-compare {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 12px;
}

.preview-current, .preview-draft {
  text-align: center;
}

.preview-label {
  font-size: 11px;
  color: #909399;
  margin-bottom: 4px;
}

.preview-box {
  width: 50px;
  height: 50px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.preview-box.draft {
  background: #fdf6ec;
  border: 1px dashed #e6a23c;
}

.preview-box img {
  max-width: 36px;
  max-height: 36px;
}

.preview-arrow {
  color: #e6a23c;
  font-weight: bold;
}

/* 资源选择对话框 */
.select-resource-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
  color: #606266;
}

/* 资源筛选区域 */
.select-resource-filter {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.select-resource-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  max-height: 400px;
  overflow-y: auto;
}

.select-resource-item {
  text-align: center;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.select-resource-item:hover {
  border-color: #409eff;
  background: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.select-preview {
  width: 50px;
  height: 50px;
  margin: 0 auto 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.select-preview img {
  max-width: 40px;
  max-height: 40px;
}

.select-name {
  font-size: 12px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.select-category {
  font-size: 10px;
  color: #909399;
  padding: 2px 6px;
  background: #f5f7fa;
  border-radius: 4px;
  display: inline-block;
}

/* 当前版本信息栏 */
.current-version-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #c2e7b0;
}

.version-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.version-info .label {
  color: #606266;
}

.version-info .update-time {
  color: #909399;
  font-size: 13px;
}

.version-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #67c23a;
  font-size: 13px;
}

.current-version {
  color: #67c23a;
  font-weight: bold;
}

/* 版本详情对话框 */
.version-detail {
  padding: 0 10px;
}

.detail-header {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-item .label {
  color: #909399;
}

.detail-content {
  margin-bottom: 20px;
}

.detail-content .label {
  color: #909399;
  display: block;
  margin-bottom: 8px;
}

.detail-content p {
  margin: 0;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
}

.detail-snapshot .label {
  color: #909399;
  display: block;
  margin-bottom: 12px;
}

.snapshot-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  max-height: 300px;
  overflow-y: auto;
}

.snapshot-item {
  text-align: center;
  padding: 12px 8px;
  background: #f5f7fa;
  border-radius: 8px;
}

.snapshot-icon {
  width: 40px;
  height: 40px;
  margin: 0 auto 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.snapshot-icon img {
  max-width: 32px;
  max-height: 32px;
}

.snapshot-icon .no-icon {
  color: #c0c4cc;
  font-size: 12px;
}

.snapshot-name {
  font-size: 11px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 编辑图标区域 */
.edit-icon-section {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.edit-preview {
  width: 80px;
  height: 80px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ebeef5;
}

.edit-preview img {
  max-width: 60px;
  max-height: 60px;
  object-fit: contain;
}

.edit-upload {
  flex: 1;
}

.edit-upload .upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.new-file-info {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Header背景图卡片 */
.header-card {
  grid-column: span 3;
}

.header-preview {
  margin-bottom: 12px;
}

.header-preview-box {
  width: 100%;
  min-height: 80px;
  aspect-ratio: 750 / 200;  /* 保持750×200px比例 */
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  border: 2px dashed #dcdfe6;
  transition: all 0.3s;
}

.header-preview-box:hover {
  border-color: #409eff;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
}

.header-preview-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.header-placeholder {
  text-align: center;
  color: #909399;
}

.header-placeholder .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.header-placeholder span {
  display: block;
}

.header-placeholder .size-hint {
  font-size: 12px;
  margin-top: 4px;
  color: #c0c4cc;
}

.header-draft-preview {
  margin-top: 12px;
  padding: 12px;
  background: #fdf6ec;
  border-radius: 8px;
  border: 1px solid #faecd8;
}

.header-draft-preview .preview-label {
  font-size: 12px;
  color: #e6a23c;
  margin-bottom: 8px;
}

.header-draft-preview img {
  width: 100%;
  border-radius: 4px;
}

/* 手机预览区Header背景 - 模拟小程序实际布局(200rpx) */
.phone-header-bg {
  width: 100%;
  height: 70px;  /* 模拟200rpx */
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-size: cover;
  background-position: center;
  overflow: hidden;
}

.phone-header-bg .header-bg-img {
  position: absolute !important;
  top: 0 !important;
  left: 0 !important;
  width: 100% !important;
  height: 100% !important;
  max-width: none !important;
  max-height: none !important;
  object-fit: cover !important;  /* 覆盖填充 */
  z-index: 0;
  margin: 0 !important;
  padding: 0 !important;
  border: none !important;
}

/* 覆盖层：搜索框+卡券包 */
.header-overlay {
  position: absolute;
  z-index: 1;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 0 10px 10px;
  box-sizing: border-box;
}

.header-search-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-search-bar {
  flex: 1;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 14px;
  padding: 6px 10px;
  font-size: 9px;
  color: #999;
}

.header-voucher {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: rgba(255, 255, 255, 0.25);
  border-radius: 6px;
  padding: 4px 6px;
  font-size: 8px;
  color: #fff;
  min-width: 30px;
}

.header-voucher span {
  font-size: 8px;
  margin-top: 2px;
}

.header-bg-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}

/* 页面切换按钮 */
.phone-page-switch {
  margin-bottom: 12px;
  text-align: center;
}

/* 我的页面预览样式 */
.mine-page {
  padding: 12px;
}

.mine-user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  margin-bottom: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.user-info {
  color: #fff;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
}

.user-tag {
  font-size: 11px;
  opacity: 0.8;
}

/* 订单状态预览 */
.order-status-preview {
  display: flex;
  justify-content: space-around;
  padding: 8px 0;
}

.order-status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.status-icon-wrapper {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-icon-wrapper img {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.status-icon-placeholder {
  width: 24px;
  height: 24px;
  background: #f5f5f5;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #909399;
}

.status-text {
  font-size: 10px;
  color: #606266;
}

/* 快捷服务预览 */
.service-preview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  padding: 8px 0;
}

.service-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.service-icon-wrapper {
  width: 36px;
  height: 36px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.service-icon-wrapper img {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.service-icon-placeholder {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #909399;
}

.service-text {
  font-size: 9px;
  color: #606266;
  text-align: center;
  max-width: 50px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
