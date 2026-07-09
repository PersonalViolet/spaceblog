# SpaceBlog 项目接口实现说明文档

## 一、文档说明

- **关联文档**：与《SpaceBlog 项目开发接口文档》配套，对应接口的具体技术实现细节
- **目标读者**：后端开发、前端开发、数据库设计人员
- **更新日期**：2025-10-5

## 二、核心接口实现细节（按模块划分）

### 模块 1：用户模块（/user/*）

#### 接口 1：用户登录（POST /user/login）

##### 1. 前端实现

- 参数处理：
  - 表单提交的 `username` 需去除前后空格（避免空格导致登录失败）
  - `password` 在前端可进行简单加密（如 MD5）后再传输（示例：`CryptoJS.MD5(password).toString()`）
  - `remember` 复选框值转换为布尔值（`true`/`false`）
- Token 存储：
  - 若 `remember=true`：`localStorage.setItem('token', 后端返回的token)`（有效期 30 天）
  - 若 `remember=false`：`sessionStorage.setItem('token', 后端返回的token)`（有效期 2 小时）
- **跳转逻辑**：登录成功后，跳转到首页
- **存储角色与权限**:

##### 2. 后端实现

- 接口层：
  - 控制器：`UserController.login(LoginDTO dto)`，接收表单参数
  - 参数校验：`@Valid` 注解校验 `username`（非空）、`password`（长度≥6）
- 业务层：
  - 判断是否被锁定: 若是,返回被锁定信息
- 安全校验：
  - 失败次数限制：5 次密码错误后，锁定账号 10 分钟（基于 Redis 存储失败次数）

##### 3. 数据库关联

- **涉及表**：`user`（用户表）
- 核心字段：
  - `username`（索引，用于查询）
  - `password`（存储加密后的字符串，如 `$2a$10$xxx...`）
  - `role_id`（角色id）
  - `status`（账号状态：0 - 锁定，1 - 正常，用于失败次数限制）
- 查询SQL

```sql
未编写
```

#### 接口 2: 用户注册(POST /user/register)

##### 1.前端实现

##### 2.后端实现

