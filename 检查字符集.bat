@echo off
chcp 65001 >nul
echo ========================================
echo 检查数据库字符集配置
echo ========================================
echo.

echo [检查MySQL服务器字符集]
docker exec mall-member-mysql mysql -uroot -p123456 -e "SHOW VARIABLES LIKE 'character_set%';"
echo.

echo [检查数据库字符集]
docker exec mall-member-mysql mysql -uroot -p123456 -e "SELECT @@character_set_database, @@collation_database;"
echo.

echo [检查表字符集]
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'mall_member' LIMIT 10;"
echo.

echo [检查实际数据]
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, shop_name, HEX(shop_name) as hex_value FROM shop LIMIT 3;"
echo.

pause
