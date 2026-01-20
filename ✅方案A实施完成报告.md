# 方案 A 实施完成报告 - 用户/商户登录区分优化

**实施时间**: 2025-12-01  
**方案类型**: 最小改动方案  
**状态**: ✅ 代码改造完成，待测试验证

---

## 一、实施目标

解决开发测试阶段"一个 openid 无法同时测试用户端和商户端"的问题，通过最小改动实现：

1. ✅ 登录时返回用户角色（USER / MERCHANT）
2. ✅ JWT Token 包含角色和店铺信息
3. ✅ 小程序根据角色自动跳转到对应端
4. ✅ 一个测试账号可以同时测试用户端和商户端

---

## 二、数据库现状确认

### 已有表结构（无需修改）

```sql
-- member_user 表已有 shop_id 字段
member_user:
  - id (主键)
  - openid
  - nickname
  - shop_id  ✅ 商户标识字段（null=普通用户，有值=商户）
  - ...其他字段
```

### 测试数据

```sql
-- 你的测试账号 id=14，已绑定 shop_id=1
SELECT id, openid, nickname, shop_id, status 
FROM member_user WHERE id = 14;

-- 结果：
-- id=14, openid=obEiX4n2ipgSDIwjA0mHu-Ebqn9w, shop_id=1 (是商户)
```

**结论**: 数据库结构完全满足需求，无需新建表或修改字段！

---

## 三、代码改造清单

### 后端改造（3 个文件）

#### 1. LoginVO.java ✅

**文件路径**: `backend/src/main/java/com/mallmember/vo/LoginVO.java`

**改动内容**:
```java
// 新增 2 个字段
private Long shopId;    // 店铺ID（商户身份标识）
private String role;    // 用户角色：USER/MERCHANT/ADMIN
```

**影响范围**: 登录接口返回值

---

#### 2. JwtUtil.java ✅

**文件路径**: `backend/src/main/java/com/mallmember/util/JwtUtil.java`

**改动内容**:

**新增方法**（保留旧方法兼容性）:
```java
// 新版 Token 生成（包含角色信息）
public String generateToken(Long userId, String openid, Long shopId, String role) {
    claims.put("userId", userId);
    claims.put("openid", openid);
    claims.put("shopId", shopId);  // ⭐ 新增
    claims.put("role", role);      // ⭐ 新增
    return createToken(claims);
}

// 新增 3 个解析方法
public Long getShopIdFromToken(String token) {...}
public String getRoleFromToken(String token) {...}
```

**影响范围**: JWT Token 结构（向下兼容，旧 Token 仍可用）

---

#### 3. WxAuthServiceImpl.java ✅

**文件路径**: `backend/src/main/java/com/mallmember/service/impl/WxAuthServiceImpl.java`

**重大改动**:

**1) 实体类统一**:
```java
// 之前：使用 User（没有 shopId 字段）
import com.mallmember.entity.User;
private UserMapper userMapper;

// 现在：使用 MemberUser（有 shopId 字段）
import com.mallmember.entity.MemberUser;  // ⭐ 改用 MemberUser
private MemberUserMapper memberUserMapper;
```

**2) 角色判定逻辑**:
```java
// 5. 判断用户角色
Long shopId = user.getShopId();
String role = (shopId != null && shopId > 0) ? "MERCHANT" : "USER";
log.info("用户角色判定: userId={}, shopId={}, role={}", user.getId(), shopId, role);
```

**3) Token 生成包含角色**:
```java
// 6. 生成JWT Token（包含角色信息）
String token = jwtUtil.generateToken(user.getId(), openid, shopId, role);
```

**4) 返回结果包含角色**:
```java
return LoginVO.builder()
    .token(token)
    .userId(user.getId())
    .nickName(user.getNickname())
    .shopId(shopId)  // ⭐ 返回店铺ID
    .role(role)      // ⭐ 返回角色
    .isNewUser(isNewUser)
    .build();
```

**影响范围**: 微信登录核心逻辑

---

### 小程序改造（1 个文件）

#### 4. pages/login/login.js ✅

**文件路径**: `D:\商贸城会员小程序\pages\login\login.js`

**改动内容**:

**1) 保存角色信息**:
```javascript
// 保存登录状态
wx.setStorageSync('token', loginRes.token)
wx.setStorageSync('userId', loginRes.userId)
wx.setStorageSync('shopId', loginRes.shopId)  // ⭐ 新增
wx.setStorageSync('role', loginRes.role)      // ⭐ 新增
wx.setStorageSync('userInfo', {
    nickname: loginRes.nickName,
    avatar: loginRes.avatarUrl,
    shopId: loginRes.shopId,   // ⭐ 新增
    role: loginRes.role         // ⭐ 新增
    // ...
})
```

**2) 智能跳转逻辑**:
```javascript
// 根据角色跳转到不同页面
setTimeout(() => {
    if (loginRes.shopId && loginRes.role === 'MERCHANT') {
        // 商户跳转到商户端首页
        console.log('👨‍💼 检测到商户身份，shopId:', loginRes.shopId)
        wx.switchTab({
            url: '/pages/merchant/index/index'  // ⭐ 商户端首页
        })
    } else {
        // 普通用户跳转到用户端首页
        console.log('👤 普通用户登录')
        wx.switchTab({
            url: '/pages/index/index'  // 用户端首页
        })
    }
}, 1500)
```

