# 重新构建后端服务脚本
Write-Host "停止后端服务..." -ForegroundColor Yellow
docker compose stop mall-member-backend

Write-Host "重新构建后端镜像..." -ForegroundColor Yellow
docker compose build --no-cache mall-member-backend

Write-Host "启动后端服务..." -ForegroundColor Yellow
docker compose up -d mall-member-backend

Write-Host "等待服务启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

Write-Host "查看后端日志..." -ForegroundColor Yellow
docker compose logs mall-member-backend --tail 30

Write-Host "`n后端服务重新构建完成！" -ForegroundColor Green
Write-Host "访问 http://localhost:8080 测试服务" -ForegroundColor Cyan
