@echo off
chcp 65001 >nul
echo ========================================
echo   插入测试数据到Docker MySQL
echo ========================================
echo.

echo [步骤1] 复制SQL文件到Docker容器...
docker cp "完整测试数据-基于真实表结构.sql" mall-member-mysql:/tmp/test-data.sql
if %ERRORLEVEL% EQU 0 (
    echo ✅ SQL文件复制成功
) else (
    echo ❌ SQL文件复制失败
    pause
    exit /b 1
)

echo.
echo [步骤2] 执行SQL插入数据...
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "source /tmp/test-data.sql"

echo.
echo ========================================
echo [完成] 测试数据已插入！
echo ========================================
echo.
echo 📊 插入的数据包括:
echo   - 4个会员等级
echo   - 10个测试用户（密码统一为: 123456）
echo   - 10个用户地址
echo   - 27条积分记录
echo.
echo 🔐 测试账号:
echo   zhangsan / 123456 (张三 - 12500积分)
echo   lisi     / 123456 (李四 - 8300积分)
echo   wangwu   / 123456 (王五 - 6800积分)
echo.
echo 💡 现在可以:
echo   1. 启动后端: cd backend ^&^& mvn spring-boot:run
echo   2. 启动前端: cd frontend ^&^& npm run dev
echo   3. 登录系统查看测试数据
echo.
echo ========================================
pause
