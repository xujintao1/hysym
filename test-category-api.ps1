# 商品分类管理API测试脚本
# 使用方法: .\test-category-api.ps1

$baseUrl = "http://localhost:8080/api/category"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "商品分类管理API测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试1: 获取分类树形结构
Write-Host "测试1: 获取分类树形结构" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/tree" -Method Get
    Write-Host "✓ 成功获取分类树" -ForegroundColor Green
    Write-Host "分类数量: $($response.data.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试2: 分页查询分类列表
Write-Host "测试2: 分页查询分类列表" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/list?current=1&size=10" -Method Get
    Write-Host "✓ 成功获取分类列表" -ForegroundColor Green
    Write-Host "总记录数: $($response.data.total)" -ForegroundColor Gray
    Write-Host "当前页记录数: $($response.data.records.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试3: 创建顶级分类
Write-Host "测试3: 创建顶级分类" -ForegroundColor Yellow
$newCategory = @{
    name = "测试分类-$(Get-Date -Format 'HHmmss')"
    parentId = 0
    icon = "http://example.com/icon.png"
    image = "http://example.com/image.png"
    sortOrder = 1
    status = 1
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Body $newCategory -ContentType "application/json"
    Write-Host "✓ 成功创建分类" -ForegroundColor Green
    $createdId = $response.data
    Write-Host "分类ID: $createdId" -ForegroundColor Gray
} catch {
    Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试4: 获取分类详情
if ($createdId) {
    Write-Host "测试4: 获取分类详情" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/$createdId" -Method Get
        Write-Host "✓ 成功获取分类详情" -ForegroundColor Green
        Write-Host "分类名称: $($response.data.name)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试5: 创建子分类
if ($createdId) {
    Write-Host "测试5: 创建子分类" -ForegroundColor Yellow
    $childCategory = @{
        name = "子分类-$(Get-Date -Format 'HHmmss')"
        parentId = $createdId
        sortOrder = 1
        status = 1
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Body $childCategory -ContentType "application/json"
        Write-Host "✓ 成功创建子分类" -ForegroundColor Green
        $childId = $response.data
        Write-Host "子分类ID: $childId" -ForegroundColor Gray
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试6: 更新分类
if ($createdId) {
    Write-Host "测试6: 更新分类" -ForegroundColor Yellow
    $updateCategory = @{
        id = $createdId
        name = "更新后的分类-$(Get-Date -Format 'HHmmss')"
        parentId = 0
        sortOrder = 2
        status = 1
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri $baseUrl -Method Put -Body $updateCategory -ContentType "application/json"
        Write-Host "✓ 成功更新分类" -ForegroundColor Green
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试7: 检查删除前的关联
if ($createdId) {
    Write-Host "测试7: 检查删除前的关联" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/$createdId/check" -Method Get
        Write-Host "✓ 成功检查关联" -ForegroundColor Green
        Write-Host "可以删除: $($response.data.canDelete)" -ForegroundColor Gray
        Write-Host "子分类数: $($response.data.childCount)" -ForegroundColor Gray
        Write-Host "关联商品数: $($response.data.productCount)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试8: 更新排序
if ($createdId) {
    Write-Host "测试8: 更新排序" -ForegroundColor Yellow
    $sortData = @{
        id = $createdId
        sortOrder = 5
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/sort" -Method Put -Body $sortData -ContentType "application/json"
        Write-Host "✓ 成功更新排序" -ForegroundColor Green
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试9: 删除子分类
if ($childId) {
    Write-Host "测试9: 删除子分类" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/$childId" -Method Delete
        Write-Host "✓ 成功删除子分类" -ForegroundColor Green
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试10: 删除父分类
if ($createdId) {
    Write-Host "测试10: 删除父分类" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/$createdId" -Method Delete
        Write-Host "✓ 成功删除分类" -ForegroundColor Green
    } catch {
        Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
}

# 测试11: 搜索分类
Write-Host "测试11: 搜索分类" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/list?current=1&size=10&name=测试" -Method Get
    Write-Host "✓ 成功搜索分类" -ForegroundColor Green
    Write-Host "搜索结果数: $($response.data.records.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试12: 按状态筛选
Write-Host "测试12: 按状态筛选" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/list?current=1&size=10&status=1" -Method Get
    Write-Host "✓ 成功按状态筛选" -ForegroundColor Green
    Write-Host "启用的分类数: $($response.data.records.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ 失败: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
