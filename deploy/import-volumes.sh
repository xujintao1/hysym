#!/bin/bash
# ============================================
# 商贸城会员系统 - Docker卷导入脚本 (Linux服务器)
# ============================================

set -e

echo "========================================"
echo "  Docker卷导入工具"
echo "========================================"
echo ""

# 配置
BACKUP_DIR="/home/backup"
PROJECT_DIR="/opt/hysym"

# 颜色
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

# 检查备份文件
echo -e "${YELLOW}检查备份文件...${NC}"
if [ ! -f "$BACKUP_DIR/mysql_data.tar" ]; then
    echo -e "${RED}  ✗ 未找到 $BACKUP_DIR/mysql_data.tar${NC}"
    echo "  请先上传备份文件到 $BACKUP_DIR/"
    exit 1
fi
echo -e "${GREEN}  ✓ 备份文件已就绪${NC}"
echo ""

# 停止服务
echo -e "${YELLOW}[1/5] 停止现有服务...${NC}"
cd $PROJECT_DIR
docker compose down 2>/dev/null || true
echo -e "${GREEN}  ✓ 服务已停止${NC}"

# 删除旧卷（如果存在）
echo ""
echo -e "${YELLOW}[2/5] 清理旧数据卷...${NC}"
docker volume rm mall-member-system_mysql_data 2>/dev/null || true
docker volume rm mall-member-system_uploads_data 2>/dev/null || true
docker volume rm mall-member-system_redis_data 2>/dev/null || true
echo -e "${GREEN}  ✓ 旧数据卷已清理${NC}"

# 创建新卷
echo ""
echo -e "${YELLOW}[3/5] 创建新数据卷...${NC}"
docker volume create mall-member-system_mysql_data
docker volume create mall-member-system_uploads_data
docker volume create mall-member-system_redis_data
echo -e "${GREEN}  ✓ 新数据卷已创建${NC}"

# 导入数据
echo ""
echo -e "${YELLOW}[4/5] 导入数据卷...${NC}"

echo "  导入 MySQL 卷..."
docker run --rm \
    -v mall-member-system_mysql_data:/data \
    -v $BACKUP_DIR:/backup \
    alpine sh -c "cd /data && tar xvf /backup/mysql_data.tar --strip-components=1"
echo -e "${GREEN}  ✓ MySQL 卷导入成功${NC}"

if [ -f "$BACKUP_DIR/uploads_data.tar" ]; then
    echo "  导入 uploads 卷..."
    docker run --rm \
        -v mall-member-system_uploads_data:/data \
        -v $BACKUP_DIR:/backup \
        alpine sh -c "cd /data && tar xvf /backup/uploads_data.tar --strip-components=1"
    echo -e "${GREEN}  ✓ uploads 卷导入成功${NC}"
fi

if [ -f "$BACKUP_DIR/redis_data.tar" ]; then
    echo "  导入 Redis 卷..."
    docker run --rm \
        -v mall-member-system_redis_data:/data \
        -v $BACKUP_DIR:/backup \
        alpine sh -c "cd /data && tar xvf /backup/redis_data.tar --strip-components=1"
    echo -e "${GREEN}  ✓ Redis 卷导入成功${NC}"
fi

# 启动服务
echo ""
echo -e "${YELLOW}[5/5] 启动服务...${NC}"
docker compose up -d
echo -e "${GREEN}  ✓ 服务已启动${NC}"

# 等待启动
echo ""
echo "等待服务启动..."
sleep 10

# 显示状态
echo ""
docker compose ps

echo ""
echo "========================================"
echo -e "${GREEN}  导入完成!${NC}"
echo "========================================"
echo ""
echo "访问地址:"
echo "  后台管理: http://$(hostname -I | awk '{print $1}'):7300"
echo "  API接口:  http://$(hostname -I | awk '{print $1}'):7301"
