# Docker 环境测试指南

## 概述

由于项目运行在 Docker 容器中，测试也应该在 Docker 环境中执行，这样可以确保：
- 使用正确的 Java 17 版本
- 连接到 Docker 网络中的 MySQL 数据库
- 环境一致性

## 方式1: 使用测试脚本（推荐）

### 运行测试脚本
```powershell
.\run-tests-in-docker.ps1
```

脚本会自动：
1. 检查 Docker 是否运行
2. 确保 MySQL 容器已启动
3. 在临时 Docker 容器中运行测试
4. 使用项目的 Docker 网络连接数据库

### 特点
- ✅ 自动管理 Docker 容器
- ✅ 使用 Java 17 环境
- ✅ 连接到正确的数据库
- ✅ 测试完成后自动清理容器
- ✅ 支持选择运行特定测试

## 方式2: 手动 Docker 命令

### 启动 MySQL 容器
```powershell
docker-compose up -d mysql
```

### 运行所有测试
```powershell
docker run --rm `
    --name mall-member-test `
    --network mall-member-system_mall-network `
    -v "${PWD}/backend:/app" `
    -w /app `
    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" `
    -e SPRING_DATASOURCE_USERNAME="root" `
    -e SPRING_DATASOURCE_PASSWORD="123456" `
    maven:3.9.4-eclipse-temurin-17 `
    mvn test
```

### 运行单个测试类
```powershell
docker run --rm `
    --name mall-member-test `
    --network mall-member-system_mall-network `
    -v "${PWD}/backend:/app" `
    -w /app `
    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" `
    -e SPRING_DATASOURCE_USERNAME="root" `
    -e SPRING_DATASOURCE_PASSWORD="123456" `
    maven:3.9.4-eclipse-temurin-17 `
    mvn test -Dtest=BrandControllerTest
```

## 方式3: 在运行中的后端容器内测试

如果后端容器已经在运行：

### 进入容器
```powershell
docker exec -it mall-member-backend sh
```

### 在容器内运行测试
```bash
# 注意：生产容器使用的是 JRE，没有 Maven
# 需要先安装 Maven 或使用方式1/2
```

## 方式4: 修改 Dockerfile 支持测试

创建专门的测试 Dockerfile：

### backend/Dockerfile.test
```dockerfile
FROM maven:3.9.4-eclipse-temurin-17

WORKDIR /app

# 复制项目文件
COPY pom.xml .
COPY src ./src

# 运行测试
CMD ["mvn", "test"]
```

### 使用测试 Dockerfile
```powershell
# 构建测试镜像
docker build -f backend/Dockerfile.test -t mall-member-test ./backend

# 运行测试
docker run --rm `
    --network mall-member-system_mall-network `
    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" `
    -e SPRING_DATASOURCE_USERNAME="root" `
    -e SPRING_DATASOURCE_PASSWORD="123456" `
    mall-member-test
```

## 测试数据库配置

### 使用生产数据库（当前配置）
测试使用与生产相同的数据库，通过 `@Transactional` 注解确保测试后回滚。

**优点：**
- 简单，无需额外配置
- 使用真实数据库环境

**缺点：**
- 可能影响生产数据（虽然有事务回滚）

### 使用独立测试数据库（推荐）

修改 `application-test.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://mysql:3308/mall_member_test?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 123456
```

在 MySQL 容器中创建测试数据库：
```powershell
docker exec -it mall-member-mysql mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS mall_member_test;"
docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member_test < backend/src/main/resources/db/schema.sql
```

## 常见问题

### Q1: Docker 网络连接失败
**错误信息：** `Could not connect to MySQL`

**解决方案：**
```powershell
# 检查网络
docker network ls | Select-String "mall-member"

# 确保 MySQL 容器在运行
docker ps | Select-String "mysql"

# 重启 MySQL 容器
docker-compose restart mysql
```

### Q2: 测试数据库未初始化
**解决方案：**
```powershell
# 重新创建 MySQL 容器（会重新初始化数据库）
docker-compose down mysql
docker volume rm mall-member-system_mysql_data
docker-compose up -d mysql
```

### Q3: Maven 依赖下载慢
**解决方案：**
在 `backend/pom.xml` 中配置国内镜像，或在运行测试时使用：
```powershell
docker run --rm `
    -v "${PWD}/backend:/app" `
    -v maven-repo:/root/.m2 `
    maven:3.9.4-eclipse-temurin-17 `
    mvn test
```

### Q4: 权限问题（Linux/Mac）
**解决方案：**
```bash
# 添加用户权限
docker run --rm \
    -u $(id -u):$(id -g) \
    -v "${PWD}/backend:/app" \
    maven:3.9.4-eclipse-temurin-17 \
    mvn test
```

## 测试环境变量

测试容器使用以下环境变量：

| 变量名 | 值 | 说明 |
|--------|-----|------|
| SPRING_DATASOURCE_URL | jdbc:mysql://mysql:3308/mall_member... | 数据库连接 |
| SPRING_DATASOURCE_USERNAME | root | 数据库用户 |
| SPRING_DATASOURCE_PASSWORD | 123456 | 数据库密码 |
| SPRING_PROFILES_ACTIVE | test | 使用测试配置 |

## Docker Compose 测试服务（可选）

在 `docker-compose.yml` 中添加测试服务：

```yaml
  # 测试服务
  test:
    build:
      context: ./backend
      dockerfile: Dockerfile.test
    container_name: mall-member-test
    environment:
      SPRING_PROFILES_ACTIVE: test
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3308/mall_member_test?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: 123456
    depends_on:
      - mysql
    networks:
      - mall-network
    profiles:
      - test
```

运行测试：
```powershell
docker-compose --profile test up test
```

## 持续集成（CI）

在 CI/CD 管道中运行测试：

```yaml
# .github/workflows/test.yml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Start MySQL
        run: docker-compose up -d mysql
      
      - name: Wait for MySQL
        run: sleep 30
      
      - name: Run Tests
        run: |
          docker run --rm \
            --network mall-member-system_mall-network \
            -v "${PWD}/backend:/app" \
            -w /app \
            -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?..." \
            maven:3.9.4-eclipse-temurin-17 \
            mvn test
```

## 总结

### 推荐方式
1. **开发环境：** 使用 `run-tests-in-docker.ps1` 脚本
2. **CI/CD：** 使用 Docker Compose 测试服务
3. **快速测试：** 使用临时 Docker 容器

### 优势
- ✅ 无需本地安装 Java 17
- ✅ 环境一致性
- ✅ 隔离性好
- ✅ 易于集成到 CI/CD

### 注意事项
- 确保 Docker Desktop 正在运行
- 确保 MySQL 容器已启动
- 首次运行会下载 Maven 依赖（较慢）
- 使用 Docker volume 缓存 Maven 依赖可加速后续测试
