# 📋 JWT拦截器排除接口详细说明

## 🔍 排除接口列表

在 `WebMvcConfig.java` 中被排除的登录相关接口：

```java
.excludePathPatterns(
        // 登录注册接口
        "/api/auth/login",              // ❓ 实际不存在
        "/api/auth/wechat/login",       // ✅ 微信登录（主要）
        "/api/miniprogram/auth/login",  // ❓ 实际路径不匹配
        "/api/auth/register",           // ❓ 实际不存在
        "/api/auth/refresh",            // ❓ 实际路径不匹配
        // ...
);
```

---

## 🎯 实际接口分析

### 1. `/api/auth/login` ❌

**状态：** 接口不存在  
**说明：** 配置中有此排除，但后端没有对应的接口

**实际的手机号登录接口：**
```java
// 文件位置：AuthController.java
@RequestMapping("/api/auth")
@PostMapping("/phone/login")    // 实际路径：/api/auth/phone/login
```

---

### 2. `/api/auth/wechat/login` ✅

**状态：** 接口存在，正确排除  
**文件位置：** `AuthController.java`  
**完整路径：** `POST /api/auth/wechat/login`

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @PostMapping("/wechat/login")
    public Result<LoginVO> wechatLogin(@RequestBody @Valid WxLoginDTO loginDTO) {
        // 微信登录逻辑
        return Result.success(result);
    }
}
```

**功能：** 小程序微信code登录  
**参数：** `{code, nickName, avatarUrl, gender}`  
**返回：** JWT Token + 用户信息

---

### 3. `/api/miniprogram/auth/login` ❌

**状态：** 路径不匹配  
**说明：** 配置中排除此路径，但实际接口路径不同

**实际的小程序登录接口：**
```java
// 文件位置：MiniProgramController.java
@RequestMapping({"/api/miniprogram", "/api/mini"})
@PostMapping("/auth/wechat-login")    // 实际路径：/api/miniprogram/auth/wechat-login
```

---

### 4. `/api/auth/register` ❌

**状态：** 接口不存在  
**说明：** 配置中有此排除，但后端没有对应的注册接口

**实际的注册相关接口：**
```java
// 文件位置：UserController.java
@RequestMapping({"/api/users", "/api/user"})
@PostMapping("/{id}/register-member")    // 会员注册，需要已有用户ID
```

---

### 5. `/api/auth/refresh` ❌

**状态：** 路径不匹配  
**说明：** 配置中排除此路径，但实际路径不同

**实际的Token刷新接口：**
```java
// 方案1：AuthController.java
@RequestMapping("/api/auth")
@PostMapping("/token/refresh")    // 实际路径：/api/auth/token/refresh

