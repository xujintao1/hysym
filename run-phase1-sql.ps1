# 执行阶段1数据库脚本
# 使用方法: .\run-phase1-sql.ps1

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  执行阶段1核心P0功能数据库脚本" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# 数据库配置
$DB_HOST = "localhost"
$DB_PORT = "3306"
$DB_NAME = "mall_member"
$DB_USER = "root"
$SQL_FILE = "backend\src\main\resources\sql\phase1-core-tables.sql"

# 检查SQL文件是否存在
if (-not (Test-Path $SQL_FILE)) {
    Write-Host "错误: SQL文件不存在: $SQL_FILE" -ForegroundColor Red
    exit 1
}

Write-Host "数据库: $DB_NAME" -ForegroundColor Green
Write-Host "SQL文件: $SQL_FILE" -ForegroundColor Green
Write-Host ""

# 提示输入密码
$DB_PASS = Read-Host "请输入MySQL root密码" -AsSecureString
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($DB_PASS)
$PlainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host ""
Write-Host "开始执行SQL脚本..." -ForegroundColor Yellow

# 执行SQL脚本
$mysqlCmd = "mysql -h $DB_HOST -P $DB_PORT -u $DB_USER -p$PlainPassword $DB_NAME < $SQL_FILE"

try {
    # 使用cmd执行，因为PowerShell的重定向有问题
    cmd /c "mysql -h $DB_HOST -P $DB_PORT -u $DB_USER -p$PlainPassword $DB_NAME < $SQL_FILE 2>&1"
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "✅ SQL脚本执行成功！" -ForegroundColor Green
        Write-Host ""
        Write-Host "已创建的表：" -ForegroundColor Cyan
        Write-Host "  ✅ points_rule - 积分规则表" -ForegroundColor White
        Write-Host "  ✅ navigation - 导航管理表" -ForegroundColor White
        Write-Host "  ✅ navigation_icon - 图标库表" -ForegroundColor White
        Write-Host "  ✅ refund - 退款表" -ForegroundColor White
        Write-Host "  ✅ logistics_company - 物流公司表" -ForegroundColor White
        Write-Host "  ✅ order_logistics - 订单物流表" -ForegroundColor White
        Write-Host ""
        Write-Host "初始化数据：" -ForegroundColor Cyan
        Write-Host "  ✅ 10家物流公司" -ForegroundColor White
        Write-Host "  ✅ 7条积分规则" -ForegroundColor White
        Write-Host "  ✅ 10个导航项" -ForegroundColor White
    } else {
        Write-Host ""
        Write-Host "❌ SQL脚本执行失败！错误码: $LASTEXITCODE" -ForegroundColor Red
        Write-Host "请检查：" -ForegroundColor Yellow
        Write-Host "  1. MySQL服务是否运行" -ForegroundColor White
        Write-Host "  2. 数据库 mall_member 是否存在" -ForegroundColor White
        Write-Host "  3. 用户名和密码是否正确" -ForegroundColor White
    }
} catch {
    Write-Host ""
    Write-Host "❌ 执行出错: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
