# 第三周数据库快速修复脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第三周数据库快速修复" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$dbHost = "localhost"
$dbPort = "3308"
$dbUser = "root"
$dbPassword = "123456"
$dbName = "mall_member"

Write-Host "步骤1: 检查user表是否存在..." -ForegroundColor Yellow
$query = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$dbName' AND table_name='user'"
$result = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword -N -e $query

if ($result -eq "1") {
    Write-Host "  ✓ user表存在" -ForegroundColor Green
    
    Write-Host ""
    Write-Host "步骤2: 添加积分字段..." -ForegroundColor Yellow
    mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName < fix-user-points-fields.sql
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ 积分字段添加成功" -ForegroundColor Green
    } else {
        Write-Host "  ✗ 积分字段添加失败" -ForegroundColor Red
    }
} else {
    Write-Host "  ⚠ user表不存在，跳过字段添加" -ForegroundColor Yellow
    Write-Host "  提示: 请先运行基础schema创建user表" -ForegroundColor Gray
}

Write-Host ""
Write-Host "步骤3: 验证第三周表..." -ForegroundColor Yellow

$tables = @(
    "points_record",
    "points_rule", 
    "sign_in_record",
    "product_sku",
    "sku_attribute",
    "product_spec",
    "member_upgrade_rule",
    "member_upgrade_record",
    "coupon_template"
)

$allExists = $true
foreach ($table in $tables) {
    $query = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$dbName' AND table_name='$table'"
    $result = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword -N -e $query
    
    if ($result -eq "1") {
        Write-Host "  ✓ $table" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $table (缺失)" -ForegroundColor Red
        $allExists = $false
    }
}

if (-not $allExists) {
    Write-Host ""
    Write-Host "⚠ 部分表缺失，建议重新运行初始化脚本:" -ForegroundColor Yellow
    Write-Host "  .\init-week3-database.ps1" -ForegroundColor White
}

Write-Host ""
Write-Host "步骤4: 检查数据..." -ForegroundColor Yellow

$query = "SELECT COUNT(*) FROM points_rule"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query 2>$null
if ($count) {
    Write-Host "  ✓ 积分规则: $count 条" -ForegroundColor Green
}

$query = "SELECT COUNT(*) FROM member_upgrade_rule"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query 2>$null
if ($count) {
    Write-Host "  ✓ 会员升级规则: $count 条" -ForegroundColor Green
}

$query = "SELECT COUNT(*) FROM coupon_template"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query 2>$null
if ($count) {
    Write-Host "  ✓ 优惠券模板: $count 条" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "修复完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "建议运行完整检查:" -ForegroundColor Yellow
Write-Host "  .\check-week3-database.ps1" -ForegroundColor White
