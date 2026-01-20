# 测试订单创建接口
Write-Host "=== 测试订单创建接口 ===" -ForegroundColor Cyan

# 测试数据
$testData = @{
    addressId = 1
    items = @(
        @{
            productId = 1
            quantity = 1
        }
    )
    buyerMessage = "测试订单"
} | ConvertTo-Json -Depth 10

Write-Host "`n发送的数据:" -ForegroundColor Yellow
Write-Host $testData

# 发送请求
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/order/create" `
        -Method Post `
        -ContentType "application/json" `
        -Body $testData `
        -Headers @{
            "Authorization" = "Bearer test_token"
        }
    
    Write-Host "`n✅ 请求成功!" -ForegroundColor Green
    Write-Host ($response | ConvertTo-Json -Depth 10)
} catch {
    Write-Host "`n❌ 请求失败!" -ForegroundColor Red
    Write-Host "状态码: $($_.Exception.Response.StatusCode.value__)"
    Write-Host "错误信息: $($_.Exception.Message)"
    
    # 尝试读取响应内容
    try {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "`n响应内容:" -ForegroundColor Yellow
        Write-Host $responseBody
    } catch {
        Write-Host "无法读取响应内容"
    }
}

Write-Host "`n=== 测试完成 ===" -ForegroundColor Cyan
