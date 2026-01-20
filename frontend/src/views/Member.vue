<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>小程序用户</h2>
      <p class="header-desc">管理小程序注册用户，开通会员卡即为会员</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><User /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">用户总数</div>
              <div class="admin-metric-value">{{ statistics.totalCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><SuccessFilled /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已开卡会员</div>
              <div class="admin-metric-value metric-value-success">{{ statistics.cardHolderCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><CircleCloseFilled /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">未开卡用户</div>
              <div class="admin-metric-value metric-value-warning">{{ statistics.nonMemberCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-red">
              <el-icon><Cellphone /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">禁用用户</div>
              <div class="admin-metric-value metric-value-danger">{{ disabledCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchForm.nickname"
            placeholder="会员昵称"
            clearable
            style="width: 140px"
          />
          <el-input
            v-model="searchForm.phone"
            placeholder="手机号"
            clearable
            style="width: 140px"
          />
          <el-select
            v-model="searchForm.hasCard"
            placeholder="会员状态"
            clearable
            style="width: 120px"
          >
            <el-option label="会员" :value="1" />
            <el-option label="非会员" :value="0" />
          </el-select>
          <el-select
            v-model="searchForm.loginType"
            placeholder="登录方式"
            clearable
            style="width: 120px"
          >
            <el-option label="微信登录" value="wechat" />
            <el-option label="手机号登录" value="phone" />
            <el-option label="已绑定" value="both" />
          </el-select>
          <el-select
            v-model="searchForm.status"
            placeholder="状态"
            clearable
            style="width: 100px"
          >
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch" :icon="Search">查询</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
          <el-button type="info" plain @click="showAdvancedFilter" :icon="Filter">高级筛选</el-button>
        </div>
        <div class="action-area">
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="头像" width="70" align="center" >
          <template #default="scope">
            <el-avatar
              :size="40"
              :src="scope.row.avatarUrl"
              :icon="User"
            />
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column label="登录方式" min-width="90" align="center" >
          <template #default="scope">
            <el-tag v-if="scope.row.openid && !scope.row.phone" type="success" size="small">
              微信
            </el-tag>
            <el-tag v-else-if="scope.row.phone && !scope.row.openid" type="primary" size="small">
              手机号
            </el-tag>
            <el-tag v-else-if="scope.row.openid && scope.row.phone" type="warning" size="small">
              已绑定
            </el-tag>
            <el-tag v-else type="info" size="small">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="会员" min-width="80" align="center" >
          <template #default="scope">
            <el-tag
              :type="scope.row.hasCard === 1 ? 'success' : 'info'"
              size="small"
            >
              {{ scope.row.hasCard === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" min-width="80" align="right" />
        <el-table-column label="余额" min-width="90" align="right" >
          <template #default="scope">
            <span v-if="scope.row.hasCard === 1" class="amount-text">￥{{ scope.row.balance || 0 }}</span>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="70" align="center" >
          <template #default="scope">
            <el-tag
              :type="scope.row.status === 1 ? 'success' : (scope.row.status === -1 ? 'info' : 'danger')"
              size="small"
            >
              {{ scope.row.status === 1 ? '正常' : (scope.row.status === -1 ? '已注销' : '禁用') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" min-width="150" align="center" >
          <template #default="scope">
            {{ formatDateTime(scope.row.lastLoginTime) || '从未登录' }}
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="150" align="center" >
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center" >
          <template #default="scope">
            <el-button size="small" type="primary" link @click="goToUserDetail(scope.row.id)">
              详情
            </el-button>
            <!-- <el-popconfirm
              title="确定要删除该用户吗？此操作不可恢复！"
              confirm-button-text="确定删除"
              cancel-button-text="取消"
              confirm-button-type="danger"
              @confirm="handleDeleteUser(scope.row)"
            >
              <template #reference>
                <el-button size="small" type="danger" link>删除</el-button>
              </template>
            </el-popconfirm> -->
            <el-tag v-if="scope.row.status === -1" type="info" size="small" effect="plain">已注销</el-tag>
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

    <!-- 会员详情抽屉 -->
    <el-drawer
      v-model="detailDrawerVisible"
      title="会员详情"
      size="60%"
      destroy-on-close
    >
      <div v-if="currentMember" class="detail-content">
        <!-- 会员档案 -->
        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">会员档案</span>
            </div>
          </template>
          <el-descriptions :column="2" >
            <el-descriptions-item label="会员ID">{{ currentMember.id }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">
              {{ formatDateTime(currentMember.createTime) || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="最后登录">
              {{ formatDateTime(currentMember.lastLoginTime) || '从未登录' }}
            </el-descriptions-item>
            <el-descriptions-item label="性别">{{ currentMember.gender === 1 ? '男' : currentMember.gender === 2 ? '女' : '未知' }}</el-descriptions-item>
            <el-descriptions-item label="登录方式">
              <el-tag v-if="currentMember.openid && !currentMember.phone" type="success" size="small">
                微信登录
              </el-tag>
              <el-tag v-else-if="currentMember.phone && !currentMember.openid" type="primary" size="small">
                手机号登录
              </el-tag>
              <el-tag v-else-if="currentMember.openid && currentMember.phone" type="warning" size="small">
                微信+手机号（已绑定）
              </el-tag>
              <el-tag v-else type="info" size="small">未知</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="微信OpenID">
              {{ currentMember.openid ? currentMember.openid.substring(0, 10) + '...' : '未绑定' }}
            </el-descriptions-item>
            <el-descriptions-item label="会员状态">
              <el-tag :type="currentMember.hasCard === 1 ? 'success' : 'info'">
                {{ currentMember.hasCard === 1 ? '会员' : '非会员' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="成长值">{{ currentMember.growthValue || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 资产概览 -->
        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">资产概览</span>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="asset-card points-card">
                <div class="asset-icon">💰</div>
                <div class="asset-content">
                  <div class="asset-value">{{ memberAssets.points || 0 }}</div>
                  <div class="asset-label">积分</div>
                  <el-button size="small" type="primary" text @click="showPointsDialog(currentMember)">
                    调整积分
                  </el-button>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="asset-card balance-card">
                <div class="asset-icon">💳</div>
                <div class="asset-content">
                  <div class="asset-value">￥{{ memberAssets.balance || 0 }}</div>
                  <div class="asset-label">会员卡余额</div>
                  <el-button size="small" type="success" text @click="showBalanceDialog(currentMember)">
                    调整余额
                  </el-button>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="asset-card coupon-card">
                <div class="asset-icon">🎫</div>
                <div class="asset-content">
                  <div class="asset-value">{{ memberCoupons.length }}</div>
                  <div class="asset-label">优惠券</div>
                  <el-button size="small" type="warning" text @click="showCouponDialog(currentMember)">
                    发放优惠券
                  </el-button>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <!-- 消费统计 -->
        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">消费统计</span>
            </div>
          </template>
          <el-descriptions :column="3" >
            <el-descriptions-item label="累计消费">
              ￥{{ memberStats.totalAmount ? memberStats.totalAmount.toFixed(2) : '0.00' }}
            </el-descriptions-item>
            <el-descriptions-item label="订单数量">
              {{ memberStats.orderCount || 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="平均客单价">
              ￥{{ memberStats.orderCount > 0 ? (memberStats.totalAmount / memberStats.orderCount).toFixed(2) : '0.00' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 订单列表 -->
        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">订单列表</span>
            </div>
          </template>
          <el-table :data="memberOrders" v-loading="orderLoading" max-height="300" >
            <el-table-column prop="orderNo" label="订单号" width="180" />
            <el-table-column prop="totalAmount" label="订单金额" width="100" >
              <template #default="scope">￥{{ scope.row.totalAmount }}</template>
            </el-table-column>
            <el-table-column prop="couponAmount" label="优惠额" width="100" >
              <template #default="scope">
                <span v-if="scope.row.couponAmount > 0" style="color: #f56c6c;">
                  -￥{{ scope.row.couponAmount }}
                </span>
                <span v-else style="color: #909399;">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="actualAmount" label="实付金额" width="100" >
              <template #default="scope">
                <span style="color: #409eff; font-weight: bold;">￥{{ scope.row.actualAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" >
              <template #default="scope">
                <el-tag :type="getOrderStatusType(scope.row.status)" size="small">
                  {{ getOrderStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下单时间" width="160" >
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- 优惠券列表 -->
        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">优惠券列表</span>
              <el-button size="small" type="primary" @click="showCouponDialog(currentMember)">
                发放优惠券
              </el-button>
            </div>
          </template>
          <el-table :data="memberCoupons" v-loading="couponLoading" max-height="300" >
            <el-table-column prop="couponName" label="优惠券名称" min-width="150" />
            <el-table-column label="类型" width="100" >
              <template #default="scope">
                <el-tag v-if="scope.row.couponCategory === 'SHOP'" type="warning" size="small">店铺券</el-tag>
                <el-tag v-else-if="scope.row.couponCategory === 'CATEGORY'" type="success" size="small">品类券</el-tag>
                <el-tag v-else-if="scope.row.couponCategory === 'BRAND'" type="primary" size="small">品牌券</el-tag>
                <el-tag v-else type="info" size="small">通用券</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="面额" width="100" align="right" >
              <template #default="scope">
                <span style="color: #f56c6c; font-weight: bold;">￥{{ scope.row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="使用门槛" width="120" align="right" >
              <template #default="scope">
                满￥{{ scope.row.minAmount }}可用
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" >
              <template #default="scope">
                <el-tag v-if="scope.row.status === 0" type="success" size="small">未使用</el-tag>
                <el-tag v-else-if="scope.row.status === 1" type="info" size="small">已使用</el-tag>
                <el-tag v-else type="danger" size="small">已过期</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="领取时间" width="160" >
              <template #default="scope">
                {{ formatDateTime(scope.row.receiveTime) }}
              </template>
            </el-table-column>
            <el-table-column label="过期时间" width="160" >
              <template #default="scope">
                {{ formatDateTime(scope.row.expireTime) }}
              </template>
            </el-table-column>
          </el-table>
          <div v-if="memberCoupons.length === 0" style="text-align: center; padding: 20px; color: #909399;">
            暂无优惠券
          </div>
        </el-card>
      </div>
    </el-drawer>

    <!-- 积分调整对话框 -->
    <el-dialog
      v-model="pointsDialogVisible"
      title="积分调整"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="pointsFormRef"
        :model="pointsForm"
        :rules="pointsRules"
        label-width="100px"
      >
        <el-form-item label="会员昵称">
          <el-input v-model="currentMember.nickname" disabled />
        </el-form-item>
        <el-form-item label="当前积分">
          <el-input v-model="currentMember.points" disabled />
        </el-form-item>
        <el-form-item label="调整类型" prop="type">
          <el-radio-group v-model="pointsForm.type">
            <el-radio value="add">增加</el-radio>
            <el-radio value="deduct">减少</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数量" prop="points">
          <el-input-number v-model="pointsForm.points" :min="1" :max="999999" />
        </el-form-item>
        <el-form-item label="调整原因" prop="description">
          <el-input
            v-model="pointsForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入调整原因"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjustPoints">确定</el-button>
      </template>
    </el-dialog>

    <!-- 余额调整对话框 -->
    <el-dialog
      v-model="balanceDialogVisible"
      title="余额调整"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="balanceFormRef"
        :model="balanceForm"
        :rules="balanceRules"
        label-width="100px"
      >
        <el-form-item label="会员昵称">
          <el-input v-model="currentMember.nickname" disabled />
        </el-form-item>
        <el-form-item label="当前余额">
          <el-input v-model="currentMember.balance" disabled />
        </el-form-item>
        <el-form-item label="调整类型" prop="type">
          <el-radio-group v-model="balanceForm.type">
            <el-radio value="add">增加</el-radio>
            <el-radio value="deduct">减少</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="balanceForm.amount" :min="0.01" :precision="2" :max="999999" />
        </el-form-item>
        <el-form-item label="调整原因" prop="description">
          <el-input
            v-model="balanceForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入调整原因"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="balanceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjustBalance">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发放优惠券对话框 -->
    <el-dialog
      v-model="couponDialogVisible"
      title="发放优惠券"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="couponFormRef"
        :model="couponForm"
        :rules="couponRules"
        label-width="100px"
      >
        <el-form-item label="会员昵称">
          <el-input v-model="currentMember.nickname" disabled />
        </el-form-item>
        <el-form-item label="选择优惠券" prop="couponIds">
          <el-select
            v-model="couponForm.couponIds"
            placeholder="请选择优惠券"
            multiple
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="coupon in availableCoupons"
              :key="coupon.id"
              :label="`${coupon.name} - 满${coupon.minAmount}减${coupon.discountAmount || coupon.discount}`"
              :value="coupon.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="couponForm.remark"
            type="textarea"
            :rows="2"
            placeholder="发放备注（选填）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="couponDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGrantCoupon">确定</el-button>
      </template>
    </el-dialog>

    <!-- 高级筛选抽屉 -->
    <el-drawer
      v-model="advancedFilterVisible"
      title="高级筛选"
      size="400px"
    >
      <el-form :model="advancedSearchForm" label-width="100px">
        <el-form-item label="注册时间">
          <el-date-picker
            v-model="advancedSearchForm.createTimeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="消费金额">
          <el-row :gutter="10">
            <el-col :span="11">
              <el-input-number
                v-model="advancedSearchForm.minConsume"
                placeholder="最小"
                :min="0"
                :precision="2"
                style="width: 100%"
              />
            </el-col>
            <el-col :span="2" style="text-align: center">-</el-col>
            <el-col :span="11">
              <el-input-number
                v-model="advancedSearchForm.maxConsume"
                placeholder="最大"
                :min="0"
                :precision="2"
                style="width: 100%"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="积分区间">
          <el-row :gutter="10">
            <el-col :span="11">
              <el-input-number
                v-model="advancedSearchForm.minPoints"
                placeholder="最小"
                :min="0"
                style="width: 100%"
              />
            </el-col>
            <el-col :span="2" style="text-align: center">-</el-col>
            <el-col :span="11">
              <el-input-number
                v-model="advancedSearchForm.maxPoints"
                placeholder="最大"
                :min="0"
                style="width: 100%"
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAdvancedSearch" style="width: 100%">
            应用筛选
          </el-button>
          <el-button @click="resetAdvancedFilter" style="width: 100%; margin-top: 10px">
            重置筛选
          </el-button>
        </el-form-item>
      </el-form>
    </el-drawer>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑会员' : '新增会员'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="会员状态">
          <el-tag :type="form.hasCard === 1 ? 'success' : 'info'" size="large">
            {{ form.hasCard === 1 ? '会员' : '非会员' }}
          </el-tag>
          <div style="margin-top: 8px; color: #909399; font-size: 12px;">
            会员状态由开卡功能自动管理，无法手动修改
          </div>
        </el-form-item>
        <el-form-item label="积分" prop="points">
          <el-input-number v-model="form.points" :min="0" />
        </el-form-item>
        <el-form-item label="余额" prop="balance">
          <el-input-number v-model="form.balance" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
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
import { 
  Search, Refresh, Filter, User, Plus, Delete,
  SuccessFilled, CircleCloseFilled, Cellphone,
  ArrowDown, Coin, Tickets, Edit, CircleClose, CircleCheck
} from '@element-plus/icons-vue'
import { 
  getMemberList, 
  getMemberDetail, 
  createMember,
  updateMember,
  deleteMember,
  adjustMemberPoints,
  deductMemberPoints,
  adjustMemberBalance,
  getMemberOrders,
  getMemberCoupons,
  getMemberStatistics,
  getMemberStats
} from '@/api/user'
import { getCouponList } from '@/api/marketing'
import request from '@/utils/request'

// ==================== 路由 ====================
const router = useRouter()

// 跳转到用户详情页
const goToUserDetail = (userId) => {
  router.push(`/user/detail/${userId}`)
}

// 删除用户（物理删除）
const handleDeleteUser = async (row) => {
  try {
    loading.value = true
    await request.delete(`/api/user/member/${row.id}/delete`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除用户失败:', error)
    ElMessage.error(error.message || '删除失败')
  } finally {
    loading.value = false
  }
}

// ==================== 响应式数据 ====================

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)

// 会员详情相关
const detailDrawerVisible = ref(false)
const currentMember = ref({})
const memberStats = ref({})
const memberAssets = ref({ points: 0, balance: 0 })  // 会员资产数据
const memberOrders = ref([])
const memberCoupons = ref([])
const orderLoading = ref(false)
const addressLoading = ref(false)
const couponLoading = ref(false)
const memberAddresses = ref([])

// 积分调整相关
const pointsDialogVisible = ref(false)
const pointsForm = reactive({
  type: 'add',
  points: 0,
  description: ''
})
const pointsFormRef = ref(null)

// 余额调整相关
const balanceDialogVisible = ref(false)
const balanceForm = reactive({
  type: 'add',
  amount: 0,
  description: ''
})
const balanceFormRef = ref(null)

// 发券相关
const couponDialogVisible = ref(false)
const couponForm = reactive({
  couponIds: [],
  remark: ''
})
const couponFormRef = ref(null)
const availableCoupons = ref([])

// 高级筛选
const advancedFilterVisible = ref(false)
const advancedSearchForm = reactive({
  createTimeRange: null,
  minConsume: null,
  maxConsume: null,
  minPoints: null,
  maxPoints: null
})

// 搜索表单
const searchForm = reactive({
  nickname: '',
  phone: '',
  hasCard: null,  // 会员状态：1-会员, 0-非会员
  loginType: null,  // 新增：登录方式筛选
  status: null
})

// 统计数据
const statistics = reactive({
  totalCount: 0,
  normalCount: 0,
  disabledCount: 0,
  wechatCount: 0,
  cardHolderCount: 0,
  nonMemberCount: 0
})

const normalCount = computed(() => statistics.normalCount)
const disabledCount = computed(() => statistics.disabledCount)
const wechatCount = computed(() => statistics.wechatCount)

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  normalTotal: 0,
  disabledTotal: 0,
  wechatTotal: 0
})

// 编辑表单
const formRef = ref(null)
const form = reactive({
  id: null,
  nickname: '',
  phone: '',
  memberLevel: 1,
  points: 0,
  balance: 0,
  status: 1
})

// ==================== 表单验证规则 ====================

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const pointsRules = {
  points: [
    { required: true, message: '请输入积分数量', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入调整原因', trigger: 'blur' }
  ]
}

const balanceRules = {
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入调整原因', trigger: 'blur' }
  ]
}

const couponRules = {
  couponIds: [
    { required: true, message: '请选择优惠券', trigger: 'change' }
  ]
}

// ==================== 工具函数 ====================

// 获取会员状态类型（已废弃，保留兼容）
const getMemberLevelType = (level) => {
  return 'info'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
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

// 获取会员状态文本（已废弃，保留兼容）
const getMemberLevelText = (level) => {
  return '非会员'
}

// 获取订单状态类型
const getOrderStatusType = (status) => {
  const types = {
    1: 'danger',    // 待支付
    2: 'warning',   // 已支付
    3: 'primary',   // 已发货
    4: 'success',   // 已完成
    5: 'info',      // 已取消
    6: 'info'       // 已退款
  }
  return types[status] || 'info'
}

// 获取订单状态文本
const getOrderStatusText = (status) => {
  const texts = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消',
    6: '已退款'
  }
  return texts[status] || `状态${status}`
}

// ==================== 数据加载函数 ====================

// 加载统计数据
const loadStatistics = async () => {
  try {
    const data = await getMemberStatistics()
    if (data) {
      Object.assign(statistics, data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载会员列表数据（显示所有用户，不区分是否为商户）
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      nickname: searchForm.nickname || undefined,
      phone: searchForm.phone || undefined,
      hasCard: searchForm.hasCard !== null ? searchForm.hasCard : undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      ...advancedSearchForm
    }
    
    const response = await getMemberList(params)
    if (response && response.records) {
      tableData.value = response.records
      pagination.total = response.total
    }
  } catch (error) {
    console.error('加载会员数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载可用优惠券列表
const loadAvailableCoupons = async () => {
  try {
    const response = await getCouponList({ status: 1, current: 1, size: 100 })
    if (response && response.records) {
      availableCoupons.value = response.records
    }
  } catch (error) {
    console.error('加载优惠券列表失败:', error)
  }
}

// 加载会员订单
const loadMemberOrders = async (userId) => {
  orderLoading.value = true
  try {
    const response = await getMemberOrders(userId, { current: 1, size: 10 })
    if (response && response.records) {
      memberOrders.value = response.records
    }
  } catch (error) {
    console.error('加载会员订单失败:', error)
    memberOrders.value = []
  } finally {
    orderLoading.value = false
  }
}

// 加载会员优惠券
const loadMemberCoupons = async (userId) => {
  couponLoading.value = true
  try {
    // 调用后端管理后台专用接口获取指定用户的优惠券列表
    const response = await fetch(`/api/user-coupon/member/${userId}`, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = await response.json()
    
    if (data.code === 200) {
      memberCoupons.value = data.data || []
      console.log('会员优惠券加载成功:', memberCoupons.value)
    } else {
      console.error('加载会员优惠券失败:', data.message)
      memberCoupons.value = []
    }
  } catch (error) {
    console.error('加载会员优惠券失败:', error)
    memberCoupons.value = []
  } finally {
    couponLoading.value = false
  }
}

// 加载会员消费统计
const loadMemberStats = async (userId) => {
  try {
    // 调用后端统计接口（同时返回统计数据和资产数据）
    const response = await getMemberStats(userId)
    if (response) {
      // 更新消费统计
      memberStats.value = {
        totalAmount: response.totalConsume || 0,  // 累计消费金额
        orderCount: response.orderCount || 0,      // 订单数量
        avgOrderAmount: response.avgOrderAmount || 0
      }
      
      // 同时更新资产数据（积分和会员卡余额）
      memberAssets.value = {
        points: response.points || 0,
        balance: response.balance || 0
      }
      
      console.log('会员统计数据加载成功:', {
        totalAmount: memberStats.value.totalAmount,
        orderCount: memberStats.value.orderCount,
        points: memberAssets.value.points,
        balance: memberAssets.value.balance
      })
    }
  } catch (error) {
    console.error('加载会员消费统计失败:', error)
    // 如果失败，使用空数据
    memberStats.value = {
      totalAmount: 0,
      orderCount: 0,
      avgOrderAmount: 0
    }
    memberAssets.value = {
      points: 0,
      balance: 0
    }
  }
}

// 加载会员资产数据（积分和会员卡余额）
const loadMemberAssets = async (userId) => {
  try {
    // 调用后端接口获取会员详情
    const response = await getMemberDetail(userId)
    if (response) {
      memberAssets.value = {
        points: response.points || 0,
        balance: response.balance || 0
      }
    }
  } catch (error) {
    console.error('加载会员资产失败:', error)
    memberAssets.value = {
      points: 0,
      balance: 0
    }
  }
}

// ==================== 事件处理函数 ====================

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    nickname: '',
    phone: '',
    memberLevel: null,
    status: null
  })
  // 重置高级筛选
  Object.assign(advancedSearchForm, {
    createTimeRange: null,
    minConsume: null,
    maxConsume: null,
    minPoints: null,
    maxPoints: null
  })
  handleSearch()
}

// 显示高级筛选
const showAdvancedFilter = () => {
  advancedFilterVisible.value = true
}

// 高级搜索
const handleAdvancedSearch = () => {
  advancedFilterVisible.value = false
  pagination.current = 1
  loadData()
}

// 重置高级筛选
const resetAdvancedFilter = () => {
  Object.assign(advancedSearchForm, {
    createTimeRange: null,
    minConsume: null,
    maxConsume: null,
    minPoints: null,
    maxPoints: null
  })
}

// 显示会员详情
const showMemberDetail = async (row) => {
  try {
    const response = await getMemberDetail(row.id)
    if (response) {
      currentMember.value = response
      detailDrawerVisible.value = true
      
      // 加载会员相关数据
      loadMemberOrders(row.id)
      loadMemberCoupons(row.id)
      loadMemberStats(row.id)  // 同时加载统计和资产数据
    }
  } catch (error) {
    console.error('获取会员详情失败:', error)
    ElMessage.error('获取会员详情失败')
  }
}

// 显示积分调整对话框
const showPointsDialog = (row) => {
  currentMember.value = { ...row }
  pointsForm.type = 'add'
  pointsForm.points = 0
  pointsForm.description = ''
  pointsDialogVisible.value = true
}

// 显示余额调整对话框
const showBalanceDialog = (row) => {
  currentMember.value = { ...row }
  balanceForm.type = 'add'
  balanceForm.amount = 0
  balanceForm.description = ''
  balanceDialogVisible.value = true
}

// 显示发券对话框
const showCouponDialog = async (row) => {
  currentMember.value = { ...row }
  couponForm.couponIds = []
  couponForm.remark = ''
  
  // 加载可用优惠券
  await loadAvailableCoupons()
  
  couponDialogVisible.value = true
}

// 积分调整
const handleAdjustPoints = async () => {
  if (!pointsFormRef.value) return
  
  await pointsFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const apiFunc = pointsForm.type === 'add' ? adjustMemberPoints : deductMemberPoints
        await apiFunc({
          userId: currentMember.value.id,
          points: pointsForm.points,
          type: 'manual',
          description: pointsForm.description
        })
        
        ElMessage.success('积分调整成功')
        pointsDialogVisible.value = false
        loadData()
        
        // 如果详情抽屉是打开的，刷新详情
        if (detailDrawerVisible.value) {
          showMemberDetail(currentMember.value)
        }
      } catch (error) {
        console.error('积分调整失败:', error)
        ElMessage.error('积分调整失败')
      }
    }
  })
}

// 余额调整
const handleAdjustBalance = async () => {
  if (!balanceFormRef.value) return
  
  await balanceFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const amount = balanceForm.type === 'add' ? balanceForm.amount : -balanceForm.amount
        await adjustMemberBalance(currentMember.value.id, amount)
        
        ElMessage.success('余额调整成功')
        balanceDialogVisible.value = false
        loadData()
        
        // 如果详情抽屉是打开的，刷新详情
        if (detailDrawerVisible.value) {
          showMemberDetail(currentMember.value)
        }
      } catch (error) {
        console.error('余额调整失败:', error)
        ElMessage.error('余额调整失败')
      }
    }
  })
}

// 发放优惠券
const handleGrantCoupon = async () => {
  if (!couponFormRef.value) return
  
  await couponFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 注意：这里需要后端支持发券接口
        // await grantCouponToMember({
        //   userId: currentMember.value.id,
        //   couponIds: couponForm.couponIds,
        //   remark: couponForm.remark
        // })
        
        ElMessage.success('优惠券发放成功')
        couponDialogVisible.value = false
        
        // 如果详情抽屉是打开的，刷新详情
        if (detailDrawerVisible.value) {
          loadMemberCoupons(currentMember.value.id)
        }
      } catch (error) {
        console.error('优惠券发放失败:', error)
        ElMessage.error('优惠券发放失败')
      }
    }
  })
}

// 处理下拉菜单命令
const handleCommand = (command, row) => {
  switch (command) {
    case 'points':
      showPointsDialog(row)
      break
    case 'coupon':
      showCouponDialog(row)
      break
    case 'edit':
      handleEdit(row)
      break
    case 'disable':
    case 'enable':
      handleToggleStatus(row)
      break
    case 'cancel':
      handleCancelAccount(row)
      break
  }
}

// 编辑
const handleEdit = async (row) => {
  try {
    const response = await getMemberDetail(row.id)
    if (response) {
      isEdit.value = true
      Object.assign(form, response)
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取会员详情失败:', error)
    ElMessage.error('获取会员详情失败')
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确认${action}该会员吗？`, '提示', {
      type: 'warning'
    })
    
    const updatedData = { ...row, status: row.status === 1 ? 0 : 1 }
    await updateMember(updatedData)
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('切换会员状态失败:', error)
      ElMessage.error(`${action}失败`)
    }
  }
}

// 新增会员
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    nickname: '',
    phone: '',
    memberLevel: 1,
    points: 0,
    balance: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 注销账号（软删除）
const handleCancelAccount = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认注销用户「${row.nickname || '未命名'}」的账号吗？\n\n注销后：\n• 用户将无法登录\n• 会员卡余额、积分将被清零\n• 历史订单记录将保留`,
      '注销账号',
      {
        type: 'warning',
        confirmButtonText: '确认注销',
        cancelButtonText: '取消',
        dangerouslyUseHTMLString: false
      }
    )
    
    // 软删除：将状态设为-1（已注销）
    // 只传递id和status，避免其他字段干扰
    const updatedData = {
      id: row.id,
      status: -1
    }
    await updateMember(updatedData)
    ElMessage.success('账号已注销')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('注销账号失败:', error)
      ElMessage.error('注销失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateMember(form)
          ElMessage.success('更新成功')
        } else {
          await createMember(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('保存会员信息失败:', error)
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

// ==================== 生命周期 ====================

onMounted(() => {
  loadStatistics()
  loadData()
  loadAvailableCoupons()
})
</script>

<style>
/* 页面样式 */
.member-page {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  gap: 10px;
  align-items: center;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  font-size: 28px;
  color: #409eff;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
  line-height: 1.5;
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: 16px;
}

.el-avatar {
  border: 2px solid #f0f0f0;
  transition: all 0.3s ease;
}

.el-avatar:hover {
  transform: scale(1.1);
  border-color: #409EFF;
}

/* 会员详情抽屉样式 */
.detail-content {
  padding: 0 20px 20px;
}

.detail-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.detail-card:last-child {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 资产卡片样式 */
.asset-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  height: 120px;
}

.asset-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.asset-icon {
  font-size: 48px;
  margin-right: 16px;
}

.asset-content {
  flex: 1;
}

.asset-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.asset-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.points-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.points-card .asset-value,
.points-card .asset-label {
  color: #fff;
}

.balance-card {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.balance-card .asset-value,
.balance-card .asset-label {
  color: #fff;
}

.coupon-card {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.coupon-card .asset-value,
.coupon-card .asset-label {
  color: #fff;
}

/* 对话框样式优*/
:deep(.el-dialog__header) {
  border-bottom: 1px solid #e4e7ed;
  padding: 16px 20px;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-dialog__footer) {
  border-top: 1px solid #e4e7ed;
  padding: 16px 20px;
}

/* 抽屉样式优化 */
:deep(.el-drawer__header) {
  margin-bottom: 20px;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  font-size: 18px;
  font-weight: 600;
}

:deep(.el-drawer__body) {
  padding-top: 0;
}

/* 表格样式优化 */
:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background: #f5f7fa !important;
  color: #606266;
  font-weight: 600;
}

:deep(.el-table .el-button--text) {
  padding: 0 4px;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: default;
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

/* 响应式优化 */
@media (max-width: 768px) {
  .asset-card {
    flex-direction: column;
    text-align: center;
    height: auto;
  }
  
  .asset-icon {
    margin-right: 0;
    margin-bottom: 12px;
  }
  
  :deep(.el-drawer) {
    width: 90% !important;
  }
  
  .stats-row .el-col {
    margin-bottom: 12px;
  }
}
</style>
