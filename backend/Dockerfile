# 使用Maven镜像进行构建
FROM maven:3.9.4-eclipse-temurin-17 AS builder

# 设置工作目录
WORKDIR /app

# 复制Maven配置文件（包含阿里云镜像配置）
COPY settings.xml /root/.m2/settings.xml
COPY pom.xml .

# 下载依赖（利用Docker缓存）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用（跳过测试编译和执行）
RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# 运行阶段使用更轻量的JRE镜像
FROM eclipse-temurin:17-jre-alpine

# 设置时区为北京时间（东八区）
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata

# 设置工作目录
WORKDIR /app

# 从构建阶段复制jar文件
COPY --from=builder /app/target/mall-member-admin-1.0.0.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置启动命令，添加时区参数
CMD ["java", "-Duser.timezone=Asia/Shanghai", "-jar", "app.jar"]
