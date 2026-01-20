# Docker 容器启动问题诊断与修复

## 🔍 问题现象

容器启动后立即退出，`docker-compose ps` 显示为空。

## 📋 诊断步骤

### 1. 查看所有容器状态（包括已停止的）

```bash
docker ps -a
```

### 2. 查看容器日志

```bash
# 查看后端日志
docker logs mall-member-backend

# 查看前端日志
docker logs mall-member-frontend

# 查看 MySQL 日志
docker logs mall-member-mysql

# 查看 Redis 日志
docker logs mall-member-redis
```

### 3. 查看 Docker Compose 日志

```bash
docker-compose logs
```

## 🔧 常见问题和解决方案

### 问题 1：后端容器一直重启

**原因**：Spring Boot 启动失败（MyBatis 版本问题）

**解决方案**：

1. 检查后端日志：
```bash
docker logs mall-member-backend
```

2. 如果看到 `factoryBeanObjectType` 错误，需要修改 `pom.xml`：
```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.5.5</version>
</dependency>
```

3. 重新构建：
```bash
docker-compose down
docker-compose build --no-cache backend
docker-compose up -d
```

### 问题 2：MySQL 容器无法启动

**原因**：端口被占用或数据卷权限问题

**解决方案**：

1. 检查 3306 端口：
```bash
netstat -ano | findstr :3306
```

2. 如果被占用，修改 `docker-compose.yml` 中的端口：
```yaml
mysql:
  ports:
    - "3307:3306"  # 改为 3307
```

3. 清理数据卷重新启动：
```bash
docker-compose down -v
docker-compose up -d
```

### 问题 3：前端容器无法启动

**原因**：构建失败或 Nginx 配置错误

**解决方案**：

1. 查看前端日志：
```bash
docker logs mall-member-frontend
```

2. 重新构建前端：
```bash
docker-compose build --no-cache frontend
docker-compose up -d frontend
```

### 问题 4：网络问题

**原因**：Docker 网络配置问题

**解决方案**：

```bash
# 删除所有容器和网络
docker-compose down

# 清理 Docker 网络
docker network prune

# 重新启动
docker-compose up -d
```

## 🚀 完整重置步骤

如果以上方法都不行，执行完整重置：

```bash
# 1. 停止并删除所有容器、网络、数据卷
docker-compose down -v

# 2. 清理 Docker 系统
docker system prune -a

# 3. 重新构建（不使用缓存）
docker-compose build --no-cache

# 4. 启动服务
docker-compose up -d

# 5. 查看日志
docker-compose logs -f
```

## 📊 检查服务状态

### 1. 查看容器状态

```bash
docker-compose ps
```

应该看到类似输出：
```
NAME                    STATUS          PORTS
mall-member-backend     Up 2 minutes    0.0.0.0:8080->8080/tcp
mall-member-frontend    Up 2 minutes    0.0.0.0:80->80/tcp
mall-member-mysql       Up 2 minutes    0.0.0.0:3306->3306/tcp
mall-member-redis       Up 2 minutes    6379/tcp
```

### 2. 测试服务

```bash
# 测试后端 API
curl http://localhost:8080/api/health

# 测试前端
curl http://localhost

# 测试 MySQL
docker-compose exec mysql mysql -uroot -proot123456 -e "SELECT 1"
```

### 3. 查看端口监听

```bash
# Windows
netstat -ano | findstr :8080
netstat -ano | findstr :80
netstat -ano | findstr :3306

# 应该看到 0.0.0.0:8080 LISTENING
```

## 🐛 调试模式启动

如果需要详细的启动日志：

```bash
# 前台启动，查看实时日志
docker-compose up

# 或者后台启动后查看日志
docker-compose up -d
docker-compose logs -f
```

## 📝 检查配置文件

### 1. 检查 docker-compose.yml

确保文件格式正确，没有缩进错误。

### 2. 检查 Dockerfile

确保 backend 和 frontend 的 Dockerfile 存在且正确。

### 3. 检查应用配置

- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/application-prod.yml`

## 🔍 常用诊断命令

```bash
# 查看容器详细信息
docker inspect mall-member-backend

# 进入容器内部
docker exec -it mall-member-backend /bin/sh

# 查看容器资源使用
docker stats

# 查看 Docker 事件
docker events

# 查看 Docker Compose 配置
docker-compose config
```

## ✅ 成功启动的标志

1. **容器状态**：所有容器 STATUS 显示 "Up"
2. **端口监听**：8080、80、3306 端口正常监听
3. **日志正常**：没有错误日志，看到 "Started" 消息
4. **服务可访问**：
   - http://localhost - 前端页面
   - http://localhost:8080 - 后端 API

## 🆘 如果还是无法启动

请提供以下信息：

1. `docker-compose logs` 的完整输出
2. `docker ps -a` 的输出
3. 具体的错误信息

或者尝试：

### 方案 A：不使用 Docker，直接运行

**后端**：
```bash
cd backend
mvn spring-boot:run
```

**前端**：
```bash
cd frontend
npm install
npm run dev
```

### 方案 B：简化 Docker 配置

只启动必要的服务：

```bash
# 只启动 MySQL
docker-compose up -d mysql

# 等待 MySQL 启动完成
sleep 10

# 本地运行后端
cd backend
mvn spring-boot:run
```

---

**需要帮助？** 请提供错误日志，我会帮你分析具体问题。
