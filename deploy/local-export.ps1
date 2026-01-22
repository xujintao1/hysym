# ============================================
# 商贸城会员系统 - 本地导出脚本 (Windows PowerShell)
# ============================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  商贸城会员系统 - 本地导出" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 切换到项目目录
$PROJECT_DIR = "d:\商贸城会员系统"
Set-Location $PROJECT_DIR

# 1. 导出数据库
Write-Host "[1/4] 导出数据库..." -ForegroundColor Yellow
$DB_EXPORT_PATH = "$PROJECT_DIR\backend\src\main\resources\db\init.sql"

# 使用Docker导出MySQL数据库
docker exec mall-member-mysql mysqldump -uroot -p123456 --single-transaction --routines --triggers mall_member > $DB_EXPORT_PATH

if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ 数据库导出成功: $DB_EXPORT_PATH" -ForegroundColor Green
} else {
    Write-Host "  ✗ 数据库导出失败，请使用Navicat手动导出" -ForegroundColor Red
    Write-Host "    Navicat: 右键 mall_member → 转储SQL文件 → 结构和数据" -ForegroundColor Gray
    Write-Host "    保存到: $DB_EXPORT_PATH" -ForegroundColor Gray
    exit 1
}

# 2. Git添加文件
Write-Host ""
Write-Host "[2/4] 添加文件到Git..." -ForegroundColor Yellow
git add .
Write-Host "  ✓ 文件已添加" -ForegroundColor Green

# 3. Git提交
Write-Host ""
Write-Host "[3/4] 提交更改..." -ForegroundColor Yellow
$COMMIT_MSG = "feat: 更新数据库初始化脚本 $(Get-Date -Format 'yyyy-MM-dd HH:mm')"
git commit -m $COMMIT_MSG
Write-Host "  ✓ 已提交: $COMMIT_MSG" -ForegroundColor Green

# 4. 推送到GitHub
Write-Host ""
Write-Host "[4/4] 推送到GitHub..." -ForegroundColor Yellow
git push origin main

if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ 推送成功!" -ForegroundColor Green
} else {
    Write-Host "  ✗ 推送失败，请检查网络或认证" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  导出完成!" -ForegroundColor Cyan
Write-Host "  GitHub: https://github.com/xujintao1/hysym" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
