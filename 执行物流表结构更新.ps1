# 执行物流公司表结构更新
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "执行物流公司表结构更新" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 执行更新物流公司表结构的SQL
docker exec -i mall-member-mysql mysql -uroot -proot123456 mall_member < "更新物流公司表结构.sql"

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ 物流公司表结构更新成功" -ForegroundColor Green
} else {
    Write-Host "❌ 物流公司表结构更新失败" -ForegroundColor Red
    exit 1
}

# 执行生成物流测试数据的SQL（如果存在）
if (Test-Path "生成物流测试数据.sql") {
    Write-Host "`n执行生成物流测试数据..." -ForegroundColor Cyan
    docker exec -i mall-member-mysql mysql -uroot -proot123456 mall_member < "生成物流测试数据.sql"
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ 物流测试数据生成成功" -ForegroundColor Green
    } else {
        Write-Host "❌ 物流测试数据生成失败" -ForegroundColor Red
    }
}

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "验证数据库表结构" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 验证物流公司表结构
docker exec -i mall-member-mysql mysql -uroot -proot123456 mall_member -e "DESC logistics_company;"

Write-Host "`n查询物流公司数据示例：" -ForegroundColor Cyan
docker exec -i mall-member-mysql mysql -uroot -proot123456 mall_member -e "SELECT id, code, name, contact_phone, website, status FROM logistics_company LIMIT 5;"

Write-Host "`n查询运费模板数据：" -ForegroundColor Cyan
docker exec -i mall-member-mysql mysql -uroot -proot123456 mall_member -e "SELECT id, template_name, template_type, status FROM freight_template LIMIT 5;"

Write-Host "`n✅ 所有操作完成！" -ForegroundColor Green
