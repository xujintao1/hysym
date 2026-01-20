@echo off
chcp 65001 >nul
cls
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║         商贸城会员系统 - 插入所有表的测试数据             ║
echo ╚══════════════════════════════════════════════════════════╝
echo.

echo [提示] 即将插入以下数据:
echo.
echo   ✅ 店铺表 (shop) - 1条
echo   ✅ 后台管理员 (sys_admin) - 2条
echo   ✅ 小程序会员 (member_user) - 4条
echo   ✅ 品牌 (brand) - 5条
echo   ✅ 商品分类 (product_category) - 9条
echo   ✅ 商品 (product) - 5条
echo   ✅ 轮播图 (banner) - 5条
echo   ✅ 优惠券 (coupon) - 3条
echo   ✅ 用户优惠券 (user_coupon) - 3条
echo   ✅ 导航 (navigation) - 9条
echo   ✅ 物流公司 (logistics_company) - 5条
echo   ✅ 订单 (order) - 4条
echo   ✅ 订单明细 (order_item) - 4条
echo   ✅ 购物车 (shopping_cart) - 4条
echo   ✅ 积分规则 (points_rule) - 6条
echo   ✅ 签到记录 (sign_in_record) - 4条
echo   ✅ 促销活动 (promotions) - 3条
echo   ✅ 拼团活动 (group_buying) - 2条
echo   ✅ 系统配置 (system_config) - 5条
echo.
echo [提示] 已有数据的表:
echo   📊 用户 (users) - 10条
echo   📊 用户地址 (user_address) - 16条
echo   📊 积分记录 (points_record) - 23条
echo   📊 会员等级 (member_levels) - 6条
echo.

pause

echo.
echo [步骤1] 复制SQL文件到Docker容器...
docker cp "🎁所有表的完整测试数据.sql" mall-member-mysql:/tmp/all-test-data.sql
if %ERRORLEVEL% EQU 0 (
    echo ✅ 文件复制成功
) else (
    echo ❌ 文件复制失败
    pause
    exit /b 1
)

echo.
echo [步骤2] 执行SQL插入数据（可能需要1-2分钟）...
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "source /tmp/all-test-data.sql"

echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║                    插入完成！                             ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 📊 数据概览:
echo   - 22个表都有测试数据
echo   - 总计100+条记录
echo   - 覆盖所有业务场景
echo.
echo 🔐 测试账号:
echo   小程序用户:
echo     - openid: oMini001 (张三 - 12500积分)
echo     - openid: oMini002 (李四 - 8300积分)
echo   
echo   后台管理员:
echo     - admin/123456 (超级管理员)
echo     - manager/123456 (运营经理)
echo.
echo 💡 下一步:
echo   1. 启动后端: cd backend ^&^& mvn spring-boot:run
echo   2. 启动前端: cd frontend ^&^& npm run dev
echo   3. 登录系统查看数据
echo.
echo ╔══════════════════════════════════════════════════════════╗
pause
