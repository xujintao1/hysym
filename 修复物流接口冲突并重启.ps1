# 修复物流接口冲突并重启后端服务
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "修复物流接口冲突并重启后端服务" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 1. 停止后端容器
Write-Host "`n步骤1: 停止后端容器..." -ForegroundColor Yellow
docker stop mall-member-backend

# 2. 等待容器完全停止
Start-Sleep -Seconds 3

# 3. 删除旧容器
Write-Host "`n步骤2: 删除旧容器..." -ForegroundColor Yellow
docker rm mall-member-backend

# 4. 重新编译后端
Write-Host "`n步骤3: 重新编译后端..." -ForegroundColor Yellow
Set-Location "backend"
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ 后端编译失败" -ForegroundColor Red
    Set-Location ".."
    exit 1
}

Write-Host "✅ 后端编译成功" -ForegroundColor Green
Set-Location ".."

# 5. 重新启动所有服务
Write-Host "`n步骤4: 重新启动所有服务..." -ForegroundColor Yellow
docker-compose up -d

# 6. 等待服务启动
Write-Host "`n等待服务启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# 7. 检查服务状态
Write-Host "`n步骤5: 检查服务状态..." -ForegroundColor Yellow
docker-compose ps

# 8. 查看后端日志
Write-Host "`n步骤6: 查看后端启动日志（最后30行）..." -ForegroundColor Yellow
docker logs --tail 30 mall-member-backend

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "✅ 修复完成！" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "如果服务启动成功，可以访问：" -ForegroundColor Cyan
Write-Host "  - 前端: http://localhost" -ForegroundColor White
Write-Host "  - 后端API: http://localhost:8080" -ForegroundColor White
Write-Host "`n如需查看实时日志，运行：" -ForegroundColor Cyan
Write-Host "  docker logs -f mall-member-backend" -ForegroundColor White
