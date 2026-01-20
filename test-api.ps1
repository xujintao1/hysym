# API Test Script
$baseUrl = "http://localhost:8080"
$results = @()

function Test-Endpoint {
    param([string]$name, [string]$path)
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl$path" -Method GET -TimeoutSec 5
        Write-Host "[OK] $name" -ForegroundColor Green
        return @{name=$name; path=$path; status="OK"; code=$response.code}
    }
    catch {
        Write-Host "[FAIL] $name - $($_.Exception.Message)" -ForegroundColor Red
        return @{name=$name; path=$path; status="FAIL"; error=$_.Exception.Message}
    }
}

Write-Host "========== API Testing ==========" -ForegroundColor Cyan

# Dashboard
Write-Host "`nDashboard:" -ForegroundColor Yellow
$results += Test-Endpoint "Dashboard Overview" "/api/dashboard/overview"
$results += Test-Endpoint "Realtime Data" "/api/dashboard/realtime"
$results += Test-Endpoint "Today Data" "/api/dashboard/today"

# Users
Write-Host "`nUsers:" -ForegroundColor Yellow
$results += Test-Endpoint "User List" "/api/users?current=1&size=10"
$results += Test-Endpoint "Member List" "/api/member/list?current=1&size=10"
$results += Test-Endpoint "Member Level" "/api/member-level/list"

# Products
Write-Host "`nProducts:" -ForegroundColor Yellow
$results += Test-Endpoint "Product List" "/api/product/list?current=1&size=10"
$results += Test-Endpoint "Category List" "/api/category/list"
$results += Test-Endpoint "Brand List" "/api/brands/list?current=1&size=10"

# Orders
Write-Host "`nOrders:" -ForegroundColor Yellow
$results += Test-Endpoint "Order List" "/api/order/list?current=1&size=10"
$results += Test-Endpoint "Order Stats" "/api/order/statistics"
$results += Test-Endpoint "Cart List" "/api/cart/list?current=1&size=10"
$results += Test-Endpoint "Cart Stats" "/api/cart/statistics"

# Refund
Write-Host "`nRefund:" -ForegroundColor Yellow
$results += Test-Endpoint "Refund List" "/api/refund/list?current=1&size=10"
$results += Test-Endpoint "Refund Stats" "/api/refund/stats"

# Marketing
Write-Host "`nMarketing:" -ForegroundColor Yellow
$results += Test-Endpoint "Banner List" "/api/banner/list?current=1&size=10"
$results += Test-Endpoint "Coupon List" "/api/coupon/list?current=1&size=10"
$results += Test-Endpoint "Promotion List" "/api/promotion/list?current=1&size=10"
$results += Test-Endpoint "GroupBuying List" "/api/group-buying/list?current=1&size=10"
$results += Test-Endpoint "SignIn Config" "/api/signin/config"

# Navigation
Write-Host "`nNavigation:" -ForegroundColor Yellow
$results += Test-Endpoint "Nav List" "/api/navigation/list"
$results += Test-Endpoint "Nav Tree" "/api/navigation/tree"
$results += Test-Endpoint "Nav Stats" "/api/navigation/statistics"
$results += Test-Endpoint "Nav Hot" "/api/navigation/hot?limit=10"

# Points
Write-Host "`nPoints:" -ForegroundColor Yellow
$results += Test-Endpoint "Points Rules" "/api/points/rules?current=1&size=10"
$results += Test-Endpoint "Points Stats" "/api/points/stats"
$results += Test-Endpoint "Points Trend" "/api/points/statistics/trend?period=week"
$results += Test-Endpoint "Points Ranking" "/api/points/statistics/ranking?limit=10"

# Logistics
Write-Host "`nLogistics:" -ForegroundColor Yellow
$results += Test-Endpoint "Logistics List" "/api/logistics/list?current=1&size=10"
$results += Test-Endpoint "Logistics Companies" "/api/logistics/companies"

# Shop
Write-Host "`nShop:" -ForegroundColor Yellow
$results += Test-Endpoint "Shop Info" "/api/shop/info"

# System
Write-Host "`nSystem:" -ForegroundColor Yellow
$results += Test-Endpoint "System Config" "/api/system/config"

# Statistics
Write-Host "`nStatistics:" -ForegroundColor Yellow
$results += Test-Endpoint "Stats Overview" "/api/statistics/overview"
$results += Test-Endpoint "Sales Trend" "/api/statistics/sales-trend?period=week"

# Payment
Write-Host "`nPayment:" -ForegroundColor Yellow
$results += Test-Endpoint "Payment List" "/api/payment/list?current=1&size=10"

# Address
Write-Host "`nAddress:" -ForegroundColor Yellow
$results += Test-Endpoint "Address List" "/api/address/list?current=1&size=10"

# SKU
Write-Host "`nSKU:" -ForegroundColor Yellow
$results += Test-Endpoint "SKU List" "/api/sku/list?current=1&size=10"

# Summary
Write-Host "`n========== Summary ==========" -ForegroundColor Cyan
$success = ($results | Where-Object {$_.status -eq "OK"}).Count
$fail = ($results | Where-Object {$_.status -eq "FAIL"}).Count
$total = $results.Count

Write-Host "Total: $total" -ForegroundColor White
Write-Host "Success: $success" -ForegroundColor Green
Write-Host "Failed: $fail" -ForegroundColor Red
Write-Host "Success Rate: $([math]::Round($success/$total*100,2))%" -ForegroundColor Cyan

if ($fail -gt 0) {
    Write-Host "`nFailed APIs:" -ForegroundColor Red
    $results | Where-Object {$_.status -eq "FAIL"} | ForEach-Object {
        Write-Host "  - $($_.name): $($_.path)" -ForegroundColor Yellow
        Write-Host "    Error: $($_.error)" -ForegroundColor Gray
    }
}
