@echo off
chcp 65001 >nul
echo ========================================
echo   插入测试数据
echo ========================================
echo.

echo [执行] 正在插入测试数据...
echo.

REM 复制SQL文件到容器
docker cp "test-data-part1.sql" mall-member-mysql:/tmp/

REM 执行SQL文件
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "source /tmp/test-data-part1.sql"

echo.
echo [成功] 测试数据插入完成！
echo.

REM 验证数据
echo [验证] 检查插入的数据...
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT '会员用户' AS 表名, COUNT(*) AS 数量 FROM member_user UNION ALL SELECT '会员等级', COUNT(*) FROM member_levels UNION ALL SELECT '用户地址', COUNT(*) FROM user_address UNION ALL SELECT '商品分类', COUNT(*) FROM categories UNION ALL SELECT '品牌', COUNT(*) FROM brand;"

echo.
echo ========================================
echo [提示] 可以登录后台查看测试数据
echo   - 会员管理 → 小程序会员
echo   - 商品管理 → 商品列表
echo   - 会员管理 → 地址管理
echo ========================================
echo.

pause
