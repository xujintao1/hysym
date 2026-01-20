# 修复DateTimeUtil导入错误的脚本

$rootPath = "src\main\java\com\mallmember"
$files = Get-ChildItem -Path $rootPath -Filter *.java -Recurse

$count = 0
$fileCount = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $originalContent = $content
    
    # 检查是否包含错误的java.time.DateTimeUtil
    if ($content -match 'java\.time\.DateTimeUtil') {
        Write-Host "Processing: $($file.Name)" -ForegroundColor Yellow
        
        # 替换错误的java.time.DateTimeUtil为DateTimeUtil
        $content = $content -replace 'java\.time\.DateTimeUtil', 'DateTimeUtil'
        
        # 保存文件
        if ($content -ne $originalContent) {
            [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.UTF8Encoding]::new($false))
            $count++
            Write-Host "Fixed: $($file.Name)" -ForegroundColor Green
        }
        
        $fileCount++
    }
}

Write-Host "`n修复完成!" -ForegroundColor Green
Write-Host "处理文件数: $fileCount" -ForegroundColor Cyan
Write-Host "修复文件数: $count" -ForegroundColor Cyan

if ($count -eq 0) {
    Write-Host "没有发现需要修复的文件" -ForegroundColor Green
}
