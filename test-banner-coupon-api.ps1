# 轮播图和优惠券管理功能测试脚本
# 测试日期: 2025-11-14

$baseUrl = "http://localhost:8080"
$testResults = @()

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "轮播图和优惠券管理功能测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试函数
function Test-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null
    )
    
    Write-Host "测试: $Name" -ForegroundColor Yellow
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            ContentType = "application/json"
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $response = Invoke-RestMethod @params
        
        if ($response.code -eq 200) {
            Write-Host "✓ 成功" -ForegroundColor Green
            $script:testResults += [PSCustomObject]@{
                Test = $Name
                Status = "通过"
                Message = $response.message
            }
            return $response.data
        } else {
            Write-Host "✗ 失败: $($response.message)" -ForegroundColor Red
            $script:testResults += [PSCustomObject]@{
                Test = $Name
                Status = "失败"
                Message = $response.message
            }
            return $null
        }
    }
    catch {
        Write-Host "✗ 错误: $($_.Exception.Message)" -ForegroundColor Red
        $script:testResults += [PSCustomObject]@{
            Test = $Name
            Status = "错误"
            Message = $_.Exception.Message
        }
        return $null
    }
    
    Write-Host ""
}

# ==================== 轮播图管理测试 ====================
Write-Host "`n【轮播图管理功能测试】" -ForegroundColor Cyan
Write-Host "----------------------------------------`n"

# 1. 测试查询轮播图列表
$bannerList = Test-Api -Name "查询轮播图列表" -Method "GET" -Url "$baseUrl/api/banner/list?current=1&amp;size=10"

# 2. 测试新增轮播图
$newBanner = @{
    title = "测试轮播图"
    imageUrl = "https://example.com/banner.jpg"
    linkType = "url"
    linkUrl = "https://example.com"
    sortOrder = 1
    status = 1
    startTime = "2024-01-01 00:00:00"
    endTime = "2024-12-31 23:59:59"
}
$createdBanner = Test-Api -Name "新增轮播图" -Method "POST" -Url "$baseUrl/api/banner" -Body $newBanner

# 3. 测试获取轮播图详情
if ($createdBanner -and $createdBanner.id) {
    $bannerId = $createdBanner.id
    $bannerDetail = Test-Api -Name "获取轮播图详情" -Method "GET" -Url "$baseUrl/api/banner/$bannerId"
    
    # 4. 测试更新轮播图
    $updateBanner = @{
        id = $bannerId
        title = "更新后的轮播图"
        imageUrl = "https://example.com/banner-updated.jpg"
        linkType = "product"
        linkUrl = ""
        targetId = 1
        sortOrder = 2
        status = 1
        startTime = "2024-01-01 00:00:00"
        endTime = "2024-12-31 23:59:59"
    }
    Test-Api -Name "更新轮播图" -Method "PUT" -Url "$baseUrl/api/banner" -Body $updateBanner
    
    # 5. 测试更新轮播图状态
    Test-Api -Name "禁用轮播图" -Method "PUT" -Url "$baseUrl/api/banner/$bannerId/status?status=0"
    Test-Api -Name "启用轮播图" -Method "PUT" -Url "$baseUrl/api/banner/$bannerId/status?status=1"
    
    # 6. 测试获取启用的轮播图
    Test-Api -Name "获取启用的轮播图" -Method "GET" -Url "$baseUrl/api/banner/active"
    
    # 7. 测试删除轮播图
    Test-Api -Name "删除轮播图" -Method "DELETE" -Url "$baseUrl/api/banner/$bannerId"
}

# ==================== 优惠券管理测试 ====================
Write-Host "`n【优惠券管理功能测试】" -ForegroundColor Cyan
Write-Host "----------------------------------------`n"

# 1. 测试查询优惠券列表
$couponList = Test-Api -Name "查询优惠券列表" -Method "GET" -Url "$baseUrl/api/coupon/list?current=1&size=10"

