# 为所有分类添加图标的脚本
$content = Get-Content "d:\商贸城会员系统\category-data.js" -Raw

# 女装分类
$content = $content -replace "{ categoryName: '连衣裙', sortOrder: 1,", "{ categoryName: '连衣裙', icon: '👗', sortOrder: 1,"
$content = $content -replace "{ categoryName: '雪纺连衣裙', sortOrder: 1 }", "{ categoryName: '雪纺连衣裙', icon: '🎀', sortOrder: 1 }"
$content = $content -replace "{ categoryName: '针织连衣裙', sortOrder: 2 }", "{ categoryName: '针织连衣裙', icon: '🧶', sortOrder: 2 }"
$content = $content -replace "{ categoryName: '吊带连衣裙', sortOrder: 3 }", "{ categoryName: '吊带连衣裙', icon: '👙', sortOrder: 3 }"
$content = $content -replace "{ categoryName: '长袖连衣裙', sortOrder: 4 }", "{ categoryName: '长袖连衣裙', icon: '👗', sortOrder: 4 }"
$content = $content -replace "{ categoryName: '短袖连衣裙', sortOrder: 5 }", "{ categoryName: '短袖连衣裙', icon: '👗', sortOrder: 5 }"

$content = $content -replace "{ categoryName: 'T恤', sortOrder: 2,", "{ categoryName: 'T恤', icon: '👕', sortOrder: 2,"
$content = $content -replace "{ categoryName: '短袖T恤', sortOrder: 1 }", "{ categoryName: '短袖T恤', icon: '👕', sortOrder: 1 }"
$content = $content -replace "{ categoryName: '长袖T恤', sortOrder: 2 }", "{ categoryName: '长袖T恤', icon: '👕', sortOrder: 2 }"
$content = $content -replace "{ categoryName: '无袖背心', sortOrder: 3 }", "{ categoryName: '无袖背心', icon: '🎽', sortOrder: 3 }"

$content = $content -replace "{ categoryName: '裤装', sortOrder: 3,", "{ categoryName: '裤装', icon: '👖', sortOrder: 3,"
$content = $content -replace "{ categoryName: '牛仔裤', sortOrder: 1 }", "{ categoryName: '牛仔裤', icon: '👖', sortOrder: 1 }"
$content = $content -replace "{ categoryName: '休闲裤', sortOrder: 2 }", "{ categoryName: '休闲裤', icon: '👖', sortOrder: 2 }"
$content = $content -replace "{ categoryName: '阔腿裤', sortOrder: 3 }", "{ categoryName: '阔腿裤', icon: '👖', sortOrder: 3 }"
$content = $content -replace "{ categoryName: '打底裤', sortOrder: 4 }", "{ categoryName: '打底裤', icon: '🩱', sortOrder: 4 }"

$content = $content -replace "{ categoryName: '半身裙', sortOrder: 4,", "{ categoryName: '半身裙', icon: '👗', sortOrder: 4,"
$content = $content -replace "{ categoryName: 'A字裙', sortOrder: 1 }", "{ categoryName: 'A字裙', icon: '👗', sortOrder: 1 }"
$content = $content -replace "{ categoryName: '包臀裙', sortOrder: 2 }", "{ categoryName: '包臀裙', icon: '👗', sortOrder: 2 }"
$content = $content -replace "{ categoryName: '百褶裙', sortOrder: 3 }", "{ categoryName: '百褶裙', icon: '👗', sortOrder: 3 }"

$content = $content -replace "{ categoryName: '外套', sortOrder: 5,", "{ categoryName: '外套', icon: '🧥', sortOrder: 5,"
$content = $content -replace "{ categoryName: '风衣', sortOrder: 1 }", "{ categoryName: '风衣', icon: '🧥', sortOrder: 1 }"
$content = $content -replace "{ categoryName: '西装', sortOrder: 2 }", "{ categoryName: '西装', icon: '👔', sortOrder: 2 }"
$content = $content -replace "{ categoryName: '羽绒服', sortOrder: 3 }", "{ categoryName: '羽绒服', icon: '🧥', sortOrder: 3 }"
$content = $content -replace "{ categoryName: '棉衣', sortOrder: 4 }", "{ categoryName: '棉衣', icon: '🧥', sortOrder: 4 }"

Write-Output "已添加女装分类图标"

# 保存文件
$content | Set-Content "d:\商贸城会员系统\category-data.js" -NoNewline
Write-Output "完成！"
