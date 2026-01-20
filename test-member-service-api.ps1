# ============================================
# 测试会员服务API接口
# ============================================

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "测试会员服务API" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080"

# 1. 测试获取服务列表
Write-Host "`n【测试1】获取服务列表..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/member-service/active" -Method Get
    if ($response.code -eq 200) {
        Write-Host "✅ API正常" -ForegroundColor Green
        Write-Host "服务数量: $($response.data.Count)" -ForegroundColor White
        Write-Host "前3个服务:" -ForegroundColor White
        $response.data | Select-Object -First 3 | Format-Table id, name, category, serviceType
    } else {
        Write-Host "❌ API返回异常: $($response.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ API调用失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 2. 测试按分类获取
Write-Host "`n【测试2】按分类获取服务..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/member-service/by-category" -Method Get
    if ($response.code -eq 200) {
        Write-Host "✅ API正常" -ForegroundColor Green
        Write-Host "分类数量: $($response.data.PSObject.Properties.Name.Count)" -ForegroundColor White
        foreach ($category in $response.data.PSObject.Properties.Name) {
            Write-Host "  - $category : $($response.data.$category.Count)个服务" -ForegroundColor White
        }
    }
} catch {
    Write-Host "❌ API调用失败" -ForegroundColor Red
}

# 3. 测试分页列表
Write-Host "`n【测试3】分页查询..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/member-service/list?current=1&size=5" -Method Get
    if ($response.code -eq 200) {
        Write-Host "✅ API正常" -ForegroundColor Green
        Write-Host "总记录数: $($response.data.total)" -ForegroundColor White
        Write-Host "当前页: $($response.data.current)" -ForegroundColor White
        Write-Host "每页: $($response.data.size)" -ForegroundColor White
    }
} catch {
    Write-Host "❌ API调用失败" -ForegroundColor Red
}

Write-Host "`n==================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan

Write-Host "`n💡 下一步操作：" -ForegroundColor Yellow
Write-Host "1. 访问管理页面：http://localhost/user/member-service" -ForegroundColor White
Write-Host "2. 在左侧菜单点击：会员管理 → 会员服务" -ForegroundColor White
Write-Host "3. 测试增删改查功能" -ForegroundColor White
