# 查看Docker数据库表结构

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Docker数据库表结构检查" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$containerName = "mall-member-mysql"
$dbName = "mall_member"

# 检查容器是否运行
Write-Host "检查Docker容器状态..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=$containerName" --format "{{.Status}}"

if (-not $containerStatus) {
    Write-Host "✗ 容器 $containerName 未运行" -ForegroundColor Red
    Write-Host ""
    Write-Host "请先启动Docker容器:" -ForegroundColor Yellow
    Write-Host "  docker-compose up -d" -ForegroundColor White
    exit 1
}

Write-Host "✓ 容器运行中: $containerStatus" -ForegroundColor Green
Write-Host ""

# 查看所有表
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "数据库表列表" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$tables = docker exec $containerName mysql -uroot -p123456 $dbName -e "SHOW TABLES;" 2>$null

if ($tables) {
    Write-Host $tables
} else {
    Write-Host "✗ 无法获取表列表" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "核心表结构详情" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 定义要检查的表
$coreTables = @(
    "user",
    "shopping_cart",
    "order_item",
    "user_address",
    "orders",
    "payment_record",
    "refund_record",
    "user_coupon",
    "points_record",
    "points_rule",
    "sign_in_record",
    "product_sku",
    "member_upgrade_rule",
    "coupon_template"
)

foreach ($table in $coreTables) {
    Write-Host ""
    Write-Host "--- $table ---" -ForegroundColor Yellow
    
    # 检查表是否存在
    $exists = docker exec $containerName mysql -uroot -p123456 $dbName -e "SHOW TABLES LIKE '$table';" 2>$null
    
    if ($exists -match $table) {
        # 显示表结构
        $structure = docker exec $containerName mysql -uroot -p123456 $dbName -e "DESCRIBE $table;" 2>$null
        Write-Host $structure -ForegroundColor White
        
        # 显示记录数
        $count = docker exec $containerName mysql -uroot -p123456 $dbName -N -e "SELECT COUNT(*) FROM $table;" 2>$null
        Write-Host "记录数: $count" -ForegroundColor Gray
    } else {
        Write-Host "✗ 表不存在" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第三周新增表检查" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$week3Tables = @(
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

foreach ($table in $week3Tables) {
    $exists = docker exec $containerName mysql -uroot -p123456 $dbName -e "SHOW TABLES LIKE '$table';" 2>$null
    
    if ($exists -match $table) {
        Write-Host "  ✓ $table" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $table (不存在)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "user表字段检查" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$userExists = docker exec $containerName mysql -uroot -p123456 $dbName -e "SHOW TABLES LIKE 'user';" 2>$null

if ($userExists -match "user") {
    Write-Host "user表结构:" -ForegroundColor Yellow
    $userStructure = docker exec $containerName mysql -uroot -p123456 $dbName -e "DESCRIBE user;" 2>$null
    Write-Host $userStructure
    
    Write-Host ""
    Write-Host "检查积分相关字段:" -ForegroundColor Yellow
    $fields = @("total_points", "available_points", "last_sign_date", "continuous_sign_days")
    
    foreach ($field in $fields) {
        $fieldExists = docker exec $containerName mysql -uroot -p123456 $dbName -e "SHOW COLUMNS FROM user LIKE '$field';" 2>$null
        
        if ($fieldExists -match $field) {
            Write-Host "  ✓ $field" -ForegroundColor Green
        } else {
            Write-Host "  ✗ $field (不存在)" -ForegroundColor Yellow
        }
    }
} else {
    Write-Host "✗ user表不存在" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "检查完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "提示: 如需查看特定表的详细信息，可以运行:" -ForegroundColor Yellow
Write-Host "  docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e 'DESCRIBE 表名;'" -ForegroundColor White
