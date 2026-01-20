@echo off
chcp 65001 >nul
echo ======================================
echo 修复分类表字符集
echo ======================================
echo.

docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < 修复分类表字符集.sql

echo.
echo ======================================
echo 修复完成！
echo ======================================
pause
