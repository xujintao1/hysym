-- 检查招租信息的图片字段
SELECT 
    id,
    title,
    images,
    CHAR_LENGTH(images) as images_length,
    created_at
FROM rental_info 
WHERE id = (SELECT MAX(id) FROM rental_info)
ORDER BY id DESC 
LIMIT 5;

-- 查看最近5条记录
SELECT id, title, LEFT(images, 100) as images_preview
FROM rental_info 
ORDER BY created_at DESC 
LIMIT 5;
