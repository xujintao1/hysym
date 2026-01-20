@echo off
chcp 65001 >nul
echo ========================================
echo   删除重复表和备份表
echo ========================================
echo.

echo [警告] 即将删除以下表：
echo   - cart (旧表)
echo   - points_records (旧表)
echo   - user_addresses (旧表)
echo   - cart_backup (备份表)
echo   - points_records_backup (备份表)
echo   - user_addresses_backup (备份表)
echo.

set /p confirm="确定要删除吗？(输入 YES 确认): "
if not "%confirm%"=="YES" (
    echo [取消] 操作已取消
    pause
    exit /b 0
)

echo.
echo [执行] 正在删除表...
echo.

REM 方法1：直接执行SQL命令
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DROP TABLE IF EXISTS cart; DROP TABLE IF EXISTS points_records; DROP TABLE IF EXISTS user_addresses; DROP TABLE IF EXISTS cart_backup; DROP TABLE IF EXISTS points_records_backup; DROP TABLE IF EXISTS user_addresses_backup; SELECT '✅ 所有表已删除' AS status;"

if errorlevel 1 (
    echo [错误] 删除失败！
    pause
    exit /b 1
)

echo.
echo [验证] 检查删除结果...
echo.

docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT '检查旧表' AS 说明; SELECT COUNT(*) as 旧表数量 FROM information_schema.tables WHERE table_schema='mall_member' AND table_name IN ('cart', 'points_records', 'user_addresses'); SELECT '检查备份表' AS 说明; SELECT COUNT(*) as 备份表数量 FROM information_schema.tables WHERE table_schema='mall_member' AND table_name LIKE '%%backup%%';"

echo.
echo [成功] 删除完成！
echo.
echo 接下来执行后端代码清理...
echo.

pause

REM 调用后端代码删除脚本
if exist "删除重复Controller.bat" (
    call "删除重复Controller.bat"
) else (
    echo [提示] 请手动删除重复的Controller文件
)

pause
