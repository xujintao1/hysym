# 批量修复Vue组件中的axios导入问题
# 将直接使用的axios替换为封装的request实例

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "开始修复 Axios 导入问题" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""

# 确定正确的路径
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$viewsPath = Join-Path $scriptDir "src\views"

if (-not (Test-Path $viewsPath)) {
    Write-Host "错误: 找不到 src/views 目录" -ForegroundColor Red
    Write-Host "当前脚本位置: $scriptDir" -ForegroundColor Yellow
    Write-Host "查找路径: $viewsPath" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "请确保脚本在 frontend 目录下运行，或将脚本放在 frontend 目录" -ForegroundColor Yellow
    exit 1
}

Write-Host "工作目录: $scriptDir" -ForegroundColor Green
Write-Host "扫描路径: $viewsPath" -ForegroundColor Green
Write-Host ""

# 获取所有Vue文件
$files = Get-ChildItem -Path $viewsPath -Filter "*.vue" -Recurse

$totalFiles = 0
$fixedFiles = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $originalContent = $content
    $fixed = $false
    
    # 检查是否包含 axios 导入
    if ($content -match "import axios from 'axios'") {
        Write-Host "处理文件: $($file.FullName.Replace((Get-Location).Path, '.'))" -ForegroundColor Yellow
        
        # 1. 替换import语句
        if ($content -match "import axios from 'axios'") {
            $content = $content -replace "import axios from 'axios'", "import request from '@/api/request'"
            Write-Host "  ✓ 已替换 import 语句" -ForegroundColor Green
            $fixed = $true
        }
        
        # 2. 替换axios.get调用
        if ($content -match 'axios\.get\(') {
            $content = $content -replace 'axios\.get\(', 'request.get('
            Write-Host "  ✓ 已替换 axios.get() 调用" -ForegroundColor Green
        }
        
        # 3. 替换axios.post调用
        if ($content -match 'axios\.post\(') {
            $content = $content -replace 'axios\.post\(', 'request.post('
            Write-Host "  ✓ 已替换 axios.post() 调用" -ForegroundColor Green
        }
        
        # 4. 替换axios.put调用
        if ($content -match 'axios\.put\(') {
            $content = $content -replace 'axios\.put\(', 'request.put('
            Write-Host "  ✓ 已替换 axios.put() 调用" -ForegroundColor Green
        }
        
        # 5. 替换axios.delete调用
        if ($content -match 'axios\.delete\(') {
            $content = $content -replace 'axios\.delete\(', 'request.delete('
            Write-Host "  ✓ 已替换 axios.delete() 调用" -ForegroundColor Green
        }
        
        # 6. 替换response.data.data为直接的data
        # 这个替换比较复杂，需要谨慎
        $content = $content -replace 'response\.data\.code === 200 && response\.data\.data', 'data'
        $content = $content -replace 'response\.data\.data', 'data'
        
        # 保存文件
        if ($fixed) {
            Set-Content -Path $file.FullName -Value $content -Encoding UTF8 -NoNewline
            $fixedFiles++
            Write-Host "  ✅ 文件已修复!" -ForegroundColor Green
            Write-Host ""
        }
    }
    
    $totalFiles++
}

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "修复完成!" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "总文件数: $totalFiles" -ForegroundColor White
Write-Host "已修复: $fixedFiles" -ForegroundColor Green
Write-Host ""
Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host "1. 在VS Code中验证修改是否正确" -ForegroundColor White
Write-Host "2. 重新启动前端开发服务器 (npm run dev)" -ForegroundColor White
Write-Host "3. 清除浏览器缓存并重新登录" -ForegroundColor White
Write-Host "4. 测试各个页面的数据加载功能" -ForegroundColor White
Write-Host ""
