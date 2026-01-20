@echo off
chcp 65001 >nul
echo ========================================
echo 修复数据库中的图片URL
echo ========================================
echo.

echo [执行SQL修复...]
docker exec -i mall-member-mysql mysql -uroot -p123456 < 修复图片URL.sql

echo.
echo ========================================
echo ✅ 修复完成！
echo ========================================
echo.
echo 说明:
echo - 已将所有cdn.example.com的图片URL替换为placeholder占位图
echo - 使用via.placeholder.com提供的占位图服务
echo - 刷新前端页面即可看到效果
echo.
pause
