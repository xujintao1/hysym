# 修复拼团数据导入脚本
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "修复拼团活动数据" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 数据库连接信息
$MYSQL_HOST = "localhost"
$MYSQL_PORT = "3307"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "123456"
$MYSQL_DATABASE = "mall_member"

# 清空现有数据
Write-Host "`n清空现有数据..." -ForegroundColor Yellow
$clearSQL = "DELETE FROM group_buying;"
$clearSQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

# 直接执行INSERT语句，使用UTF-8编码
Write-Host "插入数据..." -ForegroundColor Yellow

$insertSQL = @"
SET NAMES utf8mb4;

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) VALUES
('爆款护肤套装拼团', 1, '【爆款】高端护肤套装3件套', 'https://picsum.photos/400/400?random=1', 599.00, 299.00, 3, 5, 500, 1234, 2, 412, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY)),
('时尚运动鞋拼团', 2, '时尚运动鞋 透气舒适', 'https://picsum.photos/400/400?random=2', 399.00, 199.00, 5, 10, 300, 856, 5, 171, 1, NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY)),
('智能家电拼购', 3, '智能扫地机器人', 'https://picsum.photos/400/400?random=3', 1299.00, 899.00, 2, 3, 200, 423, 1, 211, 1, NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY)),
('进口零食大礼包', 4, '进口零食大礼包', 'https://picsum.photos/400/400?random=4', 168.00, 88.00, 10, 20, 1000, 2345, 15, 234, 1, NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY)),
('经典图书套装', 5, '经典名著套装10册', 'https://picsum.photos/400/400?random=5', 299.00, 159.00, 3, 5, 500, 678, 2, 226, 1, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY)),
('数码配件精选', 6, '无线蓝牙耳机', 'https://picsum.photos/400/400?random=6', 199.00, 99.00, 5, 8, 800, 1567, 3, 313, 1, NOW(), DATE_ADD(NOW(), INTERVAL 12 DAY)),
('美妆爆品', 7, '口红套装礼盒', 'https://picsum.photos/400/400?random=7', 280.00, 180.00, 3, 5, 600, 934, 2, 311, 1, NOW(), DATE_ADD(NOW(), INTERVAL 8 DAY)),
('母婴用品特惠', 8, '婴儿纸尿裤组合装', 'https://picsum.photos/400/400?random=8', 198.00, 138.00, 5, 10, 1200, 2156, 6, 431, 1, NOW(), DATE_ADD(NOW(), INTERVAL 6 DAY));
"@

# 写入临时文件（使用UTF-8编码）
$tempFile = [System.IO.Path]::GetTempFileName()
[System.IO.File]::WriteAllText($tempFile, $insertSQL, [System.Text.Encoding]::UTF8)

# 执行SQL
Get-Content $tempFile -Encoding UTF8 | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

# 删除临时文件
Remove-Item $tempFile

Write-Host "✓ 数据插入完成" -ForegroundColor Green

# 验证数据
Write-Host "`n验证数据..." -ForegroundColor Yellow
$verifySQL = "SELECT id, activity_name, product_name, original_price, group_price FROM group_buying ORDER BY total_sold DESC LIMIT 5;"
Write-Output $verifySQL | mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 $MYSQL_DATABASE

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "修复完成!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n下一步:" -ForegroundColor Yellow
Write-Host "1. 重启后端: docker-compose up -d --build" -ForegroundColor White
Write-Host "2. 重新编译小程序" -ForegroundColor White
Write-Host "3. 测试拼团功能" -ForegroundColor White
