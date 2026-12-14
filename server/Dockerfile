# syntax=docker/dockerfile:1

# ---- 构建阶段：JDK 21 + Maven。依赖下载走项目自带的阿里云镜像配置（.mvn/settings.xml）----

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# 先只拷 pom，让依赖层能被 Docker 缓存：改代码时不用重新下载依赖
COPY pom.xml ./
COPY .mvn .mvn
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests dependency:go-offline

COPY src src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package

# ---- 运行阶段：只保留 JRE 和 jar ----

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
COPY --from=build /build/target/*.jar app.jar

EXPOSE 8080
# 用 exec 保证容器收到停止信号时 JVM 能正常退出；需要调内存时覆盖 JAVA_OPTS
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
