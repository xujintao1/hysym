# 批量修复编译错误脚本

Write-Host "开始修复编译错误..." -ForegroundColor Green

# 1. 修复 Result<Void> 类型不匹配
$files = @(
    "backend\src\main\java\com\mallmember\controller\ShoppingCartController.java",
    "backend\src\main\java\com\mallmember\controller\OrderManagementController.java",
    "backend\src\main\java\com\mallmember\controller\RefundController.java",
    "backend\src\main\java\com\mallmember\controller\UserCouponController.java",
    "backend\src\main\java\com\mallmember\controller\PaymentController.java"
)

foreach ($file in $files) {
    $path = Join-Path $PSScriptRoot $file
    if (Test-Path $path) {
        Write-Host "处理: $file" -ForegroundColor Yellow
        $content = Get-Content $path -Raw -Encoding UTF8
        $content = $content -replace 'public Result<Void>', 'public Result<String>'
        Set-Content $path $content -Encoding UTF8 -NoNewline
    }
}

Write-Host "Result<Void> 修复完成！" -ForegroundColor Green
Write-Host ""
Write-Host "注意：还有其他编译错误需要手动修复："
Write-Host "1. Order实体类缺少getter/setter方法" -ForegroundColor Red
Write-Host "2. Product实体类缺少getName/getImage方法" -ForegroundColor Red  
Write-Host "3. Coupon实体类缺少相关方法" -ForegroundColor Red
Write-Host "4. User实体类缺少方法" -ForegroundColor Red
Write-Host ""
Write-Host "建议：检查实体类是否使用了@Data注解（Lombok）" -ForegroundColor Cyan
