# 检查店铺数据
$MYSQL_HOST = "localhost"
$MYSQL_PORT = "3307"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "123456"
$MYSQL_DATABASE = "mall_member"

Write-Host "检查商品ID=20的店铺关联..." -ForegroundColor Cyan

$sql1 = "SELECT id, product_name, shop_id FROM product WHERE id = 20;"
Write-Host "`n商品信息:" -ForegroundColor Yellow
Write-Output $sql1 | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE

Write-Host "`n检查店铺ID=24的数据..." -ForegroundColor Cyan

$sql2 = "SELECT id, shop_name, shop_logo, address FROM shop WHERE id = 24;"
Write-Host "`n店铺信息:" -ForegroundColor Yellow
Write-Output $sql2 | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE

Write-Host "`n所有店铺列表:" -ForegroundColor Yellow
$sql3 = "SELECT id, shop_name FROM shop ORDER BY id;"
Write-Output $sql3 | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE
