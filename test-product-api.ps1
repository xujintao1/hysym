# 测试商品详情API
Write-Host "测试商品详情API..." -ForegroundColor Cyan

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/product/20" -Method Get -ContentType "application/json"

Write-Host "`n完整响应数据:" -ForegroundColor Yellow
$response | ConvertTo-Json -Depth 10

Write-Host "`n店铺相关字段:" -ForegroundColor Green
Write-Host "shopId: $($response.data.shopId)"
Write-Host "shopName: $($response.data.shopName)"
Write-Host "shopLogo: $($response.data.shopLogo)"
Write-Host "shopAddress: $($response.data.shopAddress)"
