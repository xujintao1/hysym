@echo off
chcp 65001 >nul
echo ==========================================
echo   安装商品管理功能所需依赖
echo ==========================================
echo.
echo 正在安装 vuedraggable（用于图片拖拽排序）...
echo.

call npm install vuedraggable@next

echo.
echo ==========================================
echo   安装完成！
echo ==========================================
echo.
echo 请运行以下命令启动前端服务：
echo   npm run dev
echo.
pause
