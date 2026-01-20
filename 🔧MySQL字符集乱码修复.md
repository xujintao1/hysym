# 🔧 MySQL字符集乱码修复

## 🐛 问题描述

**现象：**
- 数据库中数据正常：`服装鞋帽`、`男装`
- API返回乱码：`æè£éå¸½`、空字符串
- PowerShell显示乱码

**测试结果：**
```
数据库查询：
  category_name: 服装鞋帽  ✅ 正常

API返回：
  名称: æè£éå¸½  ❌ 乱码
  
子分类名称：
  名称: (空)  ❌ 空字符串
```

---

## 🔍 问题根源

### 1. JDBC连接字符集配置不完整

**原配置：**
```yaml
url: jdbc:mysql://localhost:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
```

**问题：**
- ❌ 使用了小写 `utf-8`（应该是 `UTF-8`）
- ❌ 缺少 `connectionCollation` 参数
- ❌ 没有设置连接初始化SQL

### 2. HikariCP连接池缺少初始化配置

**问题：**
- ❌ 没有设置 `connection-init-sql`
- ❌ 每次从连接池获取连接时，字符集可能不一致

### 3. MyBatis-Plus缺少字符集配置

**问题：**
- ❌ 没有显式配置字符编码
- ❌ 依赖默认配置可能导致问题

---

## ✅ 解决方案

### 修改1：优化JDBC URL

**修改前：**
```yaml
url: jdbc:mysql://localhost:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
```

**修改后：**
```yaml
url: jdbc:mysql://localhost:3308/mall_member?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&connectionCollation=utf8mb4_unicode_ci
```

**改进点：**
1. ✅ `utf-8` → `UTF-8`（标准写法）
2. ✅ 添加 `connectionCollation=utf8mb4_unicode_ci`
3. ✅ 确保使用utf8mb4字符集

### 修改2：添加HikariCP初始化SQL

**添加配置：**
```yaml
hikari:
  connection-init-sql: SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci
```

**作用：**
- ✅ 每次获取连接时自动设置字符集
- ✅ 确保所有连接使用相同的字符集
- ✅ 避免字符集不一致导致的乱码

### 修改3：配置MyBatis-Plus字符集

**添加配置：**
```yaml
mybatis-plus:
  configuration-properties:
    characterEncoding: UTF-8
    useUnicode: true
```

**作用：**
- ✅ 显式指定MyBatis使用UTF-8
- ✅ 确保查询和插入都使用正确的字符集

---

## 🚀 执行修复

### 步骤1：重新构建后端

```powershell
docker-compose down
docker-compose up -d --build
```

**等待30秒：**
```powershell
Start-Sleep -Seconds 30
```

### 步骤2：验证修复

```powershell
.\测试分类数据.ps1
```

**预期结果：**
```
第一个分类详情：
  ID: 60
  名称: 服装鞋帽  ✅ 不再是乱码
  图标: 👔
  
第一个子分类：
  ID: 65
  名称: 男装  ✅ 不再是空字符串
  图标: 👨
```

### 步骤3：测试创建新分类

```powershell
# 在PowerShell中测试
$body = @{
    name = "测试分类"
    parentId = 60
    icon = "🧪"
    sortOrder = 99
    status = 1
} | ConvertTo-Json -Depth 10

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/category" `
    -Method Post `
    -Body $body `
    -ContentType "application/json; charset=utf-8"

Write-Host "创建结果: $($response.message)"
```

**预期：**
- ✅ 创建成功
- ✅ 数据库中 `category_name` 有值
- ✅ API返回的 `name` 字段正常

---

## 📋 完整配置对比

### 修改前

```yaml
datasource:
  url: jdbc:mysql://localhost:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
  hikari:
    connection-test-query: SELECT 1

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
```

### 修改后

```yaml
datasource:
  url: jdbc:mysql://localhost:3308/mall_member?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&connectionCollation=utf8mb4_unicode_ci
  hikari:
    connection-test-query: SELECT 1
    connection-init-sql: SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  configuration-properties:
    characterEncoding: UTF-8
    useUnicode: true
