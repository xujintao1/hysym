# 商贸城会员系统 - 钉钉小程序API接口文档

> 版本: 1.0.0  
> 基础URL: `https://your-domain.com/api`  
> 认证方式: Bearer Token (JWT)

---

## 一、认证接口

### 1.1 钉钉免登登录

**POST** `/dingtalk/login`

**请求参数**
```json
{
  "authCode": "string"  // 钉钉授权码
}
```

**响应结果**
```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "dingtalkUserId": "user123",
    "userInfo": {
      "userId": "user123",
      "name": "张三",
      "nickname": "张三",
      "avatar": "https://xxx.png",
      "mobile": "13800138000",
      "title": "系统管理员"
    },
    "permissions": ["*"]
  }
}
```

### 1.2 检查登录状态

**GET** `/dingtalk/check-login`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "valid": true
  }
}
```

### 1.3 刷新Token

**POST** `/dingtalk/refresh-token`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "token": "new_jwt_token..."
  }
}
```

---

## 二、数据概览接口

### 2.1 获取首页统计数据

**GET** `/admin/dashboard/stats`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "todaySales": 12580.00,
    "todayOrders": 156,
    "todayMembers": 23,
    "activeUsers": 89,
    "salesGrowth": 15.5,
    "orderGrowth": 8.2,
    "memberGrowth": 5
  }
}
```

### 2.2 获取待办事项

**GET** `/admin/dashboard/todo`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "pendingShip": 12,
    "pendingRefund": 3,
    "pendingAudit": 2,
    "pendingProduct": 5
  }
}
```

### 2.3 获取趋势数据

**GET** `/admin/dashboard/trend`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | string | 是 | 类型：sales/orders/members |
| days | int | 否 | 天数，默认7 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "labels": ["12-01", "12-02", "12-03"],
    "values": [1200, 1500, 1800]
  }
}
```

---

## 三、订单管理接口

### 3.1 获取订单列表

**GET** `/order/admin/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认10 |
| orderStatus | int | 否 | 订单状态：1待支付,2已支付,3已发货,4已完成,5已取消,6已退款 |
| keyword | string | 否 | 搜索关键词（订单号/用户名/手机号） |
| shopId | long | 否 | 店铺ID |
| startTime | string | 否 | 开始时间 yyyy-MM-dd |
| endTime | string | 否 | 结束时间 yyyy-MM-dd |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD202412010001",
        "userId": 100,
        "userName": "张三",
        "phone": "13800138000",
        "shopId": 1,
        "shopName": "店铺名称",
        "productName": "商品名称",
        "productImage": "https://xxx.jpg",
        "productSpec": "规格",
        "quantity": 1,
        "totalAmount": 100.00,
        "actualAmount": 90.00,
        "paymentType": 1,
        "payStatus": 1,
        "orderStatus": 2,
        "deliveryType": 1,
        "createTime": "2024-12-01 10:00:00",
        "payTime": "2024-12-01 10:05:00"
      }
    ],
    "total": 100,
    "current": 1,
    "size": 10
  }
}
```

### 3.2 获取订单详情

**GET** `/order/admin/{orderId}`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "orderNo": "ORD202412010001",
    "userId": 100,
    "userName": "张三",
    "phone": "13800138000",
    "shopId": 1,
    "shopName": "店铺名称",
    "totalAmount": 100.00,
    "actualAmount": 90.00,
    "discountAmount": 10.00,
    "paymentType": 1,
    "paymentTypeName": "微信支付",
    "payStatus": 1,
    "orderStatus": 2,
    "orderStatusName": "已支付",
    "deliveryType": 1,
    "deliveryTypeName": "门店自提",
    "pickupCode": "1234",
    "address": {
      "name": "收货人",
      "phone": "13800138000",
      "address": "详细地址"
    },
    "items": [
      {
        "productId": 1,
        "productName": "商品名称",
        "productImage": "https://xxx.jpg",
        "spec": "规格",
        "price": 100.00,
        "quantity": 1,
        "subtotal": 100.00
      }
    ],
    "timeline": [
      {
        "status": "创建订单",
        "time": "2024-12-01 10:00:00"
      },
      {
        "status": "支付成功",
        "time": "2024-12-01 10:05:00"
      }
    ],
    "createTime": "2024-12-01 10:00:00",
    "payTime": "2024-12-01 10:05:00",
    "remark": "备注"
  }
}
```

### 3.3 确认发货

**POST** `/order/admin/{orderId}/ship`

**响应结果**
```json
{
  "code": 200,
  "message": "发货成功"
}
```

### 3.4 核销订单

**POST** `/order/merchant/scan-confirm`

**请求参数**
```json
{
  "pickupCode": "1234"
}
```

**响应结果**
```json
{
  "code": 200,
  "data": {
    "orderId": 1,
    "orderNo": "ORD202412010001"
  },
  "message": "核销成功"
}
```

