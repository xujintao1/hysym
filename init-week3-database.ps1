# 第三周数据库初始化脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第三周数据库初始化" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 数据库配置
$dbHost = "localhost"
$dbPort = "3308"
$dbUser = "root"
$dbPassword = "123456"
$dbName = "mall_member"
$sqlFile = "backend/src/main/resources/db/migration/V1.3__week3_points_sku.sql"

Write-Host "数据库配置:" -ForegroundColor Yellow
Write-Host "  主机: $dbHost" -ForegroundColor Gray
Write-Host "  端口: $dbPort" -ForegroundColor Gray
Write-Host "  数据库: $dbName" -ForegroundColor Gray
Write-Host ""

# 检查SQL文件是否存在
if (-not (Test-Path $sqlFile)) {
    Write-Host "✗ SQL文件不存在: $sqlFile" -ForegroundColor Red
    exit 1
}

Write-Host "执行SQL脚本..." -ForegroundColor Yellow
try {
    mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName < $sqlFile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ 数据库初始化成功" -ForegroundColor Green
        Write-Host ""
        Write-Host "已创建的表:" -ForegroundColor Cyan
        Write-Host "  - points_record (积分记录表)" -ForegroundColor White
        Write-Host "  - points_rule (积分规则表)" -ForegroundColor White
        Write-Host "  - sign_in_record (签到记录表)" -ForegroundColor White
        Write-Host "  - product_sku (商品SKU表)" -ForegroundColor White
        Write-Host "  - sku_attribute (SKU属性表)" -ForegroundColor White
        Write-Host "  - product_spec (商品规格表)" -ForegroundColor White
        Write-Host "  - member_upgrade_rule (会员升级规则表)" -ForegroundColor White
        Write-Host "  - member_upgrade_record (会员升级记录表)" -ForegroundColor White
        Write-Host "  - coupon_template (优惠券模板表)" -ForegroundColor White
        Write-Host ""
        Write-Host "已更新的表:" -ForegroundColor Cyan
        Write-Host "  - user (添加积分相关字段，如果表存在)" -ForegroundColor White
        Write-Host "  注意: order_item和shopping_cart的SKU字段已在第一周创建" -ForegroundColor Gray
        Write-Host ""
        Write-Host "已插入的数据:" -ForegroundColor Cyan
        Write-Host "  - 4条积分规则" -ForegroundColor White
        Write-Host "  - 4条会员升级规则" -ForegroundColor White
        Write-Host "  - 3条优惠券模板" -ForegroundColor White
        Write-Host ""
    } else {
        Write-Host "✗ 数据库初始化失败" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ 执行失败: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "========================================" -ForegroundColor Green
Write-Host "初始化完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "下一步:" -ForegroundColor Yellow
Write-Host "1. 重启后端服务" -ForegroundColor White
Write-Host "2. 开始实现第三周功能" -ForegroundColor White
