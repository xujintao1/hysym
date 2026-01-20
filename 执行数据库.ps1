# 执行阶段1数据库脚本
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  执行阶段1数据库脚本" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

$sqlFile = "backend\src\main\resources\sql\phase1-core-tables.sql"
$database = "mall_member"

Write-Host "SQL文件: $sqlFile" -ForegroundColor Yellow
Write-Host "数据库: $database" -ForegroundColor Yellow
Write-Host ""

# 读取SQL文件
$sql = Get-Content $sqlFile -Raw -Encoding UTF8

# 提示输入密码
$password = Read-Host "请输入MySQL root密码" -AsSecureString
$passwordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($password))

Write-Host ""
Write-Host "正在执行SQL脚本..." -ForegroundColor Yellow

try {
    # 使用mysql命令执行
    $sql | mysql -u root -p$passwordPlain $database 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "✅ 数据库脚本执行成功！" -ForegroundColor Green
        Write-Host ""
        Write-Host "已创建的表：" -ForegroundColor Cyan
        Write-Host "  - points_rule (积分规则表)" -ForegroundColor White
        Write-Host "  - navigation (导航管理表)" -ForegroundColor White
        Write-Host "  - navigation_icon (图标库表)" -ForegroundColor White
        Write-Host "  - refund (退款表)" -ForegroundColor White
        Write-Host "  - logistics_company (物流公司表)" -ForegroundColor White
        Write-Host "  - order_logistics (订单物流表)" -ForegroundColor White
        Write-Host ""
        Write-Host "验证数据：" -ForegroundColor Yellow
        Write-Host "mysql -u root -p $database" -ForegroundColor Gray
        Write-Host "SELECT COUNT(*) FROM points_rule;" -ForegroundColor Gray
        Write-Host "SELECT COUNT(*) FROM logistics_company;" -ForegroundColor Gray
        Write-Host "SELECT COUNT(*) FROM navigation;" -ForegroundColor Gray
    } else {
        Write-Host ""
        Write-Host "❌ 执行失败！错误代码: $LASTEXITCODE" -ForegroundColor Red
    }
} catch {
    Write-Host ""
    Write-Host "❌ 执行出错: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "请使用以下方法手动执行：" -ForegroundColor Yellow
    Write-Host "1. 打开 MySQL Workbench" -ForegroundColor White
    Write-Host "2. 打开文件: $sqlFile" -ForegroundColor White
    Write-Host "3. 执行SQL" -ForegroundColor White
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
pause
