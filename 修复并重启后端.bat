@echo off
chcp 65001 >nul
echo ========================================
echo 修复UserCoupon字段问题并重启后端
echo ========================================
echo.

echo [1/4] 停止现有容器...
docker-compose down

echo.
echo [2/4] 清理旧镜像...
docker rmi mall-member-backend 2>nul

echo.
echo [3/4] 重新构建后端...
cd backend
call mvnw.cmd clean package -DskipTests
cd ..

echo.
echo [4/4] 启动所有服务...
docker-compose up -d

echo.
echo ========================================
echo ✅ 修复完成！
echo ========================================
echo.
echo 查看日志: docker-compose logs -f backend
echo.
pause
