# SpaceBlog 后端项目 AI 编码指南

## 项目架构概览

基于 **Spring Boot 3.x + MyBatis** 的博客后端系统，前后端分离，采用标准三层架构：

```
Controller → Service → Mapper (MyBatis)
```

- 模块入口：`SpaceBlogApplication.java`
- 根包名：`com.anon`
- 配置文件：`src/main/resources/application.yml`（多环境：dev/prod）
- 实体类位于 `entity/`，DTO 位于 `dto/`，VO 位于 `vo/`

## 模块概览

### SpaceBlog-Admin为管理的模块

SpaceBlog-Admin为管理的模块，由ruoyi框架组成

### SpaceBlog-User为与用户交互的模块

SpaceBlog-User模块下按modules开发将各个module分类

如：

- article	聚焦文章相关功能的module
- file	聚焦文件相关功能的module
- auth	聚焦认证相关功能的module
- search	聚焦搜索相关功能的module
- user	聚焦用户相关功能的module

module之间**想要实现跨module调用**，需通过module下的**api包**进行调用

## 核心技术栈

- **Spring Boot 3** + **Spring Security**（JWT 认证，无状态）
- **MyBatis**
- **MySQL**（主数据库）
- **Redis**（缓存 + Token 存储）
- **OSS**（文件上传）
- **spring-boot-starter-data-elasticsearch**（与ES交互）

## 关键代码约定

### 统一响应格式
所有接口必须返回 `Result<T>` 或 `PageResult<T>`：
```java
return Result.success(data);
return Result.fail("错误信息");
```


### 实体类规范
- 继承 `BaseEntity`（含 `createTime`、`updateTime`、`isDeleted` 逻辑删除）
- 使用 `@TableLogic` 标注逻辑删除字段
- VO/DTO 转换使用 `BeanUtil.copyProperties()`

### 安全与权限（Spring Security）
- JWT Token 存储于 Redis，key 格式：`login:token:{userId}`
- 当前用户信息从 `SecurityContextHolder` 中获取：
  ```java
  UserDetails user = (UserDetails) SecurityContextHolder.getContext()
      .getAuthentication().getPrincipal();
  ```
- 公开接口需在 `SecurityConfig` 的白名单中注册（`permitAll()`）
- 权限控制通过 `@PreAuthorize` 注解实现

## 常用开发命令

```bash
# 启动开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 打包
mvn clean package -DskipTests

# 运行测试
mvn test
```

## 目录结构参考

```
src/main/java/com/anon/
├── controller/     # REST 接口层（@RestController）
├── service/        # 业务逻辑（impl/ 存放实现类）
├── mapper/         # MyBatis-Plus Mapper 接口
├── entity/         # 数据库实体（对应表结构）
├── dto/            # 请求参数对象
├── vo/             # 响应视图对象
├── common/         # 通用组件（Result、异常、常量）
├── config/         # Spring 配置类（含 SecurityConfig）
└── utils/          # 工具类
```

## 注意事项

- 敏感配置（数据库密码、Redis 密码、OSS 密钥）统一放 `application-prod.yml`，不提交仓库
- 业务异常统一抛出 `ServiceException`，由 `GlobalExceptionHandler` 全局处理
- 跨域配置在 `SecurityConfig` 或独立 `CorsConfig` 中维护，勿在 Controller 上加 `@CrossOrigin`
