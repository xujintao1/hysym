# 执行生成退款和购物车测试数据脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "生成退款和购物车测试数据" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 复制SQL文件到容器
Write-Host "[1/3] 复制SQL文件到Docker容器..." -ForegroundColor Yellow
docker cp "生成退款和购物车测试数据.sql" mall-member-mysql:/tmp/

# 2. 执行SQL
Write-Host "[2/3] 执行SQL脚本..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/生成退款和购物车测试数据.sql"

# 3. 验证结果
Write-Host "[3/3] 验证生成结果..." -ForegroundColor Yellow
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "退款数据统计" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    status,
    CASE status
        WHEN 1 THEN '待审核'
        WHEN 2 THEN '已同意'
        WHEN 3 THEN '已拒绝'
    END AS '状态',
    COUNT(*) AS '数量',
    SUM(amount) AS '总金额'
FROM refund
GROUP BY status
ORDER BY status;
"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "购物车数据统计" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    CASE 
        WHEN DATEDIFF(NOW(), create_time) <= 30 THEN '活跃'
        ELSE '过期'
    END AS '状态',
    COUNT(*) AS '商品数',
    COUNT(DISTINCT user_id) AS '用户数',
    SUM(quantity) AS '总数量'
FROM shopping_cart
GROUP BY CASE 
    WHEN DATEDIFF(NOW(), create_time) <= 30 THEN '活跃'
    ELSE '过期'
END;
"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "最新退款记录（前5条）" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    refund_no AS '退款单号',
    order_no AS '订单号',
    amount AS '退款金额',
    CASE status
        WHEN 1 THEN '待审核'
        WHEN 2 THEN '已同意'
        WHEN 3 THEN '已拒绝'
    END AS '状态',
    reason AS '退款原因'
FROM refund
ORDER BY create_time DESC
LIMIT 5;
"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "购物车商品分布TOP5" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    product_id AS '商品ID',
    COUNT(*) AS '加入次数',
    SUM(quantity) AS '总数量'
FROM shopping_cart
WHERE DATEDIFF(NOW(), create_time) <= 30
GROUP BY product_id
ORDER BY COUNT(*) DESC
LIMIT 5;
"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✅ 测试数据生成完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "现在可以访问以下页面查看测试数据：" -ForegroundColor White
Write-Host "退款管理：http://localhost:5173/order/refund" -ForegroundColor Cyan
Write-Host "购物车分析：http://localhost:5173/order/cart" -ForegroundColor Cyan
Write-Host ""

Read-Host "按Enter键退出"
