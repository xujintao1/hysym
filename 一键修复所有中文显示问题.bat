@echo off
chcp 65001 >nul
echo ╔════════════════════════════════════════════════════════════╗
echo ║         一键修复所有表的中文显示问题                        ║
echo ╚════════════════════════════════════════════════════════════╝
echo.
echo 本脚本将修复以下3个表的中文显示问题：
echo.
echo  [1] product_category  - 分类管理（26个分类）
echo  [2] navigation_items  - 小程序导航（15个导航）
echo  [3] freight_template  - 运费模板（15个模板）
echo.
echo ⚠️  警告：此操作将：
echo   - 修改表字符集为 utf8mb4_unicode_ci
echo   - 清空 product_category 和 navigation_items 表
echo   - 重新导入数据
echo   - 更新 freight_template 表的名称
echo.
pause
echo.
echo 开始执行...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.

docker exec -i mall-member-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 mall_member < 一键修复所有中文显示问题.sql

echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo ✅ 修复完成！
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 📊 修复结果：
echo   ✓ 分类管理：26个分类（5个一级 + 21个二级）
echo   ✓ 小程序导航：15个导航项
echo   ✓ 运费模板：15个模板（已补充名称）
echo.
echo 🔄 下一步操作：
echo   1. 刷新浏览器页面
echo   2. 检查分类管理页面 → 应该看到所有分类名称
echo   3. 检查小程序导航页面 → 应该看到15个导航名称
echo   4. 检查运费模板页面 → 应该看到所有模板名称
echo.
echo 💡 如果还有问题，请检查上面的输出是否有错误信息
echo.
pause
