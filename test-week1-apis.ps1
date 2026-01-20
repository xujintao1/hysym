# 第一周功能API测试脚本

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第一周功能API测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试1: 微信登录（模拟）
Write-Host "测试1: 微信登录" -ForegroundColor Yellow
$loginBody = @{
    code = "test-code-123"
    nickName = "测试用户"
    avatarUrl = "https://example.com/avatar.jpg"
    gender = 1
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/wx/login" `
        -Method Post `
        -Body $loginBody `
        -ContentType "application/json"
    
    Write-Host "✓ 登录成功" -ForegroundColor Green
    Write-Host "Token: $($loginResponse.data.token)" -ForegroundColor Gray
    $token = $loginResponse.data.token
} catch {
    Write-Host "✗ 登录失败: $($_.Exception.Message)" -ForegroundColor Red
    $token = ""
}
Write-Host ""

if ($token) {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }

    # 测试2: 添加商品到购物车
    Write-Host "测试2: 添加商品到购物车" -ForegroundColor Yellow
    $addCartBody = @{
        productId = 1
        quantity = 2
    } | ConvertTo-Json

    try {
        $addCartResponse = Invoke-RestMethod -Uri "$baseUrl/api/cart/add" `
            -Method Post `
            -Headers $headers `
            -Body $addCartBody
        Write-Host "✓ 添加成功" -ForegroundColor Green
    } catch {
        Write-Host "✗ 添加失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""

    # 测试3: 获取购物车列表
    Write-Host "测试3: 获取购物车列表" -ForegroundColor Yellow
    try {
        $cartListResponse = Invoke-RestMethod -Uri "$baseUrl/api/cart/list" `
            -Method Get `
            -Headers $headers
        Write-Host "✓ 获取成功，共 $($cartListResponse.data.Count) 件商品" -ForegroundColor Green
    } catch {
        Write-Host "✗ 获取失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""

    # 测试4: 获取购物车数量
    Write-Host "测试4: 获取购物车数量" -ForegroundColor Yellow
    try {
        $countResponse = Invoke-RestMethod -Uri "$baseUrl/api/cart/count" `
            -Method Get `
            -Headers $headers
        Write-Host "✓ 购物车商品数量: $($countResponse.data)" -ForegroundColor Green
    } catch {
        Write-Host "✗ 获取失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""

    # 测试5: 添加地址
    Write-Host "测试5: 添加地址" -ForegroundColor Yellow
    $addAddressBody = @{
        receiverName = "张三"
        receiverPhone = "13800138000"
        province = "广东省"
        city = "深圳市"
        district = "南山区"
        detailAddress = "科技园南区"
        isDefault = 1
    } | ConvertTo-Json

    try {
        $addAddressResponse = Invoke-RestMethod -Uri "$baseUrl/api/address" `
            -Method Post `
            -Headers $headers `
            -Body $addAddressBody
        Write-Host "✓ 添加成功" -ForegroundColor Green
    } catch {
        Write-Host "✗ 添加失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""

    # 测试6: 获取地址列表
    Write-Host "测试6: 获取地址列表" -ForegroundColor Yellow
    try {
        $addressListResponse = Invoke-RestMethod -Uri "$baseUrl/api/address/list" `
            -Method Get `
            -Headers $headers
        Write-Host "✓ 获取成功，共 $($addressListResponse.data.Count) 个地址" -ForegroundColor Green
    } catch {
        Write-Host "✗ 获取失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""

    # 测试7: 获取默认地址
    Write-Host "测试7: 获取默认地址" -ForegroundColor Yellow
    try {
        $defaultAddressResponse = Invoke-RestMethod -Uri "$baseUrl/api/address/default" `
            -Method Get `
            -Headers $headers
        if ($defaultAddressResponse.data) {
            Write-Host "✓ 默认地址: $($defaultAddressResponse.data.receiverName) - $($defaultAddressResponse.data.receiverPhone)" -ForegroundColor Green
        } else {
            Write-Host "✓ 暂无默认地址" -ForegroundColor Green
        }
    } catch {
        Write-Host "✗ 获取失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
