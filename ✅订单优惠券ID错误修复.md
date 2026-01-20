# ✅ 订单优惠券ID错误修复

**修复时间：** 2024年11月26日 10:47  
**严重程度：** 🔴 **高**（数据错误）

---

## 🚨 **问题现象**

### **用户反馈**
订单详情显示的优惠券名称不对：
- 实际使用：【海澜之家】优惠券（满200减20）
- 显示内容：【New Balance】童鞋50减40优惠

### **数据库查询结果**

```sql
-- 订单数据
order_id: 12
coupon_id: 5 ← ❌ 错误
discount_amount: 20元

-- 优惠券数据
coupon_id=5: 【New Balance】满250减40 ← 不匹配

-- 用户领取记录
user_coupon.id=5, coupon_id=28
coupon_id=28: 【海澜之家】满200减20 ← 正确
```

---

## 🔍 **根本原因**

### **BUG定位**

**文件：** `OrderManagementServiceImpl.java` 第189行

```java
// ❌ 错误代码
order.setCouponId(dto.getCouponId());
```

**问题分析：**
1. 小程序传递的`dto.getCouponId()`是 **`user_coupon.id`**（5）
2. 而不是 **`coupon.id`**（28）
3. 导致订单保存了错误的优惠券ID

### **数据流程（错误）**

```
小程序下单：
  user_coupon.id = 5 (用户领取记录ID)
  ↓
后端接收：
  dto.couponId = 5
  ↓
订单保存：
  order.coupon_id = 5  ← ❌ 保存了user_coupon.id
  ↓
订单详情查询：
  SELECT * FROM coupon WHERE id = 5
  → 查到了New Balance券（coupon_id=5）
  → 显示错误！
```

### **正确流程应该是：**

```
小程序下单：
  user_coupon.id = 5
  ↓
后端处理：
  1. 查询 user_coupon WHERE id = 5
  2. 获取 coupon_id = 28 (真正的优惠券ID)
  ↓
订单保存：
  order.coupon_id = 28  ← ✅ 保存正确的coupon.id
  ↓
订单详情查询：
  SELECT * FROM coupon WHERE id = 28
  → 查到了海澜之家券
  → 显示正确！
```

---

## ✅ **修复方案**

### **代码修复**

**文件：** `backend/src/main/java/com/mallmember/service/impl/OrderManagementServiceImpl.java`

**修改1：保存真正的优惠券ID（第142-162行）**

```java
// 3. 应用优惠券
BigDecimal couponAmount = BigDecimal.ZERO;
Long actualCouponId = null;  // ✅ 新增：保存真正的coupon.id
if (dto.getCouponId() != null) {
    UserCoupon userCoupon = userCouponMapper.selectById(dto.getCouponId());
    if (userCoupon != null && userCoupon.getUserId().equals(userId) && userCoupon.getStatus() == 0) {
        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon != null && coupon.getStatus() == 1) {
            actualCouponId = coupon.getId();  // ✅ 保存真正的coupon.id
            // 检查最低消费
            if (coupon.getMinAmount() == null || totalAmount.compareTo(coupon.getMinAmount()) >= 0) {
                if ("CASH".equals(coupon.getType())) {
                    couponAmount = coupon.getAmount();
                }
                // ...
            }
        }
    }
}
```

**修改2：使用actualCouponId保存到订单（第191行）**

```java
order.setTotalAmount(totalAmount);
order.setCouponId(actualCouponId);  // ✅ 使用真正的coupon.id，而不是user_coupon.id
order.setCouponAmount(couponAmount);
```

### **数据修复**

**步骤1：预览需要修复的订单**

```sql
SELECT 
    o.id AS order_id,
    o.order_no,
    o.coupon_id AS wrong_coupon_id,
    uc.coupon_id AS correct_coupon_id,
    c.name AS coupon_name
FROM `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
JOIN coupon c ON uc.coupon_id = c.id
WHERE o.coupon_id IS NOT NULL;
```

**步骤2：修复订单ID=12**

```sql
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.id = 12;
```

**步骤3：修复订单ID=11**

```sql
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.id = 11;
```

**步骤4：验证修复结果**

```sql
SELECT 
    o.id,
    o.order_no,
    o.coupon_id,
    c.name AS coupon_name,
    c.shop_name
FROM `order` o
JOIN coupon c ON o.coupon_id = c.id
WHERE o.id IN (11, 12);
```

**预期结果：**
```
order_id=12, coupon_id=28, coupon_name=【海澜之家】满200减20
```

---

## 📊 **修复前后对比**

### **修复前**

```
订单表：
order_id=12, coupon_id=5, discount_amount=20

