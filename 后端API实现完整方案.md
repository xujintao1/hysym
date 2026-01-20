# 后端API实现完整方案

## 📊 总览

**总API数量**: 91个  
**优先级P0（核心）**: 60个  
**优先级P1（增强）**: 31个  

---

## 🎯 优先级P0 - 核心功能API（60个）

### 1️⃣ 会员管理 - 15个API

#### UserController
```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    // P0-1: 获取会员列表（分页、筛选）
    @GetMapping("/list")
    public Result<Page<User>> getUserList(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String levelId,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        // 实现分页查询，支持关键词、等级、注册时间筛选
    }
    
    // P0-2: 获取会员详情
    @GetMapping("/{id}")
    public Result<UserDetailVO> getUserDetail(@PathVariable Long id) {
        // 返回会员完整信息：基本信息、资产、订单统计、地址等
    }
    
    // P0-3: 调整会员积分
    @PostMapping("/adjust-points")
    public Result<String> adjustPoints(@RequestBody AdjustPointsDTO dto) {
        // userId, points, type(1增加2减少), reason, remark
        // 修改用户积分并记录积分明细
    }
    
    // P0-4: 调整会员余额
    @PostMapping("/adjust-balance")
    public Result<String> adjustBalance(@RequestBody AdjustBalanceDTO dto) {
        // userId, amount, type, reason, remark
        // 修改用户余额并记录流水
    }
    
    // P0-5: 获取会员统计
    @GetMapping("/{id}/statistics")
    public Result<UserStatsVO> getUserStatistics(@PathVariable Long id) {
        // 返回订单数、消费额、积分、优惠券等统计
    }
    
    // P0-6: 获取会员订单
    @GetMapping("/{id}/orders")
    public Result<Page<Order>> getUserOrders(
        @PathVariable Long id,
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size
    ) {
        // 返回该用户的订单列表
    }
    
    // P0-7: 获取会员地址
    @GetMapping("/{id}/addresses")
    public Result<List<Address>> getUserAddresses(@PathVariable Long id) {
        // 返回用户的收货地址列表
    }
}
```

#### UserCouponController
```java
@RestController
@RequestMapping("/api/user-coupon")
public class UserCouponController {
    
    // P0-8: 发放优惠券给用户
    @PostMapping("/grant")
    public Result<String> grantCoupon(@RequestBody GrantCouponDTO dto) {
        // userId, couponId, quantity
    }
    
    // P0-9: 批量发放优惠券
    @PostMapping("/batch-grant")
    public Result<String> batchGrantCoupon(@RequestBody BatchGrantDTO dto) {
        // userIds[], couponId, quantity
    }
}
```

---

### 2️⃣ 订单管理 - 12个API

#### OrderController
```java
@RestController
@RequestMapping("/api/order")
public class OrderController {
    
    // P0-10: 获取订单列表（分页、筛选）
    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String orderNo,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        // 订单列表查询
    }
    
    // P0-11: 获取订单详情
    @GetMapping("/{id}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable Long id) {
        // 完整订单信息：商品、金额、物流、时间轴
    }
    
    // P0-12: 订单发货
    @PostMapping("/{id}/deliver")
    public Result<String> deliverOrder(@RequestBody DeliverDTO dto) {
        // orderId, logisticsCompany, trackingNumber
        // 更新状态为"已发货"，记录物流信息
    }
    
    // P0-13: 批量发货
    @PostMapping("/batch-deliver")
    public Result<String> batchDeliver(@RequestBody List<DeliverDTO> dtoList) {
        // 批量处理发货
    }
    
    // P0-14: 取消订单
    @PostMapping("/{id}/cancel")
    public Result<String> cancelOrder(
        @PathVariable Long id,
        @RequestParam String reason
    ) {
        // 取消订单，退款处理
    }
    
    // P0-15: 完成订单
    @PostMapping("/{id}/complete")
    public Result<String> completeOrder(@PathVariable Long id) {
        // 标记为已完成
    }
    
    // P0-16: 获取订单统计
    @GetMapping("/statistics")
    public Result<OrderStatsVO> getOrderStatistics(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        // 各状态订单数、总金额等
    }
}
```

#### LogisticsController
```java
@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {
    
    // P0-17: 查询物流信息
    @GetMapping("/track/{orderNo}")
    public Result<LogisticsVO> trackLogistics(@PathVariable String orderNo) {
        // 调用第三方物流接口获取物流轨迹
    }
    
    // P0-18: 获取物流公司列表
    @GetMapping("/companies")
    public Result<List<LogisticsCompany>> getLogisticsCompanies() {
        // 返回支持的物流公司
    }
}
```

---

### 3️⃣ 退款管理 - 9个API

