# 核心接口快速测试
$baseUrl = "http://localhost:8080"
$userId = 1

Write-Host "========== 核心接口测试 ==========" -ForegroundColor Cyan

function Test-Url {
    param($name, $url)
    try {
        $response = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        Write-Host "[OK] $name - $($response.StatusCode)" -ForegroundColor Green
        return $true
    } catch {
        $status = $_.Exception.Response.StatusCode.value__
        Write-Host "[FAIL] $name - $status $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

# 系统健康
Test-Url "健康检查" "$baseUrl/actuator/health"
Test-Url "系统信息" "$baseUrl/api/system/info"

# 商品相关
Test-Url "商品详情" "$baseUrl/api/product/1"
Test-Url "品牌列表" "$baseUrl/api/brand/list"
Test-Url "分类列表" "$baseUrl/api/category/list"

# SKU管理
Test-Url "SKU列表" "$baseUrl/api/sku/product/1"
Test-Url "SKU详情" "$baseUrl/api/sku/1"

# 积分系统
Test-Url "积分余额" "$baseUrl/api/points/balance/$userId"
Test-Url "积分历史" "$baseUrl/api/points/history/$userId"
Test-Url "积分统计" "$baseUrl/api/points/statistics/$userId"

# 签到系统
Test-Url "签到历史" "$baseUrl/api/signin/history/$userId"
Test-Url "签到统计" "$baseUrl/api/signin/statistics/$userId"

# 会员升级
Test-Url "升级检查" "$baseUrl/api/member/upgrade/check/$userId"
Test-Url "升级历史" "$baseUrl/api/member/upgrade/history/$userId"
Test-Url "会员等级" "$baseUrl/api/member/level/list"

# 广告/导航
Test-Url "广告列表" "$baseUrl/api/banner/list"
Test-Url "广告活动" "$baseUrl/api/banner/active"
Test-Url "导航列表" "$baseUrl/api/navigation/list"
Test-Url "导航活动" "$baseUrl/api/navigation/active"

# 订单相关
Test-Url "订单详情" "$baseUrl/api/order/1"
Test-Url "订单统计" "$baseUrl/api/order/statistics"

# 优惠券
Test-Url "优惠券列表" "$baseUrl/api/coupon/list"

# 统计/小程序
Test-Url "仪表盘" "$baseUrl/api/dashboard/overview"
Test-Url "用户统计" "$baseUrl/api/statistics/users"
Test-Url "小程序首页" "$baseUrl/api/mini/home"
Test-Url "小程序配置" "$baseUrl/api/mini/config"

Write-Host "`n========== 测试完成 ==========" -ForegroundColor Cyan
