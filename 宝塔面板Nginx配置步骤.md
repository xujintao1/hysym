# 宝塔面板Nginx配置步骤 - 解决API和图片404问题

## 当前问题

1. **小程序所有API调用返回404**
2. **后台管理系统图片上传失败404**
3. **已上传的图片无法显示404**

错误示例:
```
POST /api/upload/image 404
GET /api/uploads/2025/12/08/xxx.png 404
GET /api/banner/active 404
```

## 问题原因

阿里云服务器的Nginx缺少两个关键配置:
1. `/api/` 路径代理 - 用于API调用
2. `/uploads/` 路径代理 - 用于图片访问

---

## 配置步骤（宝塔面板）

### 步骤1: 登录宝塔面板

访问: `http://你的服务器IP:8888`

输入用户名和密码登录

---

### 步骤2: 进入网站配置

1. 点击左侧菜单 **网站**
2. 在网站列表中找到 **hy.ahzhongheng.com**
3. 点击右侧的 **设置** 按钮

![宝塔面板网站列表](https://via.placeholder.com/800x200?text=网站列表)

---

### 步骤3: 打开配置文件

1. 在弹出的设置窗口中，点击 **配置文件** 标签
2. 你会看到Nginx配置文件的内容

![配置文件标签](https://via.placeholder.com/800x400?text=配置文件)

---

### 步骤4: 找到插入位置

在配置文件中找到 `server {` 配置块，然后找到 `location / {` 这一行。

**重要**: 新配置要添加在 `location / {` 的**前面**，不是里面！

示例:
```nginx
server {
    listen 80;
    listen 443 ssl http2;
    server_name hy.ahzhongheng.com;
    
    # SSL证书配置
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    # ⬇️ 在这里添加新配置（location / 的前面）
    
    location / {
        root /www/wwwroot/hy.ahzhongheng.com;
        index index.html;
    }
}
```

---

### 步骤5: 添加配置

在 `location / {` 的**前面**添加以下配置:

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
    
    # 文件上传大小限制
    client_max_body_size 10M;
}

# 图片文件访问
location /uploads/ {
    proxy_pass http://127.0.0.1:7301/uploads/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

**完整示例**:
```nginx
server {
    listen 80;
    listen 443 ssl http2;
    server_name hy.ahzhongheng.com;
    
    # SSL证书配置
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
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
        
        client_max_body_size 10M;
    }
    
    # 图片文件访问
    location /uploads/ {
        proxy_pass http://127.0.0.1:7301/uploads/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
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

### 步骤6: 保存配置

1. 点击配置文件编辑器下方的 **保存** 按钮
2. 宝塔会自动检查配置语法

![保存按钮](https://via.placeholder.com/400x100?text=保存按钮)

---

### 步骤7: 重载Nginx

保存后，有两种方式重载Nginx:

**方法1: 在配置窗口中**
- 点击 **重载配置** 按钮

**方法2: 在软件商店中**
1. 点击左侧菜单 **软件商店**
2. 找到 **Nginx**
3. 点击 **重载配置** 或 **重启**

![重载Nginx](https://via.placeholder.com/400x200?text=重载Nginx)

---

## 验证配置

### 验证1: 检查后端服务

在宝塔面板中打开 **终端**，执行:

```bash
# 检查后端服务是否运行
docker ps | grep backend

# 检查7301端口是否监听
netstat -tlnp | grep 7301
```

应该看到后端服务正在运行。

---

### 验证2: 测试API

在终端中执行:

```bash
# 测试本地API
curl http://127.0.0.1:7301/api/banner/active

# 测试公网API
curl https://hy.ahzhongheng.com/api/banner/active
```

应该返回JSON数据，而不是404。

---

### 验证3: 测试小程序

1. 打开微信开发者工具
2. 清除缓存: **工具** → **清除缓存** → **清除所有缓存**
3. 点击 **编译** 重新编译小程序
4. 查看控制台，应该没有404错误了

---

### 验证4: 测试后台管理系统

1. 打开后台管理系统 `https://hy.ahzhongheng.com`
2. 尝试上传图片
3. 应该能成功上传，并且图片能正常显示

---

## 常见问题

### Q1: 保存配置时提示语法错误

**原因**: 配置格式不正确，可能是缺少分号或大括号

**解决**:
1. 检查每行末尾是否有分号 `;`
2. 检查大括号 `{}` 是否配对
3. 复制上面的完整示例重新粘贴

---

### Q2: 配置后还是404

**检查步骤**:

1. **确认后端服务运行**
```bash
docker ps | grep backend
```

2. **确认端口正确**
```bash
netstat -tlnp | grep 7301
```

3. **查看Nginx错误日志**
```bash
tail -f /www/wwwlogs/hy.ahzhongheng.com.error.log
```

4. **重启Nginx（不是重载）**
   - 软件商店 → Nginx → 重启

---

### Q3: 后端服务不在7301端口

如果后端运行在其他端口（如8080），修改配置:

```nginx
location /api/ {
    proxy_pass http://127.0.0.1:8080/;  # 改为实际端口
    # ... 其他配置不变
}

location /uploads/ {
    proxy_pass http://127.0.0.1:8080/uploads/;  # 改为实际端口
    # ... 其他配置不变
}
```

---

### Q4: 图片上传大小限制

如果需要上传更大的图片，修改 `client_max_body_size`:

```nginx
location /api/ {
    # ... 其他配置
    client_max_body_size 50M;  # 改为50MB
}
```

---

### Q5: 后端服务没有运行

**启动后端服务**:

```bash
# 如果是Docker部署
cd /path/to/商贸城会员系统
docker-compose up -d backend

# 查看日志
docker logs -f mall-member-backend
```

---

## 配置检查清单

完成配置后，请确认:

- [ ] 已登录宝塔面板
- [ ] 已找到 hy.ahzhongheng.com 网站配置
- [ ] 已在 `location / {` 前面添加 `/api/` 配置
- [ ] 已在 `location / {` 前面添加 `/uploads/` 配置
- [ ] 已保存配置文件
- [ ] 已重载Nginx
- [ ] 后端服务正在运行（docker ps 或 netstat）
- [ ] 本地测试API返回数据（curl 127.0.0.1:7301）
- [ ] 公网测试API返回数据（curl https://hy.ahzhongheng.com）
- [ ] 小程序清除缓存重新编译
- [ ] 小程序没有404错误
- [ ] 后台管理系统图片上传成功
- [ ] 后台管理系统图片显示正常

---

## 配置完成后的效果

✅ **小程序**:
- 所有API调用正常
- 轮播图显示正常
- 商品列表加载正常
- 购物车功能正常
- 订单功能正常

✅ **后台管理系统**:
- 所有API调用正常
- 图片上传成功
- 图片显示正常
- 数据统计正常

✅ **图片访问**:
- 已上传的图片能正常显示
- 新上传的图片能正常显示
- 图片URL正确: `https://hy.ahzhongheng.com/uploads/xxx.png`

---

## 需要帮助？

如果配置过程中遇到问题，请提供:

1. **宝塔面板截图** - Nginx配置文件内容
2. **终端命令输出** - `docker ps` 和 `netstat -tlnp | grep 7301`
3. **错误日志** - Nginx错误日志或浏览器控制台错误
4. **测试结果** - `curl http://127.0.0.1:7301/api/banner/active` 的输出

---

**配置完成后，所有问题都会解决！小程序和后台管理系统都能正常工作！**
