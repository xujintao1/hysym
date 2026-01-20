# 测试积分记录接口
# 验证是否只返回当前用户的积分记录

$baseUrl = "http://localhost:8080/api"

Write-Host "=== 测试积分记录接口 ===" -ForegroundColor Cyan
Write-Host ""

# 1. 先登录获取token
Write-Host "1. 用户登录..." -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "123456"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.data.token
    $userId = $loginResponse.data.user.id
    Write-Host "✓ 登录成功，用户ID: $userId" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ 登录失败: $_" -ForegroundColor Red
    exit 1
}

# 2. 查询积分记录（第一页）
Write-Host "2. 查询积分记录（第一页）..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
}

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/miniprogram/points/records?page=1&pageSize=10" -Method Get -Headers $headers
    
    Write-Host "✓ 查询成功" -ForegroundColor Green
    Write-Host "  总记录数: $($response.data.total)" -ForegroundColor Cyan
    Write-Host "  当前页: $($response.data.page)" -ForegroundColor Cyan
    Write-Host "  每页数量: $($response.data.pageSize)" -ForegroundColor Cyan
    Write-Host "  总页数: $($response.data.totalPages)" -ForegroundColor Cyan
    Write-Host ""
    
    # 显示记录详情
    if ($response.data.records.Count -gt 0) {
        Write-Host "  积分记录列表:" -ForegroundColor Cyan
        foreach ($record in $response.data.records) {
            Write-Host "    - ID: $($record.id), 用户ID: $($record.userId), 积分: $($record.points), 来源: $($record.source), 时间: $($record.createTime)" -ForegroundColor White
            
            # 验证所有记录都属于当前用户
            if ($record.userId -ne $userId) {
                Write-Host "    ✗ 错误：发现其他用户的记录！记录用户ID: $($record.userId), 当前用户ID: $userId" -ForegroundColor Red
            }
        }
        
        # 检查是否所有记录都属于当前用户
        $otherUserRecords = $response.data.records | Where-Object { $_.userId -ne $userId }
        if ($otherUserRecords.Count -eq 0) {
            Write-Host ""
            Write-Host "✓ 验证通过：所有记录都属于当前用户" -ForegroundColor Green
        } else {
            Write-Host ""
            Write-Host "✗ 验证失败：发现 $($otherUserRecords.Count) 条其他用户的记录" -ForegroundColor Red
        }
    } else {
        Write-Host "  暂无积分记录" -ForegroundColor Yellow
    }
    Write-Host ""
    
} catch {
    Write-Host "✗ 查询失败: $_" -ForegroundColor Red
    Write-Host "错误详情: $($_.Exception.Message)" -ForegroundColor Red
}

# 3. 测试分页
Write-Host "3. 测试分页（第二页）..." -ForegroundColor Yellow
try {
    $response2 = Invoke-RestMethod -Uri "$baseUrl/miniprogram/points/records?page=2&pageSize=5" -Method Get -Headers $headers
    
    Write-Host "✓ 第二页查询成功" -ForegroundColor Green
    Write-Host "  返回记录数: $($response2.data.records.Count)" -ForegroundColor Cyan
    Write-Host ""
    
} catch {
    Write-Host "✗ 第二页查询失败: $_" -ForegroundColor Red
}

Write-Host "=== 测试完成 ===" -ForegroundColor Cyan
