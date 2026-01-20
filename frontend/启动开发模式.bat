@echo off
chcp 65001 >nul
echo ===================================
echo 启动商贸城会员管理系统 - 开发模式
echo ===================================
echo.
echo 开发模式特点：
echo - 使用 .env.development 配置
echo - API地址: http://localhost:8080
echo - 支持热更新
echo - 便于调试
echo.

cd /d "%~dp0"
npm run dev

pause
