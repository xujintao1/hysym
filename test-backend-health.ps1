# 测试后端健康状态
Write-Host "=== 测试后端服务健康状态 ===" -ForegroundColor Cyan

# 测试后端是否启动
Write-Host "`n1. 测试后端基础连接..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/health" -Method GET -ErrorAction Stop
    Write-Host "✓ 后端服务正常运行" -ForegroundColor Green
} catch {
    Write-Host "✗ 后端服务连接失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "  尝试测试根路径..." -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/" -Method GET -ErrorAction Stop
        Write-Host "✓ 后端服务在运行，但可能没有 /api/health 接口" -ForegroundColor Yellow
    } catch {
        Write-Host "✗ 后端服务完全无法访问" -ForegroundColor Red
        exit 1
    }
}

# 测试几个关键 API
$testApis = @(
    @{ Name = "用户列表"; Url = "http://localhost:8080/api/user/list?current=1&size=10" },
    @{ Name = "品牌列表"; Url = "http://localhost:8080/api/brands/list?page=1&size=10" },
    @{ Name = "分类列表"; Url = "http://localhost:8080/api/categories/list?page=1&size=10" },
    @{ Name = "轮播图列表"; Url = "http://localhost:8080/api/banners/list?page=1&size=10" },
    @{ Name = "优惠券列表"; Url = "http://localhost:8080/api/coupons/list?page=1&size=10" }
)

Write-Host "`n2. 测试关键 API 接口..." -ForegroundColor Yellow
foreach ($api in $testApis) {
    try {
        $response = Invoke-WebRequest -Uri $api.Url -Method GET -ErrorAction Stop
        $statusCode = $response.StatusCode
        if ($statusCode -eq 200) {
            Write-Host "✓ $($api.Name): 正常 (200)" -ForegroundColor Green
        } else {
            Write-Host "⚠ $($api.Name): 状态码 $statusCode" -ForegroundColor Yellow
        }
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode) {
            Write-Host "✗ $($api.Name): 错误 ($statusCode)" -ForegroundColor Red
        } else {
            Write-Host "✗ $($api.Name): 连接失败" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`n=== 测试完成 ===" -ForegroundColor Cyan
Write-Host "请检查后端日志获取详细错误信息" -ForegroundColor Yellow
