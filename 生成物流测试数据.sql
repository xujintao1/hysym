USE mall_member;

-- ========================================
-- 1. 物流公司测试数据
-- ========================================

-- 清空现有数据
TRUNCATE TABLE logistics_company;

-- 插入主流物流公司数据
INSERT INTO logistics_company (code, name, logo, status, sort_order, create_time) VALUES
-- 顺丰速运
('SF', '顺丰速运', 'https://via.placeholder.com/100x40/FF6B00/FFFFFF?text=SF', 1, 1, NOW()),
-- 京东物流
('JD', '京东物流', 'https://via.placeholder.com/100x40/E3170D/FFFFFF?text=JD', 1, 2, NOW()),
-- 圆通速递
('YTO', '圆通速递', 'https://via.placeholder.com/100x40/0066CC/FFFFFF?text=YTO', 1, 3, NOW()),
-- 中通快递
('ZTO', '中通快递', 'https://via.placeholder.com/100x40/FFD700/333333?text=ZTO', 1, 4, NOW()),
-- 申通快递
('STO', '申通快递', 'https://via.placeholder.com/100x40/00A0E9/FFFFFF?text=STO', 1, 5, NOW()),
-- 韵达速递
('YD', '韵达速递', 'https://via.placeholder.com/100x40/00A651/FFFFFF?text=YD', 1, 6, NOW()),
-- 百世快递
('BEST', '百世快递', 'https://via.placeholder.com/100x40/FF6600/FFFFFF?text=BEST', 1, 7, NOW()),
-- 德邦快递
('DBL', '德邦快递', 'https://via.placeholder.com/100x40/E60012/FFFFFF?text=DBL', 1, 8, NOW()),
-- 天天快递
('HHTT', '天天快递', 'https://via.placeholder.com/100x40/FF9900/FFFFFF?text=HHTT', 1, 9, NOW()),
-- 极兔速递
('JTEXPRESS', '极兔速递', 'https://via.placeholder.com/100x40/FF0000/FFFFFF?text=JT', 1, 10, NOW()),
-- EMS
('EMS', 'EMS中国邮政', 'https://via.placeholder.com/100x40/009900/FFFFFF?text=EMS', 1, 11, NOW()),
-- 菜鸟速递
('CAINIAO', '菜鸟速递', 'https://via.placeholder.com/100x40/FF6600/FFFFFF?text=CN', 1, 12, NOW()),
-- 邮政快递包裹
('YZPY', '邮政快递包裹', 'https://via.placeholder.com/100x40/006633/FFFFFF?text=YZ', 1, 13, NOW()),
-- 宅急送
('ZJS', '宅急送', 'https://via.placeholder.com/100x40/CC0000/FFFFFF?text=ZJS', 1, 14, NOW()),
-- 速尔快递
('SURE', '速尔快递', 'https://via.placeholder.com/100x40/0099CC/FFFFFF?text=SURE', 1, 15, NOW());

-- ========================================
-- 2. 创建运费模板表（如果不存在）
-- ========================================

