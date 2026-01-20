# 阿里云Nginx配置指南 - 解决API 404问题

## 问题描述

当前小程序和前端网页调用API时出现404错误：
- `https://hy.ahzhongheng.com/api/merchant/info` → 404
- `https://hy.ahzhongheng.com/api/banner/active` → 404
- `https://hy.ahzhongheng.com/api/upload/image` → 404

**原因**: 阿里云服务器的Nginx配置缺少 `/api/` 路径的代理规则

## 解决方案

### 方案一：宝塔面板配置（推荐）

如果你使用宝塔面板管理服务器：

#### 步骤1: 登录宝塔面板
访问: `http://你的服务器IP:8888`

#### 步骤2: 找到网站配置
1. 点击左侧菜单 **网站**
2. 找到 `hy.ahzhongheng.com` 这个网站
3. 点击 **设置**

#### 步骤3: 修改配置文件
1. 点击 **配置文件** 标签
2. 找到 `server { ... }` 配置块
3. 在 `location / { ... }` 配置的**前面**添加以下内容：

```nginx
# API代理到后端服务
location /api/ {
    proxy_pass http://127.0.0.1:7301/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header X-Forwarded-Host $host;
    
    # 超时设置
    proxy_connect_timeout 60s;
    proxy_send_timeout 60s;
    proxy_read_timeout 60s;
}

# 上传文件代理
location /upload/ {
    proxy_pass http://127.0.0.1:7301/upload/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    
    # 文件上传大小限制
    client_max_body_size 10M;
}
```

#### 步骤4: 保存并重启
1. 点击 **保存**
2. 点击 **重载配置** 或 **重启Nginx**

---

### 方案二：SSH命令行配置

如果你使用SSH登录服务器：

#### 步骤1: 登录服务器
```bash
ssh root@你的服务器IP
```

#### 步骤2: 找到Nginx配置文件
```bash
# 查找配置文件
cd /etc/nginx/conf.d/
ls -la

# 或者
cd /www/server/panel/vhost/nginx/
ls -la
```

找到 `hy.ahzhongheng.com.conf` 或类似名称的文件

#### 步骤3: 编辑配置文件
```bash
# 使用vim编辑
vim hy.ahzhongheng.com.conf

# 或使用nano编辑
nano hy.ahzhongheng.com.conf
```

#### 步骤4: 添加配置
在 `server { ... }` 块中，`location / { ... }` 的**前面**添加：

```nginx
# API代理到后端服务
location /api/ {
    proxy_pass http://127.0.0.1:7301/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header X-Forwarded-Host $host;
    
    proxy_connect_timeout 60s;
    proxy_send_timeout 60s;
    proxy_read_timeout 60s;
}

# 上传文件代理
location /upload/ {
    proxy_pass http://127.0.0.1:7301/upload/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    
    client_max_body_size 10M;
}
```

#### 步骤5: 测试并重启
```bash
# 测试配置是否正确
nginx -t

# 如果显示 "syntax is ok" 和 "test is successful"，则重启Nginx
nginx -s reload

# 或者
systemctl reload nginx
```

---

## 配置说明

### 端口说明
- `127.0.0.1:7301` - 后端服务端口
- 如果你的后端服务运行在其他端口，请修改为对应端口号

### 配置项说明
- `proxy_pass` - 代理目标地址（后端服务地址）
- `proxy_set_header` - 传递请求头信息
- `client_max_body_size` - 上传文件大小限制（默认10MB）
- `proxy_*_timeout` - 超时设置（默认60秒）

---

## 验证配置

配置完成后，在浏览器或命令行测试：

### 方法1: 浏览器测试
访问: `https://hy.ahzhongheng.com/api/health`

应该返回后端服务的健康检查信息，而不是404

### 方法2: 命令行测试（Windows PowerShell）
```powershell
Invoke-WebRequest -Uri "https://hy.ahzhongheng.com/api/merchant/info" -Method GET
```

应该返回数据或401（需要登录），而不是404

### 方法3: 小程序测试
重新打开小程序，查看是否还有404错误

---

## 常见问题

### Q1: 配置后还是404
**检查项**:
1. 确认后端服务是否运行在7301端口
2. 在服务器上测试: `curl http://127.0.0.1:7301/api/health`
3. 检查防火墙是否开放7301端口
4. 查看Nginx错误日志: `/var/log/nginx/error.log`

### Q2: 如何确认后端服务端口
在服务器上执行:
```bash
# 查看7301端口是否被监听
netstat -tlnp | grep 7301

# 或
ss -tlnp | grep 7301

# 查看Docker容器
docker ps
```

### Q3: 后端服务不在7301端口
如果后端在其他端口（如8080），修改配置为:
```nginx
proxy_pass http://127.0.0.1:8080/;
```

### Q4: 后端服务在另一台服务器
如果后端在其他服务器，修改为:
```nginx
proxy_pass http://后端服务器IP:7301/;
```

---

## 完整配置示例

```nginx
server {
    listen 80;
    listen 443 ssl http2;
    server_name hy.ahzhongheng.com;
    
    # SSL证书配置
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    # API代理
    location /api/ {
        proxy_pass http://127.0.0.1:7301/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header X-Forwarded-Host $host;
        
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
    
    # 上传文件代理
    location /upload/ {
        proxy_pass http://127.0.0.1:7301/upload/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        client_max_body_size 10M;
    }
    
    # 前端静态文件
    location / {
        root /www/wwwroot/hy.ahzhongheng.com;
        index index.html;
        try_files $uri $uri/ /index.html;
    }
}
```

---

## 需要帮助？

如果配置过程中遇到问题，请提供以下信息：

1. **服务器管理方式**: 宝塔面板 / SSH / 其他
2. **后端服务部署方式**: Docker / 直接运行jar包 / 其他
3. **后端服务端口**: 7301 / 8080 / 其他
4. **错误日志**: Nginx错误日志内容
5. **测试结果**: `curl http://127.0.0.1:7301/api/health` 的输出

---

## 配置检查清单

- [ ] 已登录阿里云服务器
- [ ] 已找到Nginx配置文件
- [ ] 已添加 `/api/` 代理配置
- [ ] 已添加 `/upload/` 代理配置
- [ ] 已测试Nginx配置语法 (`nginx -t`)
- [ ] 已重启Nginx服务
- [ ] 已测试API是否返回正常（不是404）
- [ ] 已测试小程序是否正常调用API
- [ ] 已测试图片上传功能

---

**配置完成后，小程序和前端网页的所有API调用都应该正常工作！**
