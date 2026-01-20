@echo off
chcp 65001 >nul
echo ======================================
echo 检查分类数据详情
echo ======================================
echo.

docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < 检查分类数据详情.sql

echo.
echo ======================================
echo 检查完成！
echo ======================================
pause
