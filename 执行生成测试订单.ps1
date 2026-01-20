# 执行生成测试订单数据脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "生成测试订单数据" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 复制SQL文件到容器
Write-Host "[1/3] 复制SQL文件到Docker容器..." -ForegroundColor Yellow
docker cp "生成测试订单.sql" mall-member-mysql:/tmp/

# 2. 执行SQL
Write-Host "[2/3] 执行SQL脚本..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/生成测试订单.sql"

# 3. 验证结果
Write-Host "[3/3] 验证生成结果..." -ForegroundColor Yellow
Write-Host ""
Write-Host "订单统计：" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    order_status,
    CASE order_status
        WHEN 1 THEN '待支付'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '已发货'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
    END AS '状态',
    COUNT(*) AS '数量'
FROM \`order\`
GROUP BY order_status
ORDER BY order_status;
"

Write-Host ""
Write-Host "最新5条订单：" -ForegroundColor Green
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "
SELECT 
    order_no AS '订单号',
    receiver_name AS '收货人',
    total_amount AS '金额',
    CASE order_status
        WHEN 1 THEN '待支付'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '已发货'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
    END AS '状态',
    create_time AS '创建时间'
FROM \`order\`
ORDER BY create_time DESC
LIMIT 5;
"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✅ 测试数据生成完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "现在可以访问订单列表页面查看测试数据：" -ForegroundColor White
Write-Host "http://localhost:5173/order" -ForegroundColor Cyan
Write-Host ""

Read-Host "按Enter键退出"
