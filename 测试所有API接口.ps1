# ========================================
# 商贸城会员系统 - API接口全面测试脚本
# ========================================

$baseUrl = "http://localhost:8080"
$testResults = @()
$successCount = 0
$failCount = 0

function Test-API {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null
    )
    
    try {
        $headers = @{
            "Content-Type" = "application/json"
        }
        
        $params = @{
            Uri = "$baseUrl$Url"
            Method = $Method
            Headers = $headers
            TimeoutSec = 10
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $response = Invoke-RestMethod @params
        
        $result = @{
            Name = $Name
            Url = $Url
            Method = $Method
            Status = "✅ 成功"
            Code = $response.code
            Message = $response.msg
        }
        
        $script:successCount++
        Write-Host "✅ $Name - " -ForegroundColor Green -NoNewline
        Write-Host "$Method $Url" -ForegroundColor Cyan
        
        return $result
    }
    catch {
        $result = @{
            Name = $Name
            Url = $Url
            Method = $Method
            Status = "❌ 失败"
            Error = $_.Exception.Message
        }
        
        $script:failCount++
        Write-Host "❌ $Name - " -ForegroundColor Red -NoNewline
        Write-Host "$Method $Url" -ForegroundColor Yellow
        Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Red
        
        return $result
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  开始测试所有API接口" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# ========== 1. Dashboard接口测试 ==========
Write-Host "`n📊 测试Dashboard接口..." -ForegroundColor Yellow
$testResults += Test-API "Dashboard概览" "GET" "/api/dashboard/overview"
$testResults += Test-API "实时数据" "GET" "/api/dashboard/realtime"
$testResults += Test-API "今日数据" "GET" "/api/dashboard/today"

# ========== 2. 用户管理接口测试 ==========
Write-Host "`n👥 测试用户管理接口..." -ForegroundColor Yellow
$testResults += Test-API "获取用户列表" "GET" "/api/users?current=1`&size=10"
$testResults += Test-API "会员列表" "GET" "/api/member?current=1`&size=10"
$testResults += Test-API "会员等级列表" "GET" "/api/member-level/list"

# ========== 3. 商品管理接口测试 ==========
Write-Host "`n📦 测试商品管理接口..." -ForegroundColor Yellow
$testResults += Test-API "商品列表" "GET" "/api/product/list?current=1`&size=10"
$testResults += Test-API "分类列表" "GET" "/api/category/list"
$testResults += Test-API "品牌列表" "GET" "/api/brands/list?current=1`&size=10"

# ========== 4. 订单管理接口测试 ==========
Write-Host "`n📋 测试订单管理接口..." -ForegroundColor Yellow
$testResults += Test-API "订单列表" "GET" "/api/order/list?current=1`&size=10"
$testResults += Test-API "订单统计" "GET" "/api/order/statistics"
$testResults += Test-API "购物车列表" "GET" "/api/cart/list?current=1`&size=10"
$testResults += Test-API "购物车统计" "GET" "/api/cart/statistics"

# ========== 5. 退款管理接口测试 ==========
Write-Host "`n💸 测试退款管理接口..." -ForegroundColor Yellow
$testResults += Test-API "退款列表" "GET" "/api/refund/list?current=1`&size=10"
$testResults += Test-API "退款统计" "GET" "/api/refund/stats"

# ========== 6. 营销管理接口测试 ==========
Write-Host "`n🎯 测试营销管理接口..." -ForegroundColor Yellow
$testResults += Test-API "轮播图列表" "GET" "/api/banner/list?current=1`&size=10"
$testResults += Test-API "优惠券列表" "GET" "/api/coupon/list?current=1`&size=10"
$testResults += Test-API "促销列表" "GET" "/api/promotion/list?current=1`&size=10"
$testResults += Test-API "拼团列表" "GET" "/api/group-buying/list?current=1`&size=10"
$testResults += Test-API "签到配置" "GET" "/api/signin/config"

# ========== 7. 导航管理接口测试 ==========
Write-Host "`n🧭 测试导航管理接口..." -ForegroundColor Yellow
$testResults += Test-API "导航列表" "GET" "/api/navigation/list"
$testResults += Test-API "导航树形结构" "GET" "/api/navigation/tree"
$testResults += Test-API "导航统计" "GET" "/api/navigation/statistics"
$testResults += Test-API "热门导航" "GET" "/api/navigation/hot?limit=10"

# ========== 8. 积分管理接口测试 ==========
Write-Host "`n🎁 测试积分管理接口..." -ForegroundColor Yellow
$testResults += Test-API "积分规则列表" "GET" "/api/points/rules?current=1`&size=10"
$testResults += Test-API "积分统计" "GET" "/api/points/stats"
$testResults += Test-API "积分趋势" "GET" "/api/points/statistics/trend?period=week"
$testResults += Test-API "积分排行榜" "GET" "/api/points/statistics/ranking?limit=10"

# ========== 9. 物流管理接口测试 ==========
Write-Host "`n🚚 测试物流管理接口..." -ForegroundColor Yellow
$testResults += Test-API "物流公司列表" "GET" "/api/logistics/list?current=1`&size=10"
$testResults += Test-API "物流公司(启用)" "GET" "/api/logistics/companies"

# ========== 10. 店铺管理接口测试 ==========
Write-Host "`n🏪 测试店铺管理接口..." -ForegroundColor Yellow
$testResults += Test-API "店铺信息" "GET" "/api/shop/info"

# ========== 11. 系统管理接口测试 ==========
Write-Host "`n⚙️ 测试系统管理接口..." -ForegroundColor Yellow
$testResults += Test-API "系统配置列表" "GET" "/api/system/config"

# ========== 12. 统计分析接口测试 ==========
Write-Host "`n📈 测试统计分析接口..." -ForegroundColor Yellow
$testResults += Test-API "总体统计" "GET" "/api/statistics/overview"
$testResults += Test-API "销售趋势" "GET" "/api/statistics/sales-trend?period=week"

# ========== 13. 财务管理接口测试 ==========
Write-Host "`n💰 测试财务管理接口..." -ForegroundColor Yellow
$testResults += Test-API "支付记录" "GET" "/api/payment/list?current=1`&size=10"

# ========== 14. 地址管理接口测试 ==========
Write-Host "`n📍 测试地址管理接口..." -ForegroundColor Yellow
$testResults += Test-API "地址列表" "GET" "/api/address/list?current=1`&size=10"

# ========== 15. SKU管理接口测试 ==========
Write-Host "`n📦 测试SKU管理接口..." -ForegroundColor Yellow
$testResults += Test-API "SKU列表" "GET" "/api/sku/list?current=1`&size=10"

# ========== 测试结果汇总 ==========
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  测试结果汇总" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "总测试数: $($testResults.Count)" -ForegroundColor White
Write-Host "✅ 成功: $successCount" -ForegroundColor Green
Write-Host "❌ 失败: $failCount" -ForegroundColor Red
Write-Host "成功率: $([math]::Round($successCount / $testResults.Count * 100, 2))%" -ForegroundColor Cyan
Write-Host ""

# 显示失败的接口
if ($failCount -gt 0) {
    Write-Host "失败的接口详情：" -ForegroundColor Red
    Write-Host "----------------------------------------" -ForegroundColor Red
    foreach ($result in $testResults) {
        if ($result.Status -eq "❌ 失败") {
            Write-Host "❌ $($result.Name)" -ForegroundColor Red
            Write-Host "   URL: $($result.Method) $($result.Url)" -ForegroundColor Yellow
            Write-Host "   错误: $($result.Error)" -ForegroundColor Gray
            Write-Host ""
        }
    }
}

# 生成测试报告
$reportPath = "API测试报告_$(Get-Date -Format 'yyyyMMdd_HHmmss').txt"
$report = @"
========================================
API接口测试报告
========================================
测试时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
后端地址: $baseUrl
总测试数: $($testResults.Count)
成功数量: $successCount
失败数量: $failCount
成功率: $([math]::Round($successCount / $testResults.Count * 100, 2))%

========================================
测试详情
========================================

"@

foreach ($result in $testResults) {
    $status = $result.Status
    $name = $result.Name
    $method = $result.Method
    $url = $result.Url
    $report += "$status $name" + [Environment]::NewLine
    $report += "   $method $url" + [Environment]::NewLine
    if ($result.Error) {
        $error = $result.Error
        $report += "   错误: $error" + [Environment]::NewLine
    }
    $report += [Environment]::NewLine
}

$report | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "测试报告已保存到: $reportPath" -ForegroundColor Green
