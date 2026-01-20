# 微信支付测试监控脚本
# 使用方法：在PowerShell中运行此脚本

Write-Host "================================" -ForegroundColor Green
Write-Host "微信支付充值测试监控" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
Write-Host ""

# 1. 实时监控后端日志
Write-Host ">> 启动后端日志监控..." -ForegroundColor Yellow
Write-Host "关键词：收到微信支付回调、充值成功、支付回调处理成功" -ForegroundColor Cyan
Write-Host ""

# 在后台启动日志监控
Start-Process powershell -ArgumentList @"
-NoExit
-Command
`$Host.UI.RawUI.WindowTitle = '后端日志监控';
Write-Host '========== 后端日志实时监控 ==========' -ForegroundColor Green;
Write-Host '等待充值操作...' -ForegroundColor Yellow;
Write-Host '';
docker logs mall-member-backend --tail 20 --follow | Select-String -Pattern '收到微信支付回调|充值成功|支付回调处理成功|创建会员卡充值|payment/recharge|WxPaymentServiceImpl' -Context 2
"@

Start-Sleep -Seconds 2

# 2. 准备数据库查询
Write-Host ">> 数据库查询命令已准备" -ForegroundColor Yellow
Write-Host ""

# 提示用户操作步骤
Write-Host "================================" -ForegroundColor Green
Write-Host "测试步骤" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
Write-Host "1. 在真机上打开小程序" -ForegroundColor White
Write-Host "2. 进入会员卡页面" -ForegroundColor White
Write-Host "3. 点击【充值】按钮" -ForegroundColor White
Write-Host "4. 输入金额：0.01 元" -ForegroundColor White
Write-Host "5. 点击【确认充值】" -ForegroundColor White
Write-Host "6. 完成微信支付" -ForegroundColor White
Write-Host "7. 支付完成后，查看日志和数据库" -ForegroundColor White
Write-Host ""

Write-Host "================================" -ForegroundColor Green
Write-Host "支付完成后按任意键查询结果..." -ForegroundColor Yellow
Write-Host "================================" -ForegroundColor Green
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

Write-Host ""
Write-Host ">> 正在查询数据库..." -ForegroundColor Yellow
Write-Host ""

# 查询支付订单
Write-Host "【1. 支付订单状态】" -ForegroundColor Cyan
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "
SELECT 
    id,
    payment_no,
    payment_status,
    CASE payment_status
        WHEN 0 THEN '待支付'
        WHEN 1 THEN '已支付 ✅'
        WHEN 2 THEN '支付失败'
        ELSE '未知'
    END as status_text,
    payment_amount,
    DATE_FORMAT(create_time, '%H:%i:%s') as create_time,
    DATE_FORMAT(payment_time, '%H:%i:%s') as payment_time
FROM payment_record 
WHERE user_id = 24 
ORDER BY id DESC 
LIMIT 3;
" 2>$null

Write-Host ""

# 查询会员卡余额
Write-Host "【2. 会员卡余额】" -ForegroundColor Cyan
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "
SELECT 
    id,
    user_id,
    balance as '当前余额',
    total_recharge as '累计充值',
    DATE_FORMAT(updated_at, '%Y-%m-%d %H:%i:%s') as '更新时间'
FROM member_card 
WHERE user_id = 24;
" 2>$null

Write-Host ""

# 查询交易记录
Write-Host "【3. 交易记录】" -ForegroundColor Cyan
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "
SELECT 
    id,
    CASE transaction_type
        WHEN 1 THEN '充值'
        WHEN 2 THEN '消费'
        WHEN 3 THEN '退款'
        ELSE '其他'
    END as '类型',
    amount as '金额',
    balance_after as '余额',
    payment_method as '支付方式',
    DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') as '时间'
FROM member_card_transaction 
WHERE user_id = 24 
ORDER BY id DESC 
LIMIT 5;
" 2>$null

Write-Host ""
Write-Host "================================" -ForegroundColor Green
Write-Host "查询完成" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
Write-Host ""

# 判断结果
Write-Host ">> 结果分析：" -ForegroundColor Yellow
Write-Host ""
Write-Host "如果看到：" -ForegroundColor White
Write-Host "  ✅ 支付订单状态 = 已支付" -ForegroundColor Green
Write-Host "  ✅ 会员卡余额 > 0" -ForegroundColor Green
Write-Host "  ✅ 有交易记录" -ForegroundColor Green
Write-Host "  → 说明充值成功！" -ForegroundColor Green
Write-Host ""
Write-Host "如果看到：" -ForegroundColor White
Write-Host "  ❌ 支付订单状态 = 待支付" -ForegroundColor Red
Write-Host "  ❌ 会员卡余额 = 0" -ForegroundColor Red
Write-Host "  ❌ 没有交易记录" -ForegroundColor Red
Write-Host "  → 说明微信回调未到达" -ForegroundColor Red
Write-Host ""

Write-Host "按任意键退出..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
