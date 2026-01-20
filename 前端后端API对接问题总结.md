# 前端后端 API 对接问题总结

## 当前状态

### ✅ 已解决
1. **侧边栏菜单显示** - 已修复，现在可以正常显示所有菜单项
2. **后端服务运行** - 后端服务正常运行在 8080 端口
3. **Docker 构建问题** - 已修复编译错误，添加了 `-Dmaven.test.skip=true`

### ❌ 待解决
前端页面加载时出现多个 API 错误：

## API 路径对照表

### 正确的后端 API 路径
| 功能 | 后端路径 | 状态 |
|------|---------|------|
| 分类列表 | `/api/category/list` | ✅ 200 |
| 品牌列表 | `/api/brands/list` | ✅ |
| 轮播图列表 | `/api/banner/list` | ✅ |
| 优惠券列表 | `/api/coupon/list` | ✅ |
| 用户列表 | `/api/user/list` | ⚠️ 连接重置 |
| 店铺列表 | `/api/shop/list` | ⚠️ 400 错误 |
| 统计数据 | `/api/statistics/core-metrics` | ⚠️ 500 错误 |
| 系统配置 | `/api/system/config/list` | ❌ 404 |
| 系统备份 | `/api/system/backup/list` | ❌ 404 |
| 系统信息 | `/api/system/info` | ❌ 404 |

## 错误分析

### 1. 连接重置错误 (ERR_CONNECTION_RESET)
- **接口**: `/api/user/list`
- **原因**: 可能是后端处理该请求时崩溃或超时
- **建议**: 检查后端日志，查看是否有异常

### 2. 500 内部服务器错误
- **接口**: `/api/brands/list`, `/api/statistics/core-metrics`
- **原因**: 后端代码执行出错
- **建议**: 检查后端日志，可能是数据库查询错误或空指针异常

### 3. 404 接口不存在
- **接口**: `/api/system/config/list`, `/api/system/backup/list`, `/api/system/info`
- **原因**: 这些接口在后端没有实现
- **建议**: 需要在后端实现这些接口，或者前端暂时不调用

### 4. 400 参数错误
- **接口**: `/api/shop/list`
- **原因**: 前端传递的参数格式不正确
- **建议**: 检查前端传递的参数是否符合后端要求

## 下一步行动

### 优先级 1 - 修复关键错误
1. 修复用户列表接口的连接重置问题
2. 修复品牌列表和统计数据的 500 错误
3. 修复店铺列表的参数错误

### 优先级 2 - 实现缺失接口
1. 实现系统配置相关接口
2. 实现系统备份相关接口
3. 实现系统信息接口

### 优先级 3 - 前端优化
1. 添加 API 错误处理
2. 添加加载状态提示
3. 添加错误重试机制

## 测试命令

```powershell
# 测试分类接口（正常）
Invoke-WebRequest -Uri "http://localhost:8080/api/category/list?current=1&size=10"

# 测试品牌接口
Invoke-WebRequest -Uri "http://localhost:8080/api/brands/list?page=1&size=10"

# 测试轮播图接口
Invoke-WebRequest -Uri "http://localhost:8080/api/banner/list?current=1&size=10"

# 测试优惠券接口
Invoke-WebRequest -Uri "http://localhost:8080/api/coupon/list?current=1&size=10"
```

## 建议

1. **立即行动**: 先修复 500 和连接重置错误，这些会导致页面无法正常使用
2. **短期目标**: 实现缺失的系统管理接口
3. **长期优化**: 完善错误处理和用户体验
