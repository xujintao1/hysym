# 商贸城会员管理系统API文档

## 接口概览

本系统提供完整的RESTful API接口，支持会员管理、商品管理、订单管理、店铺管理等功能。

### 基础信息
- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **Authentication**: JWT Token

### 通用返回格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

## 会员管理接口

### 1. 分页查询会员列表
```http
GET /api/member/list?current=1&size=10&nickname=张三&phone=138&status=1
```

**参数说明**:
- `current`: 当前页码，默认1
- `size`: 页大小，默认10
- `nickname`: 会员昵称（可选）
- `phone`: 手机号（可选）
- `status`: 状态，1-正常，0-禁用（可选）

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "nickname": "张三",
        "phone": "13800138001",
        "memberLevel": 2,
        "points": 1500,
        "balance": 299.50,
        "status": 1,
        "createTime": "2023-01-15 10:30:00"
      }
    ],
    "total": 50,
    "current": 1,
    "size": 10
  }
}
```

### 2. 获取会员详情
```http
GET /api/member/{id}
```

### 3. 新增会员
```http
POST /api/member
```

**请求体**:
```json
{
  "nickname": "新用户",
  "phone": "13800138888",
  "memberLevel": 1,
  "points": 0,
  "balance": 0,
  "status": 1
}
```

### 4. 更新会员信息
```http
PUT /api/member
```

### 5. 删除会员
```http
DELETE /api/member/{id}
```

### 6. 更新会员积分
```http
POST /api/member/{id}/points?points=100
```

### 7. 更新会员余额
```http
POST /api/member/{id}/balance?amount=50.00
```

## 商品管理接口

### 1. 分页查询商品列表
```http
GET /api/product/list?current=1&size=10&productName=充电宝&categoryId=1&shopId=1&status=1
```

**参数说明**:
- `current`: 当前页码
- `size`: 页大小
- `productName`: 商品名称（可选）
- `categoryId`: 分类ID（可选）
- `shopId`: 店铺ID（可选）
- `status`: 状态，1-上架，0-下架（可选）

### 2. 获取推荐商品列表
```http
GET /api/product/recommend?current=1&size=10
```

### 3. 获取商品详情
```http
GET /api/product/{id}
```

### 4. 新增商品
```http
POST /api/product
```

**请求体**:
```json
{
  "productName": "迪士尼联名充电宝",
  "productCode": "P001",
  "categoryId": 2,
  "brandId": 1,
  "shopId": 1,
  "price": 99.00,
  "originalPrice": 129.00,
  "stock": 100,
  "description": "迪士尼联名款充电宝",
  "status": 1,
  "isRecommend": 1
}
```

### 5. 更新商品信息
```http
PUT /api/product
```

### 6. 删除商品
```http
DELETE /api/product/{id}
```

### 7. 更新商品库存
```http
POST /api/product/{id}/stock?quantity=50
```

### 8. 商品上架
```http
POST /api/product/{id}/online
```

### 9. 商品下架
```http
POST /api/product/{id}/offline
```

## 订单管理接口

### 1. 分页查询订单列表
```http
GET /api/order/list?current=1&size=10&orderNo=ORD&userId=1&orderStatus=1&payStatus=1
```

**参数说明**:
- `orderNo`: 订单号（可选）
- `userId`: 用户ID（可选）
- `orderStatus`: 订单状态（可选）
  - 1: 待支付
  - 2: 已支付
  - 3: 已发货
  - 4: 已完成
  - 5: 已取消
- `payStatus`: 支付状态，1-已支付，0-未支付（可选）

### 2. 获取订单详情
```http
GET /api/order/{id}
```

### 3. 更新订单状态
```http
POST /api/order/{id}/status?orderStatus=2
```

### 4. 取消订单
```http
POST /api/order/{id}/cancel?reason=库存不足
```

### 5. 订单发货
```http
POST /api/order/{id}/deliver
```

### 6. 完成订单
```http
POST /api/order/{id}/finish
```

### 7. 获取订单统计数据
```http
GET /api/order/statistics
```

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "totalOrders": 125,
    "pendingPayOrders": 8,
    "paidOrders": 15,
    "deliveredOrders": 12,
    "finishedOrders": 85
  }
}
```

## 店铺管理接口

### 1. 分页查询店铺列表
```http
GET /api/shop/list?current=1&size=10&shopName=银泰&status=1
```

### 2. 获取店铺详情
```http
GET /api/shop/{id}
```

### 3. 新增店铺
```http
POST /api/shop
```

**请求体**:
```json
{
  "shopName": "西安钟楼开元商城",
  "shopDesc": "西安市中心繁华商业区",
  "contactPhone": "029-87654321",
  "address": "西安市碑林区钟楼开元商城",
  "businessHours": "10:00-22:00",
  "status": 1
}
```

### 4. 更新店铺信息
```http
PUT /api/shop
```

### 5. 删除店铺
```http
DELETE /api/shop/{id}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权访问 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 数据模型

### 会员用户模型
```json
{
  "id": "Long, 用户ID",
  "openid": "String, 微信openid",
  "nickname": "String, 昵称",
  "avatarUrl": "String, 头像URL",
  "gender": "Integer, 性别：0-未知，1-男，2-女",
  "phone": "String, 手机号",
  "memberLevel": "Integer, 会员等级：1-普通，2-银卡，3-金卡，4-钻石",
  "points": "Integer, 积分",
  "balance": "BigDecimal, 余额",
  "totalConsumption": "BigDecimal, 总消费金额",
  "status": "Integer, 状态：0-禁用，1-正常",
  "createTime": "LocalDateTime, 创建时间",
  "updateTime": "LocalDateTime, 更新时间"
}
```

### 商品模型
```json
{
  "id": "Long, 商品ID",
  "productName": "String, 商品名称",
  "productCode": "String, 商品编码",
  "categoryId": "Long, 分类ID",
  "brandId": "Long, 品牌ID",
  "shopId": "Long, 店铺ID",
  "mainImage": "String, 主图",
  "price": "BigDecimal, 售价",
  "originalPrice": "BigDecimal, 原价",
  "stock": "Integer, 库存",
  "salesCount": "Integer, 销量",
  "description": "String, 商品描述",
  "status": "Integer, 状态：0-下架，1-上架",
  "isRecommend": "Integer, 是否推荐：0-否，1-是",
  "createTime": "LocalDateTime, 创建时间",
  "updateTime": "LocalDateTime, 更新时间"
}
```

### 订单模型
```json
{
  "id": "Long, 订单ID",
  "orderNo": "String, 订单号",
  "userId": "Long, 用户ID",
  "shopId": "Long, 店铺ID",
  "totalAmount": "BigDecimal, 订单总金额",
  "payAmount": "BigDecimal, 实付金额",
  "freight": "BigDecimal, 运费",
  "discountAmount": "BigDecimal, 优惠金额",
  "orderStatus": "Integer, 订单状态",
  "payStatus": "Integer, 支付状态",
  "receiverName": "String, 收货人姓名",
  "receiverPhone": "String, 收货人电话",
  "receiverAddress": "String, 收货地址",
  "createTime": "LocalDateTime, 创建时间"
}
```

## 接口测试

推荐使用以下工具测试接口：
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Postman**: 导入接口集合
- **curl**: 命令行测试

### 示例curl命令

```bash
# 获取会员列表
curl -X GET "http://localhost:8080/api/member/list?current=1&size=10" \
  -H "Content-Type: application/json"

# 新增商品
curl -X POST "http://localhost:8080/api/product" \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "测试商品",
    "productCode": "TEST001",
    "price": 99.00,
    "stock": 100,
    "status": 1
  }'
```
