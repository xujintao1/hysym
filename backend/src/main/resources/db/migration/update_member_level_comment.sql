-- 更新 member_user 表的 member_level 字段注释
-- 调整会员等级语义：0-普通用户（非会员），1-普通会员，2-银卡会员，3-金卡会员，4-钻石会员

USE mall_member;

-- 修改 member_level 字段的默认值为 0（普通用户）
ALTER TABLE member_user 
MODIFY COLUMN member_level TINYINT DEFAULT 0 COMMENT '会员等级：0-普通用户（非会员），1-普通会员，2-银卡会员，3-金卡会员，4-钻石会员';

-- 如果需要，可以将现有的 member_level = 1 的用户保持不变
-- 因为他们已经是会员了
