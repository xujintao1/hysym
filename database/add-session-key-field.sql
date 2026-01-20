-- 为member_user表添加session_key字段
-- 用于存储微信登录的session_key

USE mall_member;

-- 添加session_key字段（如果已存在会报错，可以忽略）
ALTER TABLE member_user 
ADD COLUMN session_key VARCHAR(200) NULL COMMENT '微信session_key' AFTER unionid;

-- 显示表结构
DESCRIBE member_user;
