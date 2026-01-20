# 第二周数据库初始化脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第二周数据库初始化" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 数据库配置
$dbHost = "localhost"
$dbPort = "3308"
$dbUser = "root"
$dbPassword = "123456"
$dbName = "mall_member"
$sqlFile = "backend/src/main/resources/db/migration/V1.2__week2_order_payment.sql"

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
        Write-Host "  - payment_record (支付记录表)" -ForegroundColor White
        Write-Host "  - refund_record (退款记录表)" -ForegroundColor White
        Write-Host "  - user_coupon (用户优惠券表)" -ForegroundColor White
        Write-Host "  - order_log (订单日志表)" -ForegroundColor White
        Write-Host ""
        Write-Host "已更新的表:" -ForegroundColor Cyan
        Write-Host "  - orders (添加支付相关字段)" -ForegroundColor White
        Write-Host "  - coupon (添加统计字段)" -ForegroundColor White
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
