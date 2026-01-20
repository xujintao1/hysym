# 快速重启后端服务
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "快速重启后端服务" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/2] 重启后端容器..." -ForegroundColor Yellow
docker restart mall-member-backend
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 容器重启成功" -ForegroundColor Green
} else {
    Write-Host "❌ 容器重启失败" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host ""

Write-Host "[2/2] 等待服务启动..." -ForegroundColor Yellow
Write-Host "等待20秒..." -ForegroundColor Gray
Start-Sleep -Seconds 20
Write-Host "✅ 服务应该已经启动完成" -ForegroundColor Green
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "📋 测试积分调整接口：" -ForegroundColor Yellow
Write-Host ""

Write-Host "测试: 增加积分" -ForegroundColor Cyan
try {
    $body = @{
        userId = 1
        points = 100
        type = 1
        reason = "测试增加积分"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/points/add" `
        -Method Post `
        -Body $body `
        -ContentType "application/json" `
        -ErrorAction Stop
    
    Write-Host "✅ 接口正常，积分记录ID: $($response.data.id)" -ForegroundColor Green
} catch {
    Write-Host "❌ 接口失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 刷新前端页面（Ctrl+F5）" -ForegroundColor White
Write-Host "2. 测试会员管理的积分调整功能" -ForegroundColor White
Write-Host "3. 检查控制台是否还有404错误" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
