<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <el-icon v-if="!isCollapse" size="28" color="#ff4757">
          <Shop />
        </el-icon>
        <span v-if="!isCollapse" class="logo-text">商贸城会员</span>
        <el-icon v-else size="28" color="#ff4757">
          <Shop />
        </el-icon>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        background-color="#001529"
        text-color="rgba(255, 255, 255, 0.65)"
        active-text-color="#ff4757"
        router
        class="sidebar-menu"
      >
        <!-- 数据概览 -->
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <template #title>数据概览</template>
        </el-menu-item>

        <!-- 会员中心（合并会员管理+会员卡+商户用户） -->
        <el-sub-menu index="user">
          <template #title>
            <el-icon><User /></el-icon>
            <span>会员中心</span>
          </template>
          <el-menu-item index="/user/member">小程序用户</el-menu-item>
          <el-menu-item index="/user/merchant-user">小程序商户</el-menu-item>
          <el-menu-item index="/user/user-analytics">用户分析</el-menu-item>
          <el-menu-item index="/user/member-card">会员卡管理</el-menu-item>
          <el-menu-item index="/user/transactions">交易记录</el-menu-item>
          <!-- <el-menu-item index="/user/refund-applications">退款申请</el-menu-item> -->
          <el-menu-item index="/user/member-level">会员等级</el-menu-item>
          <el-menu-item index="/user/verifier">核销员管理</el-menu-item>
          <el-menu-item index="/user/member-service">会员服务</el-menu-item>
        </el-sub-menu>

        <!-- 商品管理 -->
        <el-sub-menu index="product">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </template>
          <el-menu-item index="/product/list">商品列表</el-menu-item>
          <!-- 商品审核已合并到商品列表的"待审核"Tab中 -->
          <!-- <el-menu-item index="/product/audit">商品审核</el-menu-item> -->
          <el-menu-item index="/product/category">分类管理</el-menu-item>
          <el-menu-item index="/product/brand">品牌管理</el-menu-item>
        </el-sub-menu>

        <!-- 订单管理 -->
        <el-sub-menu index="order">
          <template #title>
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </template>
          <el-menu-item index="/order/list">订单列表</el-menu-item>
          <el-menu-item index="/order/refund">退款管理</el-menu-item>
          <!-- 购物车分析已隐藏 -->
          <!-- <el-menu-item index="/order/cart">购物车分析</el-menu-item> -->
        </el-sub-menu>

        <!-- 营销管理 -->
        <el-sub-menu index="marketing">
          <template #title>
            <el-icon><Promotion /></el-icon>
            <span>营销管理</span>
          </template>
          <el-menu-item index="/marketing/dashboard">数据统计</el-menu-item>
          <el-menu-item index="/marketing/banner">轮播图管理</el-menu-item>
          <el-menu-item index="/marketing/coupon">优惠券管理</el-menu-item>
          <el-menu-item index="/marketing/good-price">中恒好价管理</el-menu-item>
          <!-- <el-menu-item index="/marketing/newbie-package">新人福利</el-menu-item> -->
          <el-menu-item index="/marketing/activity">活动管理</el-menu-item>
          <el-menu-item index="/marketing/activity-signup">报名记录</el-menu-item>
          <el-menu-item index="/marketing/verify-records">核销记录</el-menu-item>
          <el-menu-item index="/marketing/lottery">抽奖管理</el-menu-item>
          <!-- 以下菜单已隐藏 - 2024-12-08 -->
          <!-- <el-menu-item index="/marketing/group-buying">拼团管理</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/theme-tag">主题标签管理</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/promotion">促销管理</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/sign-in">签到管理</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/navigation">小程序导航</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/flash-sale">限时特价</el-menu-item> -->
          <!-- <el-menu-item index="/marketing/store-service">门店服务</el-menu-item> -->
        </el-sub-menu>

        <!-- 店铺管理 -->
        <el-sub-menu index="shop">
          <template #title>
            <el-icon><Shop /></el-icon>
            <span>店铺管理</span>
          </template>
          <el-menu-item index="/shop/info">店铺信息</el-menu-item>
          <el-menu-item index="/shop/category">店铺分类</el-menu-item>
          <el-menu-item index="/shop/audit">店铺审核</el-menu-item>
          <el-menu-item index="/shop/apply-audit">入驻审核</el-menu-item>
        </el-sub-menu>

        <!-- 积分管理 -->
        <el-sub-menu index="points">
          <template #title>
            <el-icon><Coin /></el-icon>
            <span>积分管理</span>
          </template>
          <el-menu-item index="/points/rules">积分规则</el-menu-item>
          <el-menu-item index="/points/records">积分明细</el-menu-item>
          <el-menu-item index="/points/mall">积分商城</el-menu-item>
          <el-menu-item index="/points/exchange">兑换记录</el-menu-item>
        </el-sub-menu>

        <!-- 财务管理 -->
        <el-sub-menu index="finance">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/online-income">线上订单收入</el-menu-item>
          <el-menu-item index="/finance/offline-cashier">线下收银流水</el-menu-item>
          <!-- <el-menu-item index="/finance/financial-report">财务对账报表</el-menu-item> -->
          <el-menu-item index="/finance/shop-revenue">店铺营业额</el-menu-item>
        </el-sub-menu>

        <!-- 停车管理 -->
        <el-sub-menu index="parking">
          <template #title>
            <el-icon><Van /></el-icon>
            <span>停车管理</span>
          </template>
          <el-menu-item index="/parking/lot">停车场管理</el-menu-item>
          <el-menu-item index="/parking/record">停车记录</el-menu-item>
        </el-sub-menu>

        <!-- 信息管理 -->
        <el-sub-menu index="info">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>信息管理</span>
          </template>
          <el-menu-item index="/info/recruitment">招聘审核</el-menu-item>
          <el-menu-item index="/info/rental">招租管理</el-menu-item>
        </el-sub-menu>

        <!-- 系统管理 -->
        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/admin">管理员管理</el-menu-item>
          <el-menu-item index="/system/settings">系统设置</el-menu-item>
          <el-menu-item index="/system/icons">图标管理</el-menu-item>
          <el-menu-item index="/system/announcement">公告管理</el-menu-item>
          <el-menu-item index="/system/feedback">用户反馈</el-menu-item>
          <el-menu-item index="/system/merchant-repair">商户报修</el-menu-item>
          <el-menu-item index="/system/merchant-suggestion">商户建议</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <!-- 主内容区域 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-button
            type="link"
            @click="toggleSidebar"
            class="collapse-btn"
          >
            <el-icon size="18">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </el-button>
          
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">
              <el-icon style="vertical-align: middle;"><House /></el-icon>
              首页
            </el-breadcrumb-item>
            <el-breadcrumb-item v-for="(item, index) in breadcrumbList" :key="index">
              <router-link v-if="item.path && index < breadcrumbList.length - 1" :to="item.path">
                {{ item.title }}
              </router-link>
              <span v-else>{{ item.title }}</span>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 快捷操作按钮 -->
          <el-tooltip content="刷新页面" placement="bottom">
            <el-button circle @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip :content="isFullscreen ? '退出全屏' : '全屏显示'" placement="bottom">
            <el-button circle @click="toggleFullscreen">
              <el-icon><FullScreen /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="消息通知" placement="bottom">
            <el-badge :value="messageCount" :hidden="messageCount === 0" :max="99">
              <el-button circle @click="showMessages">
                <el-icon><Bell /></el-icon>
              </el-button>
            </el-badge>
          </el-tooltip>
          
          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar size="32">{{ adminInfo.avatar }}</el-avatar>
              <span class="username">{{ adminInfo.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 标签页导航 -->
      <TagsView />
      
      <!-- 内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
    
    <!-- 个人中心对话框 -->
    <el-dialog v-model="profileVisible" title="个人中心" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ adminInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ adminInfo.realName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ adminInfo.phone || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag>{{ adminInfo.role === 'admin' ? '超级管理员' : '普通管理员' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最后登录">{{ adminInfo.lastLoginTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="profileVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="450px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">确认修改</el-button>
      </template>
    </el-dialog>
    
    <!-- 消息通知抽屉 -->
    <el-drawer v-model="messageDrawerVisible" title="消息通知" size="350px">
      <div v-if="messages.length === 0" class="empty-message">
        <el-empty description="暂无新消息" />
      </div>
      <div v-else class="message-list">
        <div v-for="msg in messages" :key="msg.id" class="message-item" @click="handleMessageClick(msg)">
          <div class="message-icon" :class="msg.type">
            <el-icon v-if="msg.type === 'order'"><ShoppingCart /></el-icon>
            <el-icon v-else-if="msg.type === 'system'"><Bell /></el-icon>
            <el-icon v-else><Warning /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-title">{{ msg.title }}</div>
            <div class="message-desc">{{ msg.content }}</div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>
      </div>
    </el-drawer>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  Shop, 
  House, 
  User, 
  Goods, 
  List, 
  Setting, 
  Fold, 
  Expand, 
  ArrowDown,
  Promotion,
  Coin,
  Van,
  Money,
  CreditCard,
  DataAnalysis,
  ShoppingCart,
  Refresh,
  FullScreen,
  Bell,
  Lock,
  SwitchButton,
  Warning,
  Document
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import TagsView from '@/components/TagsView.vue'

const route = useRoute()
const router = useRouter()

// 侧边栏折叠状态
const isCollapse = ref(false)
const isFullscreen = ref(false)

// 管理员信息
const adminInfo = reactive({
  username: '',
  realName: '管理员',
  avatar: '管',
  phone: '',
  role: 'admin',
  lastLoginTime: ''
})

// 消息通知
const messageCount = ref(0)
const messages = ref([])
const messageDrawerVisible = ref(false)

// 个人中心
const profileVisible = ref(false)

// 修改密码
const passwordVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 当前活跃的菜单
const activeMenu = computed(() => route.path)

// 当前路由
const currentRoute = computed(() => route)

// 面包屑导航
const breadcrumbList = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  const list = []
  
  matched.forEach(item => {
    if (item.meta?.title) {
      list.push({
        title: item.meta.title,
        path: item.path
      })
    }
  })
  
  return list
})

// 切换侧边栏
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 刷新页面
const handleRefresh = () => {
  router.go(0)
}

// 全屏切换
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

// 显示消息
const showMessages = () => {
  messageDrawerVisible.value = true
}

// 点击消息
const handleMessageClick = (msg) => {
  // TODO: 跳转到相关页面
  ElMessage.info('点击了消息: ' + msg.title)
}

// 处理下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/system/profile')
      break
    case 'password':
      router.push('/system/profile')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    passwordLoading.value = true
    try {
      await request({
        url: '/api/admin/change-password',
        method: 'post',
        data: {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        }
      })
      
      ElMessage.success('密码修改成功，请重新登录')
      passwordVisible.value = false
      
      // 退出登录
      setTimeout(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('username')
        router.push('/login')
      }, 1500)
    } catch (error) {
      console.error('修改密码失败:', error)
      ElMessage.error(error.message || '修改密码失败')
    } finally {
      passwordLoading.value = false
    }
  })
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    ElMessage.success('退出成功')
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}

