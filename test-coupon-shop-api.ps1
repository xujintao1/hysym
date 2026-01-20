# 测试优惠券店铺API
$apiUrl = "http://localhost:8080"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "测试优惠券店铺券功能" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# 1. 测试获取店铺列表
Write-Host "`n1. 获取店铺列表..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$apiUrl/api/shops/list?current=1&size=10" -Method Get
    if ($response.code -eq 200) {
        Write-Host "✅ 获取店铺列表成功！" -ForegroundColor Green
        $shops = $response.data.records
        Write-Host "   店铺数量: $($shops.Count)" -ForegroundColor Gray
        
        if ($shops.Count -gt 0) {
            $firstShop = $shops[0]
            Write-Host "   第一个店铺: $($firstShop.shopName) (ID: $($firstShop.id))" -ForegroundColor Gray
            
            # 2. 测试获取该店铺的优惠券
            Write-Host "`n2. 获取店铺优惠券 (shopId=$($firstShop.id))..." -ForegroundColor Yellow
            $couponResponse = Invoke-RestMethod -Uri "$apiUrl/api/coupon/shop/$($firstShop.id)" -Method Get
            
            if ($couponResponse.code -eq 200) {
                Write-Host "✅ 获取店铺优惠券成功！" -ForegroundColor Green
                $coupons = $couponResponse.data
                Write-Host "   可用优惠券数量: $($coupons.Count)" -ForegroundColor Gray
                
                foreach ($coupon in $coupons) {
                    $category = switch ($coupon.couponCategory) {
                        "SHOP" { "🏪 店铺券" }
                        "BRAND" { "🏷️ 品牌券" }
                        "CATEGORY" { "📦 品类券" }
                        "UNIVERSAL" { "⭐ 通用券" }
                        default { "❓ 未知" }
                    }
                    Write-Host "   - $category | $($coupon.name) | ¥$($coupon.amount)" -ForegroundColor Cyan
                }
            } else {
                Write-Host "❌ 获取店铺优惠券失败: $($couponResponse.message)" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "❌ 获取店铺列表失败: $($response.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ API调用失败: $_" -ForegroundColor Red
}

# 3. 测试优惠券列表API
Write-Host "`n3. 获取优惠券列表..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$apiUrl/api/coupon/list?current=1&size=5" -Method Get
    if ($response.code -eq 200) {
        Write-Host "✅ 获取优惠券列表成功！" -ForegroundColor Green
        $coupons = $response.data.records
        Write-Host "   优惠券数量: $($coupons.Count)" -ForegroundColor Gray
        
        # 统计各类型优惠券
        $stats = $coupons | Group-Object -Property couponCategory
        foreach ($stat in $stats) {
            $categoryName = switch ($stat.Name) {
                "SHOP" { "🏪 店铺券" }
                "BRAND" { "🏷️ 品牌券" }
                "CATEGORY" { "📦 品类券" }
                "UNIVERSAL" { "⭐ 通用券" }
                default { "❓ 未知" }
            }
            Write-Host "   $categoryName : $($stat.Count)张" -ForegroundColor Cyan
        }
    } else {
        Write-Host "❌ 获取优惠券列表失败: $($response.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ API调用失败: $_" -ForegroundColor Red
}

Write-Host "`n======================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
