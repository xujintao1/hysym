# 验证 el-radio 修复脚本

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "验证 el-radio 组件修复" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

# 1. 搜索可能的问题
Write-Host "1. 搜索项目中的 radio 组件..." -ForegroundColor Yellow

$foundIssues = $false

# 检查 label 属性
$labelResults = Get-ChildItem -Path "frontend/src" -Filter "*.vue" -Recurse -ErrorAction SilentlyContinue | 
    Select-String -Pattern "el-radio.*label=" -SimpleMatch

if ($labelResults) {
    $foundIssues = $true
    Write-Host "   发现使用 label 属性的组件:" -ForegroundColor Red
    foreach ($result in $labelResults) {
        Write-Host "      $($result.Filename):$($result.LineNumber)" -ForegroundColor Red
    }
} else {
    Write-Host "   未发现使用 label 属性的 radio 组件" -ForegroundColor Green
}

Write-Host ""

# 2. 检查正确的用法
Write-Host "2. 验证正确的 radio 用法..." -ForegroundColor Yellow

$valueResults = Get-ChildItem -Path "frontend/src" -Filter "*.vue" -Recurse -ErrorAction SilentlyContinue | 
    Select-String -Pattern "el-radio.*value=" -SimpleMatch

if ($valueResults) {
    $correctUsage = $valueResults.Count
    Write-Host "   找到 $correctUsage 处正确使用 value 属性的 radio 组件" -ForegroundColor Green
}

Write-Host ""

# 3. 提供下一步建议
Write-Host "3. 下一步操作建议:" -ForegroundColor Yellow

if ($foundIssues) {
    Write-Host "   仍有问题需要修复" -ForegroundColor Red
    Write-Host "   请手动检查上述文件并修复" -ForegroundColor Red
} else {
    Write-Host "   所有 radio 组件已正确配置" -ForegroundColor Green
    Write-Host ""
    Write-Host "   请执行以下步骤验证:" -ForegroundColor Cyan
    Write-Host "   1. 清除浏览器缓存 (Ctrl+Shift+Delete)" -ForegroundColor White
    Write-Host "   2. 重启开发服务器" -ForegroundColor White
    Write-Host "   3. 强制刷新页面 (Ctrl+F5)" -ForegroundColor White
    Write-Host "   4. 检查浏览器控制台是否还有警告" -ForegroundColor White
}

Write-Host ""
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "验证完成" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
