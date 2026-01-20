@echo off
chcp 65001 >nul
echo ======================================
echo 彻底修复MySQL字符集问题
echo ======================================
echo.
echo 正在修复数据库和表的字符集...
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 彻底修复字符集问题.sql

echo.
echo ======================================
echo 修复完成！
echo 请查看上面的输出验证结果
echo ======================================
echo.
echo 如果还有问题，请按照以下步骤：
echo 1. 停止所有容器: docker compose down
echo 2. 删除MySQL数据卷: docker volume rm mall-member-system_mysql_data
echo 3. 重新启动: docker compose up -d --build
echo.
pause
