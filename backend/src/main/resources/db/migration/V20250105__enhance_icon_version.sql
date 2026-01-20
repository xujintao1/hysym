-- 增强图标版本管理功能

-- 1. 扩展版本表，添加快照和状态字段
ALTER TABLE system_icon_version 
ADD COLUMN IF NOT EXISTS icon_snapshot JSON COMMENT '图标配置快照（JSON格式，保存当时所有图标配置）',
ADD COLUMN IF NOT EXISTS is_current TINYINT(1) DEFAULT 0 COMMENT '是否当前生效版本：1-是，0-否',
ADD COLUMN IF NOT EXISTS operation_type VARCHAR(20) DEFAULT 'update' COMMENT '操作类型：update-更新，rollback-回退';

-- 2. 创建图标操作日志表
CREATE TABLE IF NOT EXISTS system_icon_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：upload-上传，update-更新，delete-删除，rollback-回退，publish-发布',
    icon_key VARCHAR(50) COMMENT '图标标识（单个图标操作时）',
    icon_name VARCHAR(100) COMMENT '图标名称',
    version_before VARCHAR(20) COMMENT '操作前版本',
    version_after VARCHAR(20) COMMENT '操作后版本',
    detail TEXT COMMENT '操作详情（JSON格式）',
    operator VARCHAR(50) NOT NULL COMMENT '操作人',
    operator_ip VARCHAR(50) COMMENT '操作人IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY idx_operation_type (operation_type),
    KEY idx_icon_key (icon_key),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图标操作日志表';

-- 3. 将当前最新版本标记为生效版本
UPDATE system_icon_version 
SET is_current = 1 
WHERE id = (SELECT max_id FROM (SELECT MAX(id) as max_id FROM system_icon_version) AS t);
