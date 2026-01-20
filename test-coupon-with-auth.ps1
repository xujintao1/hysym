# 测试优惠券API - 带认证
$apiUrl = "http://localhost:8080"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "测试优惠券功能（带认证）" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# 1. 先登录获取token
Write-Host "`n1. 登录获取Token..." -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "admin"
        password = "123456"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$apiUrl/api/admin/login" -Method Post -Body $loginBody -ContentType "application/json"
    
    if ($loginResponse.code -eq 200) {
        Write-Host "✅ 登录成功！" -ForegroundColor Green
        $token = $loginResponse.data.token
        Write-Host "   Token: $($token.Substring(0, 20))..." -ForegroundColor Gray
        
        # 设置请求头
        $headers = @{
            "Authorization" = "Bearer $token"
        }
        
        # 2. 测试获取店铺列表
        Write-Host "`n2. 获取店铺列表..." -ForegroundColor Yellow
        $response = Invoke-RestMethod -Uri "$apiUrl/api/shops/list?current=1&size=10" -Method Get -Headers $headers
        
        if ($response.code -eq 200) {
            Write-Host "✅ 获取店铺列表成功！" -ForegroundColor Green
            $shops = $response.data.records
            Write-Host "   店铺数量: $($shops.Count)" -ForegroundColor Gray
            
            if ($shops.Count -gt 0) {
                $firstShop = $shops[0]
                Write-Host "   测试店铺: $($firstShop.shopName) (ID: $($firstShop.id))" -ForegroundColor Gray
                
                # 3. 测试获取该店铺的优惠券（不需要认证）
                Write-Host "`n3. 获取店铺优惠券 (shopId=$($firstShop.id))..." -ForegroundColor Yellow
                $couponResponse = Invoke-RestMethod -Uri "$apiUrl/api/coupon/shop/$($firstShop.id)" -Method Get
                
                if ($couponResponse.code -eq 200) {
                    Write-Host "✅ 获取店铺优惠券成功！" -ForegroundColor Green
                    $coupons = $couponResponse.data
                    Write-Host "   可用优惠券数量: $($coupons.Count)" -ForegroundColor Gray
                    
                    foreach ($coupon in $coupons) {
                        Write-Host "   - [$($coupon.couponCategory)] $($coupon.name) | 金额: $($coupon.amount)" -ForegroundColor Cyan
                    }
                } else {
                    Write-Host "❌ 获取失败: $($couponResponse.message)" -ForegroundColor Red
                }
            }
        }
        
        # 4. 测试优惠券列表（需要认证）
        Write-Host "`n4. 获取优惠券列表..." -ForegroundColor Yellow
        $response = Invoke-RestMethod -Uri "$apiUrl/api/coupon/list?current=1&size=20" -Method Get -Headers $headers
        
        if ($response.code -eq 200) {
            Write-Host "✅ 获取优惠券列表成功！" -ForegroundColor Green
            $coupons = $response.data.records
            Write-Host "   总数: $($coupons.Count)张" -ForegroundColor Gray
            
            # 统计各类型
            $shopCount = ($coupons | Where-Object { $_.couponCategory -eq "SHOP" }).Count
            $brandCount = ($coupons | Where-Object { $_.couponCategory -eq "BRAND" }).Count
            $categoryCount = ($coupons | Where-Object { $_.couponCategory -eq "CATEGORY" }).Count
            $universalCount = ($coupons | Where-Object { $_.couponCategory -eq "UNIVERSAL" }).Count
            
            Write-Host "   - 店铺券: $shopCount 张" -ForegroundColor Cyan
            Write-Host "   - 品牌券: $brandCount 张" -ForegroundColor Cyan
            Write-Host "   - 品类券: $categoryCount 张" -ForegroundColor Cyan
            Write-Host "   - 通用券: $universalCount 张" -ForegroundColor Cyan
        }
        
    } else {
        Write-Host "❌ 登录失败: $($loginResponse.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ API调用失败: $_" -ForegroundColor Red
}

Write-Host "`n======================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
