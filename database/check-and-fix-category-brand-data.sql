-- 检查和修复分类品牌数据

-- 1. 检查当前分类数据
SELECT 'Category数据检查' as '检查项';
SELECT id, name, parent_id, status, sort_order, deleted 
FROM category 
ORDER BY id;

-- 2. 检查当前品牌数据
SELECT 'Brand数据检查' as '检查项';
SELECT id, name, logo, status, sort_order, deleted 
FROM brand 
ORDER BY id;

-- 3. 修复分类数据 - 确保有启用的分类
UPDATE category SET status = 1, deleted = 0 WHERE id IN (
  SELECT * FROM (
    SELECT id FROM category ORDER BY id LIMIT 20
  ) AS temp
);

-- 4. 修复品牌数据 - 确保有启用的品牌
UPDATE brand SET status = 1, deleted = 0 WHERE id IN (
  SELECT * FROM (
    SELECT id FROM brand ORDER BY id LIMIT 20
  ) AS temp
);

-- 5. 如果没有分类数据，插入测试分类
INSERT INTO category (name, parent_id, level, icon, image_url, status, sort_order, deleted, create_time)
SELECT * FROM (
  SELECT '服装鞋帽' as name, 0 as parent_id, 1 as level, '' as icon, '' as image_url, 1 as status, 1 as sort_order, 0 as deleted, NOW() as create_time
  UNION ALL
  SELECT '数码电器', 0, 1, '', '', 1, 2, 0, NOW()
  UNION ALL
  SELECT '食品生鲜', 0, 1, '', '', 1, 3, 0, NOW()
  UNION ALL
  SELECT '美妆护肤', 0, 1, '', '', 1, 4, 0, NOW()
  UNION ALL
  SELECT '家居日用', 0, 1, '', '', 1, 5, 0, NOW()
  UNION ALL
  SELECT '运动户外', 0, 1, '', '', 1, 6, 0, NOW()
  UNION ALL
  SELECT '母婴玩具', 0, 1, '', '', 1, 7, 0, NOW()
  UNION ALL
  SELECT '图书文娱', 0, 1, '', '', 1, 8, 0, NOW()
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM category WHERE deleted = 0 LIMIT 1);

-- 6. 如果没有品牌数据，插入测试品牌
INSERT INTO brand (name, logo, description, status, sort_order, deleted, create_time)
SELECT * FROM (
  SELECT 'Nike' as name, '' as logo, '耐克运动品牌' as description, 1 as status, 1 as sort_order, 0 as deleted, NOW() as create_time
  UNION ALL
  SELECT 'Apple', '', '苹果科技品牌', 1, 2, 0, NOW()
  UNION ALL
  SELECT 'Adidas', '', '阿迪达斯运动品牌', 1, 3, 0, NOW()
  UNION ALL
  SELECT 'Samsung', '', '三星电子品牌', 1, 4, 0, NOW()
  UNION ALL
  SELECT 'Huawei', '', '华为科技品牌', 1, 5, 0, NOW()
  UNION ALL
  SELECT 'Xiaomi', '', '小米科技品牌', 1, 6, 0, NOW()
  UNION ALL
  SELECT 'Uniqlo', '', '优衣库服装品牌', 1, 7, 0, NOW()
  UNION ALL
  SELECT 'ZARA', '', 'ZARA时尚品牌', 1, 8, 0, NOW()
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM brand WHERE deleted = 0 LIMIT 1);

-- 7. 最终验证 - 查看启用的分类和品牌
SELECT '最终验证 - 启用的分类' as '检查项';
SELECT id, name, parent_id, status, sort_order 
FROM category 
WHERE status = 1 AND deleted = 0
ORDER BY sort_order;

SELECT '最终验证 - 启用的品牌' as '检查项';
SELECT id, name, status, sort_order 
FROM brand 
WHERE status = 1 AND deleted = 0
ORDER BY sort_order;
