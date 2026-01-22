#!/bin/bash
# ============================================
# 商贸城会员系统 - 服务器部署脚本 (Linux)
# ============================================

set -e

echo "========================================"
echo "  商贸城会员系统 - 服务器部署"
echo "========================================"
echo ""

# 配置变量
GITHUB_REPO="https://github.com/xujintao1/hysym.git"
PROJECT_NAME="hysym"
DEPLOY_DIR="/opt/$PROJECT_NAME"

# 颜色输出
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 1. 检查Docker
echo -e "${YELLOW}[1/5] 检查Docker环境...${NC}"
if ! command -v docker &> /dev/null; then
    echo -e "${RED}  ✗ Docker未安装，请先安装Docker${NC}"
    echo "    安装命令: curl -fsSL https://get.docker.com | sh"
    exit 1
fi

if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo -e "${RED}  ✗ Docker Compose未安装${NC}"
    exit 1
fi
echo -e "${GREEN}  ✓ Docker环境正常${NC}"

# 2. 克隆或更新代码
echo ""
echo -e "${YELLOW}[2/5] 获取代码...${NC}"
if [ -d "$DEPLOY_DIR" ]; then
    echo "  项目目录已存在，执行更新..."
    cd $DEPLOY_DIR
    git pull origin main
    echo -e "${GREEN}  ✓ 代码更新完成${NC}"
else
    echo "  首次部署，克隆仓库..."
    git clone $GITHUB_REPO $DEPLOY_DIR
    cd $DEPLOY_DIR
    echo -e "${GREEN}  ✓ 代码克隆完成${NC}"
fi

# 3. 停止旧容器
echo ""
echo -e "${YELLOW}[3/5] 停止旧容器...${NC}"
docker compose down 2>/dev/null || true
echo -e "${GREEN}  ✓ 旧容器已停止${NC}"

# 4. 构建并启动
echo ""
echo -e "${YELLOW}[4/5] 构建并启动服务...${NC}"
docker compose up --build -d

# 等待服务启动
echo "  等待服务启动..."
sleep 10

# 5. 检查状态
echo ""
echo -e "${YELLOW}[5/5] 检查服务状态...${NC}"
docker compose ps

echo ""
echo "========================================"
echo -e "${GREEN}  部署完成!${NC}"
echo "========================================"
echo ""
echo "访问地址:"
echo "  后台管理: http://$(hostname -I | awk '{print $1}'):7300"
echo "  API接口:  http://$(hostname -I | awk '{print $1}'):7301"
echo ""
echo "管理命令:"
echo "  查看日志: docker compose logs -f"
echo "  重启服务: docker compose restart"
echo "  停止服务: docker compose down"
echo ""
