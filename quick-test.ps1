# 快速测试脚本 - 在 Docker 中运行测试

param(
    [string]$TestClass = ""
)

Write-Host "🧪 在 Docker 容器中运行测试..." -ForegroundColor Cyan

# 确保 MySQL 运行
$mysqlRunning = docker ps --filter "name=mall-member-mysql" --format "{{.Names}}"
if (-not $mysqlRunning) {
    Write-Host "⚠️  启动 MySQL 容器..." -ForegroundColor Yellow
    docker-compose up -d mysql
    Write-Host "⏳ 等待 MySQL 初始化..." -ForegroundColor Yellow
    Start-Sleep -Seconds 20
}

# 构建测试命令
$testCmd = if ($TestClass) { "mvn test -Dtest=$TestClass" } else { "mvn test" }

Write-Host "📦 运行命令: $testCmd" -ForegroundColor Green
Write-Host ""

# 运行测试
docker run --rm `
    --name mall-test `
    --network mall-member-system_mall-network `
    -v "${PWD}/backend:/app" `
    -w /app `
    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" `
    -e SPRING_DATASOURCE_USERNAME="root" `
    -e SPRING_DATASOURCE_PASSWORD="123456" `
    maven:3.9.4-eclipse-temurin-17 `
    sh -c "$testCmd"

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ 测试通过!" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "❌ 测试失败" -ForegroundColor Red
}
