# 商贸城会员系统 API接口测试脚本
# 使用方法: .\test-apis.ps1

param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$TestType = "all"  # all, banner, product, order, user, coupon, miniprogram
)

# 颜色输出函数
function Write-ColorOutput($ForegroundColor, $Message) {
    $originalColor = $host.UI.RawUI.ForegroundColor
    $host.UI.RawUI.ForegroundColor = $ForegroundColor
    Write-Output $Message
    $host.UI.RawUI.ForegroundColor = $originalColor
}

# API测试函数
function Test-Api($Method, $Url, $Body = $null, $Description) {
    Write-ColorOutput "Cyan" "测试: $Description"
    Write-ColorOutput "White" "请求: $Method $Url"
    
    try {
        $headers = @{
            "Content-Type" = "application/json"
        }
        
        if ($Body) {
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Body ($Body | ConvertTo-Json -Depth 10) -Headers $headers -TimeoutSec 10
        } else {
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $headers -TimeoutSec 10
        }
        
        Write-ColorOutput "Green" "✓ 成功: $($response.msg)"
        if ($response.data) {
            Write-ColorOutput "Gray" "数据: $($response.data | ConvertTo-Json -Compress)"
        }
        return $true
    }
    catch {
        Write-ColorOutput "Red" "✗ 失败: $($_.Exception.Message)"
        return $false
    }
    finally {
        Write-Output "----------------------------------------"
    }
}

# 轮播广告API测试
function Test-BannerApis {
    Write-ColorOutput "Yellow" "`n=== 轮播广告API测试 ==="
    
    # 获取广告列表
    Test-Api "GET" "$BaseUrl/api/banner/list?current=1&size=5" -Description "获取广告列表"
    
    # 获取启用的广告
    Test-Api "GET" "$BaseUrl/api/banner/active" -Description "获取启用的广告"
    
    # 获取广告详情
    Test-Api "GET" "$BaseUrl/api/banner/1" -Description "获取广告详情"
    
    # 创建新广告
    $newBanner = @{
        title = "测试广告"
        imageUrl = "http://example.com/test.jpg"
        linkType = 1
        linkUrl = "http://example.com"
        startTime = "2024-01-01 00:00:00"
        endTime = "2024-12-31 23:59:59"
        sortOrder = 1
        status = 1
    }
    Test-Api "POST" "$BaseUrl/api/banner" $newBanner -Description "创建新广告"
}

# 商品管理API测试
function Test-ProductApis {
    Write-ColorOutput "Yellow" "`n=== 商品管理API测试 ==="
    
    # 获取商品列表
    Test-Api "GET" "$BaseUrl/api/product/list?current=1&size=5" -Description "获取商品列表"
    
    # 获取推荐商品
    Test-Api "GET" "$BaseUrl/api/product/recommend?current=1&size=3" -Description "获取推荐商品"
    
    # 获取商品详情
    Test-Api "GET" "$BaseUrl/api/product/1" -Description "获取商品详情"
    
    # 商品上架
    Test-Api "POST" "$BaseUrl/api/product/1/online" -Description "商品上架"
    
    # 更新商品库存
    Test-Api "POST" "$BaseUrl/api/product/1/stock?quantity=10" -Description "更新商品库存"
}

# 订单管理API测试
function Test-OrderApis {
    Write-ColorOutput "Yellow" "`n=== 订单管理API测试 ==="
    
    # 获取订单列表
    Test-Api "GET" "$BaseUrl/api/order/list?current=1&size=5" -Description "获取订单列表"
    
    # 获取订单详情
    Test-Api "GET" "$BaseUrl/api/order/1" -Description "获取订单详情"
    
    # 获取订单统计
    Test-Api "GET" "$BaseUrl/api/order/statistics" -Description "获取订单统计"
    
    # 订单发货
    $deliveryInfo = @{
        status = 3
        remark = "测试发货"
    }
    Test-Api "POST" "$BaseUrl/api/order/1/status" $deliveryInfo -Description "订单发货"
}

# 订单项API测试
function Test-OrderItemApis {
    Write-ColorOutput "Yellow" "`n=== 订单项管理API测试 ==="
    
    # 获取订单项列表
    Test-Api "GET" "$BaseUrl/api/orderitem/order/1" -Description "获取订单项列表"
    
    # 获取商品销量
    Test-Api "GET" "$BaseUrl/api/orderitem/product/1/sales" -Description "获取商品销量统计"
    
    # 批量创建订单项
    $orderItems = @(
        @{
            orderId = 1
            productId = 1
            productName = "测试商品"
            productImage = "test.jpg"
            quantity = 2
            price = 99.99
            totalPrice = 199.98
        }
    )
    Test-Api "POST" "$BaseUrl/api/orderitem/batch" $orderItems -Description "批量创建订单项"
}