// 加载管理员信息
const loadAdminInfo = async () => {
  try {
    const username = localStorage.getItem('username')
    if (username) {
      adminInfo.username = username
      adminInfo.realName = username
      adminInfo.avatar = username.charAt(0).toUpperCase()
    }
    
    // 尝试从服务器获取详细信息
    const res = await request({
      url: '/api/admin/info',
      method: 'get'
    })
    
    if (res) {
      adminInfo.realName = res.realName || res.username || '管理员'
      adminInfo.avatar = (res.realName || res.username || '管').charAt(0)
      adminInfo.phone = res.phone || ''
      adminInfo.role = res.role || 'admin'
      adminInfo.lastLoginTime = res.lastLoginTime || ''
    }
  } catch (error) {
    console.log('获取管理员信息失败:', error)
  }
}

// 加载消息通知
const loadMessages = async () => {
  // TODO: 从服务器加载未读消息
  // 示例数据
  messages.value = []
  messageCount.value = 0
}

onMounted(() => {
  loadAdminInfo()
  loadMessages()
  
  // 监听全屏变化
  document.addEventListener('fullscreenchange', () => {
    isFullscreen.value = !!document.fullscreenElement
  })
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  background: linear-gradient(180deg, #1a1f3a 0%, #0f1419 100%);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1px;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.logo-text {
  margin-left: 12px;
  background: linear-gradient(135deg, #fff 0%, #e0e7ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 菜单整体样式 */
:deep(.el-menu) {
  border-right: none;
  background: transparent !important;
}

/* 菜单项样式 */
:deep(.el-menu-item) {
  margin: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #fff !important;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 子菜单样式 */
:deep(.el-sub-menu) {
  margin: 4px 0;
}

:deep(.el-sub-menu__title) {
  margin: 0 12px;
  border-radius: 8px;
  transition: all 0.3s;
  color: rgba(255, 255, 255, 0.65) !important;
}

:deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #fff !important;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: #ff4757 !important;
}

/* 子菜单展开面板 */
:deep(.el-menu--inline) {
  background: rgba(0, 0, 0, 0.2) !important;
}

:deep(.el-sub-menu .el-menu-item) {
  margin: 2px 8px;
  padding-left: 50px !important;
  min-width: 0;
}

.header {
  height: 64px;
  background: #fff;
  border-bottom: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  margin-right: 16px;
  color: #666;
  transition: all 0.3s;
}

.collapse-btn:hover {
  color: #667eea;
  transform: scale(1.1);
}

:deep(.el-breadcrumb__inner) {
  color: #666;
  font-weight: 500;
}

:deep(.el-breadcrumb__inner.is-link:hover) {
  color: #667eea;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
  color: #666;
}

.user-info:hover {
  background: #f5f7fa;
  color: #667eea;
}

:deep(.el-avatar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-weight: 600;
}

.username {
  margin-left: 8px;
  margin-right: 4px;
  font-weight: 500;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
  height: calc(100vh - 64px - 34px);
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-thumb {
  background: #d9d9d9;
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: #bfbfbf;
}

/* 顶部按钮样式 */
.header-right :deep(.el-button.is-circle) {
  border: none;
  background: #f5f7fa;
  color: #666;
}

.header-right :deep(.el-button.is-circle:hover) {
  background: #667eea;
  color: #fff;
}

/* 消息徽章 */
.header-right :deep(.el-badge) {
  margin-right: 0;
}

/* 消息列表样式 */
.message-list {
  padding: 0;
}

.message-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;
}

.message-item:hover {
  background: #f5f7fa;
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  font-size: 18px;
}

.message-icon.order {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.message-icon.system {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
}

.message-content {
  flex: 1;
}

.message-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.message-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.message-time {
  font-size: 12px;
  color: #c0c4cc;
}

.empty-message {
  padding: 60px 0;
}
</style>
