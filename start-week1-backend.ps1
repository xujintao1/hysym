# 第一周后端服务启动脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第一周后端服务启动" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Java版本
Write-Host "检查Java环境..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "✓ Java版本: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ 未找到Java，请先安装Java 17" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 检查MySQL连接
Write-Host "检查MySQL连接..." -ForegroundColor Yellow
try {
    $mysqlTest = mysql -h localhost -P 3308 -u root -p123456 -e "SELECT 1" 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ MySQL连接正常" -ForegroundColor Green
    } else {
        Write-Host "✗ MySQL连接失败，请检查配置" -ForegroundColor Red
        Write-Host "  提示: 确保MySQL运行在端口3308，用户名root，密码123456" -ForegroundColor Yellow
    }
} catch {
    Write-Host "⚠ 无法测试MySQL连接，请手动确认" -ForegroundColor Yellow
}
Write-Host ""

# 进入backend目录
Write-Host "进入backend目录..." -ForegroundColor Yellow
Set-Location backend

# 清理并编译
Write-Host "清理并编译项目..." -ForegroundColor Yellow
mvn clean compile -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ 编译失败" -ForegroundColor Red
    Set-Location ..
    exit 1
}
Write-Host "✓ 编译成功" -ForegroundColor Green
Write-Host ""

# 启动服务
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "启动Spring Boot服务..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "服务将在 http://localhost:8080 启动" -ForegroundColor Green
Write-Host "按 Ctrl+C 停止服务" -ForegroundColor Yellow
Write-Host ""

mvn spring-boot:run

Set-Location ..
