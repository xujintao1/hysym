@echo off
chcp 65001 >nul
echo ========================================
echo   查询Docker中MySQL的实际表结构
echo ========================================
echo.

echo [1] 查询所有表...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SHOW TABLES;"

echo.
echo [2] 查询users表结构...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DESCRIBE users;"

echo.
echo [3] 查询member_levels表结构...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DESCRIBE member_levels;"

echo.
echo [4] 查询products表结构...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DESCRIBE products;"

echo.
echo [5] 查询user_address表结构...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DESCRIBE user_address;"

echo.
echo [6] 查询points_record表结构...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; DESCRIBE points_record;"

echo.
echo ========================================
pause
