@echo off
chcp 65001 >nul
echo ======================================
echo 重新导入分类数据
echo ======================================
echo.
echo 正在导入分类数据...
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 重新导入分类数据.sql

echo.
echo ======================================
echo 导入完成！请检查上面的输出
echo ======================================
echo.
pause
