@echo off
chcp 65001 >nul
echo ================================================
echo   执行阶段1核心P0功能数据库脚本
echo ================================================
echo.

set DB_NAME=mall_member
set DB_USER=root
set SQL_FILE=backend\src\main\resources\sql\phase1-core-tables.sql

echo 数据库: %DB_NAME%
echo SQL文件: %SQL_FILE%
echo.
echo 请输入MySQL密码后按回车...
echo.

mysql -u %DB_USER% -p %DB_NAME% < %SQL_FILE%

if %errorlevel% equ 0 (
    echo.
    echo ✅ SQL脚本执行成功！
    echo.
    echo 已创建的表：
    echo   ✅ points_rule - 积分规则表
    echo   ✅ navigation - 导航管理表
    echo   ✅ navigation_icon - 图标库表
    echo   ✅ refund - 退款表
    echo   ✅ logistics_company - 物流公司表
    echo   ✅ order_logistics - 订单物流表
    echo.
    echo 初始化数据：
    echo   ✅ 10家物流公司
    echo   ✅ 7条积分规则
    echo   ✅ 10个导航项
    echo.
) else (
    echo.
    echo ❌ SQL脚本执行失败！
    echo 请检查：
    echo   1. MySQL服务是否运行
    echo   2. 数据库 mall_member 是否存在
    echo   3. 用户名和密码是否正确
    echo.
)

echo ================================================
pause
