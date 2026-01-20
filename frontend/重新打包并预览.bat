@echo off
chcp 65001 >nul
echo ===================================
echo 重新打包商贸城会员管理系统
echo ===================================
echo.
echo 使用生产配置打包...
echo API地址: http://localhost:8080
echo.

cd /d "%~dp0"

echo [1/2] 打包中...
call npm run build

if errorlevel 1 (
    echo.
    echo ❌ 打包失败！
    pause
    exit /b 1
)

echo.
echo ✅ 打包成功！
echo.
echo [2/2] 启动预览服务器...
echo.
call npm run preview

pause
