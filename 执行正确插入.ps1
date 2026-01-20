# PowerShell脚本 - 正确插入测试数据
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "正确插入测试数据到MySQL" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 步骤1: 复制SQL文件到容器
Write-Host "[1/4] 复制SQL文件到Docker容器..." -ForegroundColor Yellow
docker cp "最终正确插入.sql" mall-member-mysql:/tmp/final-insert.sql
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 文件复制成功" -ForegroundColor Green
} else {
    Write-Host "❌ 文件复制失败" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host ""

# 步骤2: 执行SQL
Write-Host "[2/4] 执行SQL插入数据..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/final-insert.sql"
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 数据插入成功" -ForegroundColor Green
} else {
    Write-Host "❌ 数据插入失败" -ForegroundColor Red
}
Write-Host ""

# 步骤3: 验证数据
Write-Host "[3/4] 验证插入的数据..." -ForegroundColor Yellow
Write-Host "--- Promotions表 ---" -ForegroundColor Cyan
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, title, type FROM promotions;"
Write-Host ""

Write-Host "--- System Config表 ---" -ForegroundColor Cyan
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT config_key, config_value FROM system_config LIMIT 5;"
Write-Host ""

# 步骤4: 重启后端
Write-Host "[4/4] 重启后端服务..." -ForegroundColor Yellow
docker restart mall-member-backend
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 后端重启成功" -ForegroundColor Green
} else {
    Write-Host "❌ 后端重启失败" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📋 下一步操作：" -ForegroundColor Yellow
Write-Host "1. 等待30秒让后端完全启动" -ForegroundColor White
Write-Host "2. 打开浏览器访问: http://localhost" -ForegroundColor White
Write-Host "3. 检查数据是否正常显示" -ForegroundColor White
Write-Host ""
Write-Host "⏳ 等待后端启动中..." -ForegroundColor Yellow
Start-Sleep -Seconds 30
Write-Host "✅ 后端应该已经启动完成" -ForegroundColor Green
Write-Host ""

Read-Host "按Enter键退出"
