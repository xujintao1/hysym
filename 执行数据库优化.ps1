# ========================================
# 商贸城会员系统 - 数据库优化执行脚本
# 用途：自动执行数据库优化和迁移
# ========================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  商贸城会员系统 - 数据库优化工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Docker容器是否运行
Write-Host "🔍 检查Docker容器状态..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=mall-member-mysql" --format "{{.Status}}"

if (-not $containerStatus) {
    Write-Host "❌ MySQL容器未运行！请先启动Docker容器。" -ForegroundColor Red
    Write-Host "   执行: docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

Write-Host "✅ MySQL容器运行中: $containerStatus" -ForegroundColor Green
Write-Host ""

# 选择操作
Write-Host "请选择要执行的操作：" -ForegroundColor Cyan
Write-Host "1. 🔍 查看重复表统计" -ForegroundColor White
Write-Host "2. 💾 仅备份数据（不迁移）" -ForegroundColor White
Write-Host "3. 🔄 执行数据迁移（包含备份）" -ForegroundColor White
Write-Host "4. 📊 验证迁移结果" -ForegroundColor White
Write-Host "5. 🗑️  删除重复表（谨慎！）" -ForegroundColor White
Write-Host "6. ⚠️  回滚到迁移前状态" -ForegroundColor White
Write-Host "0. 退出" -ForegroundColor White
Write-Host ""

$choice = Read-Host "请输入选项 (0-6)"

switch ($choice) {
    "1" {
        Write-Host "`n🔍 查看重复表统计..." -ForegroundColor Yellow
        
        $sql = @"
USE mall_member;
SELECT '购物车' as 功能模块, 'cart' as 旧表, 'shopping_cart' as 新表, 
       (SELECT COUNT(*) FROM cart) as 旧表数据量,
       (SELECT COUNT(*) FROM shopping_cart) as 新表数据量
UNION ALL
SELECT '积分记录' as 功能模块, 'points_records' as 旧表, 'points_record' as 新表,
       (SELECT COUNT(*) FROM points_records) as 旧表数据量,
       (SELECT COUNT(*) FROM points_record) as 新表数据量
UNION ALL
SELECT '用户地址' as 功能模块, 'user_addresses' as 旧表, 'user_address' as 新表,
       (SELECT COUNT(*) FROM user_addresses) as 旧表数据量,
       (SELECT COUNT(*) FROM user_address) as 新表数据量;
"@
        
        docker exec mall-member-mysql mysql -uroot -p123456 -e $sql
    }
    
    "2" {
        Write-Host "`n💾 开始备份数据..." -ForegroundColor Yellow
        
        $backupSql = @"
USE mall_member;
CREATE TABLE IF NOT EXISTS cart_backup AS SELECT * FROM cart;
CREATE TABLE IF NOT EXISTS points_records_backup AS SELECT * FROM points_records;
CREATE TABLE IF NOT EXISTS user_addresses_backup AS SELECT * FROM user_addresses;
SELECT '✅ 数据备份完成' AS status;
"@
        
        docker exec mall-member-mysql mysql -uroot -p123456 -e $backupSql
        Write-Host "✅ 备份完成！" -ForegroundColor Green
    }
    
    "3" {
        Write-Host "`n⚠️  警告：即将执行数据迁移！" -ForegroundColor Red
        Write-Host "   这将把旧表数据迁移到新表中" -ForegroundColor Yellow
        Write-Host "   是否继续？(Y/N)" -ForegroundColor Yellow
        $confirm = Read-Host
        
        if ($confirm -eq "Y" -or $confirm -eq "y") {
            Write-Host "`n🔄 执行数据迁移脚本..." -ForegroundColor Yellow
            
            # 检查SQL文件是否存在
            if (-not (Test-Path "数据库优化脚本.sql")) {
                Write-Host "❌ 找不到 数据库优化脚本.sql 文件！" -ForegroundColor Red
                return
            }
            
            # PowerShell方式执行迁移脚本
            Write-Host "   正在读取SQL文件..." -ForegroundColor Yellow
            $sqlContent = Get-Content "数据库优化脚本.sql" -Raw -Encoding UTF8
            
            Write-Host "   正在执行迁移..." -ForegroundColor Yellow
            $sqlContent | docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member
            
            Write-Host "`n✅ 迁移脚本执行完成！" -ForegroundColor Green
            Write-Host "   请查看上面的输出，验证数据量是否一致" -ForegroundColor Yellow
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "4" {
        Write-Host "`n📊 验证迁移结果..." -ForegroundColor Yellow
        
        $verifySql = @"
USE mall_member;

-- 购物车数据验证
SELECT '购物车数据' as 表名,
    (SELECT COUNT(*) FROM cart) as 原始数据量,
    (SELECT COUNT(*) FROM shopping_cart) as 迁移后数据量,
    (SELECT COUNT(*) FROM cart_backup) as 备份数据量;

-- 积分记录验证
SELECT '积分记录' as 表名,
    (SELECT COUNT(*) FROM points_records) as 原始数据量,
    (SELECT COUNT(*) FROM points_record) as 迁移后数据量,
    (SELECT COUNT(*) FROM points_records_backup) as 备份数据量;

-- 地址数据验证
SELECT '用户地址' as 表名,
    (SELECT COUNT(*) FROM user_addresses) as 原始数据量,
    (SELECT COUNT(*) FROM user_address) as 迁移后数据量,
    (SELECT COUNT(*) FROM user_addresses_backup) as 备份数据量;
"@
        
        docker exec mall-member-mysql mysql -uroot -p123456 -t -e $verifySql
        
        Write-Host "`n💡 提示：" -ForegroundColor Cyan
        Write-Host "   - 如果'迁移后数据量' >= '原始数据量'，说明迁移成功" -ForegroundColor White
        Write-Host "   - 如果数据量不一致，请检查日志或执行回滚" -ForegroundColor White
    }
    
    "5" {
        Write-Host "`n⚠️⚠️⚠️  危险操作警告！ ⚠️⚠️⚠️" -ForegroundColor Red
        Write-Host "   即将删除以下重复表：" -ForegroundColor Yellow
        Write-Host "   - cart" -ForegroundColor Yellow
        Write-Host "   - points_records" -ForegroundColor Yellow
        Write-Host "   - user_addresses" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "   确定要删除吗？(输入 DELETE 确认)" -ForegroundColor Red
        $confirm = Read-Host
        
        if ($confirm -eq "DELETE") {
            Write-Host "`n🗑️  删除重复表..." -ForegroundColor Yellow
            
            $deleteSql = @"
USE mall_member;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS points_records;
DROP TABLE IF EXISTS user_addresses;
SELECT '✅ 重复表已删除' AS status;
"@
            
            docker exec mall-member-mysql mysql -uroot -p123456 -e $deleteSql
            Write-Host "✅ 删除完成！" -ForegroundColor Green
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "6" {
        Write-Host "`n⚠️  警告：即将回滚数据！" -ForegroundColor Red
        Write-Host "   这将使用备份表恢复数据" -ForegroundColor Yellow
        Write-Host "   是否继续？(Y/N)" -ForegroundColor Yellow
        $confirm = Read-Host
        
        if ($confirm -eq "Y" -or $confirm -eq "y") {
            Write-Host "`n⏪ 执行回滚..." -ForegroundColor Yellow
            
            $rollbackSql = @"
USE mall_member;

-- 检查备份表是否存在
SELECT COUNT(*) INTO @backup_exists FROM information_schema.tables 
WHERE table_schema = 'mall_member' AND table_name = 'cart_backup';

-- 恢复 cart
DROP TABLE IF EXISTS cart;
CREATE TABLE cart AS SELECT * FROM cart_backup;

-- 恢复 points_records  
DROP TABLE IF EXISTS points_records;
CREATE TABLE points_records AS SELECT * FROM points_records_backup;

-- 恢复 user_addresses
DROP TABLE IF EXISTS user_addresses;
CREATE TABLE user_addresses AS SELECT * FROM user_addresses_backup;

SELECT '✅ 数据已回滚到迁移前状态' AS status;
"@
            
            docker exec mall-member-mysql mysql -uroot -p123456 -e $rollbackSql
            Write-Host "✅ 回滚完成！" -ForegroundColor Green
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "0" {
        Write-Host "`n👋 退出工具" -ForegroundColor Cyan
        exit 0
    }
    
    default {
        Write-Host "`n❌ 无效的选项！" -ForegroundColor Red
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "操作完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "💡 建议：" -ForegroundColor Cyan
Write-Host "   1. 先执行选项1查看重复表统计" -ForegroundColor White
Write-Host "   2. 执行选项3进行数据迁移" -ForegroundColor White
Write-Host "   3. 执行选项4验证迁移结果" -ForegroundColor White
Write-Host "   4. 测试应用功能是否正常" -ForegroundColor White
Write-Host "   5. 确认无问题后执行选项5删除重复表" -ForegroundColor White
Write-Host ""

# 暂停，等待用户查看结果
Read-Host "按回车键退出"
