# 测试潮玩区域API接口
# PowerShell脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  潮玩区域API接口测试工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$apiUrl = "http://localhost:8080/api/theme-tags"

# 测试1：检查后端服务是否运行
Write-Host "[测试1] 检查后端服务..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$apiUrl/list?current=1&size=1" -Method Get -ErrorAction Stop
    Write-Host "✅ 后端服务正常运行" -ForegroundColor Green
    Write-Host "   HTTP状态码: $($response.StatusCode)" -ForegroundColor Gray
} catch {
    Write-Host "❌ 后端服务未运行或无法访问" -ForegroundColor Red
    Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   请先启动后端服务！" -ForegroundColor Yellow
    exit
}

Write-Host ""

# 测试2：获取潮玩二次元标签
Write-Host "[测试2] 获取潮玩二次元标签..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$apiUrl/by-section?section=anime" -Method Get
    
    if ($response.code -eq 200) {
        Write-Host "✅ API调用成功" -ForegroundColor Green
        Write-Host "   返回数据条数: $($response.data.Count)" -ForegroundColor Gray
        
        if ($response.data.Count -gt 0) {
            Write-Host ""
            Write-Host "   标签列表:" -ForegroundColor Cyan
            foreach ($tag in $response.data) {
                Write-Host "   - [$($tag.sortOrder)] $($tag.tagName) ($($tag.tagType))" -ForegroundColor White
                Write-Host "     跳转: $($tag.linkUrl)" -ForegroundColor Gray
            }
        } else {
            Write-Host "⚠️  数据库中没有潮玩标签数据" -ForegroundColor Yellow
            Write-Host "   建议: 使用 batch-insert-theme-tags.html 工具插入数据" -ForegroundColor Yellow
        }
    } else {
        Write-Host "❌ API返回错误" -ForegroundColor Red
        Write-Host "   错误信息: $($response.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ API调用失败" -ForegroundColor Red
    Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 测试3：检查数据库连接
Write-Host "[测试3] 获取所有标签统计..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$apiUrl/list?current=1&size=100" -Method Get
    
    if ($response.code -eq 200) {
        Write-Host "✅ 数据库连接正常" -ForegroundColor Green
        Write-Host "   总标签数: $($response.data.total)" -ForegroundColor Gray
        
        # 按区域统计
        $animeCount = ($response.data.records | Where-Object { $_.section -eq 'anime' }).Count
        $lifestyleCount = ($response.data.records | Where-Object { $_.section -eq 'lifestyle' }).Count
        $foodCount = ($response.data.records | Where-Object { $_.section -eq 'food' }).Count
        
        Write-Host ""
        Write-Host "   区域统计:" -ForegroundColor Cyan
        Write-Host "   - 潮玩二次元: $animeCount" -ForegroundColor White
        Write-Host "   - 生活服务: $lifestyleCount" -ForegroundColor White
        Write-Host "   - 美食: $foodCount" -ForegroundColor White
    }
} catch {
    Write-Host "❌ 获取统计数据失败" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 给出建议
Write-Host "💡 下一步操作建议:" -ForegroundColor Yellow
Write-Host ""
Write-Host "1. 如果没有数据，打开浏览器访问:" -ForegroundColor White
Write-Host "   file:///d:/商贸城会员系统/batch-insert-theme-tags.html" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. 或者执行SQL脚本:" -ForegroundColor White
Write-Host "   mysql -u root -p mall_member < init-theme-tags-data.sql" -ForegroundColor Cyan
Write-Host ""
Write-Host "3. 小程序开发者工具查看网络请求日志" -ForegroundColor White
Write-Host ""
