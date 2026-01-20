###############################################
# 商贸城会员系统 - 完整接口自动化测试脚本
# 使用方法: .\test-apis-auto.ps1
# 作者: AI Assistant
# 日期: 2024-11-15
###############################################

param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$UserId = 1,
    [switch]$Verbose
)

$ErrorActionPreference = "Continue"
$script:passCount = 0
$script:failCount = 0
$script:totalCount = 0

# 颜色输出函数
function Write-Success { param($msg) Write-Host "✓ $msg" -ForegroundColor Green }
function Write-Failure { param($msg) Write-Host "✗ $msg" -ForegroundColor Red }
function Write-Section { param($msg) Write-Host "`n========== $msg ==========" -ForegroundColor Cyan }
function Write-Test { param($msg) Write-Host "  测试: $msg" -ForegroundColor Yellow }

# 测试接口函数
function Test-Api {
    param(
        [string]$Name,
        [string]$Method = "GET",
        [string]$Uri,
        [object]$Body = $null,
        [int]$ExpectedStatus = 200
    )
    
    $script:totalCount++
    Write-Test $Name
    
    try {
        $headers = @{ "Content-Type" = "application/json" }
        $params = @{
            Uri = $Uri
            Method = $Method
            Headers = $headers
            TimeoutSec = 10
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $response = Invoke-WebRequest @params -UseBasicParsing
        
        if ($response.StatusCode -eq $ExpectedStatus) {
            Write-Success "$Name - 状态码: $($response.StatusCode)"
            $script:passCount++
            
            if ($Verbose -and $response.Content) {
                try {
                    $json = $response.Content | ConvertFrom-Json
                    Write-Host "    响应: $($json | ConvertTo-Json -Compress)" -ForegroundColor Gray
                } catch {}
            }
            
            return $true
        } else {
            Write-Failure "$Name - 期望状态码$ExpectedStatus, 实际: $($response.StatusCode)"
            $script:failCount++
            return $false
        }
    }
    catch {
        Write-Failure "$Name - 错误: $($_.Exception.Message)"
        $script:failCount++
        return $false
    }
}

Write-Host @"
###############################################
#   商贸城会员系统 - 接口自动化测试
#   BaseURL: $BaseUrl
#   UserId: $UserId
###############################################
"@ -ForegroundColor Cyan

# 1. 系统健康检查
Write-Section "1. 系统健康检查"
Test-Api -Name "健康检查" -Uri "$BaseUrl/actuator/health"
Test-Api -Name "系统信息" -Uri "$BaseUrl/api/system/info"

# 2. 商品管理模块
Write-Section "2. 商品管理模块"
Test-Api -Name "商品列表（分页）" -Uri "$BaseUrl/api/product/page?current=1`&size=10"
Test-Api -Name "商品详情" -Uri "$BaseUrl/api/product/1"
Test-Api -Name "商品搜索" -Uri "$BaseUrl/api/product/search?keyword=测试"
Test-Api -Name "品牌列表" -Uri "$BaseUrl/api/brand/list"
Test-Api -Name "分类列表" -Uri "$BaseUrl/api/category/list"

# 3. SKU管理模块（第三周）
Write-Section "3. SKU管理模块"
Test-Api -Name "商品SKU列表" -Uri "$BaseUrl/api/sku/product/1"
Test-Api -Name "SKU详情" -Uri "$BaseUrl/api/sku/1"

# 4. 购物车模块
Write-Section "4. 购物车模块"
Test-Api -Name "查询购物车列表" -Uri "$BaseUrl/api/cart/list"
Test-Api -Name "添加到购物车" -Method "POST" -Uri "$BaseUrl/api/cart/add" -Body @{ productId = 1; quantity = 2 }

# 5. 订单管理模块（管理端）
Write-Section "5. 订单管理模块（管理端）"
Test-Api -Name "订单列表（分页）" -Uri "$BaseUrl/api/order/list?current=1`&size=10"
Test-Api -Name "订单详情" -Uri "$BaseUrl/api/order/1"
Test-Api -Name "订单统计" -Uri "$BaseUrl/api/order/statistics"

# 6. 订单管理模块（用户端）
Write-Section "6. 订单管理模块（用户端）"
Test-Api -Name "我的订单列表" -Uri "$BaseUrl/api/order/my"
Test-Api -Name "订单详情（含订单项）" -Uri "$BaseUrl/api/order/1/detail"

# 7. 优惠券模块
Write-Section "7. 优惠券模块"
Test-Api -Name "优惠券列表" -Uri "$BaseUrl/api/coupon/list"
Test-Api -Name "可用优惠券" -Uri "$BaseUrl/api/coupon/available?amount=100"
Test-Api -Name "我的优惠券" -Uri "$BaseUrl/api/user-coupon/list?status=1"

# 8. 积分模块（第三周）
Write-Section "8. 积分模块"
Test-Api -Name "查询积分余额" -Uri "$BaseUrl/api/points/balance/$UserId"
Test-Api -Name "积分明细" -Uri "$BaseUrl/api/points/history/$UserId?current=1`&size=10"
Test-Api -Name "积分统计" -Uri "$BaseUrl/api/points/statistics/$UserId"

# 9. 签到模块（第三周）
Write-Section "9. 签到模块"
Test-Api -Name "每日签到" -Method "POST" -Uri "$BaseUrl/api/signin/$UserId"
Test-Api -Name "签到记录" -Uri "$BaseUrl/api/signin/history/$UserId?month=2024-11"
Test-Api -Name "签到统计" -Uri "$BaseUrl/api/signin/statistics/$UserId"

# 10. 会员升级模块（第三周）
Write-Section "10. 会员升级模块"
Test-Api -Name "检查升级资格" -Uri "$BaseUrl/api/member/upgrade/check/$UserId"
Test-Api -Name "升级记录" -Uri "$BaseUrl/api/member/upgrade/history/$UserId?current=1`&size=10"
Test-Api -Name "会员等级列表" -Uri "$BaseUrl/api/member/level/list"

# 11. 轮播广告模块
Write-Section "11. 轮播广告模块"
Test-Api -Name "广告列表" -Uri "$BaseUrl/api/banner/list"
Test-Api -Name "活动广告" -Uri "$BaseUrl/api/banner/active"

# 12. 用户地址模块
Write-Section "12. 用户地址模块"
Test-Api -Name "地址列表" -Uri "$BaseUrl/api/address/list"

# 13. 导航模块
Write-Section "13. 导航模块"
Test-Api -Name "导航列表" -Uri "$BaseUrl/api/navigation/list"
Test-Api -Name "活动导航" -Uri "$BaseUrl/api/navigation/active"

# 14. 统计模块
Write-Section "14. 统计模块"
Test-Api -Name "仪表盘概览" -Uri "$BaseUrl/api/dashboard/overview"
Test-Api -Name "用户统计" -Uri "$BaseUrl/api/statistics/users"

# 15. 小程序配置
Write-Section "15. 小程序配置"
Test-Api -Name "小程序首页数据" -Uri "$BaseUrl/api/mini/home"
Test-Api -Name "小程序配置" -Uri "$BaseUrl/api/mini/config"

# 测试总结
Write-Host "`n" -NoNewline
Write-Host "###############################################" -ForegroundColor Cyan
Write-Host "#            测试结果汇总" -ForegroundColor Cyan
Write-Host "###############################################" -ForegroundColor Cyan
Write-Host "总测试数: $script:totalCount" -ForegroundColor White
Write-Host "通过数量: $script:passCount" -ForegroundColor Green
Write-Host "失败数量: $script:failCount" -ForegroundColor Red

$successRate = if ($script:totalCount -gt 0) { 
    [math]::Round(($script:passCount / $script:totalCount) * 100, 2) 
} else { 0 }

Write-Host "通过率: $successRate%" -ForegroundColor $(if ($successRate -ge 80) { "Green" } else { "Red" })
Write-Host "###############################################`n" -ForegroundColor Cyan

if ($script:failCount -eq 0) {
    Write-Host "🎉 所有接口测试通过！" -ForegroundColor Green
    exit 0
} else {
    Write-Host "⚠️  部分接口测试失败，请检查日志" -ForegroundColor Yellow
    exit 1
}
