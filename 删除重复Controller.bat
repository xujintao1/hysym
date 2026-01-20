@echo off
chcp 65001 >nul
echo ========================================
echo   删除重复的后端Controller
echo ========================================
echo.

echo [警告] 即将删除以下Controller文件：
echo   1. PointsController.java (已废弃，使用PointsManagementController)
echo   2. OrderController.java (已废弃，使用OrderManagementController)
echo   3. RefundController.java (已废弃，使用RefundManagementController)
echo   4. NavigationItemController.java (功能合并到NavigationController)
echo.

set /p confirm="确定要删除吗？(输入 DELETE 确认): "
if not "%confirm%"=="DELETE" (
    echo [取消] 操作已取消
    pause
    exit /b 0
)

echo.
echo [备份] 创建备份文件夹...
if not exist "backend\deleted_controllers_backup" mkdir "backend\deleted_controllers_backup"

echo [执行] 正在删除Controller...
echo.

REM 1. 删除 PointsController.java
if exist "backend\src\main\java\com\mallmember\controller\PointsController.java" (
    copy "backend\src\main\java\com\mallmember\controller\PointsController.java" "backend\deleted_controllers_backup\" >nul
    del "backend\src\main\java\com\mallmember\controller\PointsController.java"
    echo [✅] PointsController.java 已删除并备份
) else (
    echo [跳过] PointsController.java 不存在
)

REM 2. 删除 OrderController.java
if exist "backend\src\main\java\com\mallmember\controller\OrderController.java" (
    copy "backend\src\main\java\com\mallmember\controller\OrderController.java" "backend\deleted_controllers_backup\" >nul
    del "backend\src\main\java\com\mallmember\controller\OrderController.java"
    echo [✅] OrderController.java 已删除并备份
) else (
    echo [跳过] OrderController.java 不存在
)

REM 3. 删除 RefundController.java
if exist "backend\src\main\java\com\mallmember\controller\RefundController.java" (
    copy "backend\src\main\java\com\mallmember\controller\RefundController.java" "backend\deleted_controllers_backup\" >nul
    del "backend\src\main\java\com\mallmember\controller\RefundController.java"
    echo [✅] RefundController.java 已删除并备份
) else (
    echo [跳过] RefundController.java 不存在
)

REM 4. 删除 NavigationItemController.java
if exist "backend\src\main\java\com\mallmember\controller\NavigationItemController.java" (
    copy "backend\src\main\java\com\mallmember\controller\NavigationItemController.java" "backend\deleted_controllers_backup\" >nul
    del "backend\src\main\java\com\mallmember\controller\NavigationItemController.java"
    echo [✅] NavigationItemController.java 已删除并备份
) else (
    echo [跳过] NavigationItemController.java 不存在
)

echo.
echo ========================================
echo [完成] Controller删除完成！
echo ========================================
echo.
echo 已删除的文件：
dir "backend\deleted_controllers_backup" /b
echo.
echo 备份位置：backend\deleted_controllers_backup\
echo.
echo [重要] 后续操作：
echo 1. 重新编译后端项目
echo 2. 重启Docker容器
echo 3. 测试API功能是否正常
echo.

pause

echo.
echo [提示] 是否立即重启Docker容器？(Y/N)
set /p restart="请输入: "
if /i "%restart%"=="Y" (
    echo.
    echo [重启] 正在重启后端容器...
    docker-compose restart backend
    echo [完成] 容器重启完成
    echo [等待] 等待5秒让服务启动...
    timeout /t 5 /nobreak >nul
    echo.
    echo [检查] 查看后端日志...
    docker logs mall-member-backend --tail 30
)

echo.
pause
