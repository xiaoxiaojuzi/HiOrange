# 多阶段：构建 jar，再运行（使用 Debian 基础镜像以支持 ARM64/Apple Silicon）
FROM maven:3-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn -B dependency:go-offline -DskipTests

COPY src ./src
RUN mvn -B package -DskipTests -q

FROM eclipse-temurin:17-jre
WORKDIR /app

# 健康检查需要 wget
RUN apt-get update && apt-get install -y --no-install-recommends wget \
    && rm -rf /var/lib/apt/lists/*

# 可选：挂载 .env 到 /app/.env 以提供高德 API Key
ENV amap.api-key-file=.env

COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
