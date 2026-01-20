-- 为product表添加审核相关字段
-- 作者：系统
-- 日期：2025-11-29
-- 说明：支持商户端商品提交审核功能

ALTER TABLE product
ADD COLUMN audit_status INT DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核拒绝' AFTER sort_order,
ADD COLUMN audit_remark VARCHAR(500) DEFAULT NULL COMMENT '审核备注（拒绝原因等）' AFTER audit_status,
ADD COLUMN audit_time DATETIME DEFAULT NULL COMMENT '审核时间' AFTER audit_remark,
ADD COLUMN auditor_id BIGINT DEFAULT NULL COMMENT '审核人ID' AFTER audit_time;

-- 为现有商品设置默认审核状态为"审核通过"
UPDATE product SET audit_status = 1 WHERE audit_status IS NULL OR audit_status = 0;

-- 添加索引提升查询性能
CREATE INDEX idx_audit_status ON product(audit_status);
CREATE INDEX idx_shop_audit ON product(shop_id, audit_status);

