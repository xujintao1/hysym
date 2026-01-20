# =====================================================
# 应用商户审核系统数据库升级脚本
# =====================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "商户资料编辑和审核系统 - 数据库升级" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Docker容器是否运行
Write-Host "1. 检查Docker容器状态..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=mall-member-mysql" --format "{{.Status}}"

if ($containerStatus -like "*Up*") {
    Write-Host "   ✓ MySQL容器运行中" -ForegroundColor Green
} else {
    Write-Host "   ✗ MySQL容器未运行，请先启动Docker容器" -ForegroundColor Red
    Write-Host "   执行命令: docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# 备份当前shop表结构
Write-Host "2. 备份shop表结构..." -ForegroundColor Yellow
$backupTime = Get-Date -Format "yyyyMMdd_HHmmss"
$backupFile = "database/backup_shop_structure_$backupTime.sql"

docker exec mall-member-mysql mysqldump -uroot -p123456 --no-data mall_member shop > $backupFile 2>$null

if ($?) {
    Write-Host "   ✓ 备份完成: $backupFile" -ForegroundColor Green
} else {
    Write-Host "   ⚠ 备份失败，但继续执行升级" -ForegroundColor Yellow
}

Write-Host ""

# 执行升级脚本
Write-Host "3. 执行数据库升级脚本..." -ForegroundColor Yellow
Write-Host "   - 添加shop表审核字段" -ForegroundColor Gray
Write-Host "   - 创建shop_audit_log表" -ForegroundColor Gray
Write-Host "   - 创建shop_pending_changes表" -ForegroundColor Gray
Write-Host ""

# 将SQL文件复制到容器中
docker cp database/upgrade-shop-audit-system.sql mall-member-mysql:/tmp/upgrade.sql

# 执行SQL脚本
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < database/upgrade-shop-audit-system.sql 2>&1 | Out-Null

if ($?) {
    Write-Host "   ✓ 升级脚本执行成功" -ForegroundColor Green
} else {
    Write-Host "   ✗ 升级脚本执行失败" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 验证升级结果
Write-Host "4. 验证升级结果..." -ForegroundColor Yellow

Write-Host "   检查shop表新增字段..." -ForegroundColor Gray
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'mall_member' AND TABLE_NAME = 'shop' AND COLUMN_NAME IN ('audit_status', 'audit_remark', 'audit_time', 'auditor_id', 'has_pending_changes');" 2>$null

Write-Host ""
Write-Host "   检查新创建的表..." -ForegroundColor Gray
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SHOW TABLES LIKE 'shop_%';" 2>$null

Write-Host ""
Write-Host "   统计shop表审核状态分布..." -ForegroundColor Gray
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT audit_status, COUNT(*) as count FROM shop GROUP BY audit_status;" 2>$null

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✓ 数据库升级完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 查看设计方案：✅商户资料编辑和审核系统设计方案.md" -ForegroundColor White
Write-Host "2. 实施后端代码：创建实体类、Service、Controller" -ForegroundColor White
Write-Host "3. 实施小程序页面：商户端资料编辑页面" -ForegroundColor White
Write-Host "4. 实施管理后台：商户审核页面" -ForegroundColor White
Write-Host ""