```

---

## 🔍 验证方法

### 1. 查看后端日志

```powershell
docker logs mall-member-backend | Select-String -Pattern "category"
```

**查找：**
- 创建分类的日志
- 分类名称的输出
- 是否有乱码

### 2. 直接测试API

```powershell
# 获取分类树
$tree = Invoke-RestMethod -Uri "http://localhost:8080/api/category/tree"
$tree.data[0] | ConvertTo-Json -Depth 3
```

**检查：**
- `name` 字段是否有值
- 是否是正确的中文
- 子分类的 `name` 是否正常

### 3. 查看数据库

```powershell
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, category_name, HEX(category_name) FROM product_category LIMIT 5;"
```

**HEX编码检查：**
- `服装鞋帽` 的HEX应该以 `E5` 开头（UTF-8编码）
- 如果是其他编码，说明存储时就错了

---

## 💡 为什么会出现乱码？

### 字符编码流程

```
前端 (UTF-8)
  ↓
后端接收 (需要UTF-8)
  ↓
JDBC连接 (需要UTF-8)
  ↓
MySQL存储 (utf8mb4)
  ↓
JDBC读取 (需要UTF-8)
  ↓
后端返回 (需要UTF-8)
  ↓
前端显示 (UTF-8)
```

**任何一个环节字符集不对，都会导致乱码！**

### 常见乱码类型

| 乱码类型 | 原因 | 示例 |
|---------|------|------|
| `æè£éå¸½` | UTF-8按GBK解码 | 服装鞋帽 → æè£éå¸½ |
| `???` | 不支持的字符 | 中文 → ??? |
| 空字符串 | 编码转换失败 | 中文 → (空) |
| `\uXXXX` | Unicode转义 | 中文 → \u4E2D\u6587 |

---

## 🎯 关键配置说明

### 1. characterEncoding=UTF-8

**作用：** 指定JDBC连接使用的字符编码

**必须大写：** `UTF-8` 而不是 `utf-8`

### 2. connectionCollation=utf8mb4_unicode_ci

**作用：** 指定连接的排序规则

**为什么重要：** 确保字符比较和排序正确

### 3. connection-init-sql

**作用：** 连接初始化时执行的SQL

**最佳实践：**
```sql
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci
```

这等价于：
```sql
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;
SET collation_connection = utf8mb4_unicode_ci;
```

---

## 🚨 注意事项

### 1. 必须重新构建

**错误做法：**
```powershell
docker restart mall-member-backend  ❌ 不够
```

**正确做法：**
```powershell
docker-compose down
docker-compose up -d --build  ✅ 重新构建
```

**原因：** 配置文件修改需要重新编译打包

### 2. 清理旧数据

如果之前插入的数据已经乱码，需要重新插入：

```powershell
.\执行修复图标.ps1  # 这会清空并重新插入数据
```

### 3. PowerShell编码

PowerShell本身的编码也可能影响显示：

```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8
```

---

## 📖 相关文档

- [MySQL字符集说明](https://dev.mysql.com/doc/refman/8.0/en/charset.html)
- [JDBC连接参数](https://dev.mysql.com/doc/connector-j/8.0/en/connector-j-reference-configuration-properties.html)
- [HikariCP配置](https://github.com/brettwooldridge/HikariCP#configuration-knobs-baby)

---

## 🎊 预期效果

修复后应该看到：

### API返回
```json
{
  "code": 200,
  "data": [
    {
      "id": 60,
      "name": "服装鞋帽",  ✅ 正常中文
      "icon": "👔",
      "children": [
        {
          "id": 65,
          "name": "男装",  ✅ 正常中文
          "icon": "👨"
        }
      ]
    }
  ]
}
```

### 前端显示
- ✅ 所有分类名称正常显示
- ✅ 树形结构完整
- ✅ 新增分类名称正常保存和显示

---

**最后更新：** 2025-11-17 13:55  
**状态：** ✅ 配置已修复，等待重新构建  
**执行命令：** `docker-compose down && docker-compose up -d --build`
