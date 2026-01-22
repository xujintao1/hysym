# 商贸城会员系统

> 基于微信小程序的商贸城会员管理系统

## 技术栈

- **后端**: Spring Boot 2.7 + MyBatis-Plus + MySQL 8.0 + Redis
- **前端**: Vue 3 + Element Plus + Vite
- **小程序**: 微信原生开发
- **部署**: Docker + Docker Compose

## 项目结构

```
├── backend/                # 后端 Spring Boot 项目
│   ├── src/
│   │   └── main/
│   │       ├── java/       # Java 源代码
│   │       └── resources/  # 配置文件
│   └── Dockerfile
├── frontend/               # 前端 Vue 项目
│   ├── src/
│   └── Dockerfile
├── docker-compose.yml      # Docker 编排配置
└── docs/                   # 文档目录
    └── DEPLOYMENT.md       # 部署指南
```

## 快速开始

### 本地开发

```bash
# 启动 Docker 服务
docker-compose up -d

# 访问
# 后台管理: http://localhost:7300
# API 文档: http://localhost:7301/swagger-ui.html
```

### 服务器部署

详见 [部署指南](./docs/DEPLOYMENT.md)

## 端口说明

| 端口 | 服务 |
|------|------|
| 7300 | 后台管理前端 |
| 7301 | 后端 API |
| 3308 | MySQL |
| 7302 | Redis |

## 功能模块

- 会员管理
- 会员卡系统
- 商户管理
- 订单管理
- 优惠券系统
- 积分系统
- 数据统计

## License

Private - All Rights Reserved
