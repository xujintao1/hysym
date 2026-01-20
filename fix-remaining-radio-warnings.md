# 修复剩余的 el-radio 警告

## 已修复的问题

### Statistics.vue
修复了 `el-radio-button` 组件使用 `label` 属性的问题:

```vue
<!-- 修复前 -->
<el-radio-button label="week">本周</el-radio-button>
<el-radio-button label="month">本月</el-radio-button>
<el-radio-button label="year">本年</el-radio-button>

<!-- 修复后 -->
<el-radio-button value="week">本周</el-radio-button>
<el-radio-button value="month">本月</el-radio-button>
<el-radio-button value="year">本年</el-radio-button>
```

## 验证步骤

1. **清除浏览器缓存**
   - 按 `Ctrl + Shift + Delete`
   - 选择"缓存的图片和文件"
   - 点击"清除数据"

2. **重启开发服务器**
   ```bash
   # 停止当前服务器 (Ctrl+C)
   # 重新启动
   cd frontend
   npm run dev
   ```

3. **强制刷新页面**
   - 按 `Ctrl + F5` (Windows)
   - 或 `Cmd + Shift + R` (Mac)

4. **检查控制台**
   - 打开浏览器开发者工具 (F12)
   - 查看Console标签
   - 确认没有 `[el-radio] [API] label act as value` 警告

## 如果仍有警告

### 检查是否有缓存问题
```bash
# 删除 node_modules 和重新安装
cd frontend
rm -rf node_modules
rm package-lock.json
npm install
npm run dev
```

### 检查构建缓存
```bash
# 清除 Vite 缓存
cd frontend
rm -rf node_modules/.vite
npm run dev
```

### 手动搜索问题
在项目中搜索以下模式:
- `<el-radio label=`
- `<el-radio-button label=`
- `:label="`

## Element Plus Radio 组件正确用法

### el-radio
```vue
<!-- ✅ 正确 - 数字类型 -->
<el-radio :value="1" value="1">选项1</el-radio>

<!-- ✅ 正确 - 字符串类型 -->
<el-radio value="option1">选项1</el-radio>

<!-- ❌ 错误 - 会有警告 -->
<el-radio label="option1">选项1</el-radio>
<el-radio :label="1">选项1</el-radio>
```

### el-radio-button
```vue
<!-- ✅ 正确 -->
<el-radio-button value="week">本周</el-radio-button>

<!-- ❌ 错误 - 会有警告 -->
<el-radio-button label="week">本周</el-radio-button>
```

### el-radio-group
```vue
<el-radio-group v-model="selectedValue">
  <el-radio value="1">选项1</el-radio>
  <el-radio value="2">选项2</el-radio>
</el-radio-group>

<!-- 或使用 radio-button -->
<el-radio-group v-model="selectedValue">
  <el-radio-button value="1">选项1</el-radio-button>
  <el-radio-button value="2">选项2</el-radio-button>
</el-radio-group>
```

## 关于图片404错误

日志中还显示了图片加载失败:
```
da3a20129f824139858f7be58adcf0c8.png: 404
/uploads/2025/11/14/2ca64c153ab24453a7693e6482498bd5.png: 404
```

这是因为:
1. 后端服务可能没有运行
2. 图片文件不存在
3. 上传目录配置不正确

### 解决方案:
1. 确保后端服务正在运行
2. 检查后端的文件上传配置
3. 使用占位图片或默认图片

## 完成检查清单

- [x] 修复 Statistics.vue 中的 el-radio-button
- [ ] 清除浏览器缓存
- [ ] 重启开发服务器
- [ ] 强制刷新页面
- [ ] 确认控制台无警告
- [ ] 测试所有页面功能

## 预期结果

修复后,浏览器控制台应该:
- ✅ 无 Element Plus radio 相关警告
- ✅ 所有页面正常显示
- ✅ 所有交互功能正常
- ⚠️ 可能仍有图片404错误(需要后端支持)
