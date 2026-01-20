# 测试优惠券API - 简化版
$apiUrl = "http://localhost:8080"

Write-Host "======================================"
Write-Host "测试优惠券功能"
Write-Host "======================================"

# 1. 测试获取店铺列表
Write-Host "`n1. 获取店铺列表..."
$response = Invoke-RestMethod -Uri "$apiUrl/api/shops/list?current=1&size=10" -Method Get
if ($response.code -eq 200) {
    Write-Host "[OK] 店铺列表获取成功"
    $shops = $response.data.records
    Write-Host "    店铺数量: $($shops.Count)"
    
    if ($shops.Count -gt 0) {
        $firstShop = $shops[0]
        Write-Host "    测试店铺: $($firstShop.shopName) (ID: $($firstShop.id))"
        
        # 2. 测试获取该店铺的优惠券
        Write-Host "`n2. 获取店铺优惠券 (shopId=$($firstShop.id))..."
        $couponResponse = Invoke-RestMethod -Uri "$apiUrl/api/coupon/shop/$($firstShop.id)" -Method Get
        
        if ($couponResponse.code -eq 200) {
            Write-Host "[OK] 店铺优惠券获取成功"
            $coupons = $couponResponse.data
            Write-Host "    可用优惠券: $($coupons.Count)张"
            
            foreach ($coupon in $coupons) {
                Write-Host "    - [$($coupon.couponCategory)] $($coupon.name) (金额: $($coupon.amount))"
            }
        } else {
            Write-Host "[ERROR] 获取失败: $($couponResponse.message)"
        }
    }
}

# 3. 测试优惠券列表
Write-Host "`n3. 获取优惠券列表..."
$response = Invoke-RestMethod -Uri "$apiUrl/api/coupon/list?current=1&size=20" -Method Get
if ($response.code -eq 200) {
    Write-Host "[OK] 优惠券列表获取成功"
    $coupons = $response.data.records
    Write-Host "    总数: $($coupons.Count)张"
    
    # 统计各类型
    $shopCount = ($coupons | Where-Object { $_.couponCategory -eq "SHOP" }).Count
    $brandCount = ($coupons | Where-Object { $_.couponCategory -eq "BRAND" }).Count
    $categoryCount = ($coupons | Where-Object { $_.couponCategory -eq "CATEGORY" }).Count
    $universalCount = ($coupons | Where-Object { $_.couponCategory -eq "UNIVERSAL" }).Count
    
    Write-Host "    店铺券: $shopCount 张"
    Write-Host "    品牌券: $brandCount 张"
    Write-Host "    品类券: $categoryCount 张"
    Write-Host "    通用券: $universalCount 张"
}

Write-Host "`n======================================"
Write-Host "测试完成"
Write-Host "======================================"
