# 修复分类图标URL
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复分类图标URL" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "💡 说明：将使用 Emoji 作为图标，无需外部资源" -ForegroundColor Yellow
Write-Host ""

Write-Host "[1/3] 复制SQL文件到容器..." -ForegroundColor Yellow
docker cp "修复分类图标URL.sql" mall-member-mysql:/tmp/fix-icons.sql
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 文件复制成功" -ForegroundColor Green
} else {
    Write-Host "❌ 文件复制失败" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host ""

Write-Host "[2/3] 执行SQL修复..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/fix-icons.sql"
if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 图标修复成功" -ForegroundColor Green
} else {
    Write-Host "❌ 图标修复失败" -ForegroundColor Red
}
Write-Host ""

Write-Host "[3/3] 验证修复结果..." -ForegroundColor Yellow
Write-Host "--- 分类列表（含图标）---" -ForegroundColor Cyan
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, category_name, icon, parent_id, sort_order FROM product_category ORDER BY parent_id, sort_order LIMIT 30;"
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "📋 图标说明：" -ForegroundColor Yellow
Write-Host "✅ 使用 Emoji 作为图标，浏览器原生支持" -ForegroundColor White
Write-Host "✅ 无需加载外部资源，速度快" -ForegroundColor White
Write-Host "✅ 跨平台兼容，所有设备都能显示" -ForegroundColor White
Write-Host ""

Write-Host "🎨 图标列表：" -ForegroundColor Yellow
Write-Host "服装鞋帽 👔 - 男装👨 女装👗 童装👶 鞋类👟 箱包🎒" -ForegroundColor White
Write-Host "数码电器 📱 - 手机📱 电脑💻 配件🎧 智能⌚ 电器📺" -ForegroundColor White
Write-Host "美妆护肤 💄 - 护肤🧴 彩妆💄 身体🧼" -ForegroundColor White
Write-Host "食品生鲜 🍎 - 水果🍎 蔬菜🥬 零食🍿" -ForegroundColor White
Write-Host "家居生活 🏠 - 家纺🛏️ 厨房🍳 清洁🧹" -ForegroundColor White
Write-Host ""

Write-Host "📋 下一步操作：" -ForegroundColor Yellow
Write-Host "1. 刷新前端页面（Ctrl+F5）" -ForegroundColor White
Write-Host "2. 查看分类管理页面" -ForegroundColor White
Write-Host "3. 图标应该正常显示为 Emoji" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
