# 第一周数据库初始化脚本
# 功能: 自动执行数据库迁移脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第一周数据库初始化" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 配置
$DB_HOST = "localhost"
$DB_PORT = "3306"
$DB_NAME = "mall_member"
$DB_USER = "root"
$SQL_FILE = "backend/src/main/resources/db/migration/V1.1__week1_core_features.sql"

# 检查SQL文件是否存在
if (-not (Test-Path $SQL_FILE)) {
    Write-Host "错误: SQL文件不存在: $SQL_FILE" -ForegroundColor Red
    exit 1
}

Write-Host "1. 检查MySQL连接..." -ForegroundColor Yellow

# 提示输入密码
$DB_PASSWORD = Read-Host "请输入MySQL密码" -AsSecureString
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($DB_PASSWORD)
$PlainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host ""
Write-Host "2. 执行数据库脚本..." -ForegroundColor Yellow

# 执行SQL脚本
$mysqlCmd = "mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$PlainPassword $DB_NAME"

try {
    Get-Content $SQL_FILE | & mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$PlainPassword $DB_NAME
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ 数据库脚本执行成功!" -ForegroundColor Green
    } else {
        Write-Host "✗ 数据库脚本执行失败!" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ 执行出错: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "3. 验证表创建..." -ForegroundColor Yellow

# 验证表是否创建成功
$tables = @("shopping_cart", "user_address", "user_auth", "login_log", "order_item")

foreach ($table in $tables) {
    $checkCmd = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DB_NAME' AND table_name='$table'"
    $result = $checkCmd | & mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$PlainPassword -N
    
    if ($result -eq "1") {
        Write-Host "  ✓ $table" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $table (未找到)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "初始化完成!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步:" -ForegroundColor Yellow
Write-Host "1. 添加Maven依赖到 pom.xml" -ForegroundColor White
Write-Host "2. 配置 application.yml" -ForegroundColor White
Write-Host "3. 实现Service和Controller层" -ForegroundColor White
Write-Host ""
Write-Host "查看详细指南: 第一周实施指南-完整版.md" -ForegroundColor Cyan
