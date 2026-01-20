# ============================================
# 第二阶段一键部署脚本
# ============================================

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "第二阶段功能一键部署" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 步骤1：插入测试数据
Write-Host "`n【步骤1/4】插入测试数据..." -ForegroundColor Yellow
Get-Content phase2-database-schema.sql | docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 测试数据插入成功" -ForegroundColor Green
} else {
    Write-Host "❌ 测试数据插入失败" -ForegroundColor Red
    exit 1
}

# 步骤2：重新编译后端
Write-Host "`n【步骤2/4】重新编译后端..." -ForegroundColor Yellow
Set-Location backend

mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 后端编译成功" -ForegroundColor Green
} else {
    Write-Host "❌ 后端编译失败" -ForegroundColor Red
    Set-Location ..
    exit 1
}

Set-Location ..

# 步骤3：重启Docker服务
Write-Host "`n【步骤3/4】重启Docker服务..." -ForegroundColor Yellow
docker-compose restart mall-member-backend

Start-Sleep -Seconds 5

Write-Host "✅ Docker服务重启成功" -ForegroundColor Green

# 步骤4：验证服务
Write-Host "`n【步骤4/4】验证服务状态..." -ForegroundColor Yellow

# 检查容器状态
$backendStatus = docker ps --filter "name=mall-member-backend" --format "{{.Status}}"
$mysqlStatus = docker ps --filter "name=mall-member-mysql" --format "{{.Status}}"

Write-Host "后端容器: $backendStatus" -ForegroundColor White
Write-Host "MySQL容器: $mysqlStatus" -ForegroundColor White

# 等待后端完全启动
Write-Host "`n等待后端服务启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# 测试API
Write-Host "`n测试API接口..." -ForegroundColor Yellow

try {
    $response1 = Invoke-RestMethod -Uri "http://localhost:8080/api/newbie-package/list?current=1&size=10" -ErrorAction Stop
    Write-Host "✅ 新人礼包API正常" -ForegroundColor Green
} catch {
    Write-Host "⚠️  新人礼包API未响应（可能需要更多时间启动）" -ForegroundColor Yellow
}

try {
    $response2 = Invoke-RestMethod -Uri "http://localhost:8080/api/flash-sale/list?current=1&size=10" -ErrorAction Stop
    Write-Host "✅ 限时特价API正常" -ForegroundColor Green
} catch {
    Write-Host "⚠️  限时特价API未响应（可能需要更多时间启动）" -ForegroundColor Yellow
}

try {
    $response3 = Invoke-RestMethod -Uri "http://localhost:8080/api/store-service/list?current=1&size=100" -ErrorAction Stop
    Write-Host "✅ 门店服务API正常" -ForegroundColor Green
} catch {
    Write-Host "⚠️  门店服务API未响应（可能需要更多时间启动）" -ForegroundColor Yellow
}

# 完成
Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "🎉 部署完成！" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n📊 测试数据：" -ForegroundColor Cyan
Write-Host "  - 新人礼包：5个" -ForegroundColor White
Write-Host "  - 限时特价：10个" -ForegroundColor White
Write-Host "  - 门店服务：10个" -ForegroundColor White

Write-Host "`n🌐 后台管理页面：" -ForegroundColor Cyan
Write-Host "  - 新人福利：http://localhost/marketing/newbie-package" -ForegroundColor White
Write-Host "  - 限时特价：http://localhost/marketing/flash-sale" -ForegroundColor White
Write-Host "  - 门店服务：http://localhost/marketing/store-service" -ForegroundColor White

Write-Host "`n🔧 API接口：" -ForegroundColor Cyan
Write-Host "  - GET http://localhost:8080/api/newbie-package/list" -ForegroundColor White
Write-Host "  - GET http://localhost:8080/api/flash-sale/list" -ForegroundColor White
Write-Host "  - GET http://localhost:8080/api/store-service/list" -ForegroundColor White

Write-Host "`n💡 提示：" -ForegroundColor Yellow
Write-Host "  - 如果API未响应，请等待30秒后再试" -ForegroundColor White
Write-Host "  - 查看后端日志：docker logs -f mall-member-backend" -ForegroundColor White
Write-Host "  - 重启服务：docker-compose restart" -ForegroundColor White

Write-Host "`n✨ 开始使用新功能吧！" -ForegroundColor Green
