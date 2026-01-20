# Docker启动问题解决方案

## 问题现象
- MySQL和Redis容器一直处于"Starting"状态
- 错误信息：`error during connect: EOF`
- 容器状态：Created但无法启动

## 原因分析
Docker Desktop连接异常，可能原因：
1. Docker Desktop进程卡住
2. WSL2资源不足
3. Docker守护进程未正常响应

## 解决步骤

### ✅ 方法1：重启Docker Desktop（最简单）

1. **关闭Docker Desktop**
   - 右键点击任务栏Docker图标
   - 选择"Quit Docker Desktop"
   - 等待完全退出（约10秒）

2. **重新启动Docker Desktop**
   - 从开始菜单启动"Docker Desktop"
   - 等待Docker完全启动（图标变绿）

3. **重新启动项目**
   ```powershell
   cd D:\商贸城会员系统
   docker compose up -d
   ```

### ✅ 方法2：清理容器重新创建

如果重启后仍有问题，执行：

```powershell
# 1. 停止并删除所有容器
docker compose down

# 2. 删除旧容器（如果存在）
docker rm -f mall-member-mysql mall-member-redis mall-member-backend mall-member-frontend

# 3. 清理未使用的资源
docker system prune -f

# 4. 重新启动
docker compose up -d
```

### ✅ 方法3：检查Docker资源限制

1. 打开Docker Desktop设置
2. 进入 **Resources** → **Advanced**
3. 确保配置足够：
   - **CPUs**: 至少2个
   - **Memory**: 至少4GB
   - **Swap**: 至少1GB
   - **Disk image size**: 至少60GB

### ✅ 方法4：重启WSL2（Windows用户）

```powershell
# 以管理员身份运行PowerShell

# 1. 关闭WSL
wsl --shutdown

# 2. 等待10秒后重启Docker Desktop
```

## 验证是否修复

```powershell
# 检查容器状态
docker ps

# 应该看到4个容器都在Running状态：
# - mall-member-mysql
# - mall-member-redis  
# - mall-member-backend
# - mall-member-frontend
```

## 常见错误处理

### 错误1: 端口被占用
```
Error: Ports are not available: exposing port TCP 0.0.0.0:3306
```

**解决**：检查并关闭占用端口的程序
```powershell
# 检查端口占用
netstat -ano | findstr "3306"
netstat -ano | findstr "6379"
netstat -ano | findstr "8080"

# 如果有冲突，修改docker-compose.yml中的端口映射
```

### 错误2: 磁盘空间不足
```
Error: no space left on device
```

**解决**：清理Docker空间
```powershell
# 清理未使用的镜像、容器、卷
docker system prune -a --volumes

# 查看Docker磁盘使用
docker system df
```

### 错误3: 卷挂载失败
```
Error: failed to create shim task
```

**解决**：删除并重新创建卷
```powershell
docker compose down -v
docker compose up -d
```

## 快速诊断命令

```powershell
# 检查Docker状态
docker info

# 检查Docker版本
docker --version
docker compose version

# 查看系统资源
docker stats

# 查看容器日志
docker logs mall-member-mysql --tail 50
docker logs mall-member-redis --tail 50
```

## 成功启动后的验证

```powershell
# 1. 检查MySQL
docker exec mall-member-mysql mysql -uroot -p123456 -e "SELECT 1"

# 2. 检查Redis
docker exec mall-member-redis redis-cli ping

# 3. 检查后端
curl http://localhost:8080/api/system/info

# 4. 检查前端
curl http://localhost
```

---

## 💡 预防建议

1. **定期清理Docker资源**
   ```powershell
   # 每周执行一次
   docker system prune -f
   ```

2. **监控Docker资源使用**
   - 定期检查Docker Desktop资源使用情况
   - 及时增加资源限制

3. **优雅关闭**
   - 关机前先执行 `docker compose down`
   - 避免强制关闭Docker Desktop

4. **使用volumes持久化数据**
   - 数据库数据已使用volume保存
   - 重启容器不会丢失数据

---

**最后更新**: 2024-11-15  
**适用版本**: Docker Desktop 4.x + WSL2
