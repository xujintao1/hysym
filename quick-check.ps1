# 快速检查脚本 - 验证数据库和API状态

Write-Host "=== 检查数据库数据 ===" -ForegroundColor Yellow

# 检查数据库表数据量
$dbCheck = @"
USE mall_member;
SELECT 
    'banner' as table_name, COUNT(*) as count FROM banner
UNION ALL
SELECT 
    'product' as table_name, COUNT(*) as count FROM product
UNION ALL
SELECT 
    'user' as table_name, COUNT(*) as count FROM user
UNION ALL
SELECT 
    'orders' as table_name, COUNT(*) as count FROM orders;
"@

$dbCheck | docker exec -i mall-member-mysql mysql -uroot -p123456 2>$null

Write-Host "`n=== 测试核心API ===" -ForegroundColor Yellow

# 测试基础API
try {
    Write-Host "测试轮播广告API..." -NoNewline
    $banner = Invoke-RestMethod -Uri "http://localhost:8080/api/banner/list?current=1&size=2" -TimeoutSec 5
    Write-Host " ✓ 成功 ($($banner.data.records.Count)条数据)" -ForegroundColor Green
} catch {
    Write-Host " ✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    Write-Host "测试商品API..." -NoNewline
    $product = Invoke-RestMethod -Uri "http://localhost:8080/api/product/list?current=1&size=2" -TimeoutSec 5
    Write-Host " ✓ 成功 ($($product.data.records.Count)条数据)" -ForegroundColor Green
} catch {
    Write-Host " ✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    Write-Host "测试小程序API..." -NoNewline
    $miniprogram = Invoke-RestMethod -Uri "http://localhost:8080/api/miniprogram/config" -TimeoutSec 5
    Write-Host " ✓ 成功" -ForegroundColor Green
} catch {
    Write-Host " ✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== 检查完成 ===" -ForegroundColor Green
