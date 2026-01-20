# 测试后端API响应编码
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试后端API响应编码" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 等待后端启动
Write-Host "[等待] 等待后端服务启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

# 测试API列表
$apis = @(
    @{Name="店铺列表"; Url="http://localhost:8080/api/shop/list?current=1&size=5"},
    @{Name="品牌列表"; Url="http://localhost:8080/api/brand/list?current=1&size=5"},
    @{Name="商品列表"; Url="http://localhost:8080/api/product/list?current=1&size=5"}
)

foreach ($api in $apis) {
    Write-Host "----------------------------------------" -ForegroundColor Green
    Write-Host "测试: $($api.Name)" -ForegroundColor Green
    Write-Host "URL: $($api.Url)" -ForegroundColor Gray
    Write-Host ""
    
    try {
        $response = Invoke-WebRequest -Uri $api.Url -Method Get -ContentType "application/json;charset=UTF-8"
        
        Write-Host "✅ 状态码: $($response.StatusCode)" -ForegroundColor Green
        Write-Host "✅ Content-Type: $($response.Headers['Content-Type'])" -ForegroundColor Green
        
        # 将响应内容转换为UTF-8
        $content = [System.Text.Encoding]::UTF8.GetString($response.Content)
        $json = $content | ConvertFrom-Json
        
        Write-Host ""
        Write-Host "📄 响应数据（前3条）:" -ForegroundColor Cyan
        if ($json.data.records) {
            $json.data.records | Select-Object -First 3 | ConvertTo-Json -Depth 2
        } elseif ($json.data) {
            $json.data | Select-Object -First 3 | ConvertTo-Json -Depth 2
        } else {
            Write-Host $json | ConvertTo-Json -Depth 2
        }
        
    } catch {
        Write-Host "❌ 请求失败: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.Exception.Response) {
            Write-Host "响应状态: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        }
    }
    
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📋 检查要点：" -ForegroundColor Yellow
Write-Host "1. Content-Type是否包含 charset=UTF-8" -ForegroundColor White
Write-Host "2. JSON中的中文字段是否正常显示" -ForegroundColor White
Write-Host "3. 如果显示\uXXXX格式，是Unicode转义（正常），可以解析" -ForegroundColor White
Write-Host "4. 如果显示???或其他乱码，说明编码有问题" -ForegroundColor White
Write-Host ""

Read-Host "按Enter键退出"
