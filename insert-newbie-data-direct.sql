USE mall_member;
SET NAMES utf8mb4;
TRUNCATE TABLE newbie_package;

INSERT INTO newbie_package (name, description, cover_image, coupon_ids, valid_days, receive_condition, total_limit, user_limit, receive_count, use_count, status, sort_order, create_time, update_time) VALUES ('银泰新人限时礼遇', '好货保真直降 专享福利不停 3张专属优惠券', 'https://picsum.photos/750/400?random=newbie1', '1,2,3', 7, 'new_user', 10000, 1, 1234, 856, 1, 1, NOW(), NOW());

INSERT INTO newbie_package (name, description, cover_image, coupon_ids, valid_days, receive_condition, total_limit, user_limit, receive_count, use_count, status, sort_order, create_time, update_time) VALUES ('品类专享福利包', '美妆护肤专享 大牌直降优惠 4张品类券', 'https://picsum.photos/750/400?random=newbie2', '4,5,6,7', 15, 'new_user', 5000, 1, 678, 423, 1, 2, NOW(), NOW());

INSERT INTO newbie_package (name, description, cover_image, coupon_ids, valid_days, receive_condition, total_limit, user_limit, receive_count, use_count, status, sort_order, create_time, update_time) VALUES ('会员升级福利', '升级会员专享 更多权益解锁 5张超值券', 'https://picsum.photos/750/400?random=newbie3', '8,9,10,11,12', 30, 'vip_user', 3000, 1, 234, 156, 1, 3, NOW(), NOW());

INSERT INTO newbie_package (name, description, cover_image, coupon_ids, valid_days, receive_condition, total_limit, user_limit, receive_count, use_count, status, sort_order, create_time, update_time) VALUES ('首次登录礼包', '欢迎回来 开启购物之旅 2张通用券', 'https://picsum.photos/750/400?random=newbie4', '13,14', 7, 'first_login', 0, 1, 5678, 3421, 1, 4, NOW(), NOW());

SELECT id, name, description FROM newbie_package ORDER BY sort_order;
