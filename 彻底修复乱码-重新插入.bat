@echo off
chcp 65001 >nul
echo ========================================
echo 彻底修复乱码 - 清空并重新插入数据
echo ========================================
echo.

echo ⚠️  警告：此操作将清空所有测试数据并重新插入！
echo.
set /p confirm="确定继续吗？(输入 YES 继续): "
if /i not "%confirm%"=="YES" (
    echo 操作已取消
    pause
    exit /b 0
)
echo.

echo [1/6] 设置MySQL字符集
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 -e "ALTER DATABASE mall_member CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo ✅ 数据库字符集已设置
echo.

echo [2/6] 修改所有表的字符集
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE shop CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE brand CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE product CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE product_category CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE promotions CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "ALTER TABLE system_config CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo ✅ 表字符集已修改
echo.

echo [3/6] 清空现有数据
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SET FOREIGN_KEY_CHECKS=0; TRUNCATE TABLE promotions; TRUNCATE TABLE group_buying; TRUNCATE TABLE system_config; SET FOREIGN_KEY_CHECKS=1;"
echo ✅ 旧数据已清空
echo.

echo [4/6] 复制新的SQL文件到容器
echo ----------------------------------------
docker cp "正确插入3个表.sql" mall-member-mysql:/tmp/insert-data.sql
echo ✅ SQL文件已复制
echo.

echo [5/6] 使用UTF-8编码插入数据
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SET NAMES utf8mb4; SET CHARACTER_SET_CLIENT=utf8mb4; SET CHARACTER_SET_RESULTS=utf8mb4; source /tmp/insert-data.sql;"
echo ✅ 数据已插入
echo.

echo [6/6] 验证数据
echo ----------------------------------------
echo --- 检查promotions表 ---
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, title FROM promotions;"
echo.
echo --- 检查system_config表 ---
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT config_key, config_value FROM system_config LIMIT 5;"
echo.

echo ========================================
echo 🎉 修复完成！
echo ========================================
echo.
echo 📋 下一步操作：
echo 1. 重启后端容器: docker restart mall-member-backend
echo 2. 等待30秒让服务完全启动
echo 3. 访问前端页面验证数据显示
echo.
echo 如果还是乱码，请运行: 测试后端响应编码.ps1
echo.
pause
