@echo off
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT id, order_no, pickup_code, order_status, pay_status, delivery_type, create_time FROM `order` WHERE pickup_code = 'TH73499886-0046-4124';"
pause
