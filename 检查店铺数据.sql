-- 检查店铺数据的SQL
USE mall_member;

-- 1. 查看所有店铺的状态
SELECT 
    id,
    shop_name AS '店铺名称',
    CASE 
        WHEN status = 0 THEN '停业'
        WHEN status = 1 THEN '营业中'
        ELSE '未知'
    END AS '状态',
    status AS '状态值',
    shop_logo AS 'Logo',
    address AS '地址',
    deleted AS '已删除',
    create_time AS '创建时间'
FROM shop
ORDER BY create_time DESC;

-- 2. 统计店铺状态分布
SELECT 
    CASE 
        WHEN status = 0 THEN '停业'
        WHEN status = 1 THEN '营业中'
        ELSE '未知'
    END AS '状态',
    COUNT(*) AS '数量'
FROM shop
WHERE deleted = 0
GROUP BY status;

-- 3. 查看营业中的店铺（这是API返回的数据）
SELECT 
    id,
    shop_name AS '店铺名称',
    shop_logo AS 'Logo',
    shop_desc AS '描述',
    status AS '状态',
    create_time AS '创建时间'
FROM shop
WHERE status = 1 AND deleted = 0
ORDER BY create_time DESC;

-- 4. 检查是否有NULL或错误的状态值
SELECT 
    id,
    shop_name AS '店铺名称',
    status AS '状态值',
    deleted AS '已删除'
FROM shop
WHERE status IS NULL OR status NOT IN (0, 1) OR deleted IS NULL;