### 3.5 获取退款列表

**GET** `/refund/admin/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| status | int | 否 | 状态：0待处理,1已同意,2已拒绝 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "orderId": 100,
        "orderNo": "ORD202412010001",
        "userId": 1,
        "userName": "张三",
        "refundAmount": 90.00,
        "reason": "退款原因",
        "status": 0,
        "statusName": "待处理",
        "createTime": "2024-12-01 12:00:00"
      }
    ],
    "total": 10
  }
}
```

### 3.6 处理退款

**POST** `/refund/admin/{refundId}/handle`

**请求参数**
```json
{
  "approved": true,
  "reason": "处理备注"
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "处理成功"
}
```

---

## 四、财务管理接口

### 4.1 获取财务概览

**GET** `/finance/overview`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "totalAmount": 125800.00,
    "orderCount": 1560,
    "onlinePayAmount": 80000.00,
    "cardPayAmount": 45800.00,
    "refundAmount": 2000.00
  }
}
```

### 4.2 获取线上订单收入

**GET** `/finance/online`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| shopId | long | 否 | 店铺ID |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD202412010001",
        "shopId": 1,
        "shopName": "店铺名称",
        "payAmount": 100.00,
        "paymentType": 1,
        "paymentTypeName": "微信支付",
        "payTime": "2024-12-01 10:00:00"
      }
    ],
    "total": 100,
    "summary": {
      "totalAmount": 10000.00,
      "orderCount": 100
    }
  }
}
```

### 4.3 获取线下收银流水

**GET** `/member-card/admin/transactions`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| shopId | long | 否 | 店铺ID |
| transactionType | int | 否 | 交易类型：1充值,2消费,3退款 |
| remarkKeyword | string | 否 | 备注关键词 |
| startTime | string | 否 | 开始时间 |
| endTime | string | 否 | 结束时间 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "transactionNo": "TXN202412010001",
        "userId": 100,
        "userName": "张三",
        "cardNumber": "MC202400001",
        "shopId": 1,
        "shopName": "店铺名称",
        "transactionType": 2,
        "amount": 50.00,
        "balanceBefore": 200.00,
        "balanceAfter": 150.00,
        "paymentMethod": "CARD",
        "remark": "店内收银",
        "createdAt": "2024-12-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

### 4.4 获取店铺营业额

**GET** `/finance/shop-revenue`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| shopId | long | 否 | 店铺ID（不传则查所有） |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "shopList": [
      {
        "shopId": 1,
        "shopName": "店铺名称",
        "orderCount": 50,
        "totalAmount": 5000.00,
        "actualAmount": 4500.00,
        "onlinePayAmount": 3000.00,
        "cardPayAmount": 1500.00
      }
    ],
    "grandTotal": 45000.00,
    "totalOrders": 500,
    "shopCount": 10
  }
}
```

---

## 五、会员管理接口

### 5.1 获取会员列表

**GET** `/user/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| level | int | 否 | 会员等级 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "openid": "xxx",
        "nickname": "用户昵称",
        "avatar": "https://xxx.jpg",
        "phone": "13800138000",
        "level": 1,
        "levelName": "普通会员",
        "points": 1000,
        "totalConsumption": 5000.00,
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

### 5.2 获取会员详情

**GET** `/user/{userId}`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "openid": "xxx",
    "nickname": "用户昵称",
    "avatar": "https://xxx.jpg",
    "phone": "13800138000",
    "level": 1,
    "levelName": "普通会员",
    "points": 1000,
    "totalConsumption": 5000.00,
    "orderCount": 20,
    "memberCard": {
      "cardNo": "MC202400001",
      "balance": 500.00,
      "status": 1
    },
    "recentOrders": [],
    "createTime": "2024-01-01 10:00:00"
  }
}
```

### 5.3 获取会员卡列表

**GET** `/member-card/admin/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| keyword | string | 否 | 搜索（卡号/用户名） |
| status | int | 否 | 状态：1正常,0禁用 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "cardNo": "MC202400001",
        "userId": 100,
        "userName": "张三",
        "phone": "13800138000",
        "balance": 500.00,
        "totalRecharge": 1000.00,
        "totalConsumption": 500.00,
        "status": 1,
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

---

## 六、店铺管理接口

### 6.1 获取店铺列表

**GET** `/shops/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| status | int | 否 | 状态：0待审核,1正常,2关闭 |
| categoryId | int | 否 | 分类ID |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "shopName": "店铺名称",
        "logo": "https://xxx.jpg",
        "categoryId": 1,
        "categoryName": "分类名称",
        "contact": "联系人",
        "phone": "13800138000",
        "address": "地址",
        "status": 1,
        "statusName": "正常营业",
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

### 6.2 获取店铺详情

**GET** `/shops/{shopId}`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "shopName": "店铺名称",
    "logo": "https://xxx.jpg",
    "banner": "https://xxx.jpg",
    "categoryId": 1,
    "categoryName": "分类名称",
    "description": "店铺简介",
    "contact": "联系人",
    "phone": "13800138000",
    "address": "地址",
    "businessHours": "09:00-21:00",
    "status": 1,
    "productCount": 50,
    "orderCount": 200,
    "totalSales": 50000.00,
    "createTime": "2024-01-01 10:00:00"
  }
}
```

### 6.3 获取入驻申请列表

**GET** `/shops/apply/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| status | int | 否 | 状态：0待审核,1已通过,2已拒绝 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "shopName": "申请店铺名",
        "userId": 100,
        "userName": "申请人",
        "phone": "13800138000",
        "categoryId": 1,
        "categoryName": "分类",
        "businessLicense": "https://xxx.jpg",
        "status": 0,
        "createTime": "2024-12-01 10:00:00"
      }
    ],
    "total": 10
  }
}
```

### 6.4 审核入驻申请

**POST** `/shops/apply/{applyId}/audit`

**请求参数**
```json
{
  "approved": true,
  "reason": "审核备注"
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "审核成功"
}
```

### 6.5 更新店铺状态

**PUT** `/shops/{shopId}/status`

**请求参数**
```json
{
  "status": 1
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "更新成功"
}
```

---

## 七、商品管理接口

### 7.1 获取商品列表

**GET** `/product/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| shopId | long | 否 | 店铺ID |
| categoryId | int | 否 | 分类ID |
| status | int | 否 | 状态：0待审核,1上架,2下架 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "productName": "商品名称",
        "mainImage": "https://xxx.jpg",
        "shopId": 1,
        "shopName": "店铺名称",
        "categoryId": 1,
        "categoryName": "分类",
        "price": 100.00,
        "originalPrice": 120.00,
        "stock": 100,
        "sales": 50,
        "status": 1,
        "statusName": "已上架",
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

### 7.2 获取商品详情

**GET** `/product/{productId}`

**响应结果**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "productName": "商品名称",
    "mainImage": "https://xxx.jpg",
    "images": ["https://xxx.jpg"],
    "shopId": 1,
    "shopName": "店铺名称",
    "categoryId": 1,
    "categoryName": "分类",
    "price": 100.00,
    "originalPrice": 120.00,
    "stock": 100,
    "sales": 50,
    "description": "商品描述",
    "detail": "<html>详情</html>",
    "specs": [],
    "status": 1,
    "createTime": "2024-01-01 10:00:00"
  }
}
```

### 7.3 上下架商品

**PUT** `/product/{productId}/status`

**请求参数**
```json
{
  "onSale": 1
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "操作成功"
}
```

### 7.4 审核商品

**POST** `/product/{productId}/audit`

**请求参数**
```json
{
  "approved": true,
  "reason": "审核备注"
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "审核成功"
}
```

---

## 八、营销管理接口

### 8.1 获取优惠券列表

**GET** `/coupon/list`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |
| status | int | 否 | 状态 |

**响应结果**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "name": "优惠券名称",
        "type": 1,
        "typeName": "满减券",
        "amount": 10.00,
        "minAmount": 100.00,
        "total": 1000,
        "received": 500,
        "used": 200,
        "startTime": "2024-12-01",
        "endTime": "2024-12-31",
        "status": 1
      }
    ],
    "total": 10
  }
}
```

### 8.2 获取轮播图列表

**GET** `/banner/list`

**响应结果**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "title": "轮播图标题",
      "image": "https://xxx.jpg",
      "link": "/pages/xxx",
      "sort": 1,
      "status": 1
    }
  ]
}
```

---

## 九、消息推送接口

### 9.1 发送钉钉消息

**POST** `/dingtalk/send-message`

**请求参数**
```json
{
  "userId": "dingtalk_user_id",
  "title": "消息标题",
  "content": "消息内容"
}
```

**响应结果**
```json
{
  "code": 200,
  "message": "发送成功"
}
```

---

## 十、错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或Token过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 十一、数据字典

### 订单状态
| 值 | 说明 |
|----|------|
| 1 | 待支付 |
| 2 | 已支付 |
| 3 | 已发货 |
| 4 | 已完成 |
| 5 | 已取消 |
| 6 | 已退款 |

### 支付方式
| 值 | 说明 |
|----|------|
| 1 | 微信支付 |
| 2 | 会员卡余额 |

### 交易类型
| 值 | 说明 |
|----|------|
| 1 | 充值 |
| 2 | 消费 |
| 3 | 退款 |

### 店铺状态
| 值 | 说明 |
|----|------|
| 0 | 待审核 |
| 1 | 正常营业 |
| 2 | 已关闭 |
| 3 | 已驳回 |

### 商品状态
| 值 | 说明 |
|----|------|
| 0 | 待审核 |
| 1 | 已上架 |
| 2 | 已下架 |
