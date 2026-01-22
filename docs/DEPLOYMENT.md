# 商贸城会员系统 - 服务器部署指南

## 目录
- [完整部署流程](#完整部署流程)
- [系统要求](#系统要求)
- [常见问题](#常见问题)

---

## 完整部署流程

> 使用Docker卷迁移方式，完整保留数据库和上传文件

### 流程图

```
本地开发机 (Windows)                   GitHub                    生产服务器 (Linux)
┌─────────────────────┐           ┌──────────────┐          ┌─────────────────────┐
│                     │           │              │          │                     │
│  1. 导出Docker卷    │           │   代码仓库   │          │  4. 克隆代码        │
│     - mysql_data    │──────────▶│              │─────────▶│                     │
│     - uploads_data  │  git push │              │ git clone│  5. 上传tar文件     │
│     - redis_data    │           │              │          │                     │
│                     │           └──────────────┘          │  6. 导入卷并启动    │
│  2. 推送代码        │                                     │                     │
│                     │                                     │  ✓ 数据库完整      │
│  3. 上传tar文件     │────────────────────────────────────▶│  ✓ 上传文件保留    │
│                     │            SCP/FTP                  │  ✓ 服务正常运行    │
└─────────────────────┘                                     └─────────────────────┘
```

---

## 第一步：本地导出Docker卷（Windows）

### 方法A：使用一键脚本（推荐）

```powershell
cd d:\商贸城会员系统
.\deploy\export-volumes.ps1
```

脚本会自动导出到 `d:\backup\mall-member\` 目录：
- `mysql_data.tar` - 数据库（约215 MB）
- `uploads_data.tar` - 上传文件（约68 MB）
- `redis_data.tar` - Redis缓存（约6 KB）

### 方法B：手动执行命令

```powershell
# 创建备份目录
mkdir d:\backup\mall-member

# 导出 MySQL 卷
docker run --rm `
  -v mall-member-system_mysql_data:/data `
  -v d:/backup/mall-member:/backup `
  alpine tar cvf /backup/mysql_data.tar /data

# 导出 uploads 卷
docker run --rm `
  -v mall-member-system_uploads_data:/data `
  -v d:/backup/mall-member:/backup `
  alpine tar cvf /backup/uploads_data.tar /data

# 导出 Redis 卷（可选）
docker run --rm `
  -v mall-member-system_redis_data:/data `
  -v d:/backup/mall-member:/backup `
  alpine tar cvf /backup/redis_data.tar /data
```

---

## 第二步：推送代码到GitHub（Windows）

```powershell
cd d:\商贸城会员系统

# 添加所有更改
git add .

# 提交
git commit -m "feat: 更新配置"

# 推送
git push origin main
```

---

## 第三步：上传tar文件到服务器

### 方法A：使用SCP（需要OpenSSH）

```powershell
scp d:\backup\mall-member\*.tar user@服务器IP:/home/backup/
```

### 方法B：使用FTP工具

使用 FileZilla 或 WinSCP：
1. 连接到服务器
2. 在服务器创建 `/home/backup/` 目录
3. 上传 `d:\backup\mall-member\` 下的所有 `.tar` 文件

---

## 第四步：服务器克隆代码（Linux）

SSH登录服务器后执行：

```bash
# 首次部署
git clone https://github.com/xujintao1/hysym.git /opt/hysym

# 或更新已有代码
cd /opt/hysym && git pull origin main
```

---

## 第五步：导入卷并启动服务（Linux）

### 方法A：使用一键脚本（推荐）

```bash
cd /opt/hysym
chmod +x deploy/import-volumes.sh
./deploy/import-volumes.sh
```

脚本会自动：
1. 停止现有服务
2. 清理旧数据卷
3. 创建新数据卷
4. 导入数据
5. 启动服务

### 方法B：手动执行命令

```bash
cd /opt/hysym

# 1. 停止服务（如果正在运行）
docker compose down

# 2. 删除旧卷（如果存在）
docker volume rm mall-member-system_mysql_data 2>/dev/null || true
docker volume rm mall-member-system_uploads_data 2>/dev/null || true
docker volume rm mall-member-system_redis_data 2>/dev/null || true

# 3. 创建新卷
docker volume create mall-member-system_mysql_data
docker volume create mall-member-system_uploads_data
docker volume create mall-member-system_redis_data

# 4. 导入 MySQL 卷
docker run --rm \
  -v mall-member-system_mysql_data:/data \
  -v /home/backup:/backup \
  alpine sh -c "cd /data && tar xvf /backup/mysql_data.tar --strip-components=1"

# 5. 导入 uploads 卷
docker run --rm \
  -v mall-member-system_uploads_data:/data \
  -v /home/backup:/backup \
  alpine sh -c "cd /data && tar xvf /backup/uploads_data.tar --strip-components=1"

# 6. 导入 Redis 卷（可选）
docker run --rm \
  -v mall-member-system_redis_data:/data \
  -v /home/backup:/backup \
  alpine sh -c "cd /data && tar xvf /backup/redis_data.tar --strip-components=1"

# 7. 启动服务
docker compose up -d
```

---

## 第六步：验证部署

### 检查服务状态

```bash
docker compose ps
```

所有服务应显示 `Up` 状态。

### 访问系统

| 服务 | 地址 |
|------|------|
| 后台管理 | http://服务器IP:7300 |
| API接口 | http://服务器IP:7301 |
| API健康检查 | http://服务器IP:7301/api/health |

---

## 系统要求

### 服务器要求
- 操作系统：Ubuntu 20.04+ / CentOS 7+ / Debian 10+
- 内存：至少 2GB
- 硬盘：至少 10GB 可用空间
- 已安装：Docker、Docker Compose、Git

### 端口要求
| 端口 | 服务 | 说明 |
|------|------|------|
| 7300 | 前端 | 后台管理系统 |
| 7301 | 后端 | API服务 |
| 3308 | MySQL | 数据库（内部） |
| 7302 | Redis | 缓存（内部） |

---

## 常见问题

### Q1: 导入卷时报错 "tar: Cannot open: No such file or directory"

**原因**：tar文件未上传到正确位置

**解决方案**：
```bash
# 检查文件是否存在
ls -la /home/backup/

# 确保三个tar文件都已上传：
# mysql_data.tar
# uploads_data.tar
# redis_data.tar
```

### Q2: MySQL容器启动后无法连接

**原因**：卷导入后权限问题

**解决方案**：
```bash
# 进入容器修复权限
docker exec -it mall-member-mysql chown -R mysql:mysql /var/lib/mysql
docker compose restart mysql
```

### Q3: 端口被占用

**解决方案**：修改 docker-compose.yml 中的端口映射

```yaml
ports:
  - "新端口:原端口"
```

### Q4: 容器启动失败

**查看日志**：
```bash
docker-compose logs mysql
docker-compose logs backend
docker-compose logs frontend
```

### Q5: 后续更新部署

```bash
# 进入项目目录
cd hysym

# 拉取最新代码
git pull

# 重新构建并启动
docker-compose up --build -d
```

---

## 服务管理命令

```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 重启所有服务
docker-compose restart

# 查看运行状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 进入 MySQL 容器
docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member

# 进入后端容器
docker exec -it mall-member-backend sh
```

---

## 连接信息

### MySQL 数据库
- 主机：`localhost`（容器内使用 `mysql`）
- 端口：`3308`
- 用户：`root`
- 密码：`123456`
- 数据库：`mall_member`

### Redis 缓存
- 主机：`localhost`（容器内使用 `redis`）
- 端口：`7302`
- 密码：无

---

## GitHub 仓库

- 地址：https://github.com/xujintao1/hysym
- 分支：main

---

*文档更新时间：2026-01-20*
