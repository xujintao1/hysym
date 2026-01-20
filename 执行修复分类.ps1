# 修复分类名称为空的问题
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复分类名称数据" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/3] 复制SQL文件到容器..." -ForegroundColor Yellow
docker cp "修复分类名称.sql" mall-member-mysql:/tmp/fix-category.sql
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 文件复制成功" -ForegroundColor Green
} else {
    Write-Host "❌ 文件复制失败" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host ""

Write-Host "[2/3] 执行SQL修复..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/fix-category.sql"
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 数据修复成功" -ForegroundColor Green
} else {
    Write-Host "❌ 数据修复失败" -ForegroundColor Red
}
Write-Host ""

Write-Host "[3/3] 验证修复结果..." -ForegroundColor Yellow
Write-Host "--- 所有分类 ---" -ForegroundColor Cyan
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, category_name, parent_id, sort_order FROM product_category ORDER BY parent_id, sort_order;"
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📋 下一步操作：" -ForegroundColor Yellow
Write-Host "1. 刷新前端页面（Ctrl+F5）" -ForegroundColor White
Write-Host "2. 查看分类管理页面" -ForegroundColor White
Write-Host "3. 所有分类名称应该正常显示" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
