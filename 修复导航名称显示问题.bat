@echo off
chcp 65001 >nul
echo ======================================
echo 修复导航名称显示问题
echo ======================================
echo.
echo 正在更新导航项名称...
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 修复导航名称显示问题.sql

echo.
echo ======================================
echo 修复完成！
echo ======================================
echo.
pause
