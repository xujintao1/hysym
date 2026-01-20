# 检查Docker数据库中的停车相关表

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "检查Docker数据库中的停车表" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

# 检查Docker容器是否运行
Write-Host "1. 检查Docker容器状态..." -ForegroundColor Yellow
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | Select-String "mysql|mall"

Write-Host ""
Write-Host "2. 查询停车相关的表..." -ForegroundColor Yellow

# 查询所有表
docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES;" 2>$null | Select-String "parking|car_plate"

Write-Host ""
Write-Host "3. 查询详细表信息..." -ForegroundColor Yellow

# 查询parking开头的表
docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'parking%';" 2>$null

# 查询user_car_plate表
docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'user_car%';" 2>$null

Write-Host ""
Write-Host "4. 如果表存在，显示表结构..." -ForegroundColor Yellow

# 检查parking_lot表
$parkingLotExists = docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'parking_lot';" 2>$null
if ($parkingLotExists -match "parking_lot") {
    Write-Host "✓ parking_lot 表存在" -ForegroundColor Green
    docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "DESCRIBE parking_lot;" 2>$null
} else {
    Write-Host "✗ parking_lot 表不存在" -ForegroundColor Red
}

Write-Host ""

# 检查parking_record表
$parkingRecordExists = docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'parking_record';" 2>$null
if ($parkingRecordExists -match "parking_record") {
    Write-Host "✓ parking_record 表存在" -ForegroundColor Green
    docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "DESCRIBE parking_record;" 2>$null
} else {
    Write-Host "✗ parking_record 表不存在" -ForegroundColor Red
}

Write-Host ""

# 检查user_car_plate表
$userCarPlateExists = docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'user_car_plate';" 2>$null
if ($userCarPlateExists -match "user_car_plate") {
    Write-Host "✓ user_car_plate 表存在" -ForegroundColor Green
    docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "DESCRIBE user_car_plate;" 2>$null
} else {
    Write-Host "✗ user_car_plate 表不存在" -ForegroundColor Red
}

Write-Host ""
Write-Host "5. 统计所有停车相关表..." -ForegroundColor Yellow
$allParkingTables = docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE 'parking%';" 2>$null
$carPlateTables = docker exec mall-mysql mysql -uroot -proot123456 mallmember -e "SHOW TABLES LIKE '%car_plate%';" 2>$null

$tableCount = 0
if ($allParkingTables) { $tableCount += ($allParkingTables -split "`n").Count - 1 }
if ($carPlateTables) { $tableCount += ($carPlateTables -split "`n").Count - 1 }

Write-Host "找到 $tableCount 个停车相关的表" -ForegroundColor Cyan

Write-Host ""
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "检查完成" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
