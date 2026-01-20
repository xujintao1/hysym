# Docker数据库表结构标准文档

> 本文档基于Docker容器中实际运行的MySQL数据库  
> 数据库名：mall_member  
> 生成时间：2025-11-15

---

## 📋 表清单（33张表）

### 核心业务表（13张）
1. `product` - 商品表 ⭐
2. `product_category` - 商品分类表
3. `product_specs` - 商品规格表
4. `product_tags` - 商品标签表
5. `order` - 订单表 ⭐
6. `order_item` - 订单明细表 ⭐
7. `member_user` - 会员用户表 ⭐
8. `users` - 系统用户表
9. `shop` - 店铺表
10. `brand` - 品牌表
11. `categories` - 分类表（旧版）
12. `cart` - 购物车表（旧版）
13. `shopping_cart` - 购物车表（新版，带SKU）⭐

### 营销推广表（6张）
14. `banner` - 轮播广告表 ⭐
15. `coupon` - 优惠券表 ⭐
16. `user_coupon` - 用户优惠券表 ⭐
17. `promotions` - 活动推广表
18. `group_buying` - 拼团活动表
19. `navigation_items` - 导航模块表

### 会员权益表（4张）
20. `member_levels` - 会员等级表
21. `member_benefits` - 会员权益表
22. `points_records` - 积分记录表 ⭐
23. `user_favorites` - 商品收藏表

### 用户信息表（3张）
24. `user_address` - 用户地址表（新版）⭐
25. `user_addresses` - 用户地址表（旧版）
26. `user_auth` - 用户认证表 ⭐

### 交易相关表（3张）
27. `payment_record` - 支付记录表 ⭐
28. `refund_record` - 退款记录表 ⭐
29. `order_log` - 订单日志表 ⭐

### 系统表（4张）
30. `sys_admin` - 系统管理员表
31. `system_config` - 系统配置表
32. `login_log` - 登录日志表 ⭐
33. `search_records` - 搜索记录表

---

## 🎯 第三周开发需要关注的表

### 1. 积分系统相关
```sql
-- 积分记录表（已存在）
points_records
  - id, user_id, points, type, description, order_id, created_at

-- member_user表中的积分字段
member_user.points INT DEFAULT 0
```

### 2. 商品SKU相关
```sql
-- 商品规格表（已存在，但可能需要扩展）
product_specs
  - id, product_id, spec_name, spec_value
  - price_diff, stock, sku_code, created_at

-- 购物车支持SKU（使用shopping_cart表）
shopping_cart
  - sku_id BIGINT DEFAULT NULL  -- 重要：支持SKU
  - selected TINYINT DEFAULT 1  -- 重要：是否选中
```

### 3. 会员升级相关
```sql
-- 会员等级表（已存在）
member_levels
  - id, name, min_points, discount, description, created_at

-- 会员用户表
member_user
  - member_level TINYINT DEFAULT 0
  -- 注意：0-普通 1-银卡 2-金卡 3-白金卡 4-钻石卡
```

---

## ⚠️ 重要注意事项

### 1. 表名差异（必须遵循）
```java
// Java实体类注解必须使用实际表名
@Table(name = "product")      // 不是 products
@Table(name = "order")        // 不是 orders
@Table(name = "order_item")   // 不是 order_items
@Table(name = "banner")       // 不是 banners
@Table(name = "coupon")       // 不是 coupons
@Table(name = "user_coupon")  // 不是 user_coupons
```

### 2. 双表共存情况
```
用户表：users + member_user（两个表，功能不同）
  - users: 后台管理员用户
  - member_user: 小程序会员用户

购物车表：cart + shopping_cart（建议使用shopping_cart）
  - cart: 旧版，只有specifications字段
  - shopping_cart: 新版，支持sku_id和selected

地址表：user_addresses + user_address（建议使用user_address）
  - user_addresses: 旧版
  - user_address: 新版，字段更合理
```

### 3. shop_id字段（重要）
以下表都包含shop_id字段，支持多店铺：
- `banner` - shop_id BIGINT
- `coupon` - shop_id BIGINT  
- `promotions` - shop_id BIGINT
- `product` - shop_id BIGINT
- `order` - shop_id BIGINT

### 4. 时间字段命名
```sql
-- 不同表使用不同的时间字段名
create_time     -- 大部分表使用这个
created_at      -- 部分表使用这个（如categories, points_records）
update_time     -- 大部分表使用这个
updated_at      -- 部分表使用这个

-- 开发时需要注意字段名称
```

---

## 🔧 第三周开发建议

### 1. 积分系统
- ✅ 使用现有的 `points_records` 表
- ✅ 更新 `member_user.points` 字段
- ⚠️ 需要新建表：`points_rule`（积分规则）
- ⚠️ 需要新建表：`sign_in_record`（签到记录）

### 2. SKU系统
- ✅ 使用现有的 `product_specs` 表
- ⚠️ 可能需要扩展：`product_sku`（独立的SKU表）
- ⚠️ 可能需要扩展：`sku_attribute`（SKU属性表）
- ✅ 购物车使用 `shopping_cart` 表（已有sku_id字段）

### 3. 会员升级
- ✅ 使用现有的 `member_levels` 表
- ⚠️ 需要新建表：`member_upgrade_rule`（升级规则）
- ⚠️ 需要新建表：`member_upgrade_record`（升级记录）

### 4. 优惠券模板
- ✅ 使用现有的 `coupon` 表
- ⚠️ 需要扩展或新建：优惠券模板相关功能

---

## 📝 实体类开发规范

### 示例：Product实体类
```java
@Data
@Table(name = "product")  // 注意：不是products
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_name")
    private String productName;
    
    @Column(name = "shop_id")
    private Long shopId;  // 重要：店铺ID
    
    @Column(name = "create_time")  // 注意：不是created_at
    private LocalDateTime createTime;
    
    @Column(name = "update_time")  // 注意：不是updated_at
    private LocalDateTime updateTime;
}
```

### 示例：MemberUser实体类
```java
@Data
@Table(name = "member_user")  // 注意：不是users
public class MemberUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String openid;
    private String unionid;
    private String nickname;
    
    @Column(name = "member_level")
    private Integer memberLevel;  // 0-4
    
    private Integer points;
    private BigDecimal balance;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
}
```

---

## 🚀 快速检查清单

开发前请确认：
- [ ] 表名使用实际名称（product不是products）
- [ ] 时间字段名称正确（create_time或created_at）
- [ ] shop_id字段考虑在内
- [ ] 购物车使用shopping_cart（支持SKU）
- [ ] 地址表使用user_address（新版）
- [ ] member_user表的member_level从0开始
- [ ] 外键关联使用正确的表名

