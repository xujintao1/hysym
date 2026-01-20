# API自动测试脚本
$baseUrl = "http://localhost:8080"
$headers = @{
    "Content-Type" = "application/json"
    "Accept" = "application/json"
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  阶段1核心P0接口 - API自动测试" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# 测试计数器
$successCount = 0
$failCount = 0
$totalTests = 0

function Test-API {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null
    )
    
    $script:totalTests++
    Write-Host "测试 ${totalTests}: $Name" -ForegroundColor Yellow
    Write-Host "  $Method $Url" -ForegroundColor Gray
    
    try {
        if ($Body) {
            $jsonBody = $Body | ConvertTo-Json
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $headers -Body $jsonBody -ErrorAction Stop
        } else {
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $headers -ErrorAction Stop
        }
        
        Write-Host "  ✅ 成功" -ForegroundColor Green
        $script:successCount++
        return $response
    } catch {
        Write-Host "  ❌ 失败: $($_.Exception.Message)" -ForegroundColor Red
        $script:failCount++
        return $null
    }
}

Write-Host "开始测试..." -ForegroundColor Cyan
Write-Host ""

# ========== 导航管理API测试 ==========
Write-Host "【导航管理API】" -ForegroundColor Magenta
Write-Host ""

# 1. 获取导航列表
Test-API "获取导航列表" "GET" "$baseUrl/api/navigation/list"

# 2. 创建导航
$newNav = @{
    name = "API测试导航"
    icon = "/icons/test.svg"
    type = "page"
    target = "/pages/test"
    sortOrder = 99
    status = 1
}
$created = Test-API "创建导航" "POST" "$baseUrl/api/navigation" $newNav

# 3. 获取导航详情
Test-API "获取导航详情" "GET" "$baseUrl/api/navigation/1"

# 4. 切换状态
Test-API "切换导航状态" "PUT" "$baseUrl/api/navigation/1/status?status=1"

Write-Host ""

# ========== 物流管理API测试 ==========
Write-Host "【物流管理API】" -ForegroundColor Magenta
Write-Host ""

# 5. 获取物流公司列表
Test-API "获取物流公司列表" "GET" "$baseUrl/api/logistics/companies"

# 6. 查询物流信息
Test-API "查询物流信息" "GET" "$baseUrl/api/logistics/track/ORD123456"

Write-Host ""

# ========== 积分管理API测试 ==========
Write-Host "【积分管理API】" -ForegroundColor Magenta
Write-Host ""

# 7. 获取积分规则列表
Test-API "获取积分规则列表" "GET" "$baseUrl/api/points/rules?current=1&size=10"

# 8. 创建积分规则
$newRule = @{
    ruleName = "API测试规则"
    ruleType = "TEST"
    points = 100
    validDays = 365
    description = "测试规则"
    status = 1
}
Test-API "创建积分规则" "POST" "$baseUrl/api/points/rules" $newRule

# 9. 获取积分统计
Test-API "获取积分统计" "GET" "$baseUrl/api/points/statistics"

Write-Host ""

# ========== 退款管理API测试 ==========
Write-Host "【退款管理API】" -ForegroundColor Magenta
Write-Host ""

# 10. 获取退款列表
Test-API "获取退款列表" "GET" "$baseUrl/api/refund/list?current=1&size=10"

# 11. 获取退款统计
Test-API "获取退款统计" "GET" "$baseUrl/api/refund/statistics"

Write-Host ""

# ========== 测试结果汇总 ==========
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  测试结果汇总" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "总测试数: $totalTests" -ForegroundColor White
Write-Host "成功: $successCount" -ForegroundColor Green
Write-Host "失败: $failCount" -ForegroundColor Red
Write-Host "成功率: $([math]::Round($successCount/$totalTests*100, 2))%" -ForegroundColor $(if($failCount -eq 0){"Green"}else{"Yellow"})
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

if ($failCount -eq 0) {
    Write-Host "🎉 所有测试通过！" -ForegroundColor Green
} else {
    Write-Host "⚠️  部分测试失败，请检查后端服务是否正常运行" -ForegroundColor Yellow
}

Write-Host ""
pause
