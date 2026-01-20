# 重启后端服务以应用新的API接口
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "重启后端服务" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/3] 停止并删除旧容器..." -ForegroundColor Yellow
docker-compose down
Write-Host "✅ 旧容器已停止" -ForegroundColor Green
Write-Host ""

Write-Host "[2/3] 重新构建并启动..." -ForegroundColor Yellow
docker-compose up -d --build
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 构建成功，容器已启动" -ForegroundColor Green
} else {
    Write-Host "❌ 构建失败" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host ""

Write-Host "[3/3] 等待服务启动..." -ForegroundColor Yellow
Write-Host "等待30秒..." -ForegroundColor Gray
Start-Sleep -Seconds 30
Write-Host "✅ 服务应该已经启动完成" -ForegroundColor Green
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "📋 测试新增的接口：" -ForegroundColor Yellow
Write-Host ""

Write-Host "测试1: 获取用户地址" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/user-address/user/1" -Method Get -ErrorAction Stop
    Write-Host "✅ 接口正常，返回 $($response.data.Count) 条地址" -ForegroundColor Green
} catch {
    Write-Host "❌ 接口失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "测试2: 获取用户优惠券" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/user-coupon/member/1?status=available" -Method Get -ErrorAction Stop
    Write-Host "✅ 接口正常，返回 $($response.data.Count) 张优惠券" -ForegroundColor Green
} catch {
    Write-Host "❌ 接口失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 刷新前端页面（Ctrl+F5）" -ForegroundColor White
Write-Host "2. 检查控制台是否还有404错误" -ForegroundColor White
Write-Host "3. 测试会员管理功能" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
