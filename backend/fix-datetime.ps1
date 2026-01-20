# 批量替换LocalDateTime.now()为DateTimeUtil.now()的脚本

$rootPath = "src\main\java\com\mallmember"
$files = Get-ChildItem -Path $rootPath -Filter *.java -Recurse

$count = 0
$fileCount = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $originalContent = $content
    
    # 检查是否包含LocalDateTime.now()
    if ($content -match 'LocalDateTime\.now\(\)') {
        Write-Host "Processing: $($file.Name)" -ForegroundColor Yellow
        
        # 替换LocalDateTime.now()为DateTimeUtil.now()
        $content = $content -replace 'LocalDateTime\.now\(\)', 'DateTimeUtil.now()'
        
        # 检查是否已经导入DateTimeUtil
        if ($content -notmatch 'import com\.mallmember\.util\.DateTimeUtil;') {
            # 在import区域添加DateTimeUtil导入
            if ($content -match '(import java\.time\.LocalDateTime;)') {
                $content = $content -replace '(import java\.time\.LocalDateTime;)', "`$1`nimport com.mallmember.util.DateTimeUtil;"
            } elseif ($content -match '(package com\.mallmember\..+?;[\r\n]+)') {
                $content = $content -replace '(package com\.mallmember\..+?;[\r\n]+)', "`$1`nimport com.mallmember.util.DateTimeUtil;`n"
            }
        }
        
        # 保存文件
        [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.UTF8Encoding]::new($false))
        
        $fileCount++
        $matches = ([regex]::Matches($originalContent, 'LocalDateTime\.now\(\)')).Count
        $count += $matches
        Write-Host "  Replaced $matches occurrences" -ForegroundColor Green
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Replacement complete!" -ForegroundColor Green
Write-Host "Files modified: $fileCount" -ForegroundColor Cyan
Write-Host "Total replacements: $count" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