CREATE TABLE IF NOT EXISTS freight_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type TINYINT NOT NULL DEFAULT 1 COMMENT '计费方式：1-按件数 2-按重量 3-按体积',
    is_free_shipping TINYINT NOT NULL DEFAULT 0 COMMENT '是否包邮：0-否 1-是',
    free_shipping_amount DECIMAL(10,2) DEFAULT NULL COMMENT '包邮金额（满X元包邮）',
    free_shipping_count INT DEFAULT NULL COMMENT '包邮件数（满X件包邮）',
    default_first_unit INT NOT NULL DEFAULT 1 COMMENT '首件/首重/首体积',
    default_first_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '首费',
    default_continue_unit INT NOT NULL DEFAULT 1 COMMENT '续件/续重/续体积',
    default_continue_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '续费',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_template_type (template_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';

-- ========================================
-- 3. 运费模板测试数据
-- ========================================

-- 清空现有数据
TRUNCATE TABLE freight_template;

-- 插入运费模板数据
INSERT INTO freight_template (
    template_name, template_type, is_free_shipping, free_shipping_amount, free_shipping_count,
    default_first_unit, default_first_fee, default_continue_unit, default_continue_fee,
    status, sort_order, create_time
) VALUES
-- 1. 全国包邮模板
('全国包邮', 1, 1, NULL, NULL, 1, 0.00, 1, 0.00, 1, 1, NOW()),

-- 2. 满99元包邮
('满99元包邮', 1, 1, 99.00, NULL, 1, 8.00, 1, 2.00, 1, 2, NOW()),

-- 3. 满199元包邮
('满199元包邮', 1, 1, 199.00, NULL, 1, 10.00, 1, 3.00, 1, 3, NOW()),

-- 4. 满3件包邮
('满3件包邮', 1, 1, NULL, 3, 1, 6.00, 1, 2.00, 1, 4, NOW()),

-- 5. 按件计费（标准快递）
('标准快递-按件', 1, 0, NULL, NULL, 1, 8.00, 1, 2.00, 1, 5, NOW()),

-- 6. 按件计费（经济快递）
('经济快递-按件', 1, 0, NULL, NULL, 1, 5.00, 1, 1.50, 1, 6, NOW()),

-- 7. 按重量计费（首重1kg）
('标准快递-按重量', 2, 0, NULL, NULL, 1, 10.00, 1, 5.00, 1, 7, NOW()),

-- 8. 按重量计费（首重0.5kg）
('轻小件快递-按重量', 2, 0, NULL, NULL, 1, 6.00, 1, 3.00, 1, 8, NOW()),

-- 9. 大件物流（按重量）
('大件物流-按重量', 2, 0, NULL, NULL, 5, 30.00, 5, 15.00, 1, 9, NOW()),

-- 10. 按体积计费
('大件物流-按体积', 3, 0, NULL, NULL, 1, 50.00, 1, 20.00, 1, 10, NOW()),

-- 11. 生鲜配送（满50包邮）
('生鲜配送', 1, 1, 50.00, NULL, 1, 12.00, 1, 3.00, 1, 11, NOW()),

-- 12. 同城配送
('同城配送', 1, 0, NULL, NULL, 1, 5.00, 1, 0.00, 1, 12, NOW()),

-- 13. 次日达（满150包邮）
('次日达快递', 1, 1, 150.00, NULL, 1, 15.00, 1, 5.00, 1, 13, NOW()),

-- 14. 特快专递
('特快专递', 1, 0, NULL, NULL, 1, 20.00, 1, 8.00, 1, 14, NOW()),

-- 15. 偏远地区
('偏远地区配送', 1, 0, NULL, NULL, 1, 15.00, 1, 5.00, 1, 15, NOW());

-- ========================================
-- 4. 创建运费模板区域配置表（可选）
-- ========================================

CREATE TABLE IF NOT EXISTS freight_template_region (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '配置ID',
    template_id BIGINT NOT NULL COMMENT '模板ID',
    region_name VARCHAR(100) NOT NULL COMMENT '区域名称',
    province_codes TEXT COMMENT '省份代码列表（逗号分隔）',
    first_unit INT NOT NULL DEFAULT 1 COMMENT '首件/首重/首体积',
    first_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '首费',
    continue_unit INT NOT NULL DEFAULT 1 COMMENT '续件/续重/续体积',
    continue_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '续费',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_template_id (template_id),
    FOREIGN KEY (template_id) REFERENCES freight_template(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板区域配置表';

-- 插入区域配置示例
INSERT INTO freight_template_region (template_id, region_name, province_codes, first_unit, first_fee, continue_unit, continue_fee) VALUES
-- 标准快递的区域配置
(5, '江浙沪地区', '310000,320000,330000', 1, 6.00, 1, 1.50),
(5, '偏远地区', '540000,630000,650000', 1, 15.00, 1, 5.00),

-- 大件物流的区域配置
(9, '华东地区', '310000,320000,330000,340000,350000,360000,370000', 5, 25.00, 5, 12.00),
(9, '西北地区', '610000,620000,630000,640000,650000', 5, 40.00, 5, 20.00);

-- ========================================
-- 验证数据
-- ========================================

SELECT '物流公司数据统计' AS '类型', COUNT(*) AS '数量', 
       SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量'
FROM logistics_company
UNION ALL
SELECT '运费模板数据统计', COUNT(*), 
       SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END)
FROM freight_template
UNION ALL
SELECT '区域配置数据统计', COUNT(*), COUNT(*)
FROM freight_template_region;

-- 显示物流公司列表
SELECT id, code, name, status, sort_order FROM logistics_company ORDER BY sort_order;

-- 显示运费模板列表
SELECT id, template_name, 
       CASE template_type 
           WHEN 1 THEN '按件数' 
           WHEN 2 THEN '按重量' 
           WHEN 3 THEN '按体积' 
       END AS '计费方式',
       CASE is_free_shipping 
           WHEN 1 THEN '是' 
           ELSE '否' 
       END AS '包邮',
       CONCAT(default_first_unit, '件/', default_first_fee, '元') AS '首费',
       CONCAT(default_continue_unit, '件/', default_continue_fee, '元') AS '续费',
       status
FROM freight_template 
ORDER BY sort_order;

SELECT '✅ 物流公司和运费模板测试数据生成完成！' AS '状态';
