@echo off
chcp 65001 >nul
echo ========================================
echo 修复 user_coupon 表 - 添加 coupon_code 字段
echo ========================================
echo.

echo [执行SQL修复...]
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "ALTER TABLE user_coupon ADD COLUMN coupon_code VARCHAR(50) COMMENT '优惠券码' AFTER coupon_id;"

echo.
echo [为现有数据生成优惠券码...]
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "UPDATE user_coupon SET coupon_code = CONCAT('COUPON', DATE_FORMAT(receive_time, '%%Y%%m%%d'), LPAD(id, 6, '0'));"

echo.
echo [验证表结构...]
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE user_coupon;"

echo.
echo [查看数据示例...]
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, user_id, coupon_id, coupon_code, status FROM user_coupon LIMIT 5;"

echo.
echo ========================================
echo ✅ 修复完成！
echo ========================================
echo.
pause
