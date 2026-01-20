# ================================================
# 阶段2：积分和统计功能 - API测试脚本
# ================================================

$baseUrl = "http://localhost:8080"

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "阶段2：积分和统计功能 - API测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 测试函数
function Test-Api {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [object]$Body = $null
    )
    
    Write-Host "测试: $Name" -ForegroundColor Yellow
    Write-Host "URL: $Url" -ForegroundColor Gray
    
    try {
        if ($Method -eq "GET") {
            $response = Invoke-RestMethod -Uri $Url -Method GET -ContentType "application/json" -ErrorAction Stop
        } else {
            $jsonBody = $Body | ConvertTo-Json -Depth 10
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Body $jsonBody -ContentType "application/json" -ErrorAction Stop
        }
        
        if ($response.code -eq 200 -or $response.code -eq 0) {
            Write-Host "✅ 成功" -ForegroundColor Green
            Write-Host "响应数据: $($response.data | ConvertTo-Json -Compress)" -ForegroundColor Gray
        } else {
            Write-Host "❌ 失败: $($response.message)" -ForegroundColor Red
        }
    } catch {
        Write-Host "❌ 错误: $_" -ForegroundColor Red
    }
    
    Write-Host ""
}

# ================================================
# 1. 积分统计API（7个）
# ================================================
Write-Host ">>> 积分统计API测试" -ForegroundColor Cyan
Write-Host ""

# 1.1 积分总览统计
Test-Api -Name "积分总览统计" -Url "$baseUrl/api/points/statistics/summary"

# 1.2 积分趋势分析（最近30天）
Test-Api -Name "积分趋势分析" -Url "$baseUrl/api/points/statistics/trend?period=month`&days=30"

# 1.3 积分排行榜（前10名）
Test-Api -Name "积分排行榜" -Url "$baseUrl/api/points/statistics/ranking?type=total`&limit=10"

# 1.4 积分来源分析
Test-Api -Name "积分来源分析" -Url "$baseUrl/api/points/statistics/source"

# 1.5 过期积分预警
Test-Api -Name "过期积分预警" -Url "$baseUrl/api/points/statistics/expiry?days=30"

# 1.6 用户积分统计（用户ID: 1）
Test-Api -Name "用户积分统计" -Url "$baseUrl/api/points/statistics/user/1"

# 1.7 积分消费统计
Test-Api -Name "积分消费统计" -Url "$baseUrl/api/points/statistics/consumption"

# ================================================
# 2. 导航增强API（5个）
# ================================================
Write-Host ">>> 导航增强API测试" -ForegroundColor Cyan
Write-Host ""

# 2.1 获取导航树形结构
Test-Api -Name "导航树形结构" -Url "$baseUrl/api/navigation/tree?activeOnly=false"

# 2.2 获取导航点击统计
Test-Api -Name "导航点击统计" -Url "$baseUrl/api/navigation/statistics"

# 2.3 获取热门导航
Test-Api -Name "热门导航榜" -Url "$baseUrl/api/navigation/hot?limit=5`&days=7"

# 2.4 记录导航点击
Test-Api -Name "记录导航点击" `
    -Url "$baseUrl/api/navigation/click" `
    -Method "POST" `
    -Body @{
        navigationId = 1
        userId = 1
        ipAddress = "127.0.0.1"
    }

# 2.5 批量更新排序
Test-Api -Name "批量更新排序" `
    -Url "$baseUrl/api/navigation/batch-sort" `
    -Method "POST" `
    -Body @(
        @{ id = 1; sortOrder = 1 },
        @{ id = 2; sortOrder = 2 },
        @{ id = 3; sortOrder = 3 }
    )

# ================================================
# 3. 积分管理API（已有功能验证）
# ================================================
Write-Host ">>> 积分管理API测试" -ForegroundColor Cyan
Write-Host ""

# 3.1 查询积分余额
Test-Api -Name "查询积分余额" -Url "$baseUrl/api/points/balance/1"

# 3.2 查询积分明细
Test-Api -Name "查询积分明细" -Url "$baseUrl/api/points/records/1"

# 3.3 查询积分规则
Test-Api -Name "查询积分规则" -Url "$baseUrl/api/points/rules"

# ================================================
# 总结
# ================================================
Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "API Documentation: http://localhost:8080/swagger-ui.html" -ForegroundColor Yellow
