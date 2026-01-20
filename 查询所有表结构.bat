@echo off
chcp 65001 >nul
echo ========================================
echo   导出所有表结构到文件
echo ========================================
echo.

echo [执行中] 正在导出所有表结构...

docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SHOW TABLES;" > all_tables.txt

echo.
echo [完成] 表名列表已保存到: all_tables.txt
echo.

REM 导出每个表的结构
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SHOW FULL TABLES WHERE Table_type = 'BASE TABLE';" > tables_list.txt

echo [执行中] 正在导出所有表的详细结构...
docker exec mall-member-mysql mysqldump -uroot -p123456 --no-data --compact mall_member > all_tables_schema.sql

echo.
echo [完成] 表结构已导出到: all_tables_schema.sql
echo.

echo ========================================
echo 现在可以查看文件了解所有表结构
echo ========================================
pause
