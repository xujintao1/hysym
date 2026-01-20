@echo off
chcp 65001 >nul
echo ======================================
echo 补充运费模板名称
echo ======================================
echo.
echo 正在为15个运费模板补充正确的中文名称...
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 补充运费模板名称.sql

echo.
echo ======================================
echo 补充完成！
echo ======================================
echo.
echo 模板名称列表：
echo 1. 江浙沪包邮模板
echo 2. 全国标准快递
echo 3. 偏远地区运费
echo 4. 同城配送
echo 5. 经济快递
echo 6. 次日达快递
echo 7. 重货物流
echo 8. 生鲜冷链配送
echo 9. 大件家具配送
echo 10. 超大件专线
echo 11-15. 标准运费模板A-E
echo.
echo 请刷新浏览器页面查看效果！
echo.
pause
