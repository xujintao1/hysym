# ============================================
# 修复运费模板500错误
# ============================================

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "修复运费模板500错误" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

# 步骤1：检查remark字段是否存在
Write-Host "`n【步骤1/3】检查数据库表结构..." -ForegroundColor Yellow

$checkResult = docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='mall_member' AND TABLE_NAME='freight_template' AND COLUMN_NAME='remark';" 2>&1

if ($checkResult -match "remark") {
    Write-Host "✅ remark字段已存在" -ForegroundColor Green
} else {
    Write-Host "⚠️  remark字段不存在，正在添加..." -ForegroundColor Yellow
    docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; ALTER TABLE freight_template ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT '备注说明' AFTER sort_order;"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ remark字段添加成功" -ForegroundColor Green
    } else {
        Write-Host "❌ remark字段添加失败" -ForegroundColor Red
    }
}

# 步骤2：验证表结构
Write-Host "`n【步骤2/3】验证表结构..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 -e "USE mall_member; SHOW COLUMNS FROM freight_template WHERE Field='remark';" 2>&1 | Select-String "remark"

# 步骤3：重启后端服务
Write-Host "`n【步骤3/3】重启后端服务..." -ForegroundColor Yellow
docker-compose restart mall-member-backend

Write-Host "`n等待服务启动（15秒）..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

# 验证服务
Write-Host "`n验证服务状态..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/logistics/templates?current=1&size=10" -ErrorAction Stop
    if ($response.code -eq 200) {
        Write-Host "✅ API接口正常！" -ForegroundColor Green
        Write-Host "模板数量: $($response.data.total)" -ForegroundColor White
    } else {
        Write-Host "⚠️  API返回异常: $($response.message)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ API仍然无法访问" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "`n请查看后端日志：" -ForegroundColor Yellow
    Write-Host "docker logs --tail 50 mall-member-backend" -ForegroundColor White
}

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "修复完成" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n💡 如果问题仍然存在，请尝试：" -ForegroundColor Yellow
Write-Host "1. 查看后端日志：docker logs -f mall-member-backend" -ForegroundColor White
Write-Host "2. 重新构建：docker-compose up -d --build" -ForegroundColor White
Write-Host "3. 清理并重启：docker-compose down && docker-compose up -d" -ForegroundColor White
