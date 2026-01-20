# 导出 Docker 数据库的完整表结构

Write-Host "正在导出数据库表结构..." -ForegroundColor Green

# 导出完整的数据库结构（不包含数据）
docker exec -i mall-member-mysql mysqldump -uroot -p123456 --no-data --skip-add-drop-table mall_member > backend/src/main/resources/db/schema-from-docker.sql

Write-Host "数据库结构已导出到: backend/src/main/resources/db/schema-from-docker.sql" -ForegroundColor Green
Write-Host "请查看该文件以了解实际的数据库结构" -ForegroundColor Yellow
