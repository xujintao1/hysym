# 活动报名功能 - 数据库执行说明

## 方法1：使用MySQL Workbench（推荐）

1. 打开 MySQL Workbench
2. 连接到数据库：`mall_member`
3. 打开SQL脚本：`File` → `Open SQL Script` → 选择 `create-activity-signup-tables.sql`
4. 点击 ⚡ 图标执行全部脚本
5. 查看执行结果

## 方法2：使用Navicat

1. 打开 Navicat
2. 连接到 `mall_member` 数据库
3. 点击 `查询` → `新建查询`
4. 复制 `create-activity-signup-tables.sql` 文件内容
5. 粘贴并点击 `运行`

## 方法3：使用命令行（需修改mysql配置）

如果遇到 `unknown variable 'sql_mode'` 错误，需要：

1. 找到MySQL配置文件 `my.ini` (通常在MySQL安装目录)
2. 找到 `[mysql]` 部分
3. 注释掉或删除 `sql_mode=...` 这行
4. 重启MySQL服务
5. 然后执行：
```bash
mysql -u root -p123456 mall_member < create-activity-signup-tables.sql
```

## 方法4：直接复制粘贴执行

1. 打开任意MySQL客户端工具
2. 选择 `mall_member` 数据库
3. 复制以下SQL并执行：

```sql
-- 查看是否已存在表
SHOW TABLES LIKE 'promotions';
SHOW TABLES LIKE 'activity_signup_record';

-- 如果不存在，复制 create-activity-signup-tables.sql 的全部内容执行
```

## 验证执行结果

执行以下SQL验证：

```sql
-- 查看表结构
DESC promotions;
DESC activity_signup_record;

-- 查看测试数据
SELECT * FROM promotions WHERE type = 'signup';

-- 应该看到2条测试活动数据
```

## 常见问题

### Q1: 表已存在怎么办？
A: SQL脚本使用了 `CREATE TABLE IF NOT EXISTS`，不会重复创建。如果需要重建，先删除：
```sql
DROP TABLE IF EXISTS activity_signup_record;
DROP TABLE IF EXISTS promotions;
```

### Q2: 字符集问题
A: 确保数据库和表使用 `utf8mb4` 字符集：
```sql
ALTER TABLE promotions CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE activity_signup_record CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Q3: 测试数据如何修改？
A: 可以直接修改插入的数据，或删除后重新插入：
```sql
DELETE FROM promotions WHERE type = 'signup';
-- 然后重新执行INSERT语句
```