#### RefundController
```java
@RestController
@RequestMapping("/api/refund")
public class RefundController {
    
    // P0-19: 获取退款列表
    @GetMapping("/list")
    public Result<Page<Refund>> getRefundList(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String refundNo,
        @RequestParam(required = false) Integer status
    ) {
        // 退款列表查询
    }
    
    // P0-20: 获取退款详情
    @GetMapping("/{id}")
    public Result<RefundDetailVO> getRefundDetail(@PathVariable Long id) {
        // 退款详细信息
    }
    
    // P0-21: 审核退款
    @PostMapping("/{id}/audit")
    public Result<String> auditRefund(@RequestBody AuditRefundDTO dto) {
        // refundId, status(2同意3拒绝), remark
    }
    
    // P0-22: 处理退款（退款到账）
    @PostMapping("/{id}/process")
    public Result<String> processRefund(@RequestBody ProcessRefundDTO dto) {
        // refundId, refundMethod(1原路2余额), remark
        // 实际退款操作
    }
    
    // P0-23: 获取退款统计
    @GetMapping("/statistics")
    public Result<RefundStatsVO> getRefundStatistics() {
        // 待处理、已同意、已拒绝、总金额
    }
}
```

---

### 4️⃣ 积分管理 - 18个API

#### PointsRuleController
```java
@RestController
@RequestMapping("/api/points")
public class PointsRuleController {
    
    // P0-24: 获取积分规则列表
    @GetMapping("/rules")
    public Result<Page<PointsRule>> getPointsRules(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String ruleName,
        @RequestParam(required = false) String ruleType
    ) {
        // 规则列表
    }
    
    // P0-25: 创建积分规则
    @PostMapping("/rules")
    public Result<Long> createPointsRule(@RequestBody PointsRuleDTO dto) {
        // 创建新规则
    }
    
    // P0-26: 更新积分规则
    @PutMapping("/rules/{id}")
    public Result<String> updatePointsRule(
        @PathVariable Long id,
        @RequestBody PointsRuleDTO dto
    ) {
        // 更新规则
    }
    
    // P0-27: 删除积分规则
    @DeleteMapping("/rules/{id}")
    public Result<String> deletePointsRule(@PathVariable Long id) {
        // 删除规则
    }
    
    // P0-28: 启用/禁用规则
    @PutMapping("/rules/{id}/status")
    public Result<String> toggleRuleStatus(
        @PathVariable Long id,
        @RequestParam Integer status
    ) {
        // 切换状态
    }
    
    // P0-29: 获取积分明细列表
    @GetMapping("/records")
    public Result<Page<PointsRecord>> getPointsRecords(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String type
    ) {
        // 积分流水
    }
    
    // P0-30: 获取积分统计
    @GetMapping("/statistics")
    public Result<PointsStatsVO> getPointsStatistics() {
        // 今日发放、消耗、总额、用户数
    }
}
```

---

### 5️⃣ 导航管理 - 6个API

#### NavigationController
```java
@RestController
@RequestMapping("/api/navigation")
public class NavigationController {
    
    // P0-31: 获取导航列表
    @GetMapping("/list")
    public Result<List<Navigation>> getNavigationList() {
        // 按sortOrder排序返回
    }
    
    // P0-32: 创建导航
    @PostMapping("")
    public Result<Long> createNavigation(@RequestBody NavigationDTO dto) {
        // 创建导航项
    }
    
    // P0-33: 更新导航
    @PutMapping("/{id}")
    public Result<String> updateNavigation(
        @PathVariable Long id,
        @RequestBody NavigationDTO dto
    ) {
        // 更新导航
    }
    
    // P0-34: 删除导航
    @DeleteMapping("/{id}")
    public Result<String> deleteNavigation(@PathVariable Long id) {
        // 删除
    }
    
    // P0-35: 上传图标
    @PostMapping("/upload-icon")
    public Result<IconVO> uploadIcon(@RequestParam MultipartFile file) {
        // 上传SVG/PNG图标，返回URL
    }
    
    // P0-36: 保存排序
    @PutMapping("/sort")
    public Result<String> saveSort(@RequestBody List<SortDTO> sortData) {
        // 批量更新sortOrder
    }
}
```

---

## 🎯 优先级P1 - 增强功能API（31个）

### 会员管理增强（6个）
```java
// P1-1: 导出会员数据
@GetMapping("/export")
public void exportUsers(HttpServletResponse response, @RequestParam Map params)

// P1-2: 批量调整积分
@PostMapping("/batch-adjust-points")
public Result<String> batchAdjustPoints(@RequestBody BatchAdjustDTO dto)

// P1-3: 获取会员增长趋势
@GetMapping("/growth-trend")
public Result<List<GrowthVO>> getUserGrowthTrend(@RequestParam String period)

// P1-4: 获取会员等级分布
@GetMapping("/level-distribution")
public Result<List<DistributionVO>> getLevelDistribution()

// P1-5: 获取会员地域分布
@GetMapping("/region-distribution")
public Result<List<RegionVO>> getRegionDistribution()

// P1-6: 获取会员活跃度
@GetMapping("/activity-analysis")
public Result<ActivityVO> getActivityAnalysis()
```

