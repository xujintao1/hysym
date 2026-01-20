# 重新构建并重启前端服务
Write-Host "正在构建前端镜像..." -ForegroundColor Cyan

# 只构建前端镜像
docker build -t mall-member-system-frontend:latest ./frontend

if ($LASTEXITCODE -eq 0) {
    Write-Host "前端镜像构建成功！" -ForegroundColor Green
    Write-Host "正在重启前端容器..." -ForegroundColor Cyan
    
    # 停止并删除旧容器
    docker stop mall-member-frontend
    docker rm mall-member-frontend
    
    # 启动新容器
    docker run -d `
        --name mall-member-frontend `
        --network mall-member-system_mall-network `
        -p 80:80 `
        mall-member-system-frontend:latest
    
    Write-Host "前端服务已重启！" -ForegroundColor Green
    Write-Host "请访问: http://localhost" -ForegroundColor Yellow
} else {
    Write-Host "前端镜像构建失败！" -ForegroundColor Red
    exit 1
}
