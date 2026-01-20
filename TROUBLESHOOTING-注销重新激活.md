# 注销用户重新激活功能排查指南

## 当前问题现象
- 积分记录没有清理
- 会员卡交易记录没有清理
- 看到多条"账号重新激活赠送积分"

## 根本原因
**清理逻辑只在 `user.status == -1` 时触发**，但用户当前 `status = 1`（正常）。

## 排查步骤

### 步骤1：验证后台注销功能

1. 打开后台管理系统，进入"小程序用户"页面
2. 找到用户（id=24）
3. 点击"注销"按钮
4. **立即**在数据库验证status是否为-1：

```sql
SELECT id, nickname, status FROM member_user WHERE id = 24;
-- 应该显示 status = -1
```

**如果status不是-1，说明后台注销功能有问题！**

### 步骤2：检查后台注销是否被其他操作覆盖

可能的问题：
1. 前端传递了完整的row对象，包含status=1
2. 后端更新时使用了整个对象，覆盖了status

### 步骤3：手动测试清理逻辑

如果后台注销有问题，可以手动测试：

```sql
-- 1. 手动设置为已注销
UPDATE member_user SET status = -1 WHERE id = 24;

-- 2. 验证
SELECT status FROM member_user WHERE id = 24;
-- 应该显示 -1

-- 3. 小程序重新登录（触发清理逻辑）

-- 4. 验证清理效果
SELECT COUNT(*) FROM points_record WHERE user_id = 24;
-- 应该只有1条新记录

SELECT id, status FROM member_card WHERE user_id = 24;
-- 应该status=0或没有记录
```

### 步骤4：检查后端日志

清理逻辑执行时会输出日志：

```
检测到已注销用户登录，将重新激活账号: userId=24
已注销用户重新激活成功: userId=24
已注销用户的会员卡已清理: userId=24
已注销用户的积分记录已清理: userId=24
已注销用户的会员卡交易记录已清理: userId=24
```

如果看不到这些日志，说明清理逻辑没有执行。

## 可能的问题点

### 问题1：后台注销传递了错误的数据

前端代码（Member.vue:1341）：
```javascript
const updatedData = { ...row, status: -1 }
```

**检查**：row对象可能包含其他会覆盖status的字段？

### 问题2：MyBatis-Plus更新策略

后端代码使用 `updateById(memberUser)`，默认会更新所有非null字段。

**可能的问题**：如果memberUser对象中status字段未设置或为null，可能不会更新。

### 问题3：数据库触发器或约束

检查member_user表是否有触发器在更新时重置status。

## 建议的修复方案

### 方案1：前端只传递id和status

```javascript
const updatedData = {
  id: row.id,
  status: -1
}
await updateMember(updatedData)
```

### 方案2：后端专门的注销API

```java
@PutMapping("/{id}/cancel")
public Result<Boolean> cancelAccount(@PathVariable Long id) {
    MemberUser user = new MemberUser();
    user.setId(id);
    user.setStatus(-1);
    boolean result = memberUserService.updateById(user);
    return Result.success(result);
}
```

## 立即测试命令

```powershell
# 1. 检查当前状态
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, status FROM member_user WHERE id = 24;"

# 2. 手动注销
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "UPDATE member_user SET status = -1 WHERE id = 24;"

# 3. 验证
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, status FROM member_user WHERE id = 24;"

# 4. 小程序重新登录

# 5. 验证清理效果
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT COUNT(*) as count FROM points_record WHERE user_id = 24;"
```
