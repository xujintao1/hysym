# 商品分类管理功能验证清单

## 后端验证

### API端点测试

```bash
# 1. 获取分类树形结构
GET http://localhost:8080/api/category/tree

# 2. 分页查询分类列表
GET http://localhost:8080/api/category/list?current=1&size=10

# 3. 搜索分类
GET http://localhost:8080/api/category/list?current=1&size=10&name=测试&status=1

# 4. 创建顶级分类
POST http://localhost:8080/api/category
Content-Type: application/json
{
  "name": "电子产品",
  "parentId": 0,
  "icon": "http://example.com/icon.png",
  "image": "http://example.com/image.png",
  "sortOrder": 1,
  "status": 1
}

# 5. 创建子分类
POST http://localhost:8080/api/category
Content-Type: application/json
{
  "name": "手机",
  "parentId": 1,
  "icon": "http://example.com/phone-icon.png",
  "sortOrder": 1,
  "status": 1
}

# 6. 获取分类详情
GET http://localhost:8080/api/category/1

# 7. 更新分类
PUT http://localhost:8080/api/category
Content-Type: application/json
{
  "id": 1,
  "name": "电子产品（更新）",
  "sortOrder": 2
}

# 8. 检查删除前的关联
GET http://localhost:8080/api/category/1/check

# 9. 更新排序
PUT http://localhost:8080/api/category/sort
Content-Type: application/json
{
  "id": 1,
  "sortOrder": 5
}

# 10. 删除分类
DELETE http://localhost:8080/api/category/1
```

### 预期响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 数据内容
  }
}
```

## 前端验证

### 页面访问

1. 访问路由: `/product/category`
2. 确认页面正常加载

### 功能验证清单

- [ ] 页面加载时自动显示树形视图
- [ ] 点击"列表视图"按钮切换到表格视图
- [ ] 点击"树形视图"按钮切换回树形视图
- [ ] 点击"新增分类"按钮打开对话框
- [ ] 在树形视图中点击"添加子分类"按钮
- [ ] 输入分类名称进行搜索
- [ ] 选择状态进行筛选
- [ ] 点击"搜索"按钮执行搜索
- [ ] 点击"重置"按钮清空搜索条件

### 表单验证

- [ ] 分类名称为必填项
- [ ] 排序值为必填项
- [ ] 可以选择父分类
- [ ] 可以上传分类图标
- [ ] 可以上传分类图片
- [ ] 图标上传限制2MB
- [ ] 图片上传限制3MB

### CRUD操作

- [ ] 创建顶级分类成功
- [ ] 创建子分类成功
- [ ] 编辑分类信息成功
- [ ] 删除空分类成功
- [ ] 删除有子分类的分类时显示警告
- [ ] 删除有关联商品的分类时显示警告

### 树形视图

- [ ] 正确显示父子层级关系
- [ ] 显示分类图标
- [ ] 显示分类名称
- [ ] 显示状态标签（启用/禁用）
- [ ] 显示排序值
- [ ] 每个节点有"添加子分类"、"编辑"、"删除"按钮

### 列表视图

- [ ] 表格正确显示所有字段
- [ ] 图标和图片正确预览
- [ ] 父分类名称正确显示
- [ ] 状态标签正确显示
- [ ] 分页功能正常
- [ ] 每页显示数量可调整

### 图片上传

- [ ] 点击上传区域打开文件选择
- [ ] 拖拽文件到上传区域
- [ ] 上传成功后显示预览
- [ ] 可以删除已上传的图片
- [ ] 文件大小超限时显示错误
- [ ] 文件格式不支持时显示错误

## 数据库验证

```sql
-- 查看分类表结构
DESC categories;

-- 查看所有分类
SELECT * FROM categories ORDER BY sort_order;

-- 查看树形结构
SELECT 
  c1.id, 
  c1.name AS category_name,
  c2.name AS parent_name,
  c1.sort_order,
  c1.status
FROM categories c1
LEFT JOIN categories c2 ON c1.parent_id = c2.id
ORDER BY c1.parent_id, c1.sort_order;

-- 统计子分类数量
SELECT 
  parent_id,
  COUNT(*) AS child_count
FROM categories
WHERE parent_id > 0
GROUP BY parent_id;
```

## 集成测试场景

### 场景1: 创建完整的分类树

1. 创建顶级分类"电子产品"
2. 在"电子产品"下创建子分类"手机"
3. 在"电子产品"下创建子分类"电脑"
4. 在"手机"下创建子分类"苹果手机"
5. 验证树形结构正确显示

### 场景2: 删除保护测试

1. 尝试删除有子分类的"电子产品"
2. 验证系统提示无法删除
3. 删除"苹果手机"子分类
4. 删除"手机"子分类
5. 删除"电脑"子分类
6. 再次删除"电子产品"，应该成功

### 场景3: 图片上传测试

1. 创建新分类
2. 上传分类图标（64x64px）
3. 上传分类图片（750x400px）
4. 保存后验证图片URL正确保存
5. 编辑分类，验证图片正确显示
6. 删除图片，重新上传

### 场景4: 搜索和筛选

1. 创建多个分类（部分启用，部分禁用）
2. 按名称搜索，验证结果正确
3. 按状态筛选，验证结果正确
4. 组合搜索，验证结果正确
5. 重置搜索条件，验证显示所有数据

## 性能测试

- [ ] 创建100个分类，验证列表加载速度
- [ ] 创建3层深度的分类树，验证树形视图性能
- [ ] 快速切换视图模式，验证响应速度
- [ ] 上传大图片（接近限制），验证上传速度

## 浏览器兼容性

- [ ] Chrome
- [ ] Firefox
- [ ] Edge
- [ ] Safari

## 移动端响应式

- [ ] 手机浏览器访问
- [ ] 平板浏览器访问
- [ ] 触摸操作正常

## 错误处理

- [ ] 网络断开时的错误提示
- [ ] 服务器错误时的错误提示
- [ ] 表单验证错误提示
- [ ] 文件上传失败提示
