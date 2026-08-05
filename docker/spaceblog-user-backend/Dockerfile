# ============================================================
# 用户端后端 (SpaceBlog-User)
# 多阶段构建：Maven 打包 -> 精简 JRE 运行
# ============================================================

# ---- 构建阶段 ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build

# 使用阿里云 Maven 镜像源加速依赖下载（覆盖官方默认中央仓库）
COPY docker/maven/settings.xml /usr/share/maven/conf/settings.xml

# 先复制父工程 POM 与模块 POM，利用 Docker 层缓存
COPY Backend/SpaceBlog-Project/pom.xml ./
# 父 POM 同时聚合了 Admin 与 User 两个子工程；本镜像只构建 User，
# 删除 Admin 模块引用，否则 Maven 解析父 POM 会因缺少该目录而报错
RUN sed -i '/<module>SpaceBlog-Admin<\/module>/d' pom.xml
COPY Backend/SpaceBlog-Project/SpaceBlog-User/pom.xml ./SpaceBlog-User/
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Common/pom.xml ./SpaceBlog-User/SpaceBlog-Common/
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Framework/pom.xml ./SpaceBlog-User/SpaceBlog-Framework/
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Server/pom.xml ./SpaceBlog-User/SpaceBlog-Server/
# 预下载依赖（尽力而为：user 工程依赖树大，go-offline 可能长时间解析）。
# 用 timeout 硬性兜底（120s 到点强制终止），失败/超时直接跳过预热，
# 真正的依赖下载由下方 package 完成，不会阻塞构建。
RUN timeout 120 mvn -pl SpaceBlog-User/SpaceBlog-Server -am dependency:go-offline \
    -Dmaven.wagon.httpconnectionTimeout=60000 \
    -Dmaven.wagon.http.timeout=60000 || echo "[docker] go-offline 超时/失败，跳过预热"

# 复制源码
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Common/src ./SpaceBlog-User/SpaceBlog-Common/src
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Framework/src ./SpaceBlog-User/SpaceBlog-Framework/src
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Server/src ./SpaceBlog-User/SpaceBlog-Server/src

# 打包（跳过测试）
RUN mvn -pl SpaceBlog-User/SpaceBlog-Server -am package -DskipTests -q

# ---- 运行阶段 ----
FROM eclipse-temurin:17-jre
WORKDIR /app

# 时区：北京时间（容器内时间与日志对齐）
ENV TZ=Asia/Shanghai

# 从构建阶段拷出可执行 jar（spring-boot repackage 产物）
COPY --from=build /build/SpaceBlog-User/SpaceBlog-Server/target/*.jar /app/app.jar

# 生产配置（含环境变量占位符，不含密钥）打进镜像
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Server/src/main/resources/application-prod.yml /app/config/application-prod.yml
# 日志落盘配置
COPY Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Server/src/main/resources/logback-spring.xml /app/config/logback-spring.xml

# 日志目录（与 logback-spring.xml 默认路径一致，可被 volume 覆盖）
RUN mkdir -p /home/spaceblog/logs/user && chmod -R 777 /home/spaceblog/logs

EXPOSE 8081

# 通过环境变量注入所有连接信息（见 docker/.env.example）
# 激活 prod profile，并指定额外配置目录（此处配置优先级低于镜像内默认 application.yml，
# 但会覆盖占位符引用，让环境变量真正生效）
# ENV SPRING_PROFILES_ACTIVE=prod的优先级比application.yml中指定的spring.profiles.active={your-profile}高
ENV SPRING_PROFILES_ACTIVE=prod \
    SPRING_CONFIG_ADDITIONAL_LOCATION=/app/config/ \
    LOGGING_CONFIG=/app/config/logback-spring.xml

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
