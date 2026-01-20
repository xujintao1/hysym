# 在 Docker 容器中运行后端测试

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "商贸城会员系统 - Docker 容器测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Docker 是否运行
Write-Host "检查 Docker 状态..." -ForegroundColor Yellow
docker info > $null 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: Docker 未运行，请先启动 Docker Desktop" -ForegroundColor Red
    exit 1
}
Write-Host "✓ Docker 正在运行" -ForegroundColor Green
Write-Host ""

# 检查 MySQL 容器是否运行
Write-Host "检查 MySQL 容器状态..." -ForegroundColor Yellow
$mysqlRunning = docker ps --filter "name=mall-member-mysql" --format "{{.Names}}"
if (-not $mysqlRunning) {
    Write-Host "MySQL 容器未运行，正在启动..." -ForegroundColor Yellow
    docker-compose up -d mysql
    Write-Host "等待 MySQL 初始化（30秒）..." -ForegroundColor Yellow
    Start-Sleep -Seconds 30
} else {
    Write-Host "✓ MySQL 容器正在运行" -ForegroundColor Green
}
Write-Host ""

Write-Host "选择测试运行模式:" -ForegroundColor Green
Write-Host "1. 运行所有测试"
Write-Host "2. 运行品牌管理测试"
Write-Host "3. 运行分类管理测试"
Write-Host "4. 运行轮播图管理测试"
Write-Host "5. 运行优惠券管理测试"
Write-Host "6. 运行活动管理测试"
Write-Host "7. 运行拼团管理测试"
Write-Host "8. 运行会员等级管理测试"
Write-Host "9. 运行导航管理测试"
Write-Host "10. 运行图片上传测试"
Write-Host ""

$choice = Read-Host "请输入选项 (1-10)"

# 构建测试命令
$testCommand = switch ($choice) {
    "1" { "mvn test" }
    "2" { "mvn test -Dtest=BrandControllerTest" }
    "3" { "mvn test -Dtest=CategoryControllerTest" }
    "4" { "mvn test -Dtest=BannerControllerTest" }
    "5" { "mvn test -Dtest=CouponControllerTest" }
    "6" { "mvn test -Dtest=PromotionControllerTest" }
    "7" { "mvn test -Dtest=GroupBuyingControllerTest" }
    "8" { "mvn test -Dtest=MemberLevelControllerTest" }
    "9" { "mvn test -Dtest=NavigationItemControllerTest" }
    "10" { "mvn test -Dtest=UploadControllerTest" }
    default { "mvn test" }
}

Write-Host ""
Write-Host "在 Docker 容器中运行测试..." -ForegroundColor Yellow
Write-Host "命令: $testCommand" -ForegroundColor Cyan
Write-Host ""

# 使用 Docker 运行测试
# 创建临时容器，挂载代码，运行测试
docker run --rm `
    --name mall-member-test `
    --network mall-member-system_mall-network `
    -v "${PWD}/backend:/app" `
    -w /app `
    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3308/mall_member?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" `
    -e SPRING_DATASOURCE_USERNAME="root" `
    -e SPRING_DATASOURCE_PASSWORD="123456" `
    maven:3.9.4-eclipse-temurin-17 `
    sh -c "$testCommand"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
