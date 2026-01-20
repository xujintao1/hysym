# 批量修复 response.data.code 问题
# 这个脚本会搜索并修复所有Vue文件中错误的响应处理模式

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "批量修复 Response Data 处理问题" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$viewsPath = Join-Path $scriptDir "src\views"

if (-not (Test-Path $viewsPath)) {
    Write-Host "错误: 找不到 src/views 目录" -ForegroundColor Red
    exit 1
}

$files = Get-ChildItem -Path $viewsPath -Filter "*.vue" -Recurse
$fixedFiles = 0
$totalIssues = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $originalContent = $content
    $fileIssues = 0
    
    # 修复1: const data = data 错误
    if ($content -match 'const data = data') {
        Write-Host "修复文件: $($file.Name)" -ForegroundColor Yellow
        $content = $content -replace 'const data = data', '// 已删除重复的 data 赋值'
        Write-Host "  ✓ 修复 'const data = data' 错误" -ForegroundColor Green
        $fileIssues++
    }
    
    # 修复2: if (response.data.code === 200) 模式
    # 简单替换为直接使用数据
    if ($content -match 'response\.data\.code === 200') {
        Write-Host "  ⚠ 发现 response.data.code 检查，需要手动审查" -ForegroundColor Yellow
        $fileIssues++
    }
    
    # 修复3: if (data) 误写
    $content = $content -replace 'if \(data\) \{\s*const data = data', 'const data = await request'
    
    # 保存文件
    if ($content -ne $originalContent) {
        Set-Content -Path $file.FullName -Value $content -Encoding UTF8 -NoNewline
        $fixedFiles++
        $totalIssues += $fileIssues
        Write-Host "  ✅ 已保存修复" -ForegroundColor Green
        Write-Host ""
    }
}

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "修复完成!" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "检查文件数: $($files.Count)" -ForegroundColor White
Write-Host "修复文件数: $fixedFiles" -ForegroundColor Green
Write-Host "发现问题数: $totalIssues" -ForegroundColor Yellow
Write-Host ""

if ($totalIssues -gt 0) {
    Write-Host "⚠ 注意: 某些文件可能需要手动修复" -ForegroundColor Yellow
    Write-Host "请在VS Code中搜索以下模式进行最终检查:" -ForegroundColor White
    Write-Host "  1. response.data.code" -ForegroundColor Cyan
    Write-Host "  2. const data = data" -ForegroundColor Cyan
    Write-Host "  3. axios[method]" -ForegroundColor Cyan
}