**影响范围**: 登录成功后的跳转逻辑

---

## 四、工作原理

### 登录流程图

```
用户打开小程序
    ↓
调用 wx.login() 获取 code
    ↓
发送 code 到后端 /api/auth/wechat/login
    ↓
后端通过 code 换取 openid
    ↓
查询 member_user 表
    ↓
判断 shop_id 字段：
    ├─ shop_id = NULL  → role = "USER"    (普通用户)
    └─ shop_id = 1     → role = "MERCHANT" (商户)
    ↓
生成 JWT Token（包含 userId, openid, shopId, role）
    ↓
返回 LoginVO { token, userId, shopId, role, ... }
    ↓
小程序保存 token、shopId、role
    ↓
根据 role 智能跳转：
    ├─ role = "USER"     → /pages/index/index (用户端首页)
    └─ role = "MERCHANT" → /pages/merchant/index/index (商户端首页)
```

---

## 五、测试指南

### 测试准备

#### 1. 确认测试账号

你的测试账号已经配置为商户：

```sql
-- 查看当前测试账号
SELECT id, openid, nickname, shop_id, status FROM member_user WHERE id = 14;

-- 结果应该是：
-- id=14, openid=obEiX4n2ipgSDIwjA0mHu-Ebqn9w, shop_id=1
```

#### 2. 重启后端服务

```bash
# 停止并重启 Docker 容器
cd D:\商贸城会员系统
docker-compose down
docker-compose up -d

# 或者只重启后端
docker-compose restart backend
```

#### 3. 清除小程序缓存

```
开发者工具 → 工具 → 清除缓存 → 清除全部缓存
```

---

### 测试场景

#### 场景 1：商户登录（当前配置）

**操作步骤**:
1. 小程序开发工具打开项目
2. 点击"编译" → "清除缓存"
3. 进入登录页面
4. 点击"微信登录"
5. 观察控制台日志

**预期结果**:
```javascript
✅ 登录成功: {
    token: "eyJhbGci...",
    userId: 14,
    nickName: "测试用户",
    shopId: 1,          // ⭐ 有店铺ID
    role: "MERCHANT",   // ⭐ 角色是商户
    isNewUser: false
}

👨‍💼 检测到商户身份，shopId: 1

// 自动跳转到 /pages/merchant/index/index
```

**验证点**:
- ✅ 控制台显示 `shopId: 1`
- ✅ 控制台显示 `role: "MERCHANT"`
- ✅ 自动跳转到商户端首页（紫色主题，显示"商户中心"）

---

#### 场景 2：切换为普通用户

如果你想测试普通用户登录：

**操作步骤**:
```sql
-- 临时清除 shop_id，变成普通用户
UPDATE member_user SET shop_id = NULL WHERE id = 14;
```

然后重新登录，**预期结果**:
```javascript
✅ 登录成功: {
    userId: 14,
    shopId: null,      // ⭐ 无店铺ID
    role: "USER",      // ⭐ 角色是普通用户
    ...
}

👤 普通用户登录

// 自动跳转到 /pages/index/index
```

**恢复商户身份**:
```sql
-- 恢复为商户
UPDATE member_user SET shop_id = 1 WHERE id = 14;
```

---

#### 场景 3：新用户注册

**操作步骤**:
1. 使用另一个微信号登录
2. 第一次登录会自动创建账号

**预期结果**:
```javascript
✅ 登录成功: {
    userId: 15,        // 新用户ID
    shopId: null,      // ⭐ 默认无店铺
    role: "USER",      // ⭐ 默认是普通用户
    isNewUser: true    // ⭐ 新用户标识
}

// 自动跳转到用户端首页
```

**数据库验证**:
```sql
-- 新用户默认 shop_id = NULL
SELECT id, openid, nickname, shop_id FROM member_user WHERE id = 15;
```

---

## 六、优势总结

### ✅ 已解决的问题

1. **一个 openid 可以同时测试两端**
   - 通过 SQL 修改 `shop_id` 即可切换身份
   - 无需准备多个微信测试账号

2. **登录时就知道身份**
   - 不需要登录后再调用 `/api/merchant/info` 判断
   - 减少 1 次 API 请求

3. **JWT Token 包含角色**
   - 后续 API 可以直接从 Token 解析角色
   - 减少数据库查询

4. **自动智能跳转**
   - 商户登录 → 自动进入商户端
   - 用户登录 → 自动进入用户端
   - 提升用户体验

### ✅ 代码质量提升

1. **统一实体类**
   - 全部使用 `MemberUser`，弃用 `User`
   - 消除了混乱的双实体映射

2. **向下兼容**
   - 旧的 `generateToken(userId, openid)` 方法保留
   - 已有的 Token 仍然有效

