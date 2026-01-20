@echo off
chcp 65001 >nul
echo ======================================
echo 彻底修复导航表字符集
echo ======================================
echo.
echo 正在修复navigation_items表的字符集问题...
echo 1. 修改表字符集为utf8mb4_unicode_ci
echo 2. 清空表数据
echo 3. 重新插入15个导航项（带中文）
echo 4. 验证数据和字符集
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 彻底修复导航表字符集.sql

echo.
echo ======================================
echo 修复完成！
echo ======================================
echo.
echo 请检查上面的输出，确认：
echo 1. 15个导航项都显示正确的中文名称
echo 2. 分类馆关联验证没有报错
echo 3. 两个表的Collation都是utf8mb4_unicode_ci
echo.
pause
