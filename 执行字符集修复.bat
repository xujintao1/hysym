@echo off
chcp 65001 >nul
echo ========================================
echo 修复数据库字符集和乱码问题
echo ========================================
echo.

echo [1/3] 复制SQL文件到Docker容器...
docker cp "修复中文乱码.sql" mall-member-mysql:/tmp/fix-charset.sql
if %errorlevel% neq 0 (
    echo ❌ 复制失败
    pause
    exit /b 1
)
echo ✅ 复制成功
echo.

echo [2/3] 执行字符集修复...
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/fix-charset.sql"
if %errorlevel% neq 0 (
    echo ❌ 执行失败
    pause
    exit /b 1
)
echo ✅ 字符集修复成功
echo.

echo [3/3] 重新插入正确的测试数据...
docker cp "正确插入3个表.sql" mall-member-mysql:/tmp/reinsert.sql
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "DELETE FROM promotions; DELETE FROM group_buying; DELETE FROM system_config;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "source /tmp/reinsert.sql"
echo ✅ 数据重新插入成功
echo.

echo ========================================
echo 🎉 所有修复完成！
echo ========================================
echo.
echo 建议操作：
echo 1. 重启后端服务
echo 2. 刷新前端页面
echo 3. 检查数据是否正常显示
echo.
pause
