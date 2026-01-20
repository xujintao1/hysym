# 测试轮播图API
$baseUrl = "http://localhost:8080/api"

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "  轮播图API测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 1. 获取启用状态的轮播图
Write-Host "1. 获取启用状态的轮播图 (GET /banner/active)" -ForegroundColor Yellow
Write-Host "---------------------------------------"
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/banner/active" -Method Get -ContentType "application/json"
    $response | ConvertTo-Json -Depth 5
    Write-Host "✓ 成功" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 2. 获取轮播图列表
Write-Host "2. 获取轮播图列表 (GET /banner/list)" -ForegroundColor Yellow
Write-Host "---------------------------------------"
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/banner/list?current=1&size=10" -Method Get -ContentType "application/json"
    Write-Host "总数: $($response.data.total)"
    Write-Host "当前页记录数: $($response.data.records.Count)"
    $response.data.records | ForEach-Object {
        Write-Host "  - ID: $($_.id), 标题: $($_.title), 状态: $($_.status)"
    }
    Write-Host "✓ 成功" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 3. 测试新增轮播图
Write-Host "3. 新增轮播图 (POST /banner)" -ForegroundColor Yellow
Write-Host "---------------------------------------"
$testBanner = @{
    title = "测试轮播图"
    imageUrl = "https://via.placeholder.com/750x320?text=Test+Banner"
    link = "/pages/test/index"
    linkType = "miniprogram"
    sortOrder = 99
    status = 1
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/banner" -Method Post -Body $testBanner -ContentType "application/json; charset=utf-8"
    Write-Host "新增结果: $($response.message)"
    Write-Host "✓ 成功" -ForegroundColor Green
    $testId = $response.data.id
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "  测试完成" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "💡 提示:" -ForegroundColor Yellow
Write-Host "  - 确保后端服务已启动 (docker ps | findstr backend)"
Write-Host "  - 确保数据库已初始化 banner 表"
Write-Host "  - 可以在后台管理界面添加轮播图数据"
Write-Host ""
Write-Host "📱 小程序测试步骤:" -ForegroundColor Yellow
Write-Host "  1. 在后台添加至少3张轮播图"
Write-Host "  2. 打开微信开发者工具"
Write-Host "  3. 访问首页，查看轮播图效果"
Write-Host "  4. 点击轮播图，测试跳转功能"
Write-Host ""
