# 商户端API测试指南

**测试环境**: http://localhost:8080

**测试账号**: user_id=14（已绑定shop_id=1）

---

## 🔐 获取Token

首先登录获取JWT Token（如果没有Token）：

```http
POST http://localhost:8080/api/user/wxLogin
Content-Type: application/json

{
  "code": "test_code"
}
```

**返回示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userId": 14
  }
}
```

将Token复制，后续请求需要在Header中添加：
```
Authorization: Bearer <your_token>
```

---

## 📋 API列表

### 1. 获取商户信息

**接口**: `GET /api/merchant/info`

**请求示例**：
```bash
curl -X GET "http://localhost:8080/api/merchant/info" \
  -H "Authorization: Bearer <your_token>"
```

**返回示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "isMerchant": true,
    "shopInfo": {
      "id": 1,
      "shopName": "测试店铺",
      "shopLogo": "...",
      "floor": "1F",
      "location": "A区101",
      "status": 1
    }
  }
}
```

---

### 2. 获取今日数据统计

**接口**: `GET /api/merchant/today-stats`

**请求示例**：
```bash
curl -X GET "http://localhost:8080/api/merchant/today-stats" \
  -H "Authorization: Bearer <your_token>"
```

**返回示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "orderCount": 28,
    "salesAmount": 2580.00,
    "pendingPickup": 5,
    "inStoreOrders": 12,
    "newMembers": 0
  }
}
```

---

### 3. 核销取货码

**接口**: `POST /api/merchant/pickup/verify`

**参数**:
- `pickupCode`: 取货码（6位数字）

**请求示例**：
```bash
curl -X POST "http://localhost:8080/api/merchant/pickup/verify?pickupCode=123456" \
  -H "Authorization: Bearer <your_token>"
```

**返回示例（成功）**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "202511280001",
    "userId": 14,
    "shopId": 1,
    "payAmount": 199.00,
    "orderStatus": 4,
    "pickupCode": "123456"
  }
}
```

**返回示例（失败）**：
```json
{
  "code": 500,
  "msg": "取货码无效或订单状态不正确",
  "data": null
}
```

---

### 4. 获取商户订单列表

**接口**: `GET /api/merchant/orders`

**参数**:
- `status`: 订单状态（可选）：1-待支付，2-已支付，3-已发货，4-已完成
- `orderSource`: 订单来源（可选）：1-线上，2-店内
- `page`: 页码（默认1）
- `pageSize`: 每页大小（默认20）

**请求示例**：
```bash
# 查询所有订单
curl -X GET "http://localhost:8080/api/merchant/orders?page=1&pageSize=10" \
  -H "Authorization: Bearer <your_token>"

# 查询待取货订单（已支付的线上订单）
curl -X GET "http://localhost:8080/api/merchant/orders?status=2&orderSource=1" \
  -H "Authorization: Bearer <your_token>"

# 查询店内订单
curl -X GET "http://localhost:8080/api/merchant/orders?orderSource=2" \
  -H "Authorization: Bearer <your_token>"
```

**返回示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "202511280001",
        "userId": 14,
        "shopId": 1,
        "totalAmount": 199.00,
        "payAmount": 199.00,
        "orderStatus": 2,
        "orderSource": 1,
        "pickupCode": "123456",
        "createTime": "2025-11-28 10:30:00"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 5. 店内收银（创建订单）

**接口**: `POST /api/merchant/cashier/checkout`

**请求示例**：
```bash
curl -X POST "http://localhost:8080/api/merchant/cashier/checkout" \
  -H "Authorization: Bearer <your_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 14,
    "items": [
      {
        "productId": 1,
        "productName": "商品A",
        "quantity": 2,
        "price": 99.00
      },
      {
        "productId": 2,
        "productName": "商品B",
        "quantity": 1,
        "price": 88.00
      }
    ],
    "paymentType": 1,
    "remark": "店内购买"
  }'
```

**参数说明**：
- `customerId`: 顾客ID（可选，用于会员优惠）
- `items`: 商品列表
  - `productId`: 商品ID
  - `productName`: 商品名称（可选）
  - `quantity`: 数量
  - `price`: 单价
- `couponId`: 优惠券ID（可选）
- `pointsDeduction`: 积分抵扣（可选）
- `paymentType`: 支付方式（1-微信，2-会员卡，3-现金）
- `cardPayAmount`: 会员卡支付金额（paymentType=2时必填）
- `remark`: 备注

**返回示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 2,
    "orderNo": "17327435041234",
    "shopId": 1,
    "userId": 14,
    "totalAmount": 286.00,
    "payAmount": 286.00,
    "orderStatus": 4,
    "orderSource": 2,
    "payTime": "2025-11-28 17:25:04",
    "finishTime": "2025-11-28 17:25:04"
  }
}
```

---

## 🧪 测试步骤

### 步骤1：测试商户身份验证

1. 访问 `GET /api/merchant/info`
2. 如果返回 `isMerchant: true`，说明user_id=14已成功设置为商户

### 步骤2：测试今日数据统计

1. 访问 `GET /api/merchant/today-stats`
2. 查看今日订单数、销售额等数据

### 步骤3：测试店内收银

1. 使用上面的示例调用 `POST /api/merchant/cashier/checkout`
2. 创建一个店内订单
3. 检查订单是否创建成功，`orderSource`应为2

### 步骤4：测试订单列表

1. 调用 `GET /api/merchant/orders?orderSource=2`
2. 应该能看到刚才创建的店内订单

### 步骤5：测试取货码核销（需要先有线上订单）

1. 先创建一个线上订单（通过小程序或API）
2. 获取订单的`pickupCode`
3. 调用 `POST /api/merchant/pickup/verify?pickupCode=<取货码>`
4. 订单状态应该更新为已完成（status=4）

---

## ❌ 常见错误

### 1. "您不是商户用户"
**原因**: user_id=14的shop_id字段为NULL  
**解决**: 执行SQL设置shop_id
```sql
UPDATE member_user SET shop_id = 1 WHERE id = 14;
```

### 2. "店铺信息不存在"
**原因**: shop_id对应的店铺记录不存在或已删除  
**解决**: 检查shop表中是否存在对应的记录

### 3. "取货码无效或订单状态不正确"
**原因**: 
- 取货码不存在
- 订单不属于该店铺
- 订单状态不是已支付（status=2）

**解决**: 检查订单数据

---

## 📊 数据验证

执行以下SQL验证数据：

```sql
-- 1. 检查商户绑定
SELECT id, nickname, shop_id FROM member_user WHERE id = 14;

-- 2. 检查店铺信息
SELECT * FROM shop WHERE id = 1;

-- 3. 检查今日订单
SELECT * FROM `order` WHERE shop_id = 1 AND DATE(create_time) = CURDATE();

-- 4. 检查店内订单
SELECT * FROM `order` WHERE shop_id = 1 AND order_source = 2;
```

---

## 🎉 成功标志

如果以下测试都通过，说明商户端API开发成功：

- ✅ 能够获取商户信息
- ✅ 能够查看今日数据统计
- ✅ 能够创建店内订单
- ✅ 能够查询商户订单列表
- ✅ 能够核销取货码

---

## 下一步

商户端API开发完成后，可以开始：

1. **小程序商户端页面开发**（第2步）
   - 商户首页
   - 取货核销页面
   - 店内收银台
   - 订单管理页面

2. **用户端优化**（第3步）
   - 订单详情显示取货码
   - 取货码二维码展示

需要我继续开发小程序商户端页面吗？
