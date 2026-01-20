# 查看Docker中shop表的结构
Write-Host "正在查看Docker中的shop表结构..." -ForegroundColor Green

# 执行查询
docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member -e "DESCRIBE shop;"

Write-Host "`n正在查看shop表的创建语句..." -ForegroundColor Green
docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member -e "SHOW CREATE TABLE shop\G"

Write-Host "`n正在查看shop表的数据样例..." -ForegroundColor Green
docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, shop_name, shop_logo, shop_desc, contact_phone, status, create_time FROM shop LIMIT 5;"

Write-Host "`n完成!" -ForegroundColor Green
