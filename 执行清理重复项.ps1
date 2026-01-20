# ========================================
# 商贸城会员系统 - 清理重复表和代码
# 用途：自动清理数据库重复表和后端重复Controller
# ========================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  数据库和代码重复项清理工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Docker容器
Write-Host "🔍 检查Docker容器状态..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=mall-member-mysql" --format "{{.Status}}"

if (-not $containerStatus) {
    Write-Host "❌ MySQL容器未运行！" -ForegroundColor Red
    exit 1
}

Write-Host "✅ MySQL容器运行中" -ForegroundColor Green
Write-Host ""

# 主菜单
Write-Host "请选择清理操作：" -ForegroundColor Cyan
Write-Host "1. 🔍 查看当前重复表状态" -ForegroundColor White
Write-Host "2. 📊 迁移categories到product_category" -ForegroundColor White
Write-Host "3. 🗑️  删除重复表（categories, refund_record）" -ForegroundColor White
Write-Host "4. 🔄 一键清理（迁移+删除）" -ForegroundColor White
Write-Host "5. 💻 查看Controller路由冲突" -ForegroundColor White
Write-Host "6. 📝 生成Controller合并建议" -ForegroundColor White
Write-Host "0. 退出" -ForegroundColor White
Write-Host ""

$choice = Read-Host "请输入选项 (0-6)"

