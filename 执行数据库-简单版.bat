@echo off
chcp 65001 >nul
echo ================================================
echo   执行阶段1数据库脚本
echo ================================================
echo.

echo 请按照以下步骤手动执行：
echo.
echo 1. 打开MySQL命令行或MySQL Workbench
echo.
echo 2. 连接到数据库后，执行以下命令：
echo.
echo    USE mall_member;
echo.
echo 3. 复制以下SQL语句执行：
echo.
type backend\src\main\resources\sql\phase1-core-tables.sql
echo.
echo ================================================
echo.
echo 或者在MySQL命令行中执行：
echo mysql -u root -p
echo USE mall_member;
echo source d:/商贸城会员系统/backend/src/main/resources/sql/phase1-core-tables.sql
echo.
pause
