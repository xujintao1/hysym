# 测试商品保存功能

Write-Host "测试商品保存功能..." -ForegroundColor Cyan

# 测试数据
$productData = @{
    productName = "测试商品"
    productCode = "TEST001"
    categoryId = 1
    brandId = 1
    shopId = 1
    mainImage = "http://example.com/image.jpg"
    price = 99.99
    originalPrice = 199.99
    stock = 100
    status = 1
    description = "这是一个测试商品"
} | ConvertTo-Json

Write-Host "`n发送请求..." -ForegroundColor Yellow
Write-Host "URL: http://localhost:8080/api/product" -ForegroundColor Gray
Write-Host "数据: $productData" -ForegroundColor Gray

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/product" `
        -Method Post `
        -ContentType "application/json" `
        -Body $productData
    
    Write-Host "`n✅ 保存成功!" -ForegroundColor Green
    Write-Host "响应数据:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "`n❌ 保存失败!" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "响应内容: $responseBody" -ForegroundColor Yellow
    }
}

Write-Host "`n测试完成" -ForegroundColor Cyan