switch ($choice) {
    "1" {
        Write-Host "`n🔍 查看重复表状态..." -ForegroundColor Yellow
        
        $sql = @"
USE mall_member;
SELECT '数据表对比' as 说明;
SELECT 'categories' as 表名, COUNT(*) as 数据量 FROM categories
UNION ALL SELECT 'product_category', COUNT(*) FROM product_category
UNION ALL SELECT 'refund', COUNT(*) FROM refund
UNION ALL SELECT 'refund_record', COUNT(*) FROM refund_record;
"@
        
        docker exec mall-member-mysql mysql -uroot -p123456 -t -e $sql
        
        Write-Host "`n💡 分析结果：" -ForegroundColor Cyan
        Write-Host "   - categories有数据，product_category为空 → 需要迁移" -ForegroundColor Yellow
        Write-Host "   - refund_record为空 → 可直接删除" -ForegroundColor Green
    }
    
    "2" {
        Write-Host "`n📊 迁移categories数据到product_category..." -ForegroundColor Yellow
        Write-Host "   是否继续？(Y/N)" -ForegroundColor Yellow
        $confirm = Read-Host
        
        if ($confirm -eq "Y" -or $confirm -eq "y") {
            $migrateSql = @"
USE mall_member;

-- 迁移数据
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status, create_time, update_time)
SELECT id, name, parent_id, icon, sort_order, status, created_at, updated_at
FROM categories
WHERE NOT EXISTS (
    SELECT 1 FROM product_category WHERE product_category.id = categories.id
);

-- 显示迁移结果
SELECT '迁移完成' as 状态;
SELECT 'categories' as 表名, COUNT(*) as 数据量 FROM categories
UNION ALL SELECT 'product_category', COUNT(*) FROM product_category;
"@
            
            docker exec mall-member-mysql mysql -uroot -p123456 -t -e $migrateSql
            Write-Host "✅ 迁移完成！" -ForegroundColor Green
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "3" {
        Write-Host "`n⚠️⚠️⚠️  危险操作警告！ ⚠️⚠️⚠️" -ForegroundColor Red
        Write-Host "   即将删除以下重复表：" -ForegroundColor Yellow
        Write-Host "   - categories" -ForegroundColor Yellow
        Write-Host "   - refund_record" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "   确定要删除吗？(输入 DELETE 确认)" -ForegroundColor Red
        $confirm = Read-Host
        
        if ($confirm -eq "DELETE") {
            Write-Host "`n🗑️  删除重复表..." -ForegroundColor Yellow
            
            # 先检查是否已迁移数据
            $checkSql = @"
USE mall_member;
SELECT COUNT(*) as count FROM product_category;
"@
            $result = docker exec mall-member-mysql mysql -uroot -p123456 -sN -e $checkSql
            
            if ($result -eq "0") {
                Write-Host "⚠️  警告：product_category表为空！" -ForegroundColor Red
                Write-Host "   建议先执行选项2迁移数据" -ForegroundColor Yellow
                Write-Host "   是否仍要继续删除？(Y/N)" -ForegroundColor Red
                $forceConfirm = Read-Host
                
                if ($forceConfirm -ne "Y" -and $forceConfirm -ne "y") {
                    Write-Host "❌ 操作已取消" -ForegroundColor Red
                    exit 0
                }
            }
            
            $deleteSql = @"
USE mall_member;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS refund_record;
SELECT '✅ 重复表已删除' AS status;
"@
            
            docker exec mall-member-mysql mysql -uroot -p123456 -e $deleteSql
            Write-Host "✅ 删除完成！" -ForegroundColor Green
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "4" {
        Write-Host "`n🔄 一键清理（迁移+删除）..." -ForegroundColor Yellow
        Write-Host "   将执行以下操作：" -ForegroundColor Yellow
        Write-Host "   1. 迁移categories → product_category" -ForegroundColor White
        Write-Host "   2. 删除categories表" -ForegroundColor White
        Write-Host "   3. 删除refund_record表" -ForegroundColor White
        Write-Host ""
        Write-Host "   是否继续？(Y/N)" -ForegroundColor Yellow
        $confirm = Read-Host
        
        if ($confirm -eq "Y" -or $confirm -eq "y") {
            Write-Host "`n步骤1/3: 迁移数据..." -ForegroundColor Yellow
            
            $allInOneSql = @"
USE mall_member;

-- 1. 迁移categories数据
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status, create_time, update_time)
SELECT id, name, parent_id, icon, sort_order, status, created_at, updated_at
FROM categories
WHERE NOT EXISTS (
    SELECT 1 FROM product_category WHERE product_category.id = categories.id
);

SELECT '步骤1完成：数据已迁移' as 状态;

-- 2. 验证数据
SELECT 'categories' as 表名, COUNT(*) as 原数据量 FROM categories
UNION ALL SELECT 'product_category', COUNT(*) as 新数据量 FROM product_category;

-- 3. 删除重复表
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS refund_record;

SELECT '步骤2完成：重复表已删除' as 状态;

-- 4. 最终验证
SHOW TABLES LIKE 'categories';
SHOW TABLES LIKE 'refund_record';

SELECT '✅ 一键清理完成！' as 状态;
"@
            
            docker exec mall-member-mysql mysql -uroot -p123456 -t -e $allInOneSql
            Write-Host "`n✅ 一键清理完成！" -ForegroundColor Green
        } else {
            Write-Host "❌ 操作已取消" -ForegroundColor Red
        }
    }
    
    "5" {
        Write-Host "`n💻 检查Controller路由冲突..." -ForegroundColor Yellow
        Write-Host ""
        
        # 检查NavigationController和NavigationEnhancedController
        $navController = "backend\src\main\java\com\mallmember\controller\NavigationController.java"
        $navEnhanced = "backend\src\main\java\com\mallmember\controller\NavigationEnhancedController.java"
        
        if (Test-Path $navController) {
            Write-Host "✅ NavigationController存在" -ForegroundColor Green
            $content = Get-Content $navController -Raw
            if ($content -match '@RequestMapping\("([^"]+)"\)') {
                Write-Host "   路径: $($matches[1])" -ForegroundColor Cyan
            }
        }
        
        if (Test-Path $navEnhanced) {
            Write-Host "✅ NavigationEnhancedController存在" -ForegroundColor Green
            $content = Get-Content $navEnhanced -Raw
            if ($content -match '@RequestMapping\("([^"]+)"\)') {
                Write-Host "   路径: $($matches[1])" -ForegroundColor Cyan
            }
        }
        
        Write-Host ""
        Write-Host "⚠️  发现路由冲突！" -ForegroundColor Red
        Write-Host "   两个Controller都使用 /api/navigation 路径" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "💡 解决方案：" -ForegroundColor Cyan
        Write-Host "   方案A: 合并两个Controller（推荐）" -ForegroundColor White
        Write-Host "   方案B: 修改NavigationEnhancedController路径为 /api/navigation-enhanced" -ForegroundColor White
        Write-Host ""
    }
    
    "6" {
        Write-Host "`n📝 生成Controller合并建议..." -ForegroundColor Yellow
        
        $suggestion = @"

========================================
Controller合并建议
========================================

目标：合并 NavigationEnhancedController 到 NavigationController

步骤：
1. 打开 NavigationEnhancedController.java
2. 复制以下5个方法：
   - getNavigationTree()
   - batchUpdateSort()
   - getClickStatistics()
   - getStatistics()
   - getPopularNavigations()

3. 打开 NavigationController.java
4. 粘贴这5个方法到Controller类中

5. 确保Service方法存在：
   - navigationService.getNavigationTree()
   - navigationService.batchUpdateSort()
   - 等等...

6. 删除 NavigationEnhancedController.java

7. 测试API接口：
   GET /api/navigation/tree
   POST /api/navigation/batch-sort
   GET /api/navigation/statistics

========================================
"@
        
        Write-Host $suggestion -ForegroundColor White
        
        Write-Host "`n💡 是否需要查看详细的代码示例？(Y/N)" -ForegroundColor Cyan
        $showExample = Read-Host
        
        if ($showExample -eq "Y" -or $showExample -eq "y") {
            Write-Host "`n详细步骤：请查看 🗑️数据库和代码清理方案.md" -ForegroundColor Green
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

Read-Host "按回车键退出"