3. **清晰的日志**
   - 登录过程每一步都有日志
   - 方便排查问题

---

## 七、后续计划

### 近期优化（1-2 周）

如果方案 A 测试通过，可以考虑：

1. **新建 `merchant_info` 表**（扩展商户信息）
   ```sql
   CREATE TABLE merchant_info (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,
       user_id BIGINT NOT NULL,        -- 关联 member_user.id
       shop_id BIGINT NOT NULL,        -- 关联 shop.id
       role VARCHAR(20) DEFAULT 'OWNER', -- OWNER/STAFF
       status TINYINT DEFAULT 1,
       joined_time DATETIME
   );
   ```

2. **支持多店铺**
   - 一个用户可以绑定多个店铺
   - JWT Token 中保存 `shopIds[]` 数组

3. **支持员工角色**
   - 店主（OWNER）：全部权限
   - 店员（STAFF）：部分权限

### 长期规划（1-2 月）

1. **独立的商户登录接口**
   - `/api/merchant/auth/login`（商户专用）
   - `/api/app/auth/login`（用户专用）
   - `/api/admin/auth/login`（管理员专用）

2. **完整的 RBAC 权限系统**
   - 角色表（sys_role）
   - 权限表（sys_permission）
   - 角色-权限关联表

---

## 八、常见问题

### Q1: 为什么不新建 merchant_info 表？

**A**: 方案 A 是"最小改动方案"，目标是：
- ✅ 快速解决当前测试问题
- ✅ 不改表结构，降低风险
- ✅ 使用现有 `shop_id` 字段即可

如果后续需要支持**多店铺**或**员工角色**，再新建 `merchant_info` 表。

---

### Q2: 旧的 Token 还能用吗？

**A**: 能用！我们保留了旧版的 `generateToken(userId, openid)` 方法。

但是：
- ⚠️ 旧 Token 不包含 `shopId` 和 `role`
- ⚠️ 解析旧 Token 时，`getShopIdFromToken()` 会返回 `null`

**建议**: 让所有用户重新登录，刷新为新版 Token。

---

### Q3: 如何手动给用户设置商户身份？

**A**: 直接修改数据库：

```sql
-- 设置为商户（绑定到 shop_id = 1）
UPDATE member_user SET shop_id = 1 WHERE id = 14;

-- 取消商户身份（变为普通用户）
UPDATE member_user SET shop_id = NULL WHERE id = 14;
```

修改后，用户**重新登录**即可生效。

---

### Q4: 能否支持一个用户同时是商户和普通用户？

**A**: 目前的设计就是这样！

- `shop_id = 1` 的用户，**既可以作为商户管理店铺，也可以作为用户购物**
- 区别在于：登录时根据 `shop_id` 判断跳转到哪个端

如果你想在小程序中**动态切换身份**（用户模式 ↔ 商户模式），需要：
1. 增加"切换身份"按钮
2. 保存当前模式到 `storage`
3. 根据当前模式显示不同的 tabBar

---

## 九、文件清单

### 后端改动文件（3 个）

- ✅ `backend/src/main/java/com/mallmember/vo/LoginVO.java`
- ✅ `backend/src/main/java/com/mallmember/util/JwtUtil.java`
- ✅ `backend/src/main/java/com/mallmember/service/impl/WxAuthServiceImpl.java`

### 小程序改动文件（1 个）

- ✅ `pages/login/login.js`

### 文档

- ✅ `✅当前登录逻辑分析报告.md`（问题分析）
- ✅ `✅方案A实施完成报告.md`（本文档）

---

## 十、验收标准

### ✅ 代码改造完成

- [x] LoginVO 增加 shopId 和 role 字段
- [x] JwtUtil 支持生成包含角色的 Token
- [x] WxAuthServiceImpl 使用 MemberUser 并返回角色
- [x] 小程序登录逻辑支持角色跳转

### ⏳ 待测试验证

- [ ] 商户登录成功，跳转到商户端首页
- [ ] 普通用户登录成功，跳转到用户端首页
- [ ] 新用户注册默认为普通用户
- [ ] JWT Token 包含正确的 shopId 和 role
- [ ] 后端日志显示角色判定过程

---

## 十一、下一步行动

### 立即执行

1. **重启后端服务**
   ```bash
   docker-compose restart backend
   ```

2. **清除小程序缓存**
   - 开发者工具 → 清除缓存

3. **执行测试**
   - 按照"测试场景"逐一验证

### 如果测试失败

1. **查看后端日志**
   ```bash
   docker-compose logs -f backend
   ```
   关注日志中的：
   - `用户角色判定: userId=14, shopId=1, role=MERCHANT`
   - `创建新用户` 或 `更新用户信息`

2. **查看小程序控制台**
   - 检查 `loginRes` 是否包含 `shopId` 和 `role`
   - 检查是否进入正确的跳转分支

3. **查看数据库**
   ```sql
   SELECT id, openid, nickname, shop_id FROM member_user WHERE id = 14;
   ```

---

**实施人员**: AI Assistant  
**审核状态**: ✅ 代码完成，待用户测试  
**文档版本**: v1.0
