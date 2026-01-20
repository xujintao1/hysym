# 插入优惠券测试数据
Write-Host "正在插入优惠券测试数据..." -ForegroundColor Green

$sql = Get-Content "database/insert-coupon-test-data.sql" -Raw -Encoding UTF8
$sql | docker exec -i mall-member-mysql mysql -uroot -p123456 -P3308

Write-Host "✅ 数据插入完成！" -ForegroundColor Green