# 用户管理API测试
function Test-UserApis {
    Write-ColorOutput "Yellow" "`n=== 用户管理API测试 ==="
    
    # 获取用户列表
    Test-Api "GET" "$BaseUrl/api/user/list?current=1&size=5" -Description "获取用户列表"
    
    # 获取用户详情
    Test-Api "GET" "$BaseUrl/api/user/1" -Description "获取用户详情"
    
    # 用户统计
    Test-Api "GET" "$BaseUrl/api/user/statistics" -Description "获取用户统计"
}

# 优惠券API测试
function Test-CouponApis {
    Write-ColorOutput "Yellow" "`n=== 优惠券管理API测试 ==="
    
    # 获取优惠券列表
    Test-Api "GET" "$BaseUrl/api/coupon/list?current=1&size=5" -Description "获取优惠券列表"
    
    # 获取新人券
    Test-Api "GET" "$BaseUrl/api/coupon/newbie" -Description "获取新人券"
    
    # 获取用户优惠券
    Test-Api "GET" "$BaseUrl/api/coupon/user/1?current=1&size=5" -Description "获取用户优惠券"
    
    # 领取优惠券
    $claimData = @{
        userId = 1
        couponId = 1
    }
    Test-Api "POST" "$BaseUrl/api/coupon/claim" $claimData -Description "领取优惠券"
}

# 小程序API测试
function Test-MiniProgramApis {
    Write-ColorOutput "Yellow" "`n=== 小程序API测试 ==="
    
    # 获取首页数据
    Test-Api "GET" "$BaseUrl/api/miniprogram/home" -Description "获取首页完整数据"
    
    # 获取导航分类
    Test-Api "GET" "$BaseUrl/api/miniprogram/categories/nav" -Description "获取导航分类"
    
    # 获取品牌精选
    Test-Api "GET" "$BaseUrl/api/miniprogram/brands/featured" -Description "获取品牌精选"
    
    # 获取推荐商品
    Test-Api "GET" "$BaseUrl/api/miniprogram/products/recommend?limit=4" -Description "获取推荐商品"
    
    # 搜索商品
    Test-Api "GET" "$BaseUrl/api/miniprogram/products/search?keyword=测试&page=1&size=5" -Description "搜索商品"
    
    # 获取商品详情
    Test-Api "GET" "$BaseUrl/api/miniprogram/products/1" -Description "获取商品详情"
    
    # 获取小程序配置
    Test-Api "GET" "$BaseUrl/api/miniprogram/config" -Description "获取小程序配置"
    
    # 微信登录
    $loginData = @{
        openid = "test_openid_123"
        nickname = "测试用户"
        avatar = "https://example.com/avatar.jpg"
    }
    Test-Api "POST" "$BaseUrl/api/miniprogram/auth/wechat-login" $loginData -Description "微信小程序登录"
}

# 系统健康检查
function Test-HealthCheck {
    Write-ColorOutput "Yellow" "`n=== 系统健康检查 ==="
    
    # 检查服务状态
    Test-Api "GET" "$BaseUrl/actuator/health" -Description "检查应用健康状态"
    
    # 检查数据库连接
    Test-Api "GET" "$BaseUrl/api/system/info" -Description "获取系统信息"
}

# 主执行函数
function Main {
    Write-ColorOutput "Magenta" "=========================================="
    Write-ColorOutput "Magenta" "  商贸城会员系统 API接口测试脚本"
    Write-ColorOutput "Magenta" "=========================================="
    Write-ColorOutput "White" "基础URL: $BaseUrl"
    Write-ColorOutput "White" "测试类型: $TestType"
    Write-ColorOutput "White" "开始时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
    
    $successCount = 0
    $totalCount = 0
    
    # 健康检查
    Test-HealthCheck
    
    # 根据测试类型执行相应测试
    switch ($TestType.ToLower()) {
        "all" {
            Test-BannerApis
            Test-ProductApis
            Test-OrderApis
            Test-OrderItemApis
            Test-UserApis
            Test-CouponApis
            Test-MiniProgramApis
        }
        "banner" { Test-BannerApis }
        "product" { Test-ProductApis }
        "order" { 
            Test-OrderApis
            Test-OrderItemApis
        }
        "user" { Test-UserApis }
        "coupon" { Test-CouponApis }
        "miniprogram" { Test-MiniProgramApis }
        default {
            Write-ColorOutput "Red" "未知的测试类型: $TestType"
            Write-ColorOutput "White" "支持的类型: all, banner, product, order, user, coupon, miniprogram"
            return
        }
    }
    
    Write-ColorOutput "Magenta" "`n=========================================="
    Write-ColorOutput "Magenta" "  API接口测试完成"
    Write-ColorOutput "Magenta" "=========================================="
    Write-ColorOutput "White" "结束时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
    Write-ColorOutput "Green" "测试建议: 检查失败的接口，确认数据库数据和服务状态"
}

# 执行主函数
Main
