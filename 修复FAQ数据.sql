-- 修复FAQ数据乱码问题
-- 执行方式：docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < 修复FAQ数据.sql

USE mall_member;
SET NAMES utf8mb4;

-- 1. 删除旧的FAQ数据（可能是乱码的）
DELETE FROM system_config WHERE config_group = 'FAQ';

-- 2. 插入正确的FAQ数据
INSERT INTO system_config (config_group, config_key, config_value, sort_order) VALUES
('FAQ', '如何开通会员卡？', '进入"我的"页面，点击"开通商贸城会员卡"按钮，按照提示完成开卡流程即可。', 1),
('FAQ', '会员卡如何充值？', '进入会员卡页面，点击"充值"按钮，选择充值金额后完成支付即可。', 2),
('FAQ', '如何使用优惠券？', '在结算时，系统会自动显示可用优惠券，选择需要使用的优惠券即可抵扣。', 3),
('FAQ', '积分如何获取？', '通过消费、签到、参与活动等方式可以获取积分，消费1元可获得1积分。', 4),
('FAQ', '订单如何取货？', '下单成功后，前往商户门店，出示取货码即可完成取货。', 5),
('FAQ', '如何申请退款？', '进入"我的订单"，找到需要退款的订单，点击"申请退款"按钮提交退款申请。', 6);

SELECT '✅ FAQ数据修复完成' AS status;
SELECT config_key AS '问题', config_value AS '答案' FROM system_config WHERE config_group = 'FAQ' ORDER BY sort_order;