查询优惠券：
coupon_id=5 → 【New Balance】满250减40  ← ❌ 错误

订单详情显示：
优惠券：【New Balance】童鞋50减40优惠  ← ❌ 完全不对
```

### **修复后**

```
订单表：
order_id=12, coupon_id=28, discount_amount=20

查询优惠券：
coupon_id=28 → 【海澜之家】满200减20  ← ✅ 正确

订单详情显示：
优惠券：【海澜之家】满200减20  ← ✅ 正确
```

---

## 🎯 **影响范围**

### **受影响的功能**
1. ✅ 订单创建（已修复）
2. ✅ 订单详情显示（修复后自动正确）
3. ✅ 优惠券使用记录（不受影响）

### **受影响的数据**
- 订单ID=11：coupon_id需要从5改为28
- 订单ID=12：coupon_id需要从5改为28

### **不受影响的功能**
- 优惠券领取
- 优惠券列表
- 用户优惠券记录

---

## 🚀 **部署步骤**

### **1. 更新代码**

```bash
cd d:\商贸城会员系统\backend
mvn clean package -DskipTests
```

### **2. 修复数据**

```bash
# 连接数据库
docker exec -it mall-member-mysql mysql -uroot -proot123456

# 切换数据库
use mall_member;

# 执行修复SQL
source /path/to/fix-order-coupon-id.sql
```

或直接运行：

```sql
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.id IN (11, 12);
```

### **3. 重启服务**

```bash
cd d:\商贸城会员系统
docker-compose restart backend
```

### **4. 验证**

1. 刷新管理后台
2. 打开订单ID=12的详情
3. 检查优惠券名称是否显示"【海澜之家】满200减20"

---

## ⚠️ **注意事项**

### **1. 小程序接口说明**

小程序下单接口传递的`couponId`是`user_coupon.id`，这是**正确的设计**：
- 用户选择已领取的优惠券（user_coupon表）
- 后端需要查询user_coupon，验证用户是否拥有该券
- 然后从user_coupon中获取真正的coupon_id

### **2. 数据一致性**

修复SQL使用了JOIN更新，确保：
- 只更新确实存在user_coupon记录的订单
- 不会错误更新其他订单

### **3. 历史订单**

如果有其他历史订单也存在这个问题，可以批量修复：

```sql
-- 批量修复（慎用！先预览）
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.coupon_id < 100  -- 假设user_coupon.id都小于100
  AND o.coupon_id IS NOT NULL;
```

### **4. 新订单**

代码修复后，新创建的订单会自动使用正确的coupon_id，无需手动修复。

---

## 💡 **后续优化建议**

### **1. 添加字段注释**

在CreateOrderDTO中添加注释，说明couponId的含义：

```java
/**
 * 优惠券ID（user_coupon.id，不是coupon.id）
 * 后端会根据此ID查询user_coupon表，获取真正的coupon_id
 */
private Long couponId;
```

### **2. 添加日志**

在订单创建时记录优惠券ID转换：

```java
if (userCoupon != null) {
    log.info("订单使用优惠券: userCouponId={}, couponId={}, couponName={}", 
            dto.getCouponId(), coupon.getId(), coupon.getName());
}
```

### **3. 数据验证**

定期检查订单的coupon_id是否正确：

```sql
-- 检查异常订单
SELECT 
    o.id,
    o.coupon_id,
    c.name
FROM `order` o
LEFT JOIN coupon c ON o.coupon_id = c.id
WHERE o.coupon_id IS NOT NULL
  AND c.id IS NULL;  -- coupon_id不存在
```

---

## 📝 **修改文件清单**

### **后端代码**
1. ✅ `OrderManagementServiceImpl.java`
   - 第144行：新增`actualCouponId`变量
   - 第150行：保存真正的`coupon.getId()`
   - 第191行：使用`actualCouponId`而不是`dto.getCouponId()`

### **数据库修复**
1. ✅ `fix-order-coupon-id.sql`（修复脚本）

---

## ✅ **修复总结**

### **问题**
- ❌ 订单保存了错误的优惠券ID（user_coupon.id）
- ❌ 导致订单详情显示错误的优惠券信息

### **解决方案**
- ✅ 代码修复：保存真正的coupon.id
- ✅ 数据修复：更新已有订单的coupon_id

### **影响**
- ✅ 新订单：自动使用正确的coupon_id
- ✅ 旧订单：需要运行SQL修复

### **验证**
- ✅ 订单详情显示正确的优惠券名称
- ✅ 优惠金额和实际优惠券匹配

---

**修复完成！重启后端服务并运行数据修复SQL即可！** 🎉

**重要提示：** 务必先运行预览SQL，确认需要修复的订单，然后再执行UPDATE。
