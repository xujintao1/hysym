#!/bin/bash
# 数据库初始化脚本

echo "开始初始化商贸城会员系统数据库..."

# 等待MySQL服务启动
sleep 10

# 创建数据库
docker exec mall-member-mysql mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS mall_member DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 执行建表脚本
echo "执行建表脚本..."
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < backend/src/main/resources/sql/init.sql

# 执行数据插入脚本
echo "执行数据插入脚本..."
docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < backend/src/main/resources/sql/data.sql

# 验证数据库初始化
echo "验证数据库表..."
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SHOW TABLES;"

echo "验证数据插入..."
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT COUNT(*) as category_count FROM categories; SELECT COUNT(*) as brand_count FROM brands; SELECT COUNT(*) as product_count FROM products;"

echo "数据库初始化完成！"