// 方案2：WxAuthController.java
@RequestMapping("/api/wx")
@PostMapping("/refresh-token")    // 实际路径：/api/wx/refresh-token
```

---

## 📊 实际存在的登录接口

### ✅ 正在使用的登录接口

| 接口路径 | 控制器 | 功能 | 排除状态 |
|---------|--------|------|----------|
| `POST /api/auth/wechat/login` | AuthController | 微信登录（主要） | ✅ 已排除 |
| `POST /api/auth/phone/login` | AuthController | 手机号登录 | ❌ 未排除 |
| `POST /api/wx/login` | WxAuthController | 微信登录（备用） | ❌ 未排除 |
| `POST /api/miniprogram/auth/wechat-login` | MiniProgramController | 小程序登录 | ❌ 未排除 |

### ✅ Token刷新接口

| 接口路径 | 控制器 | 功能 | 排除状态 |
|---------|--------|------|----------|
| `POST /api/auth/token/refresh` | AuthController | Token刷新 | ❌ 未排除 |
| `POST /api/wx/refresh-token` | WxAuthController | Token刷新 | ❌ 未排除 |

---

## ⚠️ 配置问题分析

### 问题1：排除了不存在的接口

```java
"/api/auth/login",              // ❌ 不存在
"/api/auth/register",           // ❌ 不存在
"/api/auth/refresh",            // ❌ 路径错误
```

### 问题2：遗漏了实际的接口

```java
// 应该添加的排除：
"/api/auth/phone/login",        // 手机号登录
"/api/auth/token/refresh",      // Token刷新
"/api/wx/login",               // 备用微信登录
"/api/wx/refresh-token",       // 备用Token刷新
```

---

## 🔧 建议的完整配置

### 修正后的排除配置

```java
.excludePathPatterns(
        // === 认证相关接口 ===
        // 主要登录接口
        "/api/auth/wechat/login",       // ✅ 微信登录（主要使用）
        "/api/auth/phone/login",        // ✅ 手机号登录
        "/api/auth/sms/send",           // ✅ 发送验证码
        "/api/auth/token/refresh",      // ✅ Token刷新
        
        // 备用登录接口
        "/api/wx/login",                // ✅ 微信登录（备用）
        "/api/wx/refresh-token",        // ✅ Token刷新（备用）
        
        // 小程序登录接口
        "/api/miniprogram/auth/wechat-login",  // ✅ 小程序登录
        "/api/miniprogram/auth/login",         // ✅ 保持兼容
        
        // === 管理后台登录 ===
        "/api/admin/login",
        "/api/sys-admin/login",
        "/api/sys-admin/info",
        
        // === 公开接口 ===
        "/api/banner/**",
        "/api/product/list",
        "/api/category/**",
        // ...其他公开接口
);
```

---

## 📝 各控制器详细说明

### 1. AuthController (`/api/auth`)

**文件：** `d:\商贸城会员系统\backend\src\main\java\com\mallmember\controller\AuthController.java`

**作用：** 统一认证控制器，主要的登录入口

**接口列表：**
```java
POST /api/auth/wechat/login     // 微信登录 ✅ 已排除
POST /api/auth/phone/login      // 手机号登录 ❌ 应排除
POST /api/auth/sms/send         // 发送验证码 ❌ 应排除
POST /api/auth/token/refresh    // Token刷新 ❌ 应排除
```

### 2. WxAuthController (`/api/wx`)

**文件：** `d:\商贸城会员系统\backend\src\main\java\com\mallmember\controller\WxAuthController.java`

**作用：** 微信专用认证控制器，备用入口

**接口列表：**
```java
POST /api/wx/login          // 微信登录 ❌ 应排除
POST /api/wx/refresh-token  // Token刷新 ❌ 应排除
```

### 3. MiniProgramController (`/api/miniprogram`)

**文件：** `d:\商贸城会员系统\backend\src\main\java\com\mallmember\controller\MiniProgramController.java`

**作用：** 小程序专用控制器

**接口列表：**
```java
POST /api/miniprogram/auth/wechat-login  // 小程序登录 ❌ 应排除
```

### 4. SysAdminController (`/api/sys-admin`)

**文件：** `d:\商贸城会员系统\backend\src\main\java\com\mallmember\controller\SysAdminController.java`

**作用：** 系统管理员控制器

**接口列表：**
```java
POST /api/sys-admin/login  // 管理员登录 ✅ 已排除
```

---

## 🚨 当前风险

### 1. 手机号登录可能失效

**风险接口：** `POST /api/auth/phone/login`  
**状态：** 未被排除，可能被JWT拦截器拦截  
**影响：** 手机号登录功能可能无法使用

### 2. Token刷新功能失效

**风险接口：** 
- `POST /api/auth/token/refresh`
- `POST /api/wx/refresh-token`

**状态：** 未被排除  
**影响：** Token过期后无法刷新，用户需要重新登录

### 3. 备用登录接口失效

**风险接口：** `POST /api/wx/login`  
**状态：** 未被排除  
**影响：** 如果小程序切换到备用接口会失败

---

## ✅ 建议操作

### 立即修复

1. **添加遗漏的排除接口：**
```java
"/api/auth/phone/login",        // 手机号登录
"/api/auth/sms/send",           // 验证码发送
"/api/auth/token/refresh",      // Token刷新
"/api/wx/login",               // 备用微信登录
"/api/wx/refresh-token",       // 备用Token刷新
```

2. **清理无效的排除配置：**
```java
// 移除这些不存在的接口排除
"/api/auth/login",              // 不存在
"/api/auth/register",           // 不存在
"/api/auth/refresh",            // 路径错误
```

### 测试验证

1. **测试手机号登录**
2. **测试Token刷新功能**
3. **测试所有登录方式**
4. **确认公开接口不需要Token**

---

**文档创建时间：** 2024-11-20  
**配置文件位置：** `d:\商贸城会员系统\backend\src\main\java\com\mallmember\config\WebMvcConfig.java`  
**状态：** 需要优化配置
