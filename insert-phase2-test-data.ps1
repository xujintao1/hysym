# ============================================
# 第二阶段测试数据插入脚本
# ============================================

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "插入第二阶段测试数据" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 检查Docker容器是否运行
Write-Host "`n检查MySQL容器..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=mall-member-mysql" --format "{{.Status}}"
if (-not $containerStatus) {
    Write-Host "❌ MySQL容器未运行，请先启动Docker服务" -ForegroundColor Red
    exit 1
}
Write-Host "✅ MySQL容器运行中" -ForegroundColor Green

# 执行SQL脚本
Write-Host "`n执行数据库脚本..." -ForegroundColor Yellow

Get-Content phase2-database-schema.sql | docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 数据库脚本执行成功！" -ForegroundColor Green
} else {
    Write-Host "❌ 数据库脚本执行失败" -ForegroundColor Red
    exit 1
}

# 验证数据
Write-Host "`n验证插入的数据..." -ForegroundColor Yellow

$verifySQL = @"
USE mall_member;
SELECT '新人礼包数量：' as info, COUNT(*) as count FROM newbie_package;
SELECT '限时特价数量：' as info, COUNT(*) as count FROM flash_sale;
SELECT '门店服务数量：' as info, COUNT(*) as count FROM store_service;
"@

$verifySQL | docker exec -i mall-member-mysql mysql -uroot -p123456 -t

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "✅ 测试数据插入完成！" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n📊 插入的测试数据：" -ForegroundColor Cyan
Write-Host "  - 新人礼包：3个" -ForegroundColor White
Write-Host "  - 限时特价：3个" -ForegroundColor White
Write-Host "  - 门店服务：10个" -ForegroundColor White

Write-Host "`n🌐 访问后台管理页面：" -ForegroundColor Cyan
Write-Host "  - 新人福利：http://localhost/marketing/newbie-package" -ForegroundColor White
Write-Host "  - 限时特价：http://localhost/marketing/flash-sale" -ForegroundColor White
Write-Host "  - 门店服务：http://localhost/marketing/store-service" -ForegroundColor White

Write-Host "`n🔧 API接口测试：" -ForegroundColor Cyan
Write-Host "  - GET http://localhost:8080/api/newbie-package/list" -ForegroundColor White
Write-Host "  - GET http://localhost:8080/api/flash-sale/list" -ForegroundColor White
Write-Host "  - GET http://localhost:8080/api/store-service/list" -ForegroundColor White

Write-Host "`n提示：如果后端服务未重启，请运行：" -ForegroundColor Yellow
Write-Host "  docker-compose restart mall-member-backend" -ForegroundColor White
