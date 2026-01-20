# 轮播图和优惠券管理功能测试脚本
$baseUrl = "http://localhost:8080"
$testResults = @()

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "轮播图和优惠券管理功能测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

function Test-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null
    )
    
    Write-Host "`n测试: $Name" -ForegroundColor Yellow
    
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
            }
            return $response.data
        } else {
            Write-Host "✗ 失败: $($response.message)" -ForegroundColor Red
            $script:testResults += [PSCustomObject]@{
                Test = $Name
                Status = "失败"
            }
            return $null
        }
    }
    catch {
        Write-Host "✗ 错误: $($_.Exception.Message)" -ForegroundColor Red
        $script:testResults += [PSCustomObject]@{
            Test = $Name
            Status = "错误"
        }
        return $null
    }
}

# ==================== 轮播图管理测试 ====================
Write-Host "`n【轮播图管理功能测试】" -ForegroundColor Cyan

# 1. 查询列表
$url = $baseUrl + "/api/banner/list"
$bannerList = Test-Api -Name "查询轮播图列表" -Method "GET" -Url $url

# 2. 新增轮播图
$newBanner = @{
    title = "测试轮播图"
    imageUrl = "https://example.com/banner.jpg"
    linkType = "url"
    linkUrl = "https://example.com"
    sortOrder = 1
    status = 1
}
$url = $baseUrl + "/api/banner"
$createdBanner = Test-Api -Name "新增轮播图" -Method "POST" -Url $url -Body $newBanner

if ($createdBanner -and $createdBanner.id) {
    $bannerId = $createdBanner.id
    
    # 3. 获取详情
    $url = $baseUrl + "/api/banner/" + $bannerId
    Test-Api -Name "获取轮播图详情" -Method "GET" -Url $url
    
    # 4. 更新轮播图
    $updateBanner = @{
        id = $bannerId
        title = "更新后的轮播图"
        imageUrl = "https://example.com/banner2.jpg"
        linkType = "product"
        targetId = 1
        sortOrder = 2
        status = 1
    }
    $url = $baseUrl + "/api/banner"
    Test-Api -Name "更新轮播图" -Method "PUT" -Url $url -Body $updateBanner
    
    # 5. 更新状态
    $url = $baseUrl + "/api/banner/" + $bannerId + "/status?status=0"
    Test-Api -Name "禁用轮播图" -Method "PUT" -Url $url
    
    # 6. 删除
    $url = $baseUrl + "/api/banner/" + $bannerId
    Test-Api -Name "删除轮播图" -Method "DELETE" -Url $url
}

# ==================== 优惠券管理测试 ====================
Write-Host "`n【优惠券管理功能测试】" -ForegroundColor Cyan

# 1. 查询列表
$url = $baseUrl + "/api/coupon/list"
$couponList = Test-Api -Name "查询优惠券列表" -Method "GET" -Url $url

# 2. 新增折扣券
$newCoupon = @{
    name = "测试折扣券"
    type = "DISCOUNT"
    value = 0.8
    minAmount = 100
    totalCount = 100
    status = 1
}
$url = $baseUrl + "/api/coupon"
$createdCoupon = Test-Api -Name "新增折扣券" -Method "POST" -Url $url -Body $newCoupon

# 3. 新增代金券
$newCashCoupon = @{
    name = "测试代金券"
    type = "CASH"
    value = 50
    minAmount = 200
    totalCount = 50
    status = 1
}
$url = $baseUrl + "/api/coupon"
$createdCashCoupon = Test-Api -Name "新增代金券" -Method "POST" -Url $url -Body $newCashCoupon

if ($createdCoupon -and $createdCoupon.id) {
    $couponId = $createdCoupon.id
    
    # 4. 获取详情
    $url = $baseUrl + "/api/coupon/" + $couponId
    Test-Api -Name "获取优惠券详情" -Method "GET" -Url $url
    
    # 5. 更新优惠券
    $updateCoupon = @{
        id = $couponId
        name = "更新后的折扣券"
        type = "DISCOUNT"
        value = 0.75
        minAmount = 150
        totalCount = 100
        status = 1
    }
    $url = $baseUrl + "/api/coupon"
    Test-Api -Name "更新优惠券" -Method "PUT" -Url $url -Body $updateCoupon
    
    # 6. 更新状态
    $url = $baseUrl + "/api/coupon/" + $couponId + "/status?status=0"
    Test-Api -Name "禁用优惠券" -Method "PUT" -Url $url
    
    # 7. 删除
    $url = $baseUrl + "/api/coupon/" + $couponId
    Test-Api -Name "删除优惠券" -Method "DELETE" -Url $url
}

# 清理测试数据
if ($createdCashCoupon -and $createdCashCoupon.id) {
    $url = $baseUrl + "/api/coupon/" + $createdCashCoupon.id
    Test-Api -Name "删除代金券" -Method "DELETE" -Url $url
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

if ($failCount -eq 0 -and $errorCount -eq 0) {
    Write-Host "`n✓ 所有测试通过！" -ForegroundColor Green
} else {
    Write-Host "`n✗ 部分测试失败，请检查详细结果" -ForegroundColor Red
}
