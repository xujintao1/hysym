# 快速测试API指南

## ✅ 测试结果（已验证）

从刚才的测试看：
- ✅ 获取积分规则列表 - 成功（返回7条数据）
- ✅ 创建积分规则 - 成功（ID=8）
- ✅ 获取积分统计 - 成功
- ⚠️ 部分测试因编码问题未完成

## 🚀 使用curl测试（推荐）

### 1. 导航管理API

```bash
# 获取导航列表
curl http://localhost:8080/api/navigation/list

# 获取导航详情
curl http://localhost:8080/api/navigation/1

# 创建导航
curl -X POST http://localhost:8080/api/navigation ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"测试导航\",\"icon\":\"/icons/test.svg\",\"type\":\"page\",\"target\":\"/pages/test\",\"sortOrder\":99,\"status\":1}"

# 切换状态
curl -X PUT http://localhost:8080/api/navigation/1/status?status=1
```

### 2. 物流管理API

```bash
# 获取物流公司列表
curl http://localhost:8080/api/logistics/companies

# 查询物流信息
curl http://localhost:8080/api/logistics/track/ORD123456
```

### 3. 积分管理API

```bash
# 获取积分规则列表
curl http://localhost:8080/api/points/rules?current=1&size=10

# 创建积分规则
curl -X POST http://localhost:8080/api/points/rules ^
  -H "Content-Type: application/json" ^
  -d "{\"ruleName\":\"测试规则\",\"ruleType\":\"TEST\",\"points\":100,\"validDays\":365,\"description\":\"测试\",\"status\":1}"

# 获取积分统计
curl http://localhost:8080/api/points/statistics

# 更新积分规则
curl -X PUT http://localhost:8080/api/points/rules/1 ^
  -H "Content-Type: application/json" ^
  -d "{\"ruleName\":\"每日签到\",\"ruleType\":\"SIGN_IN\",\"points\":20,\"validDays\":365,\"description\":\"更新\",\"status\":1}"

# 切换规则状态
curl -X PUT "http://localhost:8080/api/points/rules/1/status?status=0"

# 删除积分规则
curl -X DELETE http://localhost:8080/api/points/rules/8
```

### 4. 退款管理API

```bash
# 获取退款列表
curl "http://localhost:8080/api/refund/list?current=1&size=10"

# 获取退款统计
curl http://localhost:8080/api/refund/statistics

# 审核退款（需要先创建退款数据）
curl -X POST http://localhost:8080/api/refund/1/audit ^
  -H "Content-Type: application/json" ^
  -d "{\"status\":2,\"remark\":\"审核通过\"}"
```

## 🎯 使用Postman测试（推荐）

1. 导入 `API测试集合.http` 到Postman
2. 设置环境变量：`baseUrl = http://localhost:8080`
3. 逐个点击测试即可

## 📊 已验证的接口

| 模块 | 接口 | 状态 |
|------|------|------|
| 积分管理 | GET /api/points/rules | ✅ |
| 积分管理 | POST /api/points/rules | ✅ |
| 积分管理 | GET /api/points/statistics | ✅ |
| 导航管理 | GET /api/navigation/list | ⏳ 待测 |
| 物流管理 | GET /api/logistics/companies | ⏳ 待测 |
| 退款管理 | GET /api/refund/list | ⏳ 待测 |

## 💡 测试建议

1. **使用HTTP文件**：打开 `API测试集合.http`，在VS Code中安装REST Client插件直接测试
2. **使用Postman**：导入API集合，可视化测试
3. **使用curl**：复制上面的命令行测试

## 🎉 测试成功示例

```json
// 获取积分规则列表响应
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],  // 7条积分规则
    "total": 7,
    "size": 10,
    "current": 1
  }
}

// 获取积分统计响应
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "todayGrant": 0,
    "todayConsume": 0,
    "totalPoints": 0
  }
}
```

---

后端服务运行正常！API可以正常访问！🚀
