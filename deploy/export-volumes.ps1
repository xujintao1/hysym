# ============================================
# 商贸城会员系统 - Docker卷导出脚本 (Windows PowerShell)
# ============================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Docker卷导出工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 创建备份目录
$BACKUP_DIR = "d:\backup\mall-member"
if (-not (Test-Path $BACKUP_DIR)) {
    New-Item -ItemType Directory -Path $BACKUP_DIR -Force | Out-Null
}

Write-Host "备份目录: $BACKUP_DIR" -ForegroundColor Gray
Write-Host ""

# 1. 导出 MySQL 数据卷
Write-Host "[1/3] 导出 MySQL 数据卷..." -ForegroundColor Yellow
docker run --rm `
    -v mall-member-system_mysql_data:/data `
    -v ${BACKUP_DIR}:/backup `
    alpine tar cvf /backup/mysql_data.tar /data

if ($LASTEXITCODE -eq 0) {
    $size = (Get-Item "$BACKUP_DIR\mysql_data.tar").Length / 1MB
    Write-Host "  ✓ MySQL卷导出成功 ($([math]::Round($size, 2)) MB)" -ForegroundColor Green
} else {
    Write-Host "  ✗ MySQL卷导出失败" -ForegroundColor Red
}

# 2. 导出 uploads 数据卷
Write-Host ""
Write-Host "[2/3] 导出 uploads 数据卷..." -ForegroundColor Yellow
docker run --rm `
    -v mall-member-system_uploads_data:/data `
    -v ${BACKUP_DIR}:/backup `
    alpine tar cvf /backup/uploads_data.tar /data

if ($LASTEXITCODE -eq 0) {
    $size = (Get-Item "$BACKUP_DIR\uploads_data.tar").Length / 1MB
    Write-Host "  ✓ uploads卷导出成功 ($([math]::Round($size, 2)) MB)" -ForegroundColor Green
} else {
    Write-Host "  ✗ uploads卷导出失败" -ForegroundColor Red
}

# 3. 导出 Redis 数据卷
Write-Host ""
Write-Host "[3/3] 导出 Redis 数据卷..." -ForegroundColor Yellow
docker run --rm `
    -v mall-member-system_redis_data:/data `
    -v ${BACKUP_DIR}:/backup `
    alpine tar cvf /backup/redis_data.tar /data

if ($LASTEXITCODE -eq 0) {
    $size = (Get-Item "$BACKUP_DIR\redis_data.tar").Length / 1KB
    Write-Host "  ✓ Redis卷导出成功 ($([math]::Round($size, 2)) KB)" -ForegroundColor Green
} else {
    Write-Host "  ✗ Redis卷导出失败" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  导出完成!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "导出文件位置:" -ForegroundColor White
Get-ChildItem $BACKUP_DIR -Filter "*.tar" | ForEach-Object {
    $size = $_.Length / 1MB
    Write-Host "  $($_.Name) - $([math]::Round($size, 2)) MB" -ForegroundColor Gray
}
Write-Host ""
Write-Host "下一步: 将这些tar文件上传到服务器" -ForegroundColor Yellow
Write-Host "  scp $BACKUP_DIR\*.tar user@服务器IP:/home/backup/" -ForegroundColor Gray
