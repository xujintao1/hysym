-- 更新物流公司表结构，添加缺失字段
ALTER TABLE `logistics_company` 
ADD COLUMN `website` VARCHAR(200) COMMENT '官网地址' AFTER `logo`,
ADD COLUMN `api_url` VARCHAR(500) COMMENT 'API地址' AFTER `website`,
ADD COLUMN `api_key` VARCHAR(200) COMMENT 'API密钥' AFTER `api_url`,
ADD COLUMN `contact_phone` VARCHAR(20) COMMENT '联系电话' AFTER `api_key`,
ADD COLUMN `remark` VARCHAR(500) COMMENT '备注' AFTER `contact_phone`,
ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 更新现有数据，添加一些示例信息
UPDATE `logistics_company` SET 
    website = CASE code
        WHEN 'SF' THEN 'https://www.sf-express.com'
        WHEN 'YTO' THEN 'https://www.yto.net.cn'
        WHEN 'ZTO' THEN 'https://www.zto.com'
        WHEN 'STO' THEN 'https://www.sto.cn'
        WHEN 'YD' THEN 'https://www.yundaex.com'
        WHEN 'JTSD' THEN 'https://www.jtexpress.com.cn'
        WHEN 'JD' THEN 'https://www.jdl.com'
        WHEN 'EMS' THEN 'https://www.ems.com.cn'
        WHEN 'BEST' THEN 'https://www.800best.com'
        WHEN 'DBKD' THEN 'https://www.deppon.com'
    END,
    contact_phone = CASE code
        WHEN 'SF' THEN '95338'
        WHEN 'YTO' THEN '95554'
        WHEN 'ZTO' THEN '95311'
        WHEN 'STO' THEN '95543'
        WHEN 'YD' THEN '95546'
        WHEN 'JTSD' THEN '95719'
        WHEN 'JD' THEN '950616'
        WHEN 'EMS' THEN '11183'
        WHEN 'BEST' THEN '95320'
        WHEN 'DBKD' THEN '95353'
    END,
    api_url = CONCAT('https://api.logistics.com/track/', code),
    remark = CONCAT(name, '官方物流服务')
WHERE code IN ('SF', 'YTO', 'ZTO', 'STO', 'YD', 'JTSD', 'JD', 'EMS', 'BEST', 'DBKD');

SELECT '✅ 物流公司表结构更新完成' AS '状态';
