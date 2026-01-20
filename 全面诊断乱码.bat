@echo off
chcp 65001 >nul
echo ========================================
echo 全面诊断中文乱码问题
echo ========================================
echo.

echo [步骤1] 检查MySQL服务器字符集配置
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 -e "SHOW VARIABLES LIKE 'character%%';"
echo.
echo.

echo [步骤2] 检查数据库和表的字符集
echo ----------------------------------------
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT @@character_set_database, @@collation_database;"
docker exec mall-member-mysql mysql -uroot -p123456 -e "SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'mall_member';" | findstr /V "TABLE_NAME"
echo.
echo.

echo [步骤3] 检查实际数据内容（重要）
echo ----------------------------------------
echo --- 检查shop表 ---
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 -e "USE mall_member; SELECT id, shop_name, CHAR_LENGTH(shop_name) as len FROM shop LIMIT 3;"
echo.

echo --- 检查HEX编码（用于判断存储是否正确）---
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT shop_name, HEX(shop_name) FROM shop LIMIT 1;"
echo.

echo --- 检查brand表 ---
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 -e "USE mall_member; SELECT id, brand_name FROM brand LIMIT 3;"
echo.

echo --- 检查product表 ---
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 -e "USE mall_member; SELECT id, product_name FROM product LIMIT 3;"
echo.
echo.

echo [步骤4] 测试后端API响应
echo ----------------------------------------
echo 请手动访问以下URL并检查响应：
echo http://localhost:8080/api/shop/list
echo http://localhost:8080/api/brand/list
echo.
echo 等待后端启动...
timeout /t 5 /nobreak >nul
echo.

echo [步骤5] 检查后端容器日志（最近20行）
echo ----------------------------------------
docker logs --tail 20 mall-member-backend
echo.
echo.

echo ========================================
echo 诊断完成！
echo ========================================
echo.
echo 📋 判断标准：
echo 1. 如果HEX值正常（中文是E开头的3字节），但显示乱码 → 是读取时的字符集问题
echo 2. 如果HEX值本身就乱（不是E开头），说明插入时就错了 → 需要重新插入数据
echo 3. 如果MySQL显示正常，但前端乱码 → 检查后端API响应编码
echo.
pause
