# 🧪 积分系统MVP测试指南

## 📋 部署步骤

### 1. 执行SQL脚本初始化积分规则
```bash
# 使用Docker容器执行
docker exec -i mall-member-mysql mysql -uroot -proot mall_member_system < backend/init-points-rules.sql

# 或者直接登录MySQL执行
mysql -u root -p mall_member_system
source backend/init-points-rules.sql;
```

**验证**：
```sql
SELECT * FROM points_rule;
```
应该看到5条积分规则记录。

---

### 2. 重新编译后端
```bash
cd d:\商贸城会员系统
docker compose up -d --build backend
```

**等待约30秒**，确保后端启动完成。

---

### 3. 小程序编译预览
- 打开微信开发者工具
- 编译小程序
- 确认没有编译错误

---

## 🧪 测试用例

### 测试用例1：订单支付返积分

**前置条件**：
- 用户已登录
- 用户积分余额记录：假设初始积分 = 100

**测试步骤**：
1. 进入商品详情页
2. 加入购物车
3. 进入购物车，点击结算
4. 确认订单页面，查看"本单预计返XXX积分"
5. 选择支付方式（会员卡或微信）
6. 完成支付

**预期结果**：
- ✅ 订单状态变为"已支付"
- ✅ 用户积分余额 = 100 + 实付金额（向下取整）
  - 例如：实付250元 → 积分余额 = 100 + 250 = 350
- ✅ `points_record` 表新增1条记录：
  - `user_id`: 用户ID
  - `points`: +250
  - `type`: 1（收入）
  - `rule_type`: 'ORDER_CONSUME'
  - `source`: '订单消费返积分'
  - `order_id`: 订单ID
  - `status`: 1（有效）

**SQL验证**：
```sql
-- 查看用户积分
SELECT id, points FROM user WHERE id = 用户ID;

-- 查看积分记录
SELECT * FROM points_record WHERE user_id = 用户ID ORDER BY create_time DESC LIMIT 5;
```

---

### 测试用例2：积分明细查询

**前置条件**：
- 用户至少有1条积分记录

**测试步骤**：
1. 小程序进入"我的"页面
2. 点击"积分"卡片
3. 进入积分明细页面

**预期结果**：
- ✅ 显示当前积分余额
- ✅ 列表显示积分记录，包括：
  - 来源说明（例如："订单消费返积分"）
  - 时间（例如："今天 14:30"）
  - 积分变化（例如："+250"，红色显示）
  - 备注信息
- ✅ 下拉刷新功能正常
- ✅ 上拉加载更多功能正常

---

### 测试用例3：重复返积分防护

**前置条件**：
- 订单已支付并返积分

**测试步骤**：
1. 尝试对同一订单再次触发支付逻辑（模拟）

**预期结果**：
- ✅ 后端应拒绝重复支付
- ✅ 即使重复调用，积分也不会重复增加

**代码验证**：
检查 `OrderManagementServiceImpl.payOrder` 中：
```java
if (order.getOrderStatus() != 1) {
    throw new RuntimeException("订单状态不允许支付");
}
```

---

### 测试用例4：积分返还失败降级

**测试目的**：确保积分返还失败不影响订单支付

**模拟方法**：
1. 临时修改积分服务抛出异常
2. 完成订单支付

**预期结果**：
- ✅ 订单支付成功
- ✅ 后端日志显示："⚠️ 订单支付返积分失败"
- ✅ 积分未增加，但订单状态正常

---

## 📊 数据验证SQL

### 查看用户积分余额
```sql
SELECT 
    u.id,
    u.nickname,
    u.points,
    u.update_time
FROM user u
WHERE u.id = 用户ID;
```

### 查看积分记录明细
```sql
SELECT 
    pr.id,
    pr.user_id,
    pr.points,
    pr.type,
    pr.rule_type,
    pr.source,
    pr.remark,
    pr.order_id,
    pr.create_time,
    pr.status
FROM points_record pr
WHERE pr.user_id = 用户ID
ORDER BY pr.create_time DESC
LIMIT 20;
```

### 查看订单和积分关联
```sql
SELECT 
    o.id AS order_id,
    o.order_no,
    o.pay_amount,
    o.pay_time,
    pr.id AS points_record_id,
    pr.points,
    pr.source
FROM `order` o
LEFT JOIN points_record pr ON o.id = pr.order_id
WHERE o.user_id = 用户ID
  AND o.order_status >= 2
ORDER BY o.pay_time DESC
LIMIT 10;
```

### 统计积分总览
```sql
SELECT 
    u.id,
    u.nickname,
    u.points AS current_points,
    COALESCE(SUM(CASE WHEN pr.points > 0 THEN pr.points ELSE 0 END), 0) AS total_earned,
    COALESCE(SUM(CASE WHEN pr.points < 0 THEN pr.points ELSE 0 END), 0) AS total_spent
FROM user u
LEFT JOIN points_record pr ON u.id = pr.user_id AND pr.status = 1
WHERE u.id = 用户ID
GROUP BY u.id, u.nickname, u.points;
```

---

## 🐛 常见问题排查

### 问题1：订单支付后积分没有增加

**排查步骤**：
1. 检查后端日志是否有积分返还成功的日志
2. 查询 `points_record` 表确认是否有记录
3. 查询 `user` 表确认积分字段是否更新

**可能原因**：
- PointsService未正确注入
- earnPointsFromOrder方法抛出异常
- 事务回滚

**解决方法**：
查看后端日志：
```bash
docker logs mall-member-backend --tail 100 -f
```

---

### 问题2：积分明细页面显示空白

**排查步骤**：
1. 小程序控制台查看请求是否成功
2. 检查后端接口 `/api/points/records` 是否正常
3. 检查用户是否有积分记录

**解决方法**：
手动测试接口：
```bash
curl -X GET "http://localhost:8080/api/points/records?page=1&pageSize=20" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

### 问题3：积分数值不正确

**可能原因**：
- 计算逻辑错误（应为 `order.getPayAmount().intValue()`）
- 优惠券抵扣后的金额未正确处理

**验证**：
```sql
-- 对比订单实付金额和返还积分
SELECT 
    o.order_no,
    o.pay_amount,
    pr.points,
    (o.pay_amount - pr.points) AS diff
FROM `order` o
INNER JOIN points_record pr ON o.id = pr.order_id
WHERE pr.rule_type = 'ORDER_CONSUME';
```

---

## ✅ 完成检查清单

- [ ] SQL脚本已执行，积分规则已初始化
- [ ] 后端已重新编译部署
- [ ] 小程序已编译无错误
- [ ] 测试用例1通过：订单支付返积分
- [ ] 测试用例2通过：积分明细显示正常
- [ ] 后端日志显示积分返还成功
- [ ] 数据库验证：user.points 和 points_record 一致

---

## 🎯 下一步优化建议

### 1. 防止重复返积分（强化）
在 `points_record` 表中添加唯一索引：
```sql
ALTER TABLE points_record 
ADD UNIQUE INDEX uk_user_order_consume (user_id, order_id, rule_type);
```

### 2. 积分有效期管理
- 设置积分1年有效期
- 定时任务清理过期积分

### 3. 积分抵扣功能
- 确认订单页面添加积分抵扣开关
- 100积分 = 1元抵扣

### 4. 积分活动
- 签到返积分
- 分享返积分
- 评价返积分

---

## 📞 技术支持

如遇问题，请提供：
1. 后端日志（最近100行）
2. 数据库查询结果截图
3. 小程序控制台截图
4. 错误信息完整描述
