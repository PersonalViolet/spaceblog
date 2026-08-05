# ============================================================
# 管端后端 (SpaceBlog-Admin / RuoYi)
# 多阶段构建：Maven 打包 -> 精简 JRE 运行
# ============================================================

# ---- 构建阶段 ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build

# 使用阿里云 Maven 镜像源加速依赖下载（覆盖官方默认中央仓库）
COPY docker/maven/settings.xml /usr/share/maven/conf/settings.xml

# 先复制父工程 POM 与管端各模块 POM，利用 Docker 层缓存
COPY Backend/SpaceBlog-Project/pom.xml ./
# 父 POM 同时聚合了 Admin 与 User 两个子工程；本镜像只构建 Admin，
# 删除 User 模块引用，否则 Maven 解析父 POM 会因缺少该目录而报错
RUN sed -i '/<module>SpaceBlog-User<\/module>/d' pom.xml
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/pom.xml ./SpaceBlog-Admin/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-admin/pom.xml ./SpaceBlog-Admin/spaceBlog-admin/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-framework/pom.xml ./SpaceBlog-Admin/spaceBlog-framework/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-system/pom.xml ./SpaceBlog-Admin/spaceBlog-system/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-quartz/pom.xml ./SpaceBlog-Admin/spaceBlog-quartz/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-generator/pom.xml ./SpaceBlog-Admin/spaceBlog-generator/
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-common/pom.xml ./SpaceBlog-Admin/spaceBlog-common/
RUN mvn -pl SpaceBlog-Admin/spaceBlog-admin -am dependency:go-offline -q || true

# 复制源码（复制整个管端源码目录）
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/ ./SpaceBlog-Admin/

# 打包（跳过测试）
RUN mvn -pl SpaceBlog-Admin/spaceBlog-admin -am package -DskipTests -q

# ---- 运行阶段 ----
FROM eclipse-temurin:17-jre
WORKDIR /app

ENV TZ=Asia/Shanghai

# 管端启动模块 finalName=spaceBlog-admin
COPY --from=build /build/SpaceBlog-Admin/spaceBlog-admin/target/spaceBlog-admin.jar /app/app.jar
# 日志配置（已指向 /home/spaceblog/logs/admin）
COPY Backend/SpaceBlog-Project/SpaceBlog-Admin/spaceBlog-admin/src/main/resources/logback.xml /app/config/logback.xml

# 日志目录
RUN mkdir -p /home/spaceblog/logs/admin && chmod -R 777 /home/spaceblog/logs

EXPOSE 8080

# 数据源 / Redis / OSS 通过环境变量覆盖（见 docker/.env.example 的 ADMIN_* 前缀）
# 注意：若依默认加载 classpath:logback.xml，Dockerfile 额外配置目录中的 logback 优先级高于内置，
# 但为保持与镜像内路径一致，这里显式指定 LOGGING_CONFIG
ENV LOGGING_CONFIG=classpath:logback.xml \
    SPRING_CONFIG_ADDITIONAL_LOCATION=/app/config/

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
