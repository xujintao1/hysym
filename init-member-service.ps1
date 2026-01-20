# 初始化会员服务数据
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "初始化会员服务数据" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 数据库连接信息
$MYSQL_HOST = "localhost"
$MYSQL_PORT = "3307"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "123456"
$MYSQL_DATABASE = "mall_member"

# SQL文件路径
$SQL_FILE = "init-member-service-data.sql"

Write-Host "`n检查SQL文件..." -ForegroundColor Yellow
if (-not (Test-Path $SQL_FILE)) {
    Write-Host "错误: 找不到 $SQL_FILE" -ForegroundColor Red
    exit 1
}

Write-Host "SQL文件存在: $SQL_FILE" -ForegroundColor Green

# 执行SQL
Write-Host "`n执行SQL脚本..." -ForegroundColor Yellow
try {
    # 使用mysql命令执行SQL文件
    $mysqlCmd = "mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE"
    
    Get-Content $SQL_FILE | & mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ SQL执行成功!" -ForegroundColor Green
    } else {
        Write-Host "✗ SQL执行失败!" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "执行SQL时出错: $_" -ForegroundColor Red
    exit 1
}

# 验证数据
Write-Host "`n验证数据..." -ForegroundColor Yellow
$verifySQL = @"
SELECT 
    category AS '分类',
    COUNT(*) AS '数量',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用',
    SUM(CASE WHEN service_type = 'free' THEN 1 ELSE 0 END) AS '免费'
FROM member_service
GROUP BY category;
"@

Write-Output $verifySQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "初始化完成!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n下一步操作:" -ForegroundColor Yellow
Write-Host "1. 运行后端服务: docker-compose up -d" -ForegroundColor White
Write-Host "2. 测试API: .\test-member-service-api.ps1" -ForegroundColor White
Write-Host "3. 打开小程序，点击'惠员'查看效果" -ForegroundColor White
