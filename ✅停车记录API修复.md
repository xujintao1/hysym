# ✅ 停车记录API修复

## 🐛 问题原因

后端 `/api/parking/records` 接口的 `userId` 参数是必传的，但管理端查询所有停车记录时不应该传这个参数。

**错误信息**：
```
MissingServletRequestParameterException: Required request parameter 'userId' for method parameter type Long is not present
```

## 🔧 修复内容

### 1. 修改 ParkingController.java

**文件**：`backend/src/main/java/com/mallmember/controller/ParkingController.java`

```java
// 修复前
@GetMapping("/records")
public ResponseEntity<Map<String, Object>> getUserParkingRecords(
        @RequestParam Long userId,  // 必传参数
        @RequestParam(required = false) Integer status) {
    // ...
}

// 修复后
@GetMapping("/records")
public ResponseEntity<Map<String, Object>> getUserParkingRecords(
        @RequestParam(required = false) Long userId,  // 改为可选
        @RequestParam(required = false) String plateNumber,  // 新增车牌筛选
        @RequestParam(required = false) Integer status) {
    // ...
    if (userId != null) {
        // 按用户ID查询（小程序端）
        records = parkingService.getUserParkingRecords(userId, status);
    } else {
        // 查询所有记录（管理端）
        records = parkingService.getAllParkingRecords(plateNumber, status);
    }
}
```

### 2. 添加 Service 方法

**文件**：`backend/src/main/java/com/mallmember/service/ParkingService.java`

新增方法：
```java
/**
 * 获取所有停车记录（管理端）
 */
public List<ParkingRecord> getAllParkingRecords(String plateNumber, Integer status) {
    QueryWrapper<ParkingRecord> queryWrapper = new QueryWrapper<>();
    if (plateNumber != null && !plateNumber.isEmpty()) {
        queryWrapper.eq("plate_number", plateNumber);
    }
    if (status != null) {
        queryWrapper.eq("status", status);
    }
    queryWrapper.orderByDesc("created_at");
    return parkingRecordMapper.selectList(queryWrapper);
}
```

## 🚀 应用修复

需要重新构建Docker容器：

```bash
cd d:\商贸城会员系统
docker compose up -d --build
```

## ✅ 修复后效果

### 管理端调用（不传userId）
```
GET /api/parking/records?plateNumber=&page=1&size=20
```
✅ 返回所有停车记录

### 管理端调用（按车牌筛选）
```
GET /api/parking/records?plateNumber=皖C12345&status=0
```
✅ 返回指定车牌的停车记录

### 小程序端调用（传userId）
```
GET /api/parking/records?userId=1&status=0
```
✅ 返回指定用户的停车记录

## 📋 API参数说明

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 否 | 用户ID，小程序端传，管理端不传 |
| plateNumber | String | 否 | 车牌号，用于筛选 |
| status | Integer | 否 | 状态：0-停车中，1-已缴费，2-已出场 |
| page | Integer | 否 | 页码（前端分页用） |
| size | Integer | 否 | 每页数量（前端分页用） |

## 🎯 测试步骤

1. **重新构建Docker**：
   ```bash
   docker compose up -d --build
   ```

2. **刷新管理端页面**

3. **访问停车记录页面**：
   - 停车管理 → 停车记录
   - 应该能正常加载，不再报500错误

---

**修复时间**：2024年11月22日  
**修复状态**：✅ 完成
