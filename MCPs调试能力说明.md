# MCPs调试能力完整说明

## 🔍 是的！MCPs可以帮你进行全面调试

我刚才已经展示了几个调试功能，让我详细说明所有调试能力。

---

## 🛠️ MCPs调试工具箱

### 1. **实时查看日志** ✅

**功能**：查看Docker容器、应用程序日志
```powershell
# 查看后端日志
docker logs mall-member-backend --tail 50

# 实时跟踪日志
docker logs -f mall-member-backend

# 查看数据库日志
docker logs mall-member-mysql --tail 100
```

**刚才发现的问题**：
```
NumberFormatException: For input string: "categories"
```
某处代码试图将"categories"字符串转换为Long类型。

---

### 2. **代码搜索定位** ✅

**功能**：快速找到问题代码位置

**示例1：搜索所有使用@PathVariable的地方**
```bash
grep -r "@PathVariable.*Long" backend/src/
```

**示例2：搜索特定错误相关代码**
```bash
grep -r "NumberFormatException" backend/src/
```

**示例3：找到所有API端点**
```bash
grep -r "@GetMapping\|@PostMapping\|@PutMapping\|@DeleteMapping" backend/src/
```

---

### 3. **读取和分析代码** ✅

**功能**：读取任何文件内容，分析代码逻辑

**我可以**：
- 读取Controller检查API定义
- 读取Service查看业务逻辑
- 读取配置文件检查设置
- 读取SQL文件验证数据库结构

**示例**：
```java
// 读取ProductController.java
// 分析是否正确处理了路径参数
@GetMapping("/{id}")
public Result<Product> getById(@PathVariable Long id) {
    // 检查参数验证
    // 检查错误处理
}
```

---

### 4. **数据库调试** ✅

**功能**：直接查询数据库验证数据

**刚才执行的命令**：
```sql
SELECT COUNT(*) FROM member_card;
-- 结果：2条记录
```

**其他可以做的**：
```sql
-- 检查表结构
DESCRIBE member_card;

-- 查看具体数据
SELECT * FROM member_card LIMIT 5;

-- 检查索引
SHOW INDEX FROM member_card;

-- 验证外键
SELECT * FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_NAME = 'member_card';
```

---

### 5. **运行测试命令** ✅

**功能**：执行任何命令进行测试

```bash
# 测试API端点
curl http://localhost:8080/api/member-card/statistics

# 检查端口占用
netstat -ano | findstr :8080

# 检查Docker容器状态
docker ps

# 重启服务
docker compose restart backend

# 查看网络连接
docker network ls
```

---

### 6. **文件对比和修改** ✅

**功能**：对比不同版本代码，快速修复

**我可以**：
- 读取当前代码
- 识别问题
- 提供修复建议
- 直接修改文件
- 验证修复效果

**示例**：
```java
// 发现问题
@GetMapping("/{id}")
public Result getById(@PathVariable String id) { // 错误：应该是Long
    Long productId = Long.parseLong(id); // 可能抛异常
}

// 修复后
@GetMapping("/{id}")
public Result getById(@PathVariable Long id) { // 正确
    // 直接使用id，Spring自动转换
}
```

---

### 7. **环境检查** ✅

**功能**：检查开发环境配置

```bash
# 检查Java版本
java -version

# 检查Maven
mvn -version

# 检查Docker
docker version

# 检查Node.js
node -v

# 检查依赖
docker compose config
```

---

### 8. **性能分析** ✅

**功能**：查看资源使用情况

```bash
# 查看容器资源使用
docker stats

# 查看MySQL慢查询
docker exec mall-member-mysql mysql -uroot -p123456 -e "SHOW PROCESSLIST;"

# 检查JVM内存
docker exec mall-member-backend jps -l
```

---

### 9. **配置验证** ✅

**功能**：检查配置文件是否正确

**我可以检查**：
- `application.yml` - Spring配置
- `docker-compose.yml` - Docker配置
- `pom.xml` - Maven依赖
- `package.json` - NPM依赖
- `.env` - 环境变量

**示例问题检测**：
```yaml
# 检查数据库连接配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mall_member  # ❌ Docker中应该用容器名
    url: jdbc:mysql://mysql:3306/mall_member      # ✅ 正确
```

---

### 10. **集成测试** ✅

**功能**：运行完整测试流程

```bash
# 运行单元测试
mvn test

# 运行集成测试
mvn verify

# 运行特定测试
mvn test -Dtest=MemberCardServiceTest

# 生成测试报告
mvn surefire-report:report
```

---

## 🎯 实际调试流程示例

### 场景：API返回500错误

**步骤1：查看日志**
```bash
docker logs mall-member-backend --tail 50
```
发现：`NullPointerException at line 45`

**步骤2：定位代码**
```bash
grep -rn "at line 45" backend/src/
```
找到：`MemberCardServiceImpl.java:45`

