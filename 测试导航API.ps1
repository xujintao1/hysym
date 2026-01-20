# 测试导航API接口
$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试导航API接口" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试1：获取所有启用的导航项
Write-Host "测试1: 获取所有启用的导航项" -ForegroundColor Yellow
Write-Host "GET $baseUrl/api/navigation/items/active" -ForegroundColor Gray
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/navigation/items/active" -Method Get
    Write-Host "✅ 成功! 返回 $($response.data.Count) 个导航项" -ForegroundColor Green
    $response.data | Format-Table id, name, type, badge, sortOrder, status -AutoSize
} catch {
    Write-Host "❌ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 测试2：获取导航列表（分页）
Write-Host "测试2: 获取导航列表（分页）" -ForegroundColor Yellow
Write-Host "GET $baseUrl/api/navigation/items?current=1&size=10" -ForegroundColor Gray
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/navigation/items?current=1&size=10" -Method Get
    Write-Host "✅ 成功! 总数: $($response.data.total)" -ForegroundColor Green
    $response.data.records | Format-Table id, name, type, sortOrder, status -AutoSize
} catch {
    Write-Host "❌ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 测试3：获取统计信息
Write-Host "测试3: 获取统计信息" -ForegroundColor Yellow
Write-Host "GET $baseUrl/api/navigation/items/statistics" -ForegroundColor Gray
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/navigation/items/statistics" -Method Get
    Write-Host "✅ 成功!" -ForegroundColor Green
    Write-Host "总数: $($response.data.total)" -ForegroundColor Cyan
    Write-Host "启用: $($response.data.active)" -ForegroundColor Green
    Write-Host "禁用: $($response.data.inactive)" -ForegroundColor Gray
    Write-Host "最大允许: $($response.data.maxAllowed)" -ForegroundColor Yellow
    Write-Host "剩余配额: $($response.data.remaining)" -ForegroundColor Magenta
} catch {
    Write-Host "❌ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 测试4：获取单个导航详情
Write-Host "测试4: 获取单个导航详情（ID=1）" -ForegroundColor Yellow
Write-Host "GET $baseUrl/api/navigation/items/1" -ForegroundColor Gray
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/navigation/items/1" -Method Get
    Write-Host "✅ 成功!" -ForegroundColor Green
    $response.data | Format-List id, name, icon, type, target, badge, sortOrder, status
} catch {
    Write-Host "❌ 失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "提示：" -ForegroundColor Yellow
Write-Host "1. 如果测试失败，请检查后端服务是否启动" -ForegroundColor Gray
Write-Host "2. 如果返回空数据，请先运行: .\导入15个默认导航数据.bat" -ForegroundColor Gray
Write-Host "3. API文档位置: ✅导航API接口完成文档.md" -ForegroundColor Gray
Write-Host ""
