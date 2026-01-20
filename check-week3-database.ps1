# 第三周数据库状态检查脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第三周数据库状态检查" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$dbHost = "localhost"
$dbPort = "3308"
$dbUser = "root"
$dbPassword = "123456"
$dbName = "mall_member"

Write-Host "检查数据库连接..." -ForegroundColor Yellow

# 检查必需的表
$requiredTables = @(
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

Write-Host ""
Write-Host "检查第三周新增表..." -ForegroundColor Cyan

foreach ($table in $requiredTables) {
    $query = "SELECT COUNT(*) as count FROM information_schema.tables WHERE table_schema='$dbName' AND table_name='$table'"
    $result = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword -N -e $query
    
    if ($result -eq "1") {
        Write-Host "  ✓ $table" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $table (不存在)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "检查user表的积分字段..." -ForegroundColor Cyan

$userFields = @("total_points", "available_points", "last_sign_date", "continuous_sign_days")

foreach ($field in $userFields) {
    $query = "SELECT COUNT(*) as count FROM information_schema.columns WHERE table_schema='$dbName' AND table_name='user' AND column_name='$field'"
    $result = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword -N -e $query
    
    if ($result -eq "1") {
        Write-Host "  ✓ user.$field" -ForegroundColor Green
    } else {
        Write-Host "  ✗ user.$field (不存在)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "检查数据..." -ForegroundColor Cyan

# 检查积分规则
$query = "SELECT COUNT(*) FROM points_rule"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query
Write-Host "  积分规则: $count 条" -ForegroundColor White

# 检查会员升级规则
$query = "SELECT COUNT(*) FROM member_upgrade_rule"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query
Write-Host "  会员升级规则: $count 条" -ForegroundColor White

# 检查优惠券模板
$query = "SELECT COUNT(*) FROM coupon_template"
$count = mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName -N -e $query
Write-Host "  优惠券模板: $count 条" -ForegroundColor White

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "检查完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