# 2. 测试新增折扣券
$newDiscountCoupon = @{
    name = "测试折扣券"
    type = "DISCOUNT"
    value = 0.8
    minAmount = 100
    totalCount = 100
    startTime = "2024-01-01 00:00:00"
    endTime = "2024-12-31 23:59:59"
    status = 1
}
$createdDiscountCoupon = Test-Api -Name "新增折扣券" -Method "POST" -Url "$baseUrl/api/coupon" -Body $newDiscountCoupon

# 3. 测试新增代金券
$newCashCoupon = @{
    name = "测试代金券"
    type = "CASH"
    value = 50
    minAmount = 200
    totalCount = 50
    startTime = "2024-01-01 00:00:00"
    endTime = "2024-12-31 23:59:59"
    status = 1
}
$createdCashCoupon = Test-Api -Name "新增代金券" -Method "POST" -Url "$baseUrl/api/coupon" -Body $newCashCoupon

# 4. 测试获取优惠券详情
if ($createdDiscountCoupon -and $createdDiscountCoupon.id) {
    $couponId = $createdDiscountCoupon.id
    $couponDetail = Test-Api -Name "获取优惠券详情" -Method "GET" -Url "$baseUrl/api/coupon/$couponId"
    
    # 5. 测试更新优惠券
    $updateCoupon = @{
        id = $couponId
        name = "更新后的折扣券"
        type = "DISCOUNT"
        value = 0.75
        minAmount = 150
        totalCount = 100
        startTime = "2024-01-01 00:00:00"
        endTime = "2024-12-31 23:59:59"
        status = 1
    }
    Test-Api -Name "更新优惠券" -Method "PUT" -Url "$baseUrl/api/coupon" -Body $updateCoupon
    
    # 6. 测试更新优惠券状态
    Test-Api -Name "禁用优惠券" -Method "PUT" -Url "$baseUrl/api/coupon/$couponId/status?status=0"
    Test-Api -Name "启用优惠券" -Method "PUT" -Url "$baseUrl/api/coupon/$couponId/status?status=1"
    
    # 7. 测试按类型查询
    Test-Api -Name "查询折扣券列表" -Method "GET" -Url "$baseUrl/api/coupon/list?type=DISCOUNT"
    Test-Api -Name "查询代金券列表" -Method "GET" -Url "$baseUrl/api/coupon/list?type=CASH"
    
    # 8. 测试删除优惠券
    Test-Api -Name "删除折扣券" -Method "DELETE" -Url "$baseUrl/api/coupon/$couponId"
}

# 清理测试数据
if ($createdCashCoupon -and $createdCashCoupon.id) {
    Test-Api -Name "删除代金券" -Method "DELETE" -Url "$baseUrl/api/coupon/$($createdCashCoupon.id)"
}

# ==================== 测试结果汇总 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "测试结果汇总" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$passCount = ($testResults | Where-Object { $_.Status -eq "通过" }).Count
$failCount = ($testResults | Where-Object { $_.Status -eq "失败" }).Count
$errorCount = ($testResults | Where-Object { $_.Status -eq "错误" }).Count
$totalCount = $testResults.Count

Write-Host "`n总测试数: $totalCount" -ForegroundColor White
Write-Host "通过: $passCount" -ForegroundColor Green
Write-Host "失败: $failCount" -ForegroundColor Red
Write-Host "错误: $errorCount" -ForegroundColor Red

Write-Host "`n详细结果:" -ForegroundColor Yellow
$testResults | Format-Table -AutoSize

# 保存测试结果
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$reportFile = "测试报告_轮播图和优惠券_$timestamp.txt"

@"
轮播图和优惠券管理功能测试报告
测试时间: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
========================================

测试统计:
- 总测试数: $totalCount
- 通过: $passCount
- 失败: $failCount
- 错误: $errorCount

详细结果:
$($testResults | Format-Table -AutoSize | Out-String)
"@ | Out-File -FilePath $reportFile -Encoding UTF8

Write-Host "`n测试报告已保存到: $reportFile" -ForegroundColor Cyan

if ($failCount -eq 0 -and $errorCount -eq 0) {
    Write-Host "`n✓ 所有测试通过！" -ForegroundColor Green
} else {
    Write-Host "`n✗ 部分测试失败，请检查详细结果" -ForegroundColor Red
}
