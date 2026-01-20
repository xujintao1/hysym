@echo off
chcp 65001 >nul
echo ======================================
echo 导入15个默认导航数据
echo ======================================
echo.
echo 正在导入小程序首页导航数据...
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 导入15个默认导航数据.sql

echo.
echo ======================================
echo 导入完成！
echo ======================================
echo.
echo 导航项说明：
echo 1-5:   会员服务类（惠员、每日红包、抽奖、洗衣、停车缴费）
echo 6-10:  营销活动类（领券、拼团、天天双十一、喵街好价、品类日）
echo 11-15: 商品分类馆（美妆馆、运动馆、女装馆、童装馆、家居馆）
echo.
echo 注意：图标路径为占位符，需要在后台管理系统中上传实际图标
echo.
pause
