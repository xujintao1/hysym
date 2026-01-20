# ✅ CORS跨域问题解决方案

## 🔍 问题分析

### 错误日志
```
Access to XMLHttpRequest at 'https://api.yourdomain.com/api/category/children?parentId=0' 
from origin 'http://localhost' has been blocked by CORS policy: 
Response to preflight request doesn't pass access control check: 
No 'Access-Control-Allow-Origin' header is present on the requested resource.
```

### 根本原因

#### 1. 前端请求错误的API地址
```
前端运行在：http://localhost（打包后的预览模式）
正在请求：https://api.yourdomain.com（占位符域名，不存在）
应该请求：http://localhost:8080（本地后端API）
```

#### 2. 使用了生产环境配置
```
当前模式：生产预览模式（npm run preview）
使用配置：.env.production
配置内容：VITE_API_BASE_URL=https://api.yourdomain.com ❌

应该使用：
- 开发模式：npm run dev → .env.development
- 或修改：.env.production → http://localhost:8080
```

---

## ✅ 解决方案

### **方案1：使用开发模式（推荐）**

#### 操作步骤

1. **停止当前服务**
   - 按 `Ctrl+C` 停止当前运行的preview服务

2. **启动开发模式**
   ```bash
   cd d:\商贸城会员系统\frontend
   npm run dev
   ```

   或双击运行：`启动开发模式.bat`

3. **访问地址**
   ```
   前端: http://localhost:5173
   后端: http://localhost:8080
   ```

#### 优点
- ✅ 自动使用 `.env.development` 配置
- ✅ API地址正确：`http://localhost:8080`
- ✅ 支持热更新，修改代码立即生效
- ✅ 便于调试
- ✅ 无需重新打包

---

### **方案2：修改生产配置**

如果必须使用打包后的版本进行测试：

#### 操作步骤

1. **修改生产环境配置**

已修改 `frontend/.env.production`：
```env
# 生产环境配置
# 本地测试用：
VITE_API_BASE_URL=http://localhost:8080

# 正式部署时改为：
# VITE_API_BASE_URL=https://api.yourdomain.com
```

2. **重新打包**
   ```bash
   cd d:\商贸城会员系统\frontend
   npm run build
   ```

3. **启动预览**
   ```bash
   npm run preview
   ```

   或双击运行：`重新打包并预览.bat`

4. **访问地址**
   ```
   前端: http://localhost:4173
   后端: http://localhost:8080
   ```

#### 注意事项
- ⚠️ 正式部署时，记得改回生产API地址
- ⚠️ 每次修改代码都需要重新打包

---

## 📊 对比分析

| 项目 | 开发模式（dev） | 生产模式（preview） |
|------|----------------|---------------------|
| 启动命令 | `npm run dev` | `npm run build` + `npm run preview` |
| 配置文件 | `.env.development` | `.env.production` |
| API地址 | `http://localhost:8080` ✅ | 需手动修改 |
| 热更新 | 支持 ✅ | 不支持 ❌ |
| 打包时间 | 无需打包 | 需要打包（约30秒） |
| 适用场景 | 日常开发、调试 | 上线前测试 |

---

## 🚀 推荐操作流程

### 日常开发（本地测试）

1. **启动后端**
   ```bash
   cd d:\商贸城会员系统
   docker-compose up -d
   ```

2. **启动前端（开发模式）**
   ```bash
   cd frontend
   npm run dev
   ```
   
   或双击：`启动开发模式.bat`

3. **访问系统**
   - 前端: http://localhost:5173
   - 后端: http://localhost:8080

---

### 正式部署准备

1. **修改生产配置**
   
   编辑 `frontend/.env.production`：
   ```env
   VITE_API_BASE_URL=https://your-real-domain.com
   ```

2. **打包**
   ```bash
   cd frontend
   npm run build
   ```

3. **部署**
   - 将 `dist` 文件夹部署到Web服务器（Nginx、Apache等）

---

## 🔧 后端CORS配置（已配置）

后端已正确配置CORS，允许跨域请求：

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://localhost:4173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

---

## 📝 验证修复

### 开发模式验证

1. 运行 `npm run dev`
2. 打开浏览器 http://localhost:5173
3. 打开控制台（F12）
4. 应该看到：
   ```
   ✅ 请求URL: http://localhost:8080/api/...
   ✅ 响应成功
   ```

### 生产模式验证

1. 修改 `.env.production` 为 `http://localhost:8080`
2. 运行 `npm run build`
3. 运行 `npm run preview`
4. 打开浏览器 http://localhost:4173
5. 应该看到：
   ```
   ✅ 请求URL: http://localhost:8080/api/...
   ✅ 响应成功
   ```

---

## 🎯 总结

### 问题根源
- ❌ 使用了生产环境配置，请求错误的API地址（`https://api.yourdomain.com`）

### 解决方案
- ✅ **推荐**：使用开发模式 `npm run dev`
- ✅ 或修改 `.env.production` 为本地地址

### 已创建文件
- ✅ `frontend/启动开发模式.bat` - 一键启动开发模式
- ✅ `frontend/重新打包并预览.bat` - 一键打包并预览
- ✅ `frontend/.env.production` - 已修改为本地API地址

---

**修复完成时间**：2024年12月1日 11:50  
**修复人员**：Cascade AI  
**问题优先级**：🔴 高（前端完全无法访问后端API）
