# 执行第二周数据库迁移脚本

Write-Host "正在执行第二周数据库迁移..." -ForegroundColor Green

# 读取 SQL 文件并以 UTF-8 编码执行
$sqlContent = Get-Content -Path "backend/src/main/resources/db/migration/V1.2__week2_order_payment.sql" -Raw -Encoding UTF8

# 将内容写入临时文件
$tempFile = [System.IO.Path]::GetTempFileName() + ".sql"
[System.IO.File]::WriteAllText($tempFile, $sqlContent, [System.Text.Encoding]::UTF8)

# 执行 SQL
docker cp $tempFile mall-member-mysql:/tmp/migration.sql
docker exec mall-member-mysql mysql -uroot -p123456 mall_member -e "source /tmp/migration.sql"

# 清理临时文件
Remove-Item $tempFile -Force

Write-Host "数据库迁移完成！" -ForegroundColor Green
