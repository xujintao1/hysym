# 测试分类数据和API
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试分类管理功能" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/4] 检查数据库中的分类数据..." -ForegroundColor Yellow
Write-Host ""
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, category_name, icon, parent_id, sort_order, status FROM product_category ORDER BY parent_id, sort_order LIMIT 10;"
Write-Host ""

Write-Host "[2/4] 测试分类树形API..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/category/tree" -Method Get -ErrorAction Stop
    Write-Host "✅ API调用成功" -ForegroundColor Green
    Write-Host "返回数据数量: $($response.data.Count) 个一级分类" -ForegroundColor White
    
    # 显示第一个分类的详细信息
    if ($response.data.Count -gt 0) {
        $first = $response.data[0]
        Write-Host ""
        Write-Host "第一个分类详情：" -ForegroundColor Cyan
        Write-Host "  ID: $($first.id)" -ForegroundColor White
        Write-Host "  名称: $($first.name)" -ForegroundColor White
        Write-Host "  图标: $($first.icon)" -ForegroundColor White
        Write-Host "  父ID: $($first.parentId)" -ForegroundColor White
        Write-Host "  排序: $($first.sortOrder)" -ForegroundColor White
        Write-Host "  状态: $($first.status)" -ForegroundColor White
        
        if ($first.children) {
            Write-Host "  子分类数量: $($first.children.Count)" -ForegroundColor White
            if ($first.children.Count -gt 0) {
                $firstChild = $first.children[0]
                Write-Host ""
                Write-Host "  第一个子分类：" -ForegroundColor Cyan
                Write-Host "    ID: $($firstChild.id)" -ForegroundColor White
                Write-Host "    名称: $($firstChild.name)" -ForegroundColor White
                Write-Host "    图标: $($firstChild.icon)" -ForegroundColor White
            }
        }
    }
} catch {
    Write-Host "❌ API调用失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "[3/4] 测试创建子分类..." -ForegroundColor Yellow
try {
    $newCategory = @{
        name = "测试子分类"
        parentId = 60  # 服装鞋帽的ID
        icon = "🧪"
        sortOrder = 99
        status = 1
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/category" `
        -Method Post `
        -Body $newCategory `
        -ContentType "application/json; charset=utf-8" `
        -ErrorAction Stop
    
    Write-Host "✅ 创建成功: $($response.message)" -ForegroundColor Green
    Write-Host "返回数据: $($response.data)" -ForegroundColor White
} catch {
    Write-Host "❌ 创建失败: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host "详细错误: $($_.ErrorDetails.Message)" -ForegroundColor Red
    }
}
Write-Host ""

Write-Host "[4/4] 再次查询验证..." -ForegroundColor Yellow
docker exec mall-member-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 mall_member -e "SELECT id, category_name, icon, parent_id FROM product_category WHERE parent_id = 60 ORDER BY sort_order;"
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎯 问题诊断" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. 检查数据库中 category_name 是否为空" -ForegroundColor White
Write-Host "2. 检查 API 返回的 name 字段是否有值" -ForegroundColor White
Write-Host "3. 检查前端是否正确显示 name 字段" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
