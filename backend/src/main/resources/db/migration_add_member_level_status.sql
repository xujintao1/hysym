-- 为member_levels表添加status字段
ALTER TABLE member_levels 
ADD COLUMN status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用' 
AFTER description;

-- 更新现有数据，将status设置为1（启用）
UPDATE member_levels SET status = 1 WHERE status IS NULL;
