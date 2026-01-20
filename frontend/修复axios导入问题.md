# 修复 Axios 导入问题

## 🐛 问题原因

**部分Vue组件直接使用了原生 `axios` 而不是封装的 `request` 实例**，导致请求没有携带token，返回401错误。

### 错误示例
```javascript
// ❌ 错误：直接导入axios
import axios from 'axios'

// 请求时没有token
const response = await axios.get('/api/member-level/list')
```

### 正确示例
```javascript
// ✅ 正确：使用封装的request
import request from '@/api/request'

// request自动添加token
const data = await request.get('/api/member-level/list')
```

---

## 📋 需要修复的文件列表

以下13个Vue组件文件需要修复：

1. ✅ `src/views/user/MemberLevel.vue` - 已修复
2. ⚠️ `src/views/member/MemberService.vue`
3. ⚠️ `src/views/marketing/ThemeTag.vue`
4. ⚠️ `src/views/marketing/StoreService.vue`
5. ⚠️ `src/views/marketing/NewbiePackage.vue`
6. ⚠️ `src/views/marketing/GroupBuying.vue`
7. ⚠️ `src/views/marketing/GoodPrice.vue`
8. ⚠️ `src/views/marketing/FlashSale.vue`
9. ⚠️ `src/views/marketing/CategoryDay.vue`
10. ⚠️ `src/views/marketing/Activity.vue`
11. ⚠️ `src/views/Coupon.vue`
12. ⚠️ `src/views/category-day/components/CategoryDayProducts.vue`
13. ⚠️ `src/views/category-day/components/CategoryDayEdit.vue`
14. ⚠️ `src/views/Banner.vue`

---

## 🔧 批量修复方法

### 方法1：手动批量查找替换（推荐）

在VS Code中：

1. **按 `Ctrl + Shift + H` 打开全局查找替换**

2. **第一步：替换import语句**
   - 查找：`import axios from 'axios'`
   - 替换为：`import request from '@/api/request'`
   - 文件包含：`src/views/**/*.vue`
   - 点击"全部替换"

3. **第二步：替换axios.get调用**
   - 查找正则：`axios\.get\(`
   - 替换为：`request.get(`
   - 启用正则表达式（点击.*按钮）
   - 点击"全部替换"

4. **第三步：替换axios.post调用**
   - 查找正则：`axios\.post\(`
   - 替换为：`request.post(`
   - 点击"全部替换"

5. **第四步：替换axios.put调用**
   - 查找正则：`axios\.put\(`
   - 替换为：`request.put(`
   - 点击"全部替换"

6. **第五步：替换axios.delete调用**
   - 查找正则：`axios\.delete\(`
   - 替换为：`request.delete(`
   - 点击"全部替换"

### 方法2：PowerShell脚本批量替换

创建脚本 `fix-axios-imports.ps1`：

```powershell
# 获取所有需要修复的Vue文件
$files = Get-ChildItem -Path "src/views" -Filter "*.vue" -Recurse

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    
    # 检查是否包含 axios 导入
    if ($content -match "import axios from 'axios'") {
        Write-Host "修复文件: $($file.Name)" -ForegroundColor Yellow
        
        # 替换import语句
        $content = $content -replace "import axios from 'axios'", "import request from '@/api/request'"
        
        # 替换axios调用
        $content = $content -replace 'axios\.get\(', 'request.get('
        $content = $content -replace 'axios\.post\(', 'request.post('
        $content = $content -replace 'axios\.put\(', 'request.put('
        $content = $content -replace 'axios\.delete\(', 'request.delete('
        
        # 保存文件
        Set-Content -Path $file.FullName -Value $content -Encoding UTF8 -NoNewline
        Write-Host "✓ 已修复: $($file.Name)" -ForegroundColor Green
    }
}

Write-Host "`n修复完成！" -ForegroundColor Cyan
```

在 `frontend` 目录下运行：
```powershell
cd d:\商贸城会员系统\frontend
.\fix-axios-imports.ps1
```

---

## 🔍 修复后验证

### 1. 检查替换是否完整

在VS Code中搜索：
```
import axios from 'axios'
```

**预期结果**：在 `src/views` 目录下找不到任何结果（只有 `node_modules` 中有）

### 2. 检查请求调用

搜索：
```regex
axios\.(get|post|put|delete)\(
```

**预期结果**：在 `src/views` 目录下找不到任何结果

### 3. 测试登录和数据加载

1. 清除浏览器缓存 `Ctrl + Shift + Delete`
2. 重新登录管理后台
   - 用户名：`admin`
   - 密码：`123456`
3. 查看浏览器控制台
   - ✅ 无401错误
   - ✅ 数据正常加载

---

## 📝 修复示例

### 示例1：MemberLevel.vue

**修复前**：
```vue
<script setup>
import axios from 'axios'

const loadData = async () => {
  const response = await axios.get('/api/member-level/list')
  if (response.data.code === 200) {
    tableData.value = response.data.data
  }
}
</script>
```

**修复后**：
```vue
<script setup>
import request from '@/api/request'

const loadData = async () => {
  const data = await request.get('/api/member-level/list')
  tableData.value = data || []
}
</script>
```

### 示例2：MemberService.vue

**修复前**：
```vue
import axios from 'axios'

const loadData = async () => {
  const res = await axios.get('/api/member-service/list', {
    params: { current: currentPage.value, size: pageSize.value }
  })
}
```

**修复后**：
```vue
import request from '@/api/request'

const loadData = async () => {
  const data = await request.get('/api/member-service/list', {
    params: { current: currentPage.value, size: pageSize.value }
  })
}
```

---

## ⚠️ 注意事项

### 1. 响应数据结构不同

**axios原生**：
```javascript
const response = await axios.get('/api/xxx')
const data = response.data.data  // 需要两次.data
```

**封装的request**：
```javascript
const data = await request.get('/api/xxx')
// 已经自动解包，直接是数据
```

### 2. 错误处理

**request已经在拦截器中统一处理了错误**：
- 401自动跳转登录
- 显示错误提示
- 不需要手动处理response.data.code

### 3. 不要修改这些文件

以下文件使用axios是正确的，**不要修改**：
- `src/utils/request.js` - axios配置文件
- `src/api/request.js` - 封装的request实例
- `node_modules/**` - 第三方库

---

## 🚀 立即执行

### 快速修复步骤：

1. **打开VS Code**
2. **按 `Ctrl + Shift + H`** 打开全局替换
3. **在 "要查找" 输入**：`import axios from 'axios'`
4. **在 "替换为" 输入**：`import request from '@/api/request'`
5. **在 "包含的文件" 输入**：`src/views/**/*.vue`
6. **点击 "全部替换"** 按钮
7. **重复步骤3-6** 替换 `axios.get` → `request.get`
8. **保存所有文件** `Ctrl + K S`
9. **刷新浏览器** 测试

**修复完成后，所有401错误应该消失！** 🎉