### 订单管理增强（5个）
```java
// P1-7: 导出订单数据
@GetMapping("/export")
public void exportOrders(HttpServletResponse response, @RequestParam Map params)

// P1-8: 获取订单趋势
@GetMapping("/trend")
public Result<List<TrendVO>> getOrderTrend(@RequestParam String period)

// P1-9: 获取销售额统计
@GetMapping("/sales-stats")
public Result<SalesStatsVO> getSalesStats(@RequestParam Map params)

// P1-10: 获取客单价分析
@GetMapping("/customer-unit-price")
public Result<CUPAnalysisVO> getCustomerUnitPrice()

// P1-11: 获取复购率
@GetMapping("/repurchase-rate")
public Result<RepurchaseVO> getRepurchaseRate()
```

### 退款管理增强（3个)
```java
// P1-12: 批量审核退款
@PostMapping("/batch-audit")
public Result<String> batchAudit(@RequestBody List<Long> refundIds, @RequestParam Integer status)

// P1-13: 导出退款数据
@GetMapping("/export")
public void exportRefunds(HttpServletResponse response)

// P1-14: 获取退款趋势
@GetMapping("/trend")
public Result<List<TrendVO>> getRefundTrend(@RequestParam String period)
```

### 积分管理增强（5个）
```java
// P1-15: 导出积分明细
@GetMapping("/records/export")
public void exportRecords(HttpServletResponse response, @RequestParam Map params)

// P1-16: 获取积分趋势
@GetMapping("/trend")
public Result<List<TrendVO>> getPointsTrend(@RequestParam String period)

// P1-17: 获取积分来源分析
@GetMapping("/source-analysis")
public Result<List<SourceVO>> getSourceAnalysis()

// P1-18: 获取TOP用户
@GetMapping("/top-users")
public Result<List<UserVO>> getTopUsers(@RequestParam Integer limit)

// P1-19: 获取积分兑换记录
@GetMapping("/exchange/records")
public Result<Page<ExchangeRecord>> getExchangeRecords(@RequestParam Map params)
```

### 导航管理增强（3个）
```java
// P1-20: 获取图标库
@GetMapping("/icon-library")
public Result<List<IconVO>> getIconLibrary()

// P1-21: 切换状态
@PutMapping("/{id}/status")
public Result<String> toggleStatus(@PathVariable Long id, @RequestParam Integer status)

// P1-22: 获取详情
@GetMapping("/{id}")
public Result<Navigation> getDetail(@PathVariable Long id)
```

### 拼团管理（9个）
```java
// P1-23: 获取拼团活动列表
@GetMapping("/group-buying/list")
public Result<Page<GroupBuying>> getList(@RequestParam Map params)

// P1-24: 创建拼团活动
@PostMapping("/group-buying")
public Result<Long> create(@RequestBody GroupBuyingDTO dto)

// P1-25: 更新拼团活动
@PutMapping("/group-buying/{id}")
public Result<String> update(@PathVariable Long id, @RequestBody GroupBuyingDTO dto)

// P1-26: 删除拼团活动
@DeleteMapping("/group-buying/{id}")
public Result<String> delete(@PathVariable Long id)

// P1-27: 获取拼团订单
@GetMapping("/group-buying/orders")
public Result<Page<GroupOrder>> getOrders(@RequestParam Map params)

// P1-28: 强制成团
@PostMapping("/group-buying/orders/{id}/force-complete")
public Result<String> forceComplete(@PathVariable Long id)

// P1-29: 获取拼团统计
@GetMapping("/group-buying/statistics")
public Result<GroupStatsVO> getStatistics()

// P1-30: 获取成团趋势
@GetMapping("/group-buying/trend")
public Result<List<TrendVO>> getTrend(@RequestParam String period)

// P1-31: 获取热门商品
@GetMapping("/group-buying/top-products")
public Result<List<ProductVO>> getTopProducts(@RequestParam Integer limit)
```

---

## 📊 数据库表设计

### 核心业务表（已存在）