**步骤3：读取代码**
```java
// 发现问题
BigDecimal balance = card.getBalance(); // card可能为null
balance.add(amount); // NPE!
```

**步骤4：修复代码**
```java
// 修复
if (card == null) {
    throw new BusinessException("会员卡不存在");
}
BigDecimal balance = card.getBalance();
```

**步骤5：验证数据库**
```sql
SELECT * FROM member_card WHERE id = 1;
-- 确认数据存在
```

**步骤6：重新测试**
```bash
curl -X POST http://localhost:8080/api/member-card/recharge \
  -H "Content-Type: application/json" \
  -d '{"amount": 100}'
```

**步骤7：确认修复**
```bash
docker logs mall-member-backend --tail 10
# 没有错误，成功！
```

---

## 🔧 常见调试场景

### 场景1：数据库连接失败
```bash
# 检查容器是否运行
docker ps | grep mysql

# 检查网络
docker network inspect mall-member-network

# 测试连接
docker exec mall-member-backend ping mysql
```

### 场景2：API返回401
```bash
# 检查JWT配置
grep -r "jwt.secret" backend/src/

# 查看拦截器日志
docker logs mall-member-backend | grep "JwtInterceptor"

# 测试token生成
curl -X POST http://localhost:8080/api/auth/login \
  -d '{"username":"admin","password":"123456"}'
```

### 场景3：前端无法访问后端
```bash
# 检查CORS配置
grep -r "@CrossOrigin" backend/src/

# 检查端口映射
docker port mall-member-backend

# 检查防火墙
netstat -ano | findstr :8080
```

### 场景4：SQL执行失败
```bash
# 查看SQL日志
docker logs mall-member-mysql --tail 100

# 手动执行SQL测试
docker exec -it mall-member-mysql mysql -uroot -p123456

# 检查表结构
SHOW CREATE TABLE member_card;
```

---

## 📊 MCPs vs 传统调试

| 调试任务 | 传统方式 | MCPs方式 |
|---------|---------|----------|
| 查看日志 | 手动打开终端，输入命令 | 直接运行命令，立即看到结果 |
| 定位错误 | 手动搜索文件，逐个打开 | 一次性搜索所有文件，精准定位 |
| 修改代码 | 切换IDE，手动修改 | 直接修改，即时生效 |
| 测试API | 使用Postman或curl | 直接执行curl命令 |
| 查数据库 | 打开数据库客户端 | 直接执行SQL查询 |
| 重启服务 | 切换终端，输入命令 | 一键重启，查看日志 |

**效率提升**: **3-5倍** ⚡

---

## 🎓 高级调试技巧

### 1. **性能问题调试**
```bash
# 找出慢SQL
docker exec mall-member-mysql mysql -uroot -p123456 -e \
  "SELECT * FROM information_schema.PROCESSLIST WHERE Time > 1;"

# 分析执行计划
EXPLAIN SELECT * FROM member_card WHERE user_id = 1;
```

### 2. **内存泄漏调试**
```bash
# 查看JVM堆内存
docker exec mall-member-backend jmap -heap 1

# 生成堆转储
docker exec mall-member-backend jmap -dump:file=/tmp/heap.hprof 1
```

### 3. **并发问题调试**
```bash
# 查看线程状态
docker exec mall-member-backend jstack 1

# 模拟并发请求
for i in {1..100}; do
  curl http://localhost:8080/api/member-card/info &
done
```

### 4. **网络问题调试**
```bash
# 检查容器网络
docker network inspect mall-member-network

# 测试服务连通性
docker exec mall-member-backend ping mysql

# 查看端口监听
docker exec mall-member-backend netstat -tlnp
```

---

## ✅ 总结

### MCPs调试能力清单
- ✅ 查看和分析日志
- ✅ 搜索定位问题代码
- ✅ 读取和修改文件
- ✅ 执行数据库查询
- ✅ 运行任意命令
- ✅ 测试API接口
- ✅ 检查配置文件
- ✅ 分析性能问题
- ✅ 验证环境配置
- ✅ 运行自动化测试

### 优势
- **快速定位问题** - 几秒钟找到错误位置
- **实时修复** - 立即修改代码并验证
- **全面检查** - 覆盖代码、数据库、配置、日志
- **自动化** - 一键执行复杂调试流程

---

## 💡 使用建议

1. **遇到错误时**：
   - 先查看日志定位问题
   - 搜索相关代码
   - 验证数据库数据
   - 修复并测试

2. **性能优化时**：
   - 分析慢查询
   - 检查JVM内存
   - 监控资源使用
   - 优化代码热点

3. **部署问题时**：
   - 检查容器状态
   - 验证网络连接
   - 测试端口映射
   - 查看配置文件

**MCPs = 你的智能调试助手！** 🤖✨
