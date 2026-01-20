# ============================================
# 增强现有表结构脚本
# ============================================

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "增强表结构 - 支持银泰365功能" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 执行SQL脚本
Write-Host "`n执行增强脚本..." -ForegroundColor Yellow
Get-Content enhance-existing-tables.sql | docker exec -i mall-member-mysql mysql -uroot -p123456

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 表结构增强成功！" -ForegroundColor Green
} else {
    Write-Host "❌ 增强失败" -ForegroundColor Red
    exit 1
}

# 验证数据
Write-Host "`n验证数据..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 -e "
USE mall_member;
SELECT '优惠券数量：' as info, COUNT(*) as count FROM coupon WHERE status = 1;
SELECT '拼团活动数量：' as info, COUNT(*) as count FROM group_buying WHERE status = 1;
SELECT '会员服务数量：' as info, COUNT(*) as count FROM member_service WHERE status = 1;
" 2>&1 | Select-String -Pattern "info|count"

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "✅ 完成！现在您可以：" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n1️⃣  惠员服务" -ForegroundColor Cyan
Write-Host "   - 表：member_service" -ForegroundColor White
Write-Host "   - 数据：9个服务" -ForegroundColor White
Write-Host "   - API：/api/member-service/*" -ForegroundColor White

Write-Host "`n2️⃣  领券中心" -ForegroundColor Cyan
Write-Host "   - 表：coupon (已增强)" -ForegroundColor White
Write-Host "   - 数据：13+个优惠券" -ForegroundColor White
Write-Host "   - API：/api/coupon/*" -ForegroundColor White

Write-Host "`n3️⃣  拼团活动" -ForegroundColor Cyan
Write-Host "   - 表：group_buying (已增强)" -ForegroundColor White
Write-Host "   - 数据：6+个活动" -ForegroundColor White
Write-Host "   - API：/api/group-buying/*" -ForegroundColor White

Write-Host "`n🔧 下一步：" -ForegroundColor Yellow
Write-Host "  1. 重启后端服务" -ForegroundColor White
Write-Host "  2. 创建对应的Controller" -ForegroundColor White
Write-Host "  3. 创建前端管理页面" -ForegroundColor White
Write-Host "  4. 创建小程序页面" -ForegroundColor White
