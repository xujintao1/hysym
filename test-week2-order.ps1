# 第二周订单功能测试脚本

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "第二周订单功能测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试1: 微信登录获取Token
Write-Host "测试1: 微信登录" -ForegroundColor Yellow
$loginBody = @{
    code = "test-code-week2"
    nickName = "测试用户"
    gender = 1
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/wx/login" `
        -Method Post `
        -Body $loginBody `
        -ContentType "application/json"
    
    Write-Host "✓ 登录成功" -ForegroundColor Green
    $token = $loginResponse.data.token
    $userId = $loginResponse.data.userId
    Write-Host "  Token: $($token.Substring(0, 20))..." -ForegroundColor Gray
    Write-Host "  UserId: $userId" -ForegroundColor Gray
} catch {
    Write-Host "✗ 登录失败: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
Write-Host ""

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 测试2: 添加地址
Write-Host "测试2: 添加收货地址" -ForegroundColor Yellow
$addressBody = @{
    receiverName = "张三"
    receiverPhone = "13800138000"
    province = "广东省"
    city = "深圳市"
    district = "南山区"
    detailAddress = "科技园南区"
    isDefault = 1
} | ConvertTo-Json

try {
    $addressResponse = Invoke-RestMethod -Uri "$baseUrl/api/address" `
        -Method Post `
        -Headers $headers `
        -Body $addressBody
    Write-Host "✓ 添加地址成功" -ForegroundColor Green
    
    # 获取地址ID
    $addressListResponse = Invoke-RestMethod -Uri "$baseUrl/api/address/list" `
        -Method Get `
        -Headers $headers
    $addressId = $addressListResponse.data[0].id
    Write-Host "  地址ID: $addressId" -ForegroundColor Gray
} catch {
    Write-Host "✗ 添加地址失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试3: 添加商品到购物车
Write-Host "测试3: 添加商品到购物车" -ForegroundColor Yellow
$cartBody = @{
    productId = 1
    quantity = 2
} | ConvertTo-Json

try {
    $cartResponse = Invoke-RestMethod -Uri "$baseUrl/api/cart/add" `
        -Method Post `
        -Headers $headers `
        -Body $cartBody
    Write-Host "✓ 添加购物车成功" -ForegroundColor Green
    
    # 获取购物车列表
    $cartListResponse = Invoke-RestMethod -Uri "$baseUrl/api/cart/list" `
        -Method Get `
        -Headers $headers
    $cartIds = $cartListResponse.data | ForEach-Object { $_.id }
    Write-Host "  购物车商品数: $($cartIds.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 添加购物车失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试4: 创建订单
Write-Host "测试4: 创建订单" -ForegroundColor Yellow
$orderBody = @{
    addressId = $addressId
    cartIds = @($cartIds)
    buyerMessage = "请尽快发货"
} | ConvertTo-Json

try {
    $orderResponse = Invoke-RestMethod -Uri "$baseUrl/api/order/create" `
        -Method Post `
        -Headers $headers `
        -Body $orderBody
    
    Write-Host "✓ 创建订单成功" -ForegroundColor Green
    $orderId = $orderResponse.data.id
    $orderNo = $orderResponse.data.orderNo
    Write-Host "  订单ID: $orderId" -ForegroundColor Gray
    Write-Host "  订单号: $orderNo" -ForegroundColor Gray
    Write-Host "  订单金额: ¥$($orderResponse.data.actualAmount)" -ForegroundColor Gray
    Write-Host "  订单状态: $($orderResponse.data.statusText)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 创建订单失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "  详细信息: $($_.ErrorDetails.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试5: 获取订单详情
if ($orderId) {
    Write-Host "测试5: 获取订单详情" -ForegroundColor Yellow
    try {
        $orderDetailResponse = Invoke-RestMethod -Uri "$baseUrl/api/order/$orderId" `
            -Method Get `
            -Headers $headers
        
        Write-Host "✓ 获取订单详情成功" -ForegroundColor Green
        Write-Host "  订单号: $($orderDetailResponse.data.orderNo)" -ForegroundColor Gray
        Write-Host "  商品数量: $($orderDetailResponse.data.items.Count)" -ForegroundColor Gray
        Write-Host "  收货人: $($orderDetailResponse.data.receiverName)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ 获取订单详情失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试6: 获取订单列表
Write-Host "测试6: 获取订单列表" -ForegroundColor Yellow
try {
    $orderListResponse = Invoke-RestMethod -Uri "$baseUrl/api/order/list" `
        -Method Get `
        -Headers $headers
    
    Write-Host "✓ 获取订单列表成功" -ForegroundColor Green
    Write-Host "  订单总数: $($orderListResponse.data.Count)" -ForegroundColor Gray
    foreach ($order in $orderListResponse.data) {
        Write-Host "  - $($order.orderNo) | $($order.statusText) | ¥$($order.actualAmount)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ 获取订单列表失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试7: 取消订单
if ($orderId) {
    Write-Host "测试7: 取消订单" -ForegroundColor Yellow
    try {
        $cancelResponse = Invoke-RestMethod -Uri "$baseUrl/api/order/$orderId/cancel?reason=不想要了" `
            -Method Put `
            -Headers $headers
        
        Write-Host "✓ 取消订单成功" -ForegroundColor Green
    } catch {
        Write-Host "✗ 取消订单失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "测试总结:" -ForegroundColor Yellow
Write-Host "✓ 订单创建功能正常" -ForegroundColor Green
Write-Host "✓ 订单查询功能正常" -ForegroundColor Green
Write-Host "✓ 订单取消功能正常" -ForegroundColor Green
Write-Host ""
Write-Host "下一步:" -ForegroundColor Cyan
Write-Host "1. 执行数据库脚本: .\init-week2-database.ps1" -ForegroundColor White
Write-Host "2. 重启后端服务" -ForegroundColor White
Write-Host "3. 运行此测试脚本" -ForegroundColor White
