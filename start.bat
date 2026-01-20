@echo off
echo ======================================
echo 启动商贸城会员管理系统
echo ======================================

echo 检查Docker是否运行...
docker version >nul 2>&1
if errorlevel 1 (
    echo 错误: Docker未运行或未安装，请先启动Docker Desktop
    pause
    exit /b 1
)

echo 检查docker-compose是否可用...
docker-compose version >nul 2>&1
if errorlevel 1 (
    echo 错误: docker-compose命令不可用
    pause
    exit /b 1
)

echo 停止并删除现有容器...
docker-compose down

echo 构建并启动服务...
docker-compose up -d --build

echo 等待服务启动...
timeout /t 30

echo ======================================
echo 部署完成！
echo ======================================
echo 前端管理后台: http://localhost
echo 后端API文档: http://localhost:8080/swagger-ui.html
echo 数据库连接: localhost:3306
echo Redis连接: localhost:6379
echo ======================================
echo 默认管理员账号: admin
echo 默认密码: 123456
echo ======================================

echo 查看容器状态...
docker-compose ps

pause
