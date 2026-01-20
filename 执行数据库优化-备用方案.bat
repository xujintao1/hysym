@echo off
REM ========================================
REM 商贸城会员系统 - 数据库优化工具（备用方案）
REM 用途：使用CMD批处理执行数据库优化
REM ========================================

echo ========================================
echo   商贸城会员系统 - 数据库优化工具
echo ========================================
echo.

REM 检查Docker容器是否运行
echo [检查] Docker容器状态...
docker ps --filter "name=mall-member-mysql" --format "{{.Status}}" >nul 2>&1
if errorlevel 1 (
    echo [错误] MySQL容器未运行！请先启动Docker容器。
    echo        执行: docker-compose up -d
    pause
    exit /b 1
)

echo [成功] MySQL容器运行中
echo.

:MENU
echo 请选择要执行的操作：
echo 1. 查看重复表统计
echo 2. 仅备份数据（不迁移）
echo 3. 执行数据迁移（包含备份）
echo 4. 验证迁移结果
echo 5. 删除重复表（谨慎！）
echo 6. 回滚到迁移前状态
echo 0. 退出
echo.

set /p choice="请输入选项 (0-6): "

if "%choice%"=="1" goto SHOW_STATS
if "%choice%"=="2" goto BACKUP
if "%choice%"=="3" goto MIGRATE
if "%choice%"=="4" goto VERIFY
if "%choice%"=="5" goto DELETE
if "%choice%"=="6" goto ROLLBACK
if "%choice%"=="0" goto EXIT
goto INVALID

:SHOW_STATS
echo.
echo [查看] 重复表统计...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT '购物车' as 功能模块, 'cart' as 旧表, 'shopping_cart' as 新表, (SELECT COUNT(*) FROM cart) as 旧表数据量, (SELECT COUNT(*) FROM shopping_cart) as 新表数据量 UNION ALL SELECT '积分记录', 'points_records', 'points_record', (SELECT COUNT(*) FROM points_records), (SELECT COUNT(*) FROM points_record) UNION ALL SELECT '用户地址', 'user_addresses', 'user_address', (SELECT COUNT(*) FROM user_addresses), (SELECT COUNT(*) FROM user_address);"
echo.
pause
goto MENU

:BACKUP
echo.
echo [备份] 开始备份数据...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; CREATE TABLE IF NOT EXISTS cart_backup AS SELECT * FROM cart; CREATE TABLE IF NOT EXISTS points_records_backup AS SELECT * FROM points_records; CREATE TABLE IF NOT EXISTS user_addresses_backup AS SELECT * FROM user_addresses; SELECT '备份完成' AS status;"
echo [成功] 备份完成！
echo.
pause
goto MENU

:MIGRATE
echo.
echo [警告] 即将执行数据迁移！
echo         这将把旧表数据迁移到新表中
set /p confirm="是否继续？(Y/N): "
if /i not "%confirm%"=="Y" (
    echo [取消] 操作已取消
    pause
    goto MENU
)

echo.
echo [执行] 数据迁移中...
echo [提示] 这可能需要几分钟，请耐心等待...
echo.

REM 复制SQL文件到容器
docker cp "数据库优化脚本.sql" mall-member-mysql:/tmp/migrate.sql

REM 在容器内执行SQL
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "source /tmp/migrate.sql"

REM 清理临时文件
docker exec mall-member-mysql rm /tmp/migrate.sql

echo.
echo [成功] 迁移脚本执行完成！
echo [提示] 请验证数据量是否一致（选择选项4）
echo.
pause
goto MENU

:VERIFY
echo.
echo [验证] 迁移结果...
docker exec mall-member-mysql mysql -uroot -p123456 -t -e "USE mall_member; SELECT '购物车数据' as 表名, (SELECT COUNT(*) FROM cart) as 原始数据量, (SELECT COUNT(*) FROM shopping_cart) as 迁移后数据量, (SELECT COUNT(*) FROM cart_backup) as 备份数据量; SELECT '积分记录' as 表名, (SELECT COUNT(*) FROM points_records) as 原始数据量, (SELECT COUNT(*) FROM points_record) as 迁移后数据量, (SELECT COUNT(*) FROM points_records_backup) as 备份数据量; SELECT '用户地址' as 表名, (SELECT COUNT(*) FROM user_addresses) as 原始数据量, (SELECT COUNT(*) FROM user_address) as 迁移后数据量, (SELECT COUNT(*) FROM user_addresses_backup) as 备份数据量;"
echo.
echo [提示] 如果'迁移后数据量' >= '原始数据量'，说明迁移成功
echo.
pause
goto MENU

:DELETE
echo.
echo ============================================
echo   警告！危险操作！
echo ============================================
echo   即将删除以下重复表：
echo   - cart
echo   - points_records
echo   - user_addresses
echo.
set /p confirm="确定要删除吗？(输入 DELETE 确认): "
if not "%confirm%"=="DELETE" (
    echo [取消] 操作已取消
    pause
    goto MENU
)

echo.
echo [删除] 删除重复表中...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DROP TABLE IF EXISTS cart; DROP TABLE IF EXISTS points_records; DROP TABLE IF EXISTS user_addresses; SELECT '重复表已删除' AS status;"
echo [成功] 删除完成！
echo.
pause
goto MENU

:ROLLBACK
echo.
echo [警告] 即将回滚数据！
echo         这将使用备份表恢复数据
set /p confirm="是否继续？(Y/N): "
if /i not "%confirm%"=="Y" (
    echo [取消] 操作已取消
    pause
    goto MENU
)

echo.
echo [回滚] 执行回滚中...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DROP TABLE IF EXISTS cart; CREATE TABLE cart AS SELECT * FROM cart_backup; DROP TABLE IF EXISTS points_records; CREATE TABLE points_records AS SELECT * FROM points_records_backup; DROP TABLE IF EXISTS user_addresses; CREATE TABLE user_addresses AS SELECT * FROM user_addresses_backup; SELECT '数据已回滚到迁移前状态' AS status;"
echo [成功] 回滚完成！
echo.
pause
goto MENU

:INVALID
echo.
echo [错误] 无效的选项！
echo.
pause
goto MENU

:EXIT
echo.
echo [退出] 感谢使用数据库优化工具
echo.
pause
exit /b 0
