# 修复会员服务数据 - 使用PowerShell直接执行SQL
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "修复会员服务数据" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 数据库连接信息
$MYSQL_HOST = "localhost"
$MYSQL_PORT = "3307"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "123456"
$MYSQL_DATABASE = "mall_member"

# 先清空表
Write-Host "`n清空现有数据..." -ForegroundColor Yellow
$clearSQL = "TRUNCATE TABLE member_service;"
$clearSQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE

# 直接执行INSERT语句
Write-Host "插入数据..." -ForegroundColor Yellow

$insertSQL = @"
SET NAMES utf8mb4;

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('专属优惠券', '每月领取会员专属优惠券', 'https://picsum.photos/400/300?random=1', '惠员服务', 'free', 0.00, 0.00, '线上领取', '每月1-5日', 0, NULL, 1234, 1, 1),
('生日礼遇', '生日当月享受8.5折优惠', 'https://picsum.photos/400/300?random=2', '惠员服务', 'free', 0.00, 0.00, '全场通用', '生日当月', 0, NULL, 856, 2, 1),
('会员日特权', '每月18日会员日专享折扣', 'https://picsum.photos/400/300?random=3', '惠员服务', 'free', 0.00, 0.00, '全场通用', '每月18日', 0, NULL, 2156, 3, 1),
('积分加倍', '消费积分双倍赠送', 'https://picsum.photos/400/300?random=4', '惠员服务', 'free', 0.00, 0.00, '全场通用', '全年有效', 0, NULL, 3421, 4, 1),
('免费停车', '停车前2小时免费', 'https://picsum.photos/400/300?random=5', '惠员服务', 'free', 20.00, 0.00, '地下停车场', '营业时间', 0, '400-888-8888', 1567, 5, 1),
('高端洗衣服务', '专业干洗会员8折', 'https://picsum.photos/400/300?random=6', '洗衣洗车', 'paid', 50.00, 40.00, 'B1层洗衣店', '10:00-21:00', 1, '0571-12345678', 423, 6, 1),
('精致洗鞋服务', '专业洗鞋护理', 'https://picsum.photos/400/300?random=7', '洗衣洗车', 'paid', 30.00, 25.00, 'B1层洗衣店', '10:00-21:00', 1, '0571-12345678', 289, 7, 1),
('汽车美容洗车', '专业洗车美容', 'https://picsum.photos/400/300?random=8', '洗衣洗车', 'paid', 100.00, 80.00, '地下停车场', '9:00-18:00', 1, '0571-87654321', 156, 8, 1),
('免费WIFI', '全场高速WIFI', 'https://picsum.photos/400/300?random=9', '生活服务', 'free', 0.00, 0.00, '全场覆盖', '营业时间', 0, NULL, 5234, 9, 1),
('免费寄存', '购物包裹免费寄存', 'https://picsum.photos/400/300?random=10', '生活服务', 'free', 0.00, 0.00, '服务台', '营业时间', 0, '400-888-8888', 1834, 10, 1),
('儿童游乐区', '会员子女免费使用', 'https://picsum.photos/400/300?random=11', '生活服务', 'free', 30.00, 0.00, '商场3楼', '10:00-21:00', 0, NULL, 987, 11, 1),
('VIP休息室', '专属休息空间', 'https://picsum.photos/400/300?random=12', '生活服务', 'free', 0.00, 0.00, '商场4楼', '10:00-21:00', 0, NULL, 654, 12, 1),
('美容护肤', '专业美容会员8折', 'https://picsum.photos/400/300?random=13', '美容美发', 'paid', 200.00, 160.00, '2楼美容区', '10:00-21:00', 1, '0571-11112222', 345, 13, 1),
('专业美发', '资深发型师服务', 'https://picsum.photos/400/300?random=14', '美容美发', 'paid', 150.00, 120.00, '2楼美发区', '10:00-21:00', 1, '0571-22223333', 456, 14, 1),
('美食优惠券', '每月赠送100元券', 'https://picsum.photos/400/300?random=15', '餐饮服务', 'free', 0.00, 0.00, '全场餐饮', '每月发放', 0, NULL, 2345, 15, 1),
('会员专属包厢', '免费预订餐厅包厢', 'https://picsum.photos/400/300?random=16', '餐饮服务', 'free', 0.00, 0.00, '餐饮区', '需提前预约', 1, '0571-33334444', 567, 16, 1);
"@

# 写入临时文件（使用UTF-8编码）
$tempFile = [System.IO.Path]::GetTempFileName()
[System.IO.File]::WriteAllText($tempFile, $insertSQL, [System.Text.Encoding]::UTF8)

# 执行SQL
Get-Content $tempFile | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

# 删除临时文件
Remove-Item $tempFile

Write-Host "✓ 数据插入完成" -ForegroundColor Green

# 验证数据
Write-Host "`n验证数据..." -ForegroundColor Yellow
$verifySQL = "SELECT id, name, category, service_type FROM member_service ORDER BY sort_order LIMIT 5;"
Write-Output $verifySQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

# 统计
Write-Host "`n统计信息..." -ForegroundColor Yellow
$statsSQL = "SELECT category, COUNT(*) as count FROM member_service GROUP BY category ORDER BY category;"
Write-Output $statsSQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "修复完成!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n下一步:" -ForegroundColor Yellow
Write-Host "1. 测试API: .\test-member-service-api.ps1" -ForegroundColor White
Write-Host "2. 刷新小程序，点击'惠员'查看效果" -ForegroundColor White
