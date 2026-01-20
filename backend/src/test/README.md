# 后端接口集成测试文档

## 概述

本目录包含商贸城会员管理系统后端API的集成测试。所有测试使用Spring Boot Test框架和MockMvc进行HTTP请求模拟。

## 测试覆盖模块

### 1. 品牌管理 (BrandControllerTest)
- ✅ 获取启用的品牌列表
- ✅ 获取精选品牌列表
- ✅ 分页查询品牌
- ✅ 创建品牌
- ✅ 更新品牌
- ✅ 删除品牌

### 2. 分类管理 (CategoryControllerTest)
- ✅ 分页查询分类列表
- ✅ 获取分类树形结构
- ✅ 创建分类
- ✅ 更新分类
- ✅ 更新分类排序
- ✅ 删除前检查关联

### 3. 轮播图管理 (BannerControllerTest)
- ✅ 分页查询轮播图列表
- ✅ 获取启用的轮播图
- ✅ 创建轮播图
- ✅ 更新轮播图
- ✅ 更新轮播图状态
- ✅ 批量更新排序
- ✅ 删除轮播图

### 4. 优惠券管理 (CouponControllerTest)
- ✅ 分页查询优惠券列表（支持名称、类型、状态筛选）
- ✅ 根据ID获取优惠券详情
- ✅ 创建优惠券
- ✅ 更新优惠券
- ✅ 更新优惠券状态
- ✅ 删除优惠券

### 5. 活动管理 (PromotionControllerTest)
- ✅ 分页查询活动列表（支持标题、类型、状态筛选）
- ✅ 根据ID获取活动详情
- ✅ 创建活动
- ✅ 更新活动
- ✅ 删除活动

### 6. 拼团管理 (GroupBuyingControllerTest)
- ✅ 分页查询拼团列表（支持标题、状态筛选）
- ✅ 根据ID获取拼团详情
- ✅ 创建拼团活动
- ✅ 更新拼团活动
- ✅ 更新拼团状态
- ✅ 删除拼团活动

### 7. 会员等级管理 (MemberLevelControllerTest)
- ✅ 分页查询会员等级列表（支持名称、状态筛选）
- ✅ 获取所有启用的等级
- ✅ 创建会员等级
- ✅ 更新会员等级
- ✅ 更新会员等级状态
- ✅ 删除会员等级

### 8. 导航管理 (NavigationItemControllerTest)
- ✅ 分页查询导航列表（支持标题、位置、状态筛选）
- ✅ 根据位置获取启用的导航
- ✅ 创建导航项
- ✅ 更新导航项
- ✅ 更新导航状态
- ✅ 删除导航项

### 9. 图片上传 (UploadControllerTest)
- ✅ 上传JPG格式图片
- ✅ 上传PNG格式图片
- ✅ 上传无效格式文件（应失败）
- ✅ 上传空文件（应失败）
- ✅ 上传大文件测试

## 测试配置

### application-test.yml
测试环境使用独立的配置文件，包括：
- 测试数据库连接
- JWT测试密钥
- 文件上传测试路径
- 日志级别配置

### 测试特性
- **@SpringBootTest**: 完整的Spring上下文加载
- **@AutoConfigureMockMvc**: 自动配置MockMvc
- **@ActiveProfiles("test")**: 使用测试配置
- **@Transactional**: 每个测试后自动回滚数据库

## 运行测试

### 运行所有测试
```bash
mvn test
```

### 运行单个测试类
```bash
mvn test -Dtest=BrandControllerTest
mvn test -Dtest=CategoryControllerTest
mvn test -Dtest=BannerControllerTest
```

### 运行特定测试方法
```bash
mvn test -Dtest=BrandControllerTest#testGetActiveBrands
```

## 测试数据

测试使用事务回滚机制，确保：
1. 每个测试独立运行
2. 测试数据不会污染数据库
3. 可重复执行测试

## 注意事项

1. **数据库要求**: 需要配置测试数据库 `mall_member_test`
2. **Java版本**: 需要Java 17或更高版本
3. **Maven版本**: 建议使用Maven 3.6+
4. **测试隔离**: 所有测试使用@Transactional确保数据隔离

## 测试覆盖率

当前测试覆盖了所有核心CRUD操作：
- ✅ 创建 (Create)
- ✅ 读取 (Read) - 列表查询、详情查询
- ✅ 更新 (Update) - 完整更新、状态更新
- ✅ 删除 (Delete)
- ✅ 特殊操作 - 排序、筛选、关联检查

## 持续改进

建议后续添加：
- 性能测试
- 并发测试
- 边界条件测试
- 安全性测试（认证授权）