#### 1. 用户表 (user)
```sql
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `openid` VARCHAR(100) UNIQUE COMMENT '微信openid',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像',
    `phone` VARCHAR(20) COMMENT '手机号',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0未知1男2女',
    `birthday` DATE COMMENT '生日',
    `level_id` BIGINT COMMENT '会员等级ID',
    `points` INT DEFAULT 0 COMMENT '积分',
    `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1正常0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_phone (phone),
    INDEX idx_level (level_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

#### 2. 积分规则表 (points_rule) - 新增
```sql
CREATE TABLE `points_rule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型：SIGN_IN/CONSUME/SHARE/REVIEW/INVITE/BIRTHDAY/REGISTER',
    `points` INT NOT NULL COMMENT '积分数量',
    `valid_days` INT DEFAULT 365 COMMENT '有效期（天）',
    `description` TEXT COMMENT '规则说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用0禁用',
    `extra` JSON COMMENT '扩展配置',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (rule_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';
```

#### 3. 积分明细表 (points_record) - 已存在，可能需要完善
```sql
CREATE TABLE `points_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `points` INT NOT NULL COMMENT '积分变动',
    `type` VARCHAR(50) NOT NULL COMMENT '变动类型',
    `reason` VARCHAR(200) COMMENT '变动原因',
    `balance` INT NOT NULL COMMENT '当前余额',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分明细表';
```

#### 4. 导航表 (navigation) - 新增
```sql
CREATE TABLE `navigation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '导航名称',
    `icon` VARCHAR(200) COMMENT '图标URL',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：page/category/external',
    `target` VARCHAR(200) NOT NULL COMMENT '跳转目标',
    `badge` VARCHAR(10) COMMENT '角标文字',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_sort (sort_order),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航管理表';
```

#### 5. 导航图标库表 (navigation_icon) - 新增
```sql
CREATE TABLE `navigation_icon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '图标名称',
    `url` VARCHAR(200) NOT NULL COMMENT '图标URL',
    `category` VARCHAR(20) COMMENT '分类',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图标库表';
```

#### 6. 退款表 (refund) - 新增
```sql
CREATE TABLE `refund` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `refund_no` VARCHAR(50) UNIQUE NOT NULL COMMENT '退款单号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `reason` VARCHAR(200) COMMENT '退款原因',
    `images` JSON COMMENT '退款凭证图片',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1待审核2已同意3已拒绝4已退款',
    `refund_method` TINYINT COMMENT '退款方式：1原路2余额',
    `audit_remark` VARCHAR(500) COMMENT '审核备注',
    `audit_time` DATETIME COMMENT '审核时间',
    `refund_time` DATETIME COMMENT '退款时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款表';
```

#### 7. 拼团活动表 (group_buying) - 新增
```sql
CREATE TABLE `group_buying` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `group_price` DECIMAL(10,2) NOT NULL COMMENT '拼团价',
    `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
    `group_size` INT NOT NULL COMMENT '成团人数',
    `limit_quantity` INT COMMENT '限购数量',
    `stock` INT NOT NULL COMMENT '库存',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1进行中2已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_status (status),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';
```

#### 8. 拼团订单表 (group_order) - 新增
```sql
CREATE TABLE `group_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `group_no` VARCHAR(50) UNIQUE NOT NULL COMMENT '团单号',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `leader_id` BIGINT NOT NULL COMMENT '团长用户ID',
    `group_size` INT NOT NULL COMMENT '成团人数要求',
    `current_size` INT DEFAULT 1 COMMENT '当前人数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1拼团中2已成团3已失败',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `complete_time` DATETIME COMMENT '成团时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_activity (activity_id),
    INDEX idx_leader (leader_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团订单表';
```

---

## 🎯 实施建议

### 阶段1：核心P0接口（1-2周）
优先实现以下模块的P0接口：
1. 会员管理（15个）
2. 订单管理（12个）
3. 退款管理（9个）
4. 积分规则（6个）
5. 导航管理（6个）

### 阶段2：积分和拼团P1接口（1周）
1. 积分明细和统计（12个）
2. 导航增强（3个）

### 阶段3：Dashboard和分析（1周）
1. Dashboard数据接口
2. 数据分析接口
3. 拼团管理（9个）

---

## 📋 开发检查清单

### 准备工作
- [ ] 创建所有数据库表
- [ ] 配置MyBatis映射
- [ ] 配置跨域和拦截器
- [ ] 准备统一返回Result类
- [ ] 准备全局异常处理

### Controller层
- [ ] 定义RESTful接口
- [ ] 参数验证（@Valid）
- [ ] 异常处理
- [ ] 日志记录

### Service层
- [ ] 业务逻辑实现
- [ ] 事务管理
- [ ] 数据校验
- [ ] 缓存处理（Redis）

### Mapper层
- [ ] SQL语句编写
- [ ] XML映射配置
- [ ] 分页处理
- [ ] 索引优化

---

**准备开始实现了吗？我可以帮您：**
1. 创建具体的Controller代码
2. 设计Service业务逻辑
3. 编写Mapper和XML
4. 创建DTO和VO类

请告诉我您想从哪个模块开始！🚀
