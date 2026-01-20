# 检查数据库表结构脚本

Write-Host "=== 检查数据库表结构 ===" -ForegroundColor Yellow

# 获取所有表
$tables = docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SHOW TABLES;" 2>$null

Write-Host "数据库中的表：" -ForegroundColor Cyan
$tables

Write-Host "`n=== 检查关键表结构 ===" -ForegroundColor Yellow

# 检查banner表
Write-Host "`n--- banner表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE banner;" 2>$null

# 检查brand表
Write-Host "`n--- brand表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE brand;" 2>$null

# 检查product表
Write-Host "`n--- product表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE product;" 2>$null

# 检查product_category表
Write-Host "`n--- product_category表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE product_category;" 2>$null

# 检查member_user表
Write-Host "`n--- member_user表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE member_user;" 2>$null

# 检查order表（不是orders）
Write-Host "`n--- order表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE \`order\`;" 2>$null

# 检查order_item表
Write-Host "`n--- order_item表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE order_item;" 2>$null

# 检查coupon表
Write-Host "`n--- coupon表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE coupon;" 2>$null

# 检查user_coupon表
Write-Host "`n--- user_coupon表结构 ---" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE user_coupon;" 2>$null

Write-Host "`n=== 检查完成 ===" -ForegroundColor Green
