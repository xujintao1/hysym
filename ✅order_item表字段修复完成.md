# ✅ order_item表字段修复完成

## 🐛 问题描述

**错误信息：**
```
Unknown column 'sku_id' in 'field list'
```

**SQL查询：**
```sql
SELECT id,order_id,product_id,product_name,product_image,sku_id,sku_name,price,quantity,total_amount,create_time 
FROM order_item 
WHERE (order_id = ?)
```

## 🔍 问题原因

`order_item` 表缺少以下字段：
- ❌ `sku_id` - SKU ID
- ❌ `sku_name` - SKU名称/规格
- ❌ `price` - 商品单价（原字段名为 `product_price`）
- ❌ `total_amount` - 小计金额（原字段名为 `total_price`）

## ✅ 解决方案

### 执行的SQL修复
```sql
-- 添加sku_id字段
ALTER TABLE `order_item` ADD COLUMN `sku_id` BIGINT COMMENT 'SKU ID' AFTER `product_image`;

-- 添加sku_name字段
ALTER TABLE `order_item` ADD COLUMN `sku_name` VARCHAR(100) COMMENT 'SKU名称/规格' AFTER `sku_id`;

-- 重命名字段以匹配实体类
ALTER TABLE `order_item` CHANGE COLUMN `product_price` `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价';
ALTER TABLE `order_item` CHANGE COLUMN `total_price` `total_amount` DECIMAL(10,2) NOT NULL COMMENT '小计金额';
```

## 📊 修复后的表结构

```
Field            Type            Null    Key     Default
id               bigint          NO      PRI     NULL
order_id         bigint          NO              NULL
product_id       bigint          NO              NULL
product_name     varchar(200)    NO              NULL
product_image    varchar(255)    YES             NULL
sku_id           bigint          YES             NULL      ✅ 新增
sku_name         varchar(100)    YES             NULL      ✅ 新增
price            decimal(10,2)   NO              NULL      ✅ 重命名
quantity         int             NO              NULL
specifications   varchar(500)    YES             NULL
total_amount     decimal(10,2)   NO              NULL      ✅ 重命名
create_time      datetime        YES             CURRENT_TIMESTAMP
```

## 🎯 字段说明

### sku_id
- **类型：** BIGINT
- **说明：** SKU（Stock Keeping Unit）库存单位ID
- **用途：** 关联商品的具体规格（如颜色、尺码等）
- **示例：** 1001（对应"红色-L码"）

### sku_name
- **类型：** VARCHAR(100)
- **说明：** SKU名称或规格描述
- **用途：** 显示商品的具体规格信息
- **示例：** "红色-L码"、"128GB-黑色"

### price
- **类型：** DECIMAL(10,2)
- **说明：** 商品单价
- **原字段名：** product_price
- **示例：** 299.00

### total_amount
- **类型：** DECIMAL(10,2)
- **说明：** 小计金额（单价 × 数量）
- **原字段名：** total_price
- **计算：** price * quantity
- **示例：** 598.00（299.00 × 2）

## 🚀 现在可以测试

### 1. 刷新订单列表页面
```
按 Ctrl + F5 强制刷新
http://localhost:5173/order
```

### 2. 预期效果
- ✅ 订单统计卡片正常显示
- ✅ 订单列表数据正常加载
- ✅ 订单详情可以查看商品明细
- ✅ 商品规格信息正确显示

### 3. 验证数据
```sql
-- 查看订单商品明细
SELECT 
    oi.id,
    oi.order_id,
    oi.product_name,
    oi.sku_name,
    oi.price,
    oi.quantity,
    oi.total_amount
FROM order_item oi
LIMIT 10;
```

## 📝 相关实体类

### OrderItem.java
```java
@Data
@TableName("order_item")
public class OrderItem {
    private Long id;
    private Long orderId;
    private Long productId;
    private String productName;
    private String productImage;
    private Long skuId;          // ✅ 对应 sku_id
    private String skuName;      // ✅ 对应 sku_name
    private BigDecimal price;    // ✅ 对应 price
    private Integer quantity;
    private BigDecimal totalAmount;  // ✅ 对应 total_amount
    private LocalDateTime createTime;
}
```

## 🔄 如果还有问题

### 检查后端日志
```powershell
docker logs mall-member-backend --tail 50
```

### 检查数据库连接
```powershell
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT COUNT(*) FROM order_item;"
```

### 重启后端服务
```powershell
docker restart mall-member-backend
```

---

**修复时间：** 2025-11-17 14:30  
**状态：** ✅ 字段已添加，可以正常使用  
**影响范围：** 订单列表、订单详情、订单统计
