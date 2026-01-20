@echo off
chcp 65001 >nul
echo ========================================
echo   商贸城会员系统 - 后端服务启动
echo ========================================
echo.

cd /d "%~dp0backend"

echo [1/3] 检查Java环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未检测到Java环境，请先安装Java 17
    echo 下载地址: https://adoptium.net/
    pause
    exit /b 1
)
echo ✅ Java环境检测成功
echo.

echo [2/3] 检查Maven环境...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未检测到Maven环境
    echo 尝试使用Maven Wrapper...
    if exist "mvnw.cmd" (
        echo ✅ 找到Maven Wrapper
    ) else (
        echo ❌ Maven Wrapper不存在
        pause
        exit /b 1
    )
) else (
    echo ✅ Maven环境检测成功
)
echo.

echo [3/3] 启动Spring Boot应用...
echo 后端服务将在 http://localhost:8080 启动
echo API文档: http://localhost:8080/swagger-ui/index.html
echo.
echo 按 Ctrl+C 可停止服务
echo ========================================
echo.

if exist "mvnw.cmd" (
    call mvnw.cmd spring-boot:run
) else (
    mvn spring-boot:run
)

pause
