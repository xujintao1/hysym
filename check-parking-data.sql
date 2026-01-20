-- 检查停车场相关数据

-- 1. 查看停车场表数据
SELECT '========== 停车场列表 ==========' AS info;
SELECT * FROM parking_lot ORDER BY id;

-- 2. 统计停车场数量
SELECT '========== 停车场统计 ==========' AS info;
SELECT 
    COUNT(*) AS total_lots,
    SUM(total_spaces) AS total_spaces,
    SUM(available_spaces) AS available_spaces,
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS active_lots,
    SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS inactive_lots
FROM parking_lot;

-- 3. 查看停车记录
SELECT '========== 最近10条停车记录 ==========' AS info;
SELECT 
    pr.*,
    pl.name AS parking_lot_name
FROM parking_record pr
LEFT JOIN parking_lot pl ON pr.parking_lot_id = pl.id
ORDER BY pr.id DESC
LIMIT 10;

-- 4. 查看用户车牌绑定
SELECT '========== 用户车牌列表 ==========' AS info;
SELECT * FROM user_car_plate ORDER BY id DESC LIMIT 10;

-- 5. 查看停车优惠券
SELECT '========== 停车优惠券 ==========' AS info;
SELECT * FROM parking_coupon ORDER BY id DESC LIMIT 10;

-- 6. 检查表结构
SELECT '========== parking_lot 表结构 ==========' AS info;
DESCRIBE parking_lot;
