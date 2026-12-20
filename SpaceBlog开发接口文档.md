# SpaceBlog

## 一、文档说明

### 1.1 文档目的

本文档旨在为前端开发人员、后端协作人员提供` SpaceBlog `项目的接口调用规范，明确各接口的请求参数、响应格式、错误码及使用场景，确保前后端协作高效顺畅。

### 1.2 基础信息

| 项目名称           | SpaceBlog                                                    |
| ------------------ | ------------------------------------------------------------ |
| 接口基础路径(开发) | `http://localhost:8081`                                      |
| 接口基础路径(生产) | 暂无                                                         |
| 接口调用方式       | RESTful API（HTTP/HTTPS）                                    |
| 数据传输格式       | 响应为 JSON 格式                                             |
| 认证方式           | JWT Token（HttpOnly Cookie 自动携带），详见 [三、3.1 授权接口](#31授权相关接口) |
| 时区               | 所有时间相关字段均为 UTC 时间，格式：`yyyy-MM-dd HH:mm:ss`   |

#### 1.2.1前端重要数据

##### 1.2.1.1本地存储

- Token 存储在 **HttpOnly Cookie**（JS 不可读取，防御 XSS）。前端仅存储非敏感的 `UserInfoItem` 用于 UI 展示。

- 用户基本信息

  ```ts
  export interface UserInfoItem {
    id: number;           // 用户 ID
    username: string;     // 用户名
    avatar: string;       // 头像 URL
    rolesCode: string[];  // 角色（admin：管理员；user：普通用户）
    permsCode: string[];  // 权限
    rememberMe: boolean;  // 是否记住我
  }
  ```

### 1.3数据库命名规范

| 只涉及用户端的数据库命名规范       | x_xxxx   |
| ---------------------------------- | -------- |
| **只涉及后台系统的数据库命名规范** | **xxxx** |

## 二、通用响应格式

### 2.1分页数据成功响应(仅后台系统)

```json
{
  "code": 200,          // 成功状态码（固定为 200）
  "msg": "success", 	// 成功提示信息
  "total": a			// a为变量,数值看后端返回
  "rows": [				
    {
    
}
    ]
}
```

### 2.2 成功响应

所有接口成功调用时，返回格式统一如下：

```json
{
  "code": 200,          // 成功状态码（固定为 200）
  "msg": "success", // 成功提示信息
  "data": {             // 业务数据（根据接口不同，结构不同）
    // 具体数据字段...
  }
}
```

### 2.3 错误响应

接口调用失败时，返回格式统一如下：

```json
{
  "code": 400,          // 错误状态码（详见 2.3 错误码说明）
  "msg": "参数格式错误", // 错误提示信息（具体错误原因）
  "data": null,         // 错误场景下无业务数据，固定为 null
}
```

### 2.4 警告响应

```json
{
    "code": 601,
    "msg": "具体警告信息",
    "data": {
        //具体数据字段
    }
}
```

### 2.5 通用错误码说明

| 错误码 | 含义           | 常见场景                                     |
| ------ | -------------- | -------------------------------------------- |
| 400    | 参数错误       | 请求参数缺失、格式错误（如手机号格式不正确） |
| 401    | 未认证         | 未携带 Token、Token 过期、Token 无效         |
| 403    | 无权限         | 已认证但无操作权限（如普通用户删除他人文章） |
| 404    | 资源不存在     | 请求的资源未找到（如查询不存在的文章 ID）    |
| 500    | 服务器内部错误 | 后端逻辑异常、数据库报错等（需联系开发排查） |

## 三、用户端核心接口详情

#### 3.1授权相关接口

##### 统一Url前缀 -> `/auth/api/v1`

##### 3.1.1 用户登录（表单提交）

- **接口描述**：用户通过账号密码登录，后端验证成功后通过 **HttpOnly Cookie** 设置 JWT Token（前端 JS 不可读取，自动携带）。根据**是否勾选记住我**设置存活时长：**勾选记住我** → Cookie/TTL/Redis 均为 **30天**，**不勾选** → **3小时**。**若用户已登录,不提供相关功能**。
- **请求 URL**：`/login`
- **请求方法**：POST
- **请求头**：
  - `Content-Type: application/x-www-form-urlencoded`

- **是否需要认证**：否
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数（表单字段）**：

| 参数名   | 类型    | 是否必传 | 说明                 | 示例值           |
| -------- | ------- | -------- | -------------------- | ---------------- |
| account  | String  | 是       | 登录账号             | `288843`         |
| password | String  | 是       | 登录密码(SHA256加密) | `@$&*(@$dwadoj)` |
| remember | Boolean | 是       | 是否记住登录状态     | `true`           |

- **成功响应（data 字段）**：

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", // 认证 Token（记住后有效期 30天 ,不记住为 3 小时）
  "userInfoVO": {
    "id": 1001,          // 用户 ID
    "username": "admin", // 用户名
    "avatar": "https://img.spaceblog.com/avatar/1001.jpg", // 头像 URL
    "rolesCode": ['ROLE_A','ROLE_B'],      // 角色（admin：管理员；user：普通用户）
    "permsCode": ['a','b','c'],
    "rememberMe": true
  }
}
```

- **响应头**：`Set-Cookie: Authorization=<JWT>; HttpOnly; Path=/; Max-Age=2592000(或10800); SameSite=Lax`

- **认证方式说明**：JWT Token 主要通过 **HttpOnly Cookie**（名称为 `Authorization`）传输：
  - `HttpOnly` — JS 不可读取，防御 XSS 窃取 Token
  - `SameSite=Lax` — 阻止跨站请求携带，防御 CSRF
  - 前端**无需**手动存储/读取 Token，浏览器自动管理
  - `data.token` 字段保留在响应体中仅供调试/兼容

- **错误场景**：
  - 400：参数缺失（如未传 password）
  - 401：用户名不存在或密码错误

##### 3.1.2 检查认证状态

- **接口描述**：验证当前用户是否已登录（检查 Cookie 中的 JWT Token 是否有效，Redis 会话是否存在）。前端路由守卫、页面初始化等场景用于快速判断登录状态。浏览器自动携带 HttpOnly Cookie，无需手动传参。

- **请求 URL**：`/check`

- **请求方法**：GET

- **是否需要认证**：否（但未认证时返回错误）

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数**：无（Cookie 自动携带）

- **成功响应**（已登录）

  ```json
  {
  	"code": 200,
      "msg": "操作成功",
      "data": null
  }
  ```

- **失败响应**（未登录）

  ```json
  {
  	"code": 401,
      "msg": "未登录",
      "data": null
  }
  ```

> **注意**：此接口不返回用户详细信息。前端应从 localStorage/sessionStorage 中读取登录时缓存的 `UserInfoItem` 用于 UI 展示。

##### 3.1.3注册用户

- **接口描述**：注册用户,需要按顺序插入两个表，第一个为x_user,第二个为x_user_profiles,**若用户已登录,不提供相关功能**

- **请求 URL**：`/register`

- **请求方法**：POST

- **请求头**：`Content-Type: multipart/form-data`

- **是否需要认证**：否

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(multipart/form-data)**：

  | 表单名称            | 类型   | 是否必传 | 说明               | 示例值     |
  | :------------------ | :----- | :------- | :----------------- | :--------- |
  | userRegisterDtoJson | String | 是       | JSON格式的用户信息 | 见下方示例 |
  | avatarFile          | File   | 否       | 头像文件           | 无         |

- **userRegisterDtoJson JSON结构**：

  - ```JSON
    {
      "account": "288843",
      "username": "千早爱音",
      "password": "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
      "avatarUrl": "http://example.com/avatar.jpg",
      "registerKey": "skdmalw",
      "email": "111@163.com"
    }
    ```

| 参数名      | 类型    | 是否必传 | 说明                                             | 示例值        |
| ----------- | ------- | -------- | ------------------------------------------------ | ------------- |
| account     | String  | 是       | 登录账号(**纯数字**,**不少于六位数**)            | `288843`      |
| username    | String  | 是       | 用户名(用户名长度不能超过50个字符)               | `千早爱音`    |
| password    | Boolean | 是       | 密码(**原密码不少于8位数**,前端使用`SHA256`加密) | 无            |
| avatarUrl   | String  | 否       | 头像路径                                         | 无            |
| registerKey | String  | 否       | 注册密钥                                         | `skdmalw`     |
| email       | String  | 否       | 邮箱                                             | `111@163.com` |

- **成功响应**：

  - ```json
    {
    	"code": 200,
        "msg": "",
        "data": null
    }
    ```

- **失败响应**

  - 账号已存在

    - ```json
      {
      	"code": 400,
          "msg": "账号已存在",
          "data": null
      }
      ```

  - 密码少于8位数

    - ```JSON
      {
      	"code": 400,
          "msg": "密码少于8位数",
          "data": null
      }
      ```

  - 注册密钥错误

    - ```json
      {
      	"code": 400,
          "msg": "注册密钥错误",
          "data": null
      }
      ```

  - 邮箱已注册过账号

    - ```json
      {
      	"code": 400,
          "msg": "邮箱已注册过账号",
          "data": null
      }
      ```

      

##### 3.1.4登出

- **接口描述**：登出功能。后端清除 Redis 中的用户会话数据，并返回 `Set-Cookie` 头将 HttpOnly Cookie 立即过期（`Max-Age=0`）。若处于未登录状态则抛出异常。

- **请求 URL**：`/logout`

- **请求方法**：DELETE

- **是否需要认证**：否

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数**：无（Cookie 自动携带）

- **成功响应**：

  ```json
  {
  	"code": 200,
      "msg": "登出成功",
      "data": null
  }
  ```

- **响应头**：`Set-Cookie: Authorization=; HttpOnly; Path=/; Max-Age=0; SameSite=Lax`（清除 Cookie）

- **前端操作**：登出成功后清除 localStorage/sessionStorage 中的 `UserInfo`、`searchHistory`，重置 Pinia 状态，跳转到登录页。

##### 3.1.5获取用户信息[待实现]

- **接口描述**：获取用户相关信息,包含`权限`、`角色`、`头像`
- **请求 URL**：`/userInfo`
- **请求方法**：GET
- **请求头**：Cookie 自动携带（无需手动设置）

- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数**：无

- **成功响应（data 字段）**：

```json
{
  "userInfoVO": {
    "id": 1001,          // 用户 ID
    "username": "admin", // 用户名
    "avatar": "https://img.spaceblog.com/avatar/1001.jpg", // 头像 URL
    "roles": ['ROLE_A','ROLE_B'],      // 角色（admin：管理员；user：普通用户）
    "permissions": ['a','b','c']
  }
}
```

##### 3.1.6 修改登录密码

- 已登录用户通过 `PUT /auth/api/v1/password` 修改自己的密码。沿用登录 Cookie 和设备指纹请求头，用户 ID 从会话读取。
- 请求为 JSON，必填字段 `oldPassword` 和 `newPassword` 分别是当前密码、新密码的 SHA-256 摘要（64 位小写十六进制）。摘要可作为登录凭证，须通过 HTTPS 传输。
- 个人页要求新密码至少 8 位、不能全为空白，两次输入一致。服务端校验摘要格式、当前密码和新旧密码不同，以 BCrypt 存储新摘要。
- 成功返回 `{"code":200,"msg":"密码修改成功，请重新登录"}`，撤销该账号所有设备的 Redis 会话并清除当前 Cookie，前端清除用户信息并跳转登录页。
- 错误码为 400（格式错误、当前密码错误或新旧相同）、401（未登录）、409（账号并发变更）。

#### 3.2文件上传相关接口

##### 统一Url前缀 -> `file/api/v1`

##### 3.2.1上传单个文件

- **接口描述**：存储前端传过来的单个文件数据进对应位置(现为阿里云OSS)并返回文件链接
- **请求 URL**：`/uploadfile`
- **请求方法**：POST
- **请求头**：
  - `Content-Type: multipart/form-data`

- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数（表单字段）**：

| 参数名 | 类型 | 是否必传 | 说明 | 示例值 |
| ------ | ---- | -------- | ---- | ------ |
| file   |      | 是       |      |        |

- **成功响应（data 字段）**：

```json
"对应的url链接"
```

##### 3.2.2上传img文件

#### 3.3用户相关接口

##### 统一Url前缀 -> `/api/user/v1`

##### 3.3.1上传/更新用户头像

- **接口描述**：上传/更新用户的头像,若数据库里**用户没头像**且**没传头像文件**则前端安排默认头像,否则上传/更新头像
- **请求 URL**：`/uploadAvatar`
- **请求方法**：POST
- **请求头**：
  - `Content-Type: multipart/form-data`

- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数（表单字段）**：

| 参数名 | 类型 | 是否必传 | 说明 | 示例值 |
| ------ | ---- | -------- | ---- | ------ |
| file   |      | 是       |      |        |

- **成功响应（data 字段）**：

```json
"对应的url链接"
```

##### 3.3.2获取用户基本信息(userProfile)

- **接口描述**：获取用户基本信息。若使用该接口的用户获取的用户信息为自身(结合SpringSecurity实现)，则data中返回的数据可以全部显示，若不为自身则data中返回的数据`email`、`account`都为"保密"。此处data的对象为UserProfileVO。用途 ->  **为个人空间展示用户信息**
- **请求 URL**：`/{userId}`
- **请求方法**：GET
- **请求头**：无

- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无302644889
- **请求参数（GET请求）**：

| 参数名 | 类型    | 是否必传 | 说明     | 示例值 |
| ------ | ------- | -------- | -------- | ------ |
| userId | Integer | 是       | 用户的id | 233    |

- **成功响应**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": {
        "userId": 2,
        "username": "未登录用户",
        "account": "2845988179",
        "email": "",
        "intro": "",
        "avatarUrl": "",
        "articleCount": 0,
        "starCount": 0,
        "likeCount": 0,
    }
}
```

##### 3.3.3修改用户基本信息(userProfile)

- **接口描述**：修改用户基本信息，请求参数除userId外必须至少有一个不为null；后端需验证执行操作的是否为本人(SpringSecurity实现),作用的表为x_user_profiles
- **请求 URL**：`/{userId}`
- **请求方法**：PUT
- **请求头**：`Content-Type: multipart/form-data`

- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数**：

| 表单名             | 类型   | 是否必传 | 说明     | 示例值 |
| ------------------ | ------ | -------- | -------- | ------ |
| userProfileDTOJSON | String | 是       | DTO      |        |
| avatar             | File   | 否       | 头像文件 |        |

- **UserProfileDTOJSON类型**

  | 参数名   | 类型    | 是否必传 | 说明       | 示例值                |
  | -------- | ------- | -------- | ---------- | --------------------- |
  | userId   | Integer | 是       | 用户的id   | 233                   |
  | username | String  | 否       | 用户的名称 | 千早爱音              |
  | intro    | String  | 否       | 用户的简介 | 大家好，我是懒人一枚~ |

- **成功响应**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": "success"
}

{     "userId": 29,     "username": "宫本樱樱酱",     "intro": "大家好，我是懒人一枚~" }
```

##### 3.3.4 获取用户自己Messages内容

- **接口描述**：获取用户自己的Message内容。优先展示最新，采用游标分页。发起请求的用户只能查询自己的messages
- **请求 URL**：`/messages/{userId}`
- **请求方法**：GET
- **请求头**：
  - 无
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(GET请求)**：

| 请求参数       | 类型    | 是否必传 | 说明                                                   | 示例值 |
| -------------- | ------- | -------- | ------------------------------------------------------ | ------ |
| messageType    | String  | 否       | 消息类型，取值 `normal`、`reply`。**不传则查询全部消息类型**，传其他值返回 400 | normal |
| lastId         | Integer | 否       | 上一页最后一条的消息 ID，与 lastCreateTime 必须同时传  | 1      |
| lastCreateTime | Long    | 否       | 上一页最后一条的时间戳（毫秒），与 lastId 必须同时传   | 5333   |
| limit          | Integer | 否       | 返回记录数，默认10，最大50                             | 10     |

- **说明**：
  - 排序规则为 `create_time DESC, id DESC`，即以 `(create_time, id)` 作为联合游标，**同一时刻（DATETIME 精确到秒）存在多条消息时不会漏读或重复**。
  - `messageType` 不传即"全部消息"，此时各类型消息混合在同一个游标序列里，每条记录自带 `messageType` 字段供前端区分。
  - 翻页时把上一次响应里的 `data.lastCreateTime`、`data.lastId` 原样回传即可；首页不传这两个参数。
  - `lastId` 与 `lastCreateTime` 只传其中一个会返回 400（游标不完整会导致查询永远返回第一页）。
  - 路径参数 `userId` 必须与当前登录用户一致，否则返回 403。
  - 返回的 `records` 条数小于 `limit` 时表示已到最后一页。
  - `extra` 为数据库 JSON 列的原始字符串，由前端按 `messageType` 自行解析。

- **request示例**

```
/messages/3?messageType=normal&lastId=3&lastCreateTime=3000&limit=5
```

- **成功响应**：

```json
{
    "code": 200,
    "msg": "操作成功",
    "data": {
        "lastCreateTime": 1758000000000,
        "lastId": 1,
        "records": [
            {
                "id": 3,
                "senderId": -1,
                "isRead": 0,
                "messageType": "normal",
                "targetType": null,
                "targetId": null,
                "title": "文章保存失败",
                "content": "你想要发布的文章《666大佬来了》保存失败，请稍后重试",
                "extra": null,
                "createTime": 1758000000000
            }
        ]
    }
}
```

- **错误场景**：
  - 400：传了 `normal`、`reply` 之外的消息类型；只传了 `lastId` / `lastCreateTime` 其中之一
  - 403：路径 `userId` 与当前登录用户不一致

##### 3.3.5 将Messages置为已读

- **接口描述**：将传进来的消息列表置为已读。只能对属于发起请求的用户的消息有效。单次最多标记200个消息为已读
- **请求 URL**：`/messages/{userId}/read`
- **请求方法**：PATCH
- **请求头**：
  - `Content-Type: application/json`
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(PATCH请求，JSON 请求体)**：

| 请求参数   | 类型       | 是否必传 | 说明                                      | 示例值     |
| ---------- | ---------- | -------- | ----------------------------------------- | ---------- |
| messageIds | List<Long> | 是       | 需要置为已读的消息ID列表，单次最多 200 条 | [1, 2, 3]  |

- **request示例**

```
PATCH /api/user/v1/messages/3/read
Content-Type: application/json

{
  "messageIds": [1, 2, 3]
}
```

- **成功响应**：

```json
{
    "code": 200,
    "msg": "操作成功",
    "data": 2
}
```

- **说明**：
  - `data` 为本次**实际**被置为已读的消息条数（入库 SQL 带 `is_read = 0` 条件，已读的消息不会被重复更新）。
  - 不属于发起请求用户的消息会被静默忽略，既不报错也不计入 `data`。
  - 接口幂等：对同一批消息重复调用，第二次 `data` 为 0。
  - 路径参数 `userId` 必须与当前登录用户一致，否则返回 403。

- **错误场景**：
  - 400：`messageIds` 为空或全部为 null；单次条数超过 200
  - 403：路径 `userId` 与当前登录用户不一致

##### 3.3.6 获取未读消息数量

- **接口描述：**获取对应消息类型未读消息数量，发起请求的用户ID必须与路径参数userId一致。若messageType为空，则获取对应用户的全部消息类型未读数量
- **请求 URL：**`/messages/{userId}/unread-count`
- **请求方法：**GET
- 请求头：
  - 无
- 是否需要认证：是
- 需要的角色：无
- 需要的权限：无
- 请求参数（GET请求）：

| 请求参数    | 类型   | 是否必传 | 说明                                                         | 示例值 |
| ----------- | ------ | -------- | ------------------------------------------------------------ | ------ |
| messageType | String | 否       | 消息类型，取值 `normal`、`reply`。不传则统计全部消息类型；传非法值返回 400 | normal |

- request示例：

  ```
  GET /api/user/v1/messages/3/unread-count
  GET /api/user/v1/messages/3/unread-count?messageType=normal
  ```

- 成功响应：

  不传 `messageType`——以全部已知消息类型为骨架，没有未读的类型返回 0：

  ```json
  {
      "code": 200,
      "msg": "操作成功",
      "data": {
          "total": 3,
          "counts": {
              "normal": 3,
              "reply": 0
          }
      }
  }
  ```

  传 `messageType=normal`——`counts` 只包含被查询的类型：

  ```json
  {
      "code": 200,
      "msg": "操作成功",
      "data": {
          "total": 3,
          "counts": {
              "normal": 3
          }
      }
  }
  ```

- **说明**：
  - `total` 为未读消息总数，`counts` 为各消息类型的未读数（key 为消息类型）。
  - 路径参数 `userId` 必须与当前登录用户一致，否则返回 403。

- **错误场景**：
  - 400：`messageType` 传了 `normal`、`reply` 之外的值
  - 403：路径 `userId` 与当前登录用户不一致

##### 3.3.7 删除用户指定Message

- **接口描述**：删除用户MessageBox里指定Message，发起请求的用户ID必须与被删除的Message所属用户ID一致。
- **请求 URL**：`/messages/{userId}`
- **请求方法**：DELETE
- **请求头**：
  - 无
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(DELETE请求)**：

| 请求参数  | 类型    | 是否必传 | 说明   | 示例值 |
| --------- | ------- | -------- | ------ | ------ |
| messageId | Integer | 是       | 消息ID | 233    |

- **request示例**

```
/messages/284?messageId=233
```

- **成功响应**：

```json
{
    "code": 200,
    "msg": "操作成功",
    "data": null
}
```

- **说明**：
  - 删除 SQL 同时带 `id` 与 `user_id` 条件，只能删除自己名下的消息。
  - 路径参数 `userId` 必须与当前登录用户一致，否则返回 403。

- **错误场景**：
  - 403：路径 `userId` 与当前登录用户不一致
  - 404：消息不存在，或该消息的归属用户不是路径中的 `userId`

#### 3.4文章相关接口

##### 统一Url前缀 -> `/api/article/v1`

##### 3.4.1保存/发表文章（已废弃）

- **接口描述**：发表/临时保存文章及文章的标签群,支持文章中包含图片,先完成基础的显示,此接口中后端会操作三张表 -> article,article_blocks,article_assets,并且在业务逻辑中从SpringSecurity中获取用户的id存进user_create_by。先不实现JSON的,留作以后处理;**注:seq间隔为10000,方便插入,前端传的seq大小从上到下必须依次递增,有限制seq大小**。表单上传文件时若存在name为CoverAsset则设为文章封面。前端需要将文件的表单字段name设为ClientId

- ![article-article_blocks-article_assets](.\DataBase\SQL\SQL Draft\article-article_blocks-article_assets.png)

- **请求 URL**：`/`

- **请求方法**：POST

- **请求头**：

  - `Content-Type: Content-Type: multipart/form-data`

- **是否需要认证**：需要

- **需要的角色**: 用户

- **需要的权限**: 发表权限

- **ArticleDraftDTOJSON类型**

  | 参数名         | 类型           | 是否必传 | 说明                         | 示例值                     |
  | -------------- | -------------- | -------- | ---------------------------- | -------------------------- |
  | title          | String         | 是       | 文章标题                     | 666大佬来了                |
  | content_format | String         | 是       | 内容格式(`blocks`,`json`)    | blocks                     |
  | articleBlocks  | [articleBlock] | 是       | 文章被拆成多个块来存储和展示 | 无                         |
  | summary        | String         | 否       | 文章概要                     | 牛逼                       |
  | remark         | String         | 否       | 备注                         | 又是哪个人才写的           |
  | isPublished    | Boolean        | 否       | 默认false                    |                            |
  | Tags           | List<String>   | 否       | 文章的标签群                 | spring-boot，linux，mujica |

- **articleBlock类型**

  | 参数名         | 类型    | 说明                                                     | 示例          | 是否必传 |
  | -------------- | ------- | -------------------------------------------------------- | ------------- | -------- |
  | seq            | Integer | 表明每个Block(块)的顺序                                  | 3             | 是       |
  | blockType      | String  | 表明该Block在文章中的类型 -> (heading,paragraph,image)等 | image         | 是       |
  | text           | String  | 传输文字的参数                                           | 大家好我是VAE | 是       |
  | articleAssetId | String  | 传输数据库里ArticleAsset表中对应ID                       | `233`         | 否       |
  | clientId       | String  | UUID生成,用于对应单一文件的表单名称,前端上传的           | `dwad232`     | 否       |

- **请求参数(multipart/form-data)**：

| 表单名                                                       | 类型   | 是否必传 | 说明                 | 示例值 |
| ------------------------------------------------------------ | ------ | -------- | -------------------- | ------ |
| articleDraftDTOJSON                                          | String | 是       | 文章数据             |        |
| Files(实际为**articleBlock类型**ClientFileId的Value,可能多个) | File   | 否       | 文章中图片格式的文件 |        |

- **request示例**

```json
//articleDTOJSON
{
  "title": "示例文章",
  "content_format": "blocks",
  "articleBlocks": [
    {"seq":10000,"Blocktype":"heading","text":"文章标题"},
    {"seq":20000,"Blocktype":"paragraph","text":"这是第一段文字。"},
    {"seq":30001,"Blocktype":"image","clientId":"2354351234","articleAssetId":222},
    {"seq":40001,"Blocktype":"paragraph","text":"图后的文字。"}
  ],
  "Tags": ["mujica", "caocaocao", "rangwoguo"]
}

//Files
// ...
```

- **成功响应**：

```json
{
	"code": 200,
    "msg": "OK",
    "data": NULL
}
```

- **错误场景**：
  - 400：参数缺失（如未传 title）

##### 3.4.2 查询指定用户的文章列表

- 作者本人可查看自己的所有未删除文章，包括草稿及管理员隐藏的文章。当前用户由登录凭证确定。作者主页对 `isShow=0` 的记录标注“管理员已隐藏 · 仅自己可见”。
- 其他用户和游客只能查看该作者已发布、允许展示且未删除的文章。首页、推荐、标签和站内搜索对所有人均只展示公开文章。
- **请求 URL**：`/{userId}`
- **请求方法**：GET
- **请求头**：
  - 无
- **是否需要认证**：否
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(GET请求)**：

| 请求参数 | 类型    | 是否必传 | 说明                                   | 示例值                |
| -------- | ------- | -------- | -------------------------------------- | --------------------- |
| userId   | Integer | 是       | 用户ID                                 | 233                   |
| page     | Integer | 否       | 分页查询,第一页开始,若不传默认为第一页 | 1                     |
| pageSize | Integer | 否       | 分页查询,若不传默认大小为5             | 5                     |
| sortBy   | String  | 否       |                                        | like+DESC, stars+DESC |

- **request示例**

```
/284?page=1&pageSize=5&sortBy=likes+DESC
```

- **成功响应**：

```json
{
    "msg": "操作成功",
    "code": 200,
    "data": {
        "total": 2,
        "records": [
            {
                "id": 45,
                "adminCreateBy": null,
                "userCreateBy": "9",
                "createTime": "2026-07-16T14:05:53Z",
                "adminUpdateBy": null,
                "userUpdateBy": "9",
                "updateTime": "2026-07-16T14:47:20Z",
                "remark": null,
                "title": "222",
                "summary": "111",
                "coverAssetId": 15,
                "coverAssetUrl": "your-url",
                "likes": 0,
                "stars": 0,
                "views": 1,
                "isShow": 1,
                "status": 1,
                "contentFormat": "markdown",
                "contentJson": null,
                "version": 1,
                "publishedAt": "2026-07-16T14:05:53Z",
                "username": null
            },
            {
                "id": 46,
                "adminCreateBy": null,
                "userCreateBy": "9",
                "createTime": "2026-07-16T14:42:48Z",
                "adminUpdateBy": null,
                "userUpdateBy": "9",
                "updateTime": "2026-07-17T06:56:27Z",
                "remark": null,
                "title": "21321",
                "summary": "312312",
                "coverAssetId": 16,
                "coverAssetUrl": "your-url",
                "likes": 0,
                "stars": 0,
                "views": 1,
                "isShow": 1,
                "status": 1,
                "contentFormat": "markdown",
                "contentJson": null,
                "version": 1,
                "publishedAt": "2026-07-16T14:42:49Z",
                "username": null
            }
        ]
    }
}
```

- **错误场景**：
  - 400：参数缺失（如未传userId）

##### 3.4.3查询指定文章（已废弃）

- **接口描述**：查询指定文章，后端通过x_article表的id查找x_article表中的数据，校验status字段值，若不为1，则只有发表文章的用户能看。利用SpringSecurity校验当前请求的用户ID是否和userId一致，若一致，isOwner则设为True。通过x_article表的id查找x_article_blocks表中的数据并按照seq大小升序返回，返回给前端之前需要特别处理block_type为image的数据，若发现有image类型则再通过x_article_blocks表中行的id查询x_article_assets中的url，最终封装到ArticleVO类返回给前端。前端需在页面展示views,likes,stars，并在文章区域顶部展示标题，若content_format的值是blocks则需要用markdown-it整理和渲染内容，若响应数据isOwner为True则页面可渲染额外按钮，如“编辑”，“下拉框(包含公开、仅自己可见)”。
- **请求 URL**：`/{userId}/{articleId}`
- **请求方法**：GET
- **请求头**：
  - 无
- **是否需要认证**：否
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(GET请求)**：

| 请求参数 | 类型 | 是否必传 | 说明 | 示例值 |
| -------- | ---- | -------- | ---- | ------ |
| 无       | 无   | 无       | 无   | 无     |
|          |      |          |      |        |

- **request示例**

```
/1/4
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": {
        "isOwner": true,
        "tagVOs": [
            {
                "tagId": 1,
                "displayName": "anon"
            },
            {
                "tagId": 2,
                "displayName": "soyorin"
            }
        ],
        "article": {
            "id": 4,
  			"title": "我的第一篇博客文章",
  			"summary": "这是文章的简短摘要，介绍文章的主要内容。",
  			"cover_asset_id": 1001,
  			"cover_asset_url": "https://annonsoyorin.com/test",
  			"likes": 42,
  			"stars": 15,
  			"views": 128,
  			"is_show": 1,
  			"status": 1,
  			"content_format": "blocks",
  			"version": 1,
  			"published_at": "2026-01-10 08:36:29",
  			"remark": "这是一篇重要文章",
 			"admin_create_by": 9527,
  			"user_create_by": 1001,
  			"create_time": "2026-01-10 08:36:29",
  			"admin_update_by": 9527,
  			"user_update_by": 1001,
  			"update_time": "2026-01-10 08:36:29"
        },
        "articleBlockVO":  [
          {
            "id": 1,
            "articleId": 4,
            "seq": 10000,
            "blockType": "paragraph",
            "text": "这是文章的第一段内容...",
            "articleAssetId": null,
            "createTime": "2023-10-01T10:30:00Z",
            "updateTime": "2023-10-01T10:30:00Z",
            "url": null
          },
          {
            "id": 2,
            "articleId": 4,
            "seq": 20000,
            "blockType": "image",
            "text": null,
            "articleAssetId": 5001,
            "createTime": "2023-10-01T10:31:00Z",
            "updateTime": "2023-10-01T10:31:00Z",
            "url": "https://example.com/images/article-image.jpg"
          },
          {
            "id": 3,
            "articleId": 4,
            "seq": 30000,
            "blockType": "paragraph",
            "text": "第二章节标题",
            "articleAssetId": null,
            "createTime": "2023-10-01T10:32:00Z",
            "updateTime": "2023-10-01T10:32:00Z",
            "url": null
          }
        ]
    }
}

```

- **错误场景**：
  - 400：参数缺失（如未传userId、articleId）

##### 3.4.4修改指定文章状态

- 仅作者可修改发布状态。管理员隐藏期间拒绝切换状态（403），已删除文章返回 404。
- **请求 URL**：`/{userId}/{articleId}/status`
- **请求方法**：patch
- **请求头**：
  - 无
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(GET请求)**：

| 请求参数 | 类型    | 是否必传 | 说明                            | 示例值 |
| -------- | ------- | -------- | ------------------------------- | ------ |
| status   | Integer | 是       | status(1:发布，0:草稿，2: 归档) | 1      |

- **request示例**

```
/1/4?status=1
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": "ojbk"
}
```

- **错误场景**：
  - 400：参数缺失（如未传userId、articleId）

#### 

##### 3.4.5文章游览量增加

- **接口描述**：记录一次页面访问事件。后端将把计数原子地写入 Redis，并周期性落库到 MySQL。接口应快速返回，不做同步落库。鉴于项目用户量少，故采用严格去重，即Redis+MySQL。

- **实现细节：**涉及的redis目录结构：articles:views:delta，articles:views:user:{userId}；涉及的MySQL表：x_article，x_article_view

- **流程图：**![游览量实现流程图](D:\My-Project\My-Blog\Backend\SpaceBlog-Project\流程图\游览量实现流程图.png)

- **请求 URL**：`/{articleId}/views`

- **请求方法**：POST

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(POST请求)**：

| 请求参数  | 类型    | 是否必传 | 说明   | 示例值 |
| --------- | ------- | -------- | ------ | ------ |
| articleId | Integer | 是       | 文章ID | 1      |

- **request示例**

```
/1/views
```

- **成功响应示例**：

```json
{
	"code": 200,
    "msg": "OK",
    "data": NULL
}
```

##### 3.4.6文章评论

**可见性规则**（适用于 v1、v2 文章共用的评论区）

- `x_article_comments.status` 取值为 1 正常、0 用户已删除或历史隐藏、2 待审核、3 管理员禁止展示。旧数据中的 0 不自动恢复。
- 仅当评论及其全部上级均正常时才公开展示。展开二级评论时，只将该分支内可见的后代扁平化到第三级。不可见的评论不能被回复、投票或继续展开。
- 删除或禁止展示会隐藏整个分支，保留其他人的回复及其原状态。直接父评论的 `replyCount` 按直接回复自身状态增减一次。恢复时仍须满足上级可见条件。

###### 3.4.6.1发表评论

- **接口描述**：只有登录的用户能使用该接口；发表n级评论，当parent_id为null表示顶级评论，否则是回复。若为回复，需要给root_id赋值

- **实现细节：**构建的表为树形结构，故最重要的是partentId和content

- **流程图：**

- **请求 URL**：`/{articleId}/comments`

- **请求方法**：POST

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(POST请求)**：

| 请求参数 | 类型    | 是否必传 | 说明                                 | 示例值               |
| -------- | ------- | -------- | ------------------------------------ | -------------------- |
| parentId | Integer | 否       | 值为null时代表是顶级评论，否则为回复 | 1                    |
| content  | string  | 是       | 评论内容                             | 日本高中生能拯救世界 |
| media    | string  | 否       | url                                  | www.chihayaanon.com  |

- **request示例**

```
/1/comments
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": {
    "id": 1,
    "articleId": 1001,
    "parentId": null,
    "rootId": 1,
    "userId": 1001,
    "content": "这是一篇很棒的文章！",
    "status": 1,
    "likeCount": 0,
    "dislikeCount": 0,
    "replyCount": 0,
    "version": 0,
    "createTime": "2023-10-15T12:20:00Z",
    "updateTime": "2023-10-15T12:20:00Z"
    }
}
```

- **错误场景**：
  - 400：参数缺失
  - parentId不存在

###### 3.4.6.2查看根级评论(按时间排序)

- **接口描述**：查看根级评论。实现懒加载。两个参数(createTime, id)要么一起传，要么都不传，否则抛异常。都不传的情况下为无cursor，执行无cursor的MySQL语句，都传的情况下为有cursor，执行对应的SQL语句。

- **实现细节：**

- **流程图：**

- **请求 URL**：`/{articleId}/comments/createTimeDesc`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：否

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(GET请求)**：

| 请求参数   | 类型      | 是否必传 | 说明               | 示例值               |
| ---------- | --------- | -------- | ------------------ | -------------------- |
| createTime | TimeStamp | 否       | 创建时对应的时间戳 | 1                    |
| id         | Integer   | 否       | id                 | 日本高中生能拯救世界 |
| limit      | Integer   | 否       | 默认值为5          | www.chihayaanon.com  |

- **request示例**

```
/1/comments/?createTime=2312412&id=23&limit=6
```

- **成功响应示例**：

```json
{
  "msg": "操作成功",
  "code": 200,
  "data": {
    "likeCount": null,
    "createTime": "2026-01-31T07:40:06Z",
    "id": 15,
    "comments": [
      {
        "id": 25,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "🙃",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T08:42:36Z",
        "updateTime": "2026-01-31T08:42:36Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 24,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "22222222222222222",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:55:44Z",
        "updateTime": "2026-01-31T07:55:44Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 22,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "你们在狗叫什么？😉",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:54:31Z",
        "updateTime": "2026-01-31T07:54:31Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 16,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "2222",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:43:16Z",
        "updateTime": "2026-01-31T07:43:16Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 15,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "22222",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:40:06Z",
        "updateTime": "2026-01-31T07:40:06Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      }
    ]
  }
}
```

- **错误场景**：
  - 400：参数缺失

###### 3.4.6.3查看根级评论(按点赞排序)

- **接口描述**：

- **实现细节：**

- **流程图：**

- **请求 URL**：`/{articleId}/comments/`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(GET请求)**：

| 请求参数   | 类型      | 是否必传 | 说明               | 示例值              |
| ---------- | --------- | -------- | ------------------ | ------------------- |
| likeCount  | Integer   | 否       | 点赞数量           | 233                 |
| createTime | TimeStamp | 否       | 创建时对应的时间戳 |                     |
| id         | Integer   | 否       | id                 | www.chihayaanon.com |
| limit      | Integer   | 否       | 默认值5            | 6                   |
|            |           |          |                    |                     |

- **request示例**

```
/1/comments/?likeCount=233&createTime=2321412&id=23&limit=5
```

- **成功响应示例**：

```json
{
  "msg": "操作成功",
  "code": 200,
  "data": {
    "likeCount": 0,
    "createTime": "2026-01-31T07:54:31Z",
    "id": 22,
    "comments": [
      {
        "id": 10,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "223发撒的哇啊挖坟挖法迷哦萨格驸马32",
        "status": 1,
        "likeCount": 3,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T14:13:23Z",
        "updateTime": "2026-01-30T14:13:32Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 3
        }
      },
      {
        "id": 1,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "wow日本高中生能拯救世界",
        "status": 1,
        "likeCount": 2,
        "dislikeCount": 0,
        "replyCount": 5,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T11:35:17Z",
        "updateTime": "2026-01-30T15:04:40Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 2
        }
      },
      {
        "id": 25,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "🙃",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T08:42:36Z",
        "updateTime": "2026-01-31T08:42:36Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 24,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "22222222222222222",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:55:44Z",
        "updateTime": "2026-01-31T07:55:44Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      },
      {
        "id": 22,
        "articleId": 3,
        "parentId": null,
        "rootId": null,
        "userId": 3,
        "content": "你们在狗叫什么？😉",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-31T07:54:31Z",
        "updateTime": "2026-01-31T07:54:31Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        }
      }
    ]
  }
}
```

- **错误场景**：
  - 400：参数缺失

###### 3.4.6.4查看n级评论的回复(按点赞排序)

- **接口描述**：查看n级评论的回复，根据点赞数量排序DESC，只针对一级和二级，其他级评论统一扁平化为三级评论。parent_id和root_id为null则为一级评论，parent_id和root_id相等为二级评论，其它统一扁平化为三级评论；前端应将返回的回复精准封装给对应评论

- **实现细节：**游标查询，lastLikeCount, lastCreateTime, lastId组合成cursor，只有三者都存在或都不存在时才不抛异常。

- **流程图：**

- **请求 URL**：`/{articleId}/comments/depth/hot`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：否

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(GET请求)**：

| 请求参数       | 类型      | 是否必传 | 说明                                | 示例值              |
| -------------- | --------- | -------- | ----------------------------------- | ------------------- |
| lastLikeCount  | Integer   | 否       | 最后一个n+1级评论点赞数量           | 233                 |
| lastCreateTime | TimeStamp | 否       | 最后一个n+1级评论创建时对应的时间戳 |                     |
| lastId         | Integer   | 否       | 最后一个n+1级评论的id               | www.chihayaanon.com |
| limit          | Integer   | 否       | 默认值5                             | 6                   |
| parentId       | Integer   | 否       | n级评论的父评论id                   |                     |
| rootId         | Integer   | 否       | n级评论的根评论id                   |                     |
| id             | Integer   | 是       | n级评论的id                         |                     |

- **request示例**

```
/1/comments/depth/hot?lastLikeCount=3&lastCreateTime=21321043&lastId=4&parentId=3&rootId=3&id=2&limit=5
```

- **成功响应示例**：

```json
{
  "msg": "操作成功",
  "code": 200,
  "data": {
    "likeCount": 0,
    "createTime": "2026-01-30T11:38:08Z",
    "id": 6,
    "hasMore": true,
    "comments": [
      {
        "id": 9,
        "articleId": 3,
        "parentId": 6,
        "rootId": 1,
        "userId": 3,
        "content": "223发撒法迷哦萨格驸马32",
        "status": 1,
        "likeCount": 5,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T14:12:47Z",
        "updateTime": "2026-02-04T07:55:29Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        },
        "targetUserProfileVO": {
          "userId": null,
          "username": "千早爱音",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        }
      },
      {
        "id": 8,
        "articleId": 3,
        "parentId": 7,
        "rootId": 1,
        "userId": 3,
        "content": "223我我打我的娃莫i驸马32",
        "status": 1,
        "likeCount": 5,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T14:12:47Z",
        "updateTime": "2026-02-04T07:55:45Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        },
        "targetUserProfileVO": {
          "userId": null,
          "username": "千早爱音",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        }
      },
      {
        "id": 7,
        "articleId": 3,
        "parentId": 6,
        "rootId": 1,
        "userId": 3,
        "content": "22332",
        "status": 1,
        "likeCount": 5,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T14:12:35Z",
        "updateTime": "2026-02-04T07:54:53Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        },
        "targetUserProfileVO": {
          "userId": null,
          "username": "千早爱音",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        }
      },
      {
        "id": 6,
        "articleId": 3,
        "parentId": 4,
        "rootId": 1,
        "userId": 3,
        "content": "你乐子你大爷的乐子",
        "status": 1,
        "likeCount": 0,
        "dislikeCount": 0,
        "replyCount": 0,
        "replyDescendantCount": null,
        "version": 0,
        "createTime": "2026-01-30T11:38:08Z",
        "updateTime": "2026-01-30T11:38:08Z",
        "userProfileVO": {
          "userId": null,
          "username": "千早爱音a123",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 0
        },
        "targetUserProfileVO": {
          "userId": null,
          "username": "千早爱音",
          "account": null,
          "email": null,
          "intro": "😙😙😙😙",
          "avatarUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload//User/3/Avatar696b965babac59b8cdbc1971.png",
          "articleCount": 0,
          "starCount": 0,
          "likeCount": 5
        }
      }
    ]
  }
}
```

- **错误场景**：
  - 400：参数缺失

前端维护的评论树

```json
comments: [
  {
    "id": 1,
    "articleId": 1001,
    "parentId": null,
    "rootId": 1,
    "userId": 1001,
    "content": "这是一篇很棒的文章！",
    "status": 1,
    "likeCount": 5,
    "dislikeCount": 0,
    "replyCount": 5,
    "returnedCount": 0,
    "children":[  
        {
    "id": 1,
    "articleId": 1001,
    "parentId": null,
    "rootId": 1,
    "userId": 1001,
    "content": "这是一篇很棒的文章！",
    "status": 1,
    "likeCount": 5,
    "dislikeCount": 0,
    "replyCount": 5,
    "returnedCount": 0,
    "children":[
              {
        "id": 1,
        "articleId": 1001,
        "parentId": null,
        "rootId": 1,
        "userId": 1001,
        "content": "这是一篇很棒的文章！",
        "status": 1,
        "likeCount": 5,
        "dislikeCount": 0,
        "replyCount": 5,
        "returnedCount": 0,
        "children":[],
        "version": 0,
        "createTime": "2023-10-15T10:30:00Z",
        "updateTime": "2023-10-15T10:30:00Z"
                }
    ],
    "version": 0,
    "createTime": "2023-10-15T10:30:00Z",
    "updateTime": "2023-10-15T10:30:00Z"
  		},
    ],
    "version": 0,
    "createTime": "2023-10-15T10:30:00Z",
    "updateTime": "2023-10-15T10:30:00Z"
  },
  {
    "id": 2,
    "articleId": 1001,
    "parentId": null,
    "rootId": null,
    "userId": 1002,
    "content": "谢谢分享，很有帮助。",
    "status": 1,
    "likeCount": 3,
    "dislikeCount": 0,
    "replyCount": 0,
    "version": 0,
    "createTime": "2023-10-15T11:15:00Z",
    "updateTime": "2023-10-15T11:15:00Z"
  },
  {
    "id": 3,
    "articleId": 1001,
    "parentId": null,
    "rootId": null,
    "userId": 1003,
    "content": "期待更多类似内容。",
    "status": 1,
    "likeCount": 2,
    "dislikeCount": 0,
    "replyCount": 1,
    "version": 0,
    "createTime": "2023-10-15T12:20:00Z",
    "updateTime": "2023-10-15T12:20:00Z"
  }
]
```

###### 3.4.6.5点赞/拉踩/无状态评论

- **接口描述**：点赞/拉踩评论
- **实现细节**：**Redis + 原子操作 + 异步落库**，涉及到的MySQL表：x_article_comments，x_article_comments_votes，涉及到的Redis表：articles:comments:likes:delta、articles:comments:likes:users:{userId}、articles:comments:dislikes:delta、articles:comments:dislikes:users:{userId}
- **请求 URL**：`/{commentId}/vote`
- **请求方法**：PUT
- **请求头**：
  - 无
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(PUT请求)**：

| 请求参数 | 类型    | 是否必传 | 说明             | 示例值 |
| -------- | ------- | -------- | ---------------- | ------ |
| type     | Integer | 是       | 点赞/拉踩/无状态 | 1      |
|          |         |          |                  |        |

- **request示例**

```
/1/4
```

- **成功响应示例**：

  ```json
  {
  	"code": 200,
      "msg": "OK",
      "data": NULL
  }
  ```

###### 3.4.6.6获取评论状态（未完成）

- **接口描述**：点赞/拉踩评论
- **实现细节**：**Redis + 原子操作 + 异步落库**，涉及到的MySQL表：x_article_comments，x_article_comments_votes，涉及到的Redis表：articles:comments:likes:delta、articles:comments:likes:users:{userId}、articles:comments:dislikes:delta、articles:comments:dislikes:users:{userId}
- **请求 URL**：`/{commentId}/vote`
- **请求方法**：PUT
- **请求头**：
  - 无
- **是否需要认证**：是
- **需要的角色**: 无
- **需要的权限**: 无
- **请求参数(PUT请求)**：

| 请求参数 | 类型    | 是否必传 | 说明             | 示例值 |
| -------- | ------- | -------- | ---------------- | ------ |
| type     | Integer | 是       | 点赞/拉踩/无状态 | 1      |
|          |         |          |                  |        |

- **request示例**

```
/1/4
```

- **成功响应示例**：

  ```json
  {
  	"code": 200,
      "msg": "OK",
      "data": NULL
  }
  ```


参考博客：

- [(1 封私信) SQL里的WITH RECURSIVE 语句 - 知乎](https://zhuanlan.zhihu.com/p/700786743)
- [26-进阶SQL-递归查询（with recursive） - 马铃薯1 - 博客园](https://www.cnblogs.com/REN-Murphy/p/17895024.html)
- [分页优化之——游标分页-CSDN博客](https://blog.csdn.net/PhilipJ0303/article/details/146342326)

###### 3.4.6.7 用户删除本人评论

`DELETE /api/article/v1/{articleId}/comments/{commentId}`

需用户端登录，两个路径参数均为 Long，无请求体。服务端从登录态获取用户 ID，校验文章归属关系及评论作者。仅将本人评论的状态改为 0，保留原文和关联记录。已被管理员隐藏的评论仍允许本人删除，不重复扣减回复数。

成功返回 AjaxResult，`code=200`。未登录为 401，非评论作者为 403，评论不存在、文章不匹配或已经删除为 404。用户端无恢复接口。

###### 3.4.6.8 管端查询文章评论

`GET /system/article/{articleId}/comments?pageNum=1&pageSize=10`

仅管端 `admin` 角色可用。按评论 ID 倒序分页，列出文章下自身状态为 1 或 3 的评论（含回复），不返回用户已删除或待审核的内容。返回 TableDataInfo，`total` 为总数，`rows` 包含 `id`、`userId`（均为字符串）、`username`（可空）、`content`、`status`、`createTime`。

评论还包含头像 `avatarUrl`、字符串父评论 ID `parentId`、数据库中的 `likeCount`、`dislikeCount`、`replyCount`。点赞和点踩数可能存在写回延迟。仅当同一文章的直接父评论状态为 1 或 3 时，返回 `targetUserId`（字符串）、`targetUsername`、`parentStatus` 和 `parentPreview`（正文前 100 个字符）。空字段可能省略。管端在当前页内按回复关系排列，父评论不在本页时展示可用的摘要。

###### 3.4.6.9 管端禁止或恢复展示

`PUT /system/article/{articleId}/comments/{commentId}/visibility?visible=false`

仅管端 `admin` 角色可用。路径参数均为 Long，必填布尔查询参数 `visible=false` 将 1 改为 3，`visible=true` 仅将 3 恢复为 1。操作记录到管端操作日志。返回 AjaxResult，成功时 `code=200`。无权限拒绝访问，文章不匹配或当前状态不允许转换时返回失败，刷新列表后再操作。

**上线兼容性**：沿用现有字段，无需变更表结构。递归查询使用 MySQL 8.0。上线前确认存量状态 3 未用于其他业务，建议先更新用户端后端，再更新管端和前端。回滚应用不会改变已写入的状态，旧版列表仍按 1 展示，但旧版不检查完整上级链。

##### 3.4.7 文章点赞

- **接口描述**：设置文章点赞状态。传 `isLike=true` 则点赞，传 `isLike=false` 则取消点赞。使用 Redis 原子操作 + 异步落库。

- **实现细节**：**Redis Lua 原子操作 + 异步落库**。Redis 使用 Hash 结构缓存用户对文章的点赞状态。涉及到的 MySQL 表：`x_article_likes`、`x_article`；涉及到的 Redis key：`articles:likes:users:{userId}`（Hash，field=articleId，value=1 表示已点赞 / 0 表示已取消）。

- **请求 URL**：`/{articleId}/like`

- **请求方法**：PUT

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(PUT请求)**：

| 请求参数  | 类型    | 是否必传 | 说明                             | 示例值 |
| --------- | ------- | -------- | -------------------------------- | ------ |
| articleId | Integer | 是       | 文章ID（路径参数）               | 1      |
| isLike    | Boolean | 是       | true=点赞，false=取消点赞        | true   |

- **request示例**

```
/1/like?isLike=true
```

取消点赞：

```
/1/like?isLike=false
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": true
}
```

> `data` 为 `true` 表示已点赞，`false` 表示已取消点赞。

##### 3.4.8 获取文章点赞状态

- **接口描述**：获取当前登录用户对指定文章的点赞状态。

- **实现细节**：先查询 Redis Hash `articles:likes:users:{userId}` 中对应 articleId 字段的值，若值为 "1" 则已点赞，若不存在则查询数据库确认。

- **请求 URL**：`/{articleId}/like-status`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数**：

| 请求参数  | 类型    | 是否必传 | 说明   | 示例值 |
| --------- | ------- | -------- | ------ | ------ |
| articleId | Integer | 是       | 文章ID | 1      |

- **request示例**

```
/1/like-status
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": true
}
```

> `data` 为 `true` 表示已点赞，`false` 表示未点赞。

##### 3.4.9 文章收藏

- **接口描述**：设置文章收藏状态。传 `isLike=true` 则收藏，传 `isLike=false` 则取消收藏。使用 Redis 原子操作 + 异步落库。

- **实现细节**：**Redis Lua 原子操作 + 异步落库**。Redis 使用 Hash 结构缓存用户对文章的收藏状态。涉及到的 MySQL 表：`x_article_stars`、`x_article`；涉及到的 Redis key：`articles:stars:users:{userId}`（Hash，field=articleId，value=1 表示已收藏 / 0 表示已取消）。

- **请求 URL**：`/{articleId}/star`

- **请求方法**：PUT

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数(PUT请求)**：

| 请求参数  | 类型    | 是否必传 | 说明                             | 示例值 |
| --------- | ------- | -------- | -------------------------------- | ------ |
| articleId | Integer | 是       | 文章ID（路径参数）               | 1      |
| isStar    | Boolean | 是       | true=收藏，false=取消收藏        | true   |

- **request示例**

```
/1/star?isStar=true
```

取消收藏：

```
/1/star?isStar=false
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": true
}
```

> `data` 为 `true` 表示已收藏，`false` 表示已取消收藏。

##### 3.4.10 获取文章收藏状态

- **接口描述**：获取当前登录用户对指定文章的收藏状态。

- **实现细节**：先查询 Redis Hash `articles:stars:users:{userId}` 中对应 articleId 字段的值，若值为 "1" 则已收藏，若不存在则查询数据库确认。

- **请求 URL**：`/{articleId}/star-status`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：是

- **需要的角色**: 无

- **需要的权限**: 无

- **请求参数**：

| 请求参数  | 类型    | 是否必传 | 说明   | 示例值 |
| --------- | ------- | -------- | ------ | ------ |
| articleId | Integer | 是       | 文章ID | 1      |

- **request示例**

```
/1/star-status
```

- **成功响应示例**：

```json
{
    "code": 200,
    "msg": "OK",
    "data": true
}
```

> `data` 为 `true` 表示已收藏，`false` 表示未收藏。

##### 3.4.11 获取文章 Feed 流（最新/推荐）

- **接口描述**：获取首页文章 Feed 流，支持"最新"和"推荐"两种排序模式，使用**游标分页**（cursor-based pagination）。返回的文章数据中额外包含作者 Profile 信息（头像、简介、文章数、获赞数、收藏数等）。

- **实现细节**：
  - **最新模式（latest）**：按发布时间 `published_at` 倒序排列，游标为 `(publishedAt, id)`
  - **推荐模式（recommended）**：按推荐评分倒序排列，推荐评分公式为 `likes * 2 + stars * 3 + views * 0.5`，收藏权重最大（3）、点赞次之（2）、浏览量最小（0.5）。游标为 `(score, id)`
  - 游标有效性校验：游标字段必须全有（翻页）或全无（首页），不允许只传部分
  - 每次查询 `limit + 1` 条记录，若存在第 `limit + 1` 条则提取其字段作为下一页游标返回
  - 每页上限 50 条，默认 10 条

- **涉及到的 MySQL 表**：`x_article`（文章）、`x_user_profiles`（用户资料）

- **请求 URL**：`/feed`

- **请求方法**：GET

- **请求头**：
  - 无

- **是否需要认证**：否

- **需要的角色**：无

- **需要的权限**：无

- **请求参数**：

| 请求参数        | 类型    | 是否必传 | 说明                                                       | 示例值       |
| --------------- | ------- | -------- | ---------------------------------------------------------- | ------------ |
| feedType        | String  | 否       | Feed 类型："latest"（最新，默认）或 "recommended"（推荐）   | latest       |
| limit           | Integer | 否       | 每页数量，默认 10，上限 50                                  | 10           |
| lastPublishedAt | Long    | 否       | 上一页最后一条的发布时间戳（毫秒），latest 模式首次不传      | 1712345678000 |
| lastScore       | Long    | 否       | 上一页最后一条的推荐评分，recommended 模式首次不传           | 150          |
| lastId          | Long    | 否       | 上一页最后一条的文章 ID（两种模式都需配合各自的游标一起传）  | 42           |

- **成功响应举例**：

```json
{
    "code": 200,
    "msg": "操作成功",
    "data": {
        "lastPublishedAt": 1712300000000,
        "lastScore": null,
        "lastId": 35,
        "records": [
            {
                "id": 35,
                "title": "我的第一篇文章",
                "summary": "这是一篇关于 Spring Boot 的入门教程",
                "coverAssetUrl": "https://oss.example.com/covers/abc.jpg",
                "coverAssetId": 10,
                "likes": 128,
                "stars": 56,
                "views": 2300,
                "isShow": 1,
                "status": 1,
                "contentFormat": "markdown",
                "version": 3,
                "publishedAt": "2025-04-05T12:00:00Z",
                "createTime": "2025-04-05T12:00:00Z",
                "updateTime": "2025-04-06T08:30:00Z",
                "userCreateBy": "7",
                "username": "zhangsan",
                "authorAvatarUrl": "https://oss.example.com/avatars/zhangsan.jpg",
                "authorIntro": "Java 后端开发工程师",
                "authorArticleCount": 15,
                "authorStarCount": 230,
                "authorLikeCount": 520
            }
        ]
    }
}
```

> **游标分页说明**：
> - `lastPublishedAt`/`lastScore` 和 `lastId` 为下一页的游标，传给下次请求即可获取下一页数据
> - 当返回的 `lastId` 为 `null` 时，表示已到最后一页，没有更多数据
> - 首次请求不传游标参数，从第一页开始

##### 3.4.12 获取文章 Feed 流（最新/推荐）——推荐算法说明

推荐评分公式：
```
score = likes × 2 + stars × 3 + views × 0.5
```

权重设计理念：
- **stars（收藏）= 权重 3**：收藏代表用户主动保存，是最强的内容认可信号
- **likes（点赞）= 权重 2**：点赞代表内容质量获得读者认可，是中等强度信号
- **views（浏览量）= 权重 0.5**：浏览量提供热度信号，但因可能被标题党等影响，权重最低

> 这是一个简单的热度推荐算法，未来可扩展为协同过滤、内容特征相似度匹配等更复杂的推荐策略。

##### 3.4.13 根据文章ID查询文章作者

- **接口描述**：已知 `articleId` 反查文章作者的用户 ID。用于消息中心等场景——消息里只带 `targetId`（文章ID），而文章详情路由 `/article/{作者userId}/{articleId}` 还需要作者 ID 才能拼出来。发起请求需登录。
- **请求 URL**：`/{articleId}/author`
- **请求方法**：GET
- **请求头**：无
- **是否需要认证**：是
- **需要的角色**：无
- **需要的权限**：无
- **请求参数（路径参数）**：

| 参数名    | 类型    | 是否必传 | 说明   | 示例值 |
| --------- | ------- | -------- | ------ | ------ |
| articleId | Integer | 是       | 文章ID | 45     |

- **request示例**

```
/api/article/v1/45/author
```

- **成功响应**：

```json
{
    "code": 200,
    "msg": "操作成功",
    "data": 9
}
```

- **说明**：
  - `data` 为文章作者的用户 ID，可直接用于拼文章详情路由。
  - 接口**复用了文章详情的可见性校验**：非发布状态或管理员隐藏的文章只有作者本人能查到作者 ID，其他人返回 403。这样该接口不会沦为「凭文章ID探测未发布文章作者」的入口。
  - 消息中心点击消息时正是靠它拿到作者 ID，再跳转到 `/article/{authorId}/{articleId}`。

- **错误场景**：
  - 400：`articleId` 为空
  - 403：文章未发布或管理员已隐藏，且当前用户不是作者
  - 404：文章不存在

##### 

##### 管理员隐藏与恢复文章

管端 `GET /system/article/list` 和 `POST /system/article/export` 分别沿用 `system:article:list` 和 `system:article:export` 权限。可选参数 `authorName` 按用户端用户名做子串匹配，`userCreateBy` 按用户 ID 精确匹配，两项同时提供时均需满足。列表的 `rows` 增加 `authorName`（可空）和 `authorId`（字符串，可空），保留原有 `userCreateBy`。无用户资料的文章仍可按 ID 查询。

管端 `PUT /system/article` 沿用 `system:article:edit` 权限。将 `isShow` 从 1 改为 0 后，仅作者可通过个人主页和详情查看文章。恢复为 1 时按原发布状态决定可见范围，草稿仍仅作者可见。隐藏和恢复均通过同一事务向原作者的收件箱新增一条未读系统消息，包含文章标题和当前展示范围。消息使用 `senderId=-1`、`messageType=normal`、`targetType=article`、`targetId=文章 ID`。重复保存相同状态、无用户作者和历史隐藏记录不发送通知。

##### 作者软删除文章

`DELETE /api/article/v2/{articleId}`，无需请求体。登录作者可删除自己的公开文章、草稿和管理员隐藏的文章。成功返回 `{"code":200,"msg":"操作成功"}`，未登录返回 401，非作者返回 403，文章不存在或重复删除返回 404。

删除记录在 `x_article.deleted_at`（UTC）。保留正文、评论、标签及资源，文章从列表和搜索中移除，作者也无法查看详情、编辑、互动或恢复展示。文章详情、作者反查、评论列表及互动均按数据库最新可见性校验。旧收件箱消息保留，目标文章删除后无法打开。

已有数据库先执行 `DataBase/SQL/article_soft_delete.sql`，再部署两端后端和用户端前端。新库使用更新后的 `article_module.sql`。回滚先备份删除记录及原状态，将已删除文章转私密并隐藏，回退应用后再按脚本注释移除列，避免旧版重新公开。

##### 统一Url前缀 -> `/api/article/v2`

**背景**：v1 接口（`/api/article/v1`）使用 Block 分块存储（将文章拆分为多个 `x_article_blocks` 记录）。v2 接口支持前端直接传整段 Markdown 原文，后端将 Markdown 内容存入新表 `x_article_content`（通过 `article_id` 与 `x_article` 一对一关联），不再分块。v1 与 v2 接口并存，互不影响。

**数据库变更**（部署前执行）：

```sql
-- 1. 扩展 content_format 枚举
ALTER TABLE x_article
MODIFY COLUMN content_format ENUM('blocks','json','markdown') NOT NULL DEFAULT 'blocks';

-- 2. 新建 Markdown 内容表
CREATE TABLE x_article_content (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    article_id BIGINT UNSIGNED NOT NULL COMMENT '关联文章ID',
    content_md LONGTEXT NOT NULL COMMENT 'Markdown 原始内容',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_id (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

##### 3.4.7 编辑器内上传图片（v2）

- **接口描述**：用户在 TipTap 编辑器内编写文章时上传图片（粘贴 / 拖放 / 工具栏选择），后端将图片上传至阿里云 OSS 并返回 URL 及 Markdown 语法。上传成功后前端编辑器自动插入 `![alt](url)` 格式的 Markdown 图片语法。
- **请求 URL**：`/upload-image`
- **请求方法**：POST
- **请求头**：
  - `Content-Type: multipart/form-data`

- **是否需要认证**：是
- **需要的角色**：用户
- **需要的权限**：无
- **请求参数（multipart/form-data）**：

| 表单名 | 类型 | 是否必传 | 说明     | 示例值 |
| ------ | ---- | -------- | -------- | ------ |
| image  | File | 是       | 图片文件 |        |

- **请求示例**：

```
POST /api/article/v2/upload-image
Content-Type: multipart/form-data

image: (binary)
```

- **成功响应**：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "url": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload/article/editor/abc123.png",
    "markdown": "![](https://anon-soyorin.oss-cn-beijing.aliyuncs.com/dkd-upload/article/editor/abc123.png)"
  }
}
```

| 字段名          | 类型   | 说明                          |
| --------------- | ------ | ----------------------------- |
| data.url        | String | OSS 图片直链                  |
| data.markdown   | String | Markdown 图片语法，可直接插入 |

- **错误场景**：
  - 400：未传图片文件
  - 401：未认证

---

##### 3.4.8 保存/发表 Markdown 文章（v2）

- **接口描述**：保存或发布 Markdown 格式的文章。后端从 SpringSecurity 获取用户 ID 存入 `user_create_by`。操作涉及三张表：`x_article`（文章主表）、`x_article_content`（Markdown 正文）、`x_article_tag`（文章-标签关联）。封面图通过表单字段 `coverImage` 上传至 OSS。保存草稿时 `isPublished` 传 `false`，文章 `status` 为 0（仅自己可见）；发布时传 `true`，`status` 为 1（所有人可见）。`contentFormat` 硬编码为 `"markdown"`。
- **请求 URL**：`/draft`
- **请求方法**：POST
- **请求头**：
  - `Content-Type: multipart/form-data`

- **是否需要认证**：是
- **需要的角色**：用户
- **需要的权限**：发表权限
- **ArticleMarkdownDraftDTO JSON 结构**：

| 参数名      | 类型         | 是否必传 | 说明                            | 示例值                     |
| ----------- | ------------ | -------- | ------------------------------- | -------------------------- |
| title       | String       | 是       | 文章标题（最大 255 字符）       | "Spring Boot 入门指南"     |
| contentMd   | String       | 是       | Markdown 原始内容（最大 5MB）   | "# 标题\n\n正文内容..."    |
| summary     | String       | 否       | 文章概要（最大 500 字符）       | "本文介绍 Spring Boot..."  |
| remark      | String       | 否       | 备注                            | "草稿，待完善"             |
| isPublished | Boolean      | 否       | 是否发布，默认 `false`（草稿）  | `true`                     |
| tags        | List\<String\> | 否       | 标签名数组（去重后写入）        | `["Spring","Java","Boot"]` |

- **请求参数（multipart/form-data）**：

| 表单名                         | 类型   | 是否必传 | 说明                                                | 示例值 |
| ------------------------------ | ------ | -------- | --------------------------------------------------- | ------ |
| articleMarkdownDraftDTOJSON    | String | 是       | ArticleMarkdownDraftDTO 的 JSON 字符串               |        |
| coverImage                     | File   | 否       | 封面图片文件                                        |        |

- **请求示例**：

```
POST /api/article/v2/draft
Content-Type: multipart/form-data

articleMarkdownDraftDTOJSON: {
  "title": "我的第一篇文章",
  "contentMd": "# 你好世界\n\n这是我的第一篇 **Markdown** 文章。\n\n## 章节一\n\n内容...\n\n```java\nSystem.out.println(\"hello\");\n```",
  "summary": "一篇测试文章",
  "isPublished": true,
  "tags": ["Java", "入门"]
}
coverImage: (binary, optional)
```

- **成功响应**：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": null
}
```

- **错误场景**：
  - 400：title 为空
  - 400：contentMd 为空
  - 400：contentMd 超过 5MB
  - 401：未认证

---

##### 3.4.9 查询指定 Markdown 文章（v2）

- **接口描述**：查询指定 Markdown 格式的文章详情。后端通过 `x_article` 表查找文章数据，已删除返回 404。仅当 `status=1` 且 `isShow=1` 时公开，否则仅作者可查看。即使正文命中缓存，权限和 `isOwner` 仍按数据库作者与登录用户判定。通过 `x_article_content` 表获取 Markdown 原文，通过 `x_article_tag` + `x_tag` 获取标签列表。与 v1 接口的区别：v2 返回 `contentMd`（Markdown 字符串）而非 `articleBlockVO`（Block 数组）。前端需使用 `markdown-it` + `highlight.js` 将 Markdown 渲染为 HTML 展示。
- **请求 URL**：`/{userId}/{articleId}`
- **请求方法**：GET
- **请求头**：无

- **是否需要认证**：否
- **需要的角色**：无
- **需要的权限**：无
- **请求参数（Path Variables）**：

| 参数名    | 类型    | 是否必传 | 说明    | 示例值 |
| --------- | ------- | -------- | ------- | ------ |
| userId    | Integer | 是       | 作者 ID | 1      |
| articleId | Integer | 是       | 文章 ID | 4      |

- **请求示例**：

```
GET /api/article/v2/1/4
```

- **成功响应**：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "isOwner": true,
    "tagVOs": [
      {
        "id": 1,
        "displayName": "Java",
        "slug": "java"
      },
      {
        "id": 2,
        "displayName": "入门",
        "slug": "入门"
      }
    ],
    "contentMd": "# 你好世界\n\n这是我的第一篇 **Markdown** 文章。\n\n## 章节一\n\n内容...\n\n```java\nSystem.out.println(\"hello\");\n```",
    "article": {
      "id": 4,
      "title": "我的第一篇文章",
      "summary": "一篇测试文章",
      "coverAssetId": 1001,
      "coverAssetUrl": "https://anon-soyorin.oss-cn-beijing.aliyuncs.com/cover.jpg",
      "likes": 42,
      "stars": 15,
      "views": 128,
      "isShow": 1,
      "status": 1,
      "contentFormat": "markdown",
      "version": 1,
      "publishedAt": "2026-01-10 08:36:29",
      "createTime": "2026-01-10 08:36:29",
      "updateTime": "2026-01-10 08:36:29"
    }
  }
}
```

**响应字段说明**

| 字段名                    | 类型           | 说明                                               |
| ------------------------- | -------------- | -------------------------------------------------- |
| data.isOwner              | Boolean        | 当前用户是否为文章作者                             |
| data.tagVOs               | Array          | 标签列表                                           |
| data.tagVOs[].id          | Long           | 标签 ID                                            |
| data.tagVOs[].displayName | String         | 标签展示名                                         |
| data.tagVOs[].slug        | String         | 标签 slug                                          |
| data.contentMd            | String         | Markdown 原始内容（前端用 markdown-it 渲染为 HTML）|
| data.article              | Object         | 文章元数据（字段同 v1 Article 对象）               |
| data.article.contentFormat| String         | 固定为 `"markdown"`，前端可据此判断使用 v2 渲染    |

- **错误场景**：
  - 400：参数缺失（如未传 userId / articleId）
  - 403：文章为草稿或管理员已隐藏，且当前用户非作者
  - 404：文章不存在

---

##### 3.4.10 更新 Markdown 文章（v2）

- **接口描述**：作者编辑已有 Markdown 格式文章。支持更新标题、内容、摘要、标签、封面图和发布状态。文章内容以 Markdown 原文存储到 `x_article_content` 表，标签采用先删后建策略。仅文章作者可编辑。

- **请求 URL**：`/{userId}/{articleId}`

- **请求方法**：PUT

- **请求头**：`Content-Type: multipart/form-data`

- **是否需要认证**：是（必须携带有效的 JWT Token Cookie）

- **需要的角色**：无

- **需要的权限**：无（仅文章作者可修改自己的文章）

- **请求参数**：

| 参数名                         | 类型   | 是否必须 | 描述                             | 示例值                     |
| ------------------------------ | ------ | -------- | -------------------------------- | -------------------------- |
| userId                         | Long   | 是       | 文章作者的用户 ID（路径参数）    | 1                          |
| articleId                      | Long   | 是       | 文章 ID（路径参数）              | 4                          |
| articleMarkdownDraftDTOJSON    | String | 是       | ArticleMarkdownDraftDTO 的 JSON 字符串（form-data 字段） | —                          |
| coverImage                     | File   | 否       | 封面图片文件，不传则保留原封面   | cover.jpg                  |

- **ArticleMarkdownDraftDTO JSON 结构**：

| 字段名      | 类型          | 是否必须 | 描述                             | 示例值                     |
| ----------- | ------------- | -------- | -------------------------------- | -------------------------- |
| title       | String        | 是       | 文章标题（最大 255 字符）        | "Spring Boot 实战指南"     |
| contentMd   | String        | 是       | Markdown 原始内容（最大 5MB）    | "# 标题\n\n正文..."        |
| summary     | String        | 否       | 文章概要（最大 500 字符）        | "本文介绍了..."            |
| remark      | String        | 否       | 备注（仅作者可见）               | "待补充示意图"             |
| isPublished | Boolean       | 否       | true=发布，false/null=保留原状态  | true                       |
| tags        | List\<String> | 否       | 标签名称列表（最大 5 个）        | ["Java", "Spring"]         |

- **请求示例**：

```http
PUT /api/article/v2/1/4
Content-Type: multipart/form-data

articleMarkdownDraftDTOJSON: {
  "title": "Spring Boot 实战指南（修订版）",
  "contentMd": "# Spring Boot 实战指南\n\n## 概述\n\n更新后的内容...",
  "summary": "修订后的 Spring Boot 入门教程",
  "isPublished": true,
  "tags": ["Java", "Spring", "Boot"]
}
```

- **成功响应**：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": null
}
```

- **错误响应**：

```json
{
  "code": 400,
  "msg": "标题不能为空"
}
```

```json
{
  "code": 403,
  "msg": "无权编辑该文章"
}
```

```json
{
  "code": 404,
  "msg": "文章不存在"
}
```

| 状态码 | 场景说明                       |
| ------ | ------------------------------ |
| 200    | 更新成功                       |
| 400    | 参数校验失败（标题/内容为空等）|
| 401    | 用户未登录                     |
| 403    | 当前用户非文章作者，无权编辑   |
| 404    | 文章不存在                     |
| 500    | 服务器内部错误                 |

- **业务逻辑说明**：
  - 仅文章作者可编辑自己的未删除文章，通过 `user_create_by` 字段校验。管理员隐藏期间可保存修改，传 `isPublished=true` 返回 403
  - `isPublished = true` 时：若文章之前未发布，设置 `published_at` 为当前时间；若已发布，保留原有发布时间
  - `isPublished = false/null` 时：保留文章原有状态不变
  - `coverImage` 不传或为空时保留原封面图，传入新文件时上传到 OSS 并替换
  - 标签采用**先删后建**策略：先删除文章的所有旧标签关联，再批量创建新标签关联
  - 文章 `version` 字段每次编辑自动 +1
  - `contentMd` 在 `x_article_content` 表中按 `article_id` 更新（一对一关系）

---

##### v1 vs v2 对照

| 特性         | v1（Block 存储）                        | v2（Markdown 存储）                           |
| ------------ | --------------------------------------- | --------------------------------------------- |
| 前缀         | `/api/article/v1`                       | `/api/article/v2`                             |
| 内容表       | `x_article_blocks`（多行，按 seq 排序） | `x_article_content`（单行 LONGTEXT）          |
| 前端编辑器   | `/editor`（Block 编辑器）               | `/editor-v2`（TipTap Markdown 编辑器）        |
| 文章详情页   | `/:userId/:articleId`               | `/article/:userId/:articleId`                 |
| 详情 VO      | `ArticleDetailVO`（articleBlockVO）     | `ArticleMarkdownDetailVO`（contentMd）        |
| contentFormat| `"blocks"` 或 `"json"`                  | `"markdown"`                                  |
| 评论/点赞等  | 完全复用，按 `article_id` 操作          | 完全复用，零改动                              |
| 搜索         | 不索引文章正文，自然兼容                | 自然兼容                                      |
| 编辑接口     | 暂无（通过状态更新接口间接修改）        | `PUT /api/article/v2/{userId}/{articleId}`    |

#### 3.5搜索相关接口

##### 综合搜索（默认）

用户端桌面和移动端搜索框默认选择「综合」。访问 `/search?keyword=Spring` 或指定 `type=all` 时，前端并行请求以下三个公开接口，各分区独立加载和重试。

- 文章使用 `GET /api/search/v1/article`，按相关度排序，每次加载 10 篇，支持滚动加载。
- 用户使用 `GET /api/search/v1/user`，预览前 4 位，纯数字关键词优先匹配 ID。更多结果可进入用户搜索查看。
- 标签使用 `GET /api/tag/v1/search`，点击标签进入原有的按标签筛选文章页面。

仍可指定 `type=article`、`type=user` 或 `type=tag` 单独搜索。

##### 标签名称搜索

`GET /api/tag/v1/search?keyword=Spring`，无需登录。必填字符串参数 `keyword` 沿用标签 slug 规范化规则（转小写、空白转连字符），按字面子串匹配。空白关键词返回参数错误，规范化后为空或超过 120 个字符时返回空数组。

仅返回可见且至少关联一篇已发布、可展示、未删除文章的标签。完全匹配优先，其次按匹配位置和 slug 升序，最多 10 个。成功响应的 `data` 为标签字符串数组，例如 `["spring","spring-boot"]`，无匹配时为 `[]`。

##### [3.5.1] 文章搜索

- **接口描述**：通过 Meilisearch 对文章进行全文搜索，支持对 `title`（标题）和 `summary`（摘要）字段进行全文检索，返回高亮匹配结果。支持按相关度、创建时间、浏览量、点赞量排序，使用 `offset/limit` 偏移分页。返回前按 MySQL 批量复核，仅返回已发布（`status=1`）、可见（`isShow=1`）且未删除的文章。恢复展示后需等待索引同步才能重新搜到，命中总数为估算值。

  - 涉及 Meilisearch 索引：`article`
  - 涉及 Document 类：`ArticleDocument`
  - 搜索引擎：Meilisearch（内置分词，无需额外安装分词插件）

- **请求 URL**：`/article`

- **请求方法**：GET

- **请求头**：无

- **是否需要认证**：否

- **需要的角色**：无

- **需要的权限**：无

- **ArticleSearchQueryDTO 类型**

  | 参数名  | 类型    | 是否必传 | 说明                                                         | 示例值           |
  | ------- | ------- | -------- | ------------------------------------------------------------ | ---------------- |
  | keyword | String  | 是       | 搜索关键词，对 title 和 summary 字段进行全文检索             | `"Spring Boot"`  |
  | sortBy  | String  | 否       | 排序方式：`relevance`（相关度，默认）、`createTime`（创建时间降序）、`views`（浏览量降序）、`likes`（点赞量降序） | `"createTime"`   |
  | limit   | Integer | 否       | 每页条数，默认 10                                            | `5`              |
  | offset  | Integer | 否       | 偏移量分页参数，跳过的记录数，首次查询传 0 或不传            | `0`              |

- **请求参数**：Query Parameters

  | 参数名  | 类型   | 是否必传 | 说明                      | 示例值      |
  | ------- | ------ | -------- | ------------------------- | ----------- |
  | keyword | String | 是       | 搜索关键词                | Spring Boot |
  | sortBy  | String | 否       | 排序方式，默认 relevance  | createTime  |
  | limit   | int    | 否       | 每页条数，默认 10         | 5           |
  | offset  | int    | 否       | 偏移量，跳过记录数，默认 0 | 10          |

- **请求示例**：

  ```
  GET /api/search/v1/article?keyword=Spring Boot&sortBy=createTime&limit=5
  ```

  翻页请求（传入上一页返回的 offset）：

  ```
  GET /api/search/v1/article?keyword=Spring Boot&sortBy=createTime&limit=5&offset=5
  ```

- **成功响应**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "total": 26,
      "records": [
        {
          "id": 101,
          "title": "Spring Boot 入门指南",
          "summary": "本文介绍 Spring Boot 的基本概念和快速上手方法...",
          "coverAssetId": 1001,
          "likes": 42,
          "stars": 15,
          "views": 128,
          "authorId": 1,
          "author": "anon",
          "createTime": "2026-01-10T08:36:29Z",
          "publishedAt": "2026-01-10T09:00:00Z",
          "highlightTitle": "<em>Spring</em> <em>Boot</em> 入门指南",
          "highlightSummary": "本文介绍 <em>Spring</em> <em>Boot</em> 的基本概念和快速上手方法..."
        },
        {
          "id": 95,
          "title": "使用 Spring Boot 搭建博客系统",
          "summary": "从零开始搭建一个基于 Spring Boot 的博客后端...",
          "coverAssetId": 998,
          "likes": 38,
          "stars": 12,
          "views": 96,
          "authorId": 2,
          "author": "soyorin",
          "createTime": "2026-01-08T14:22:10Z",
          "publishedAt": "2026-01-08T15:00:00Z",
          "highlightTitle": "使用 <em>Spring</em> <em>Boot</em> 搭建博客系统",
          "highlightSummary": "从零开始搭建一个基于 <em>Spring</em> <em>Boot</em> 的博客后端..."
        }
      ],
      "offset": 5,
      "hasMore": true
    }
  }
  ```

  **响应字段说明**

  | 字段名                          | 类型            | 说明                                                         |
  | ------------------------------- | --------------- | ------------------------------------------------------------ |
  | data.total                      | Long            | 总命中数                                                     |
  | data.records                    | Array           | 当前页文章列表                                               |
  | data.records[].id               | Long            | 文章 ID                                                      |
  | data.records[].title            | String          | 文章标题（原始值）                                           |
  | data.records[].summary          | String          | 文章摘要（原始值）                                           |
  | data.records[].coverAssetId     | Long            | 封面图资产 ID                                                |
  | data.records[].likes            | Integer         | 点赞数                                                       |
  | data.records[].stars            | Integer         | 收藏数                                                       |
  | data.records[].views            | Integer         | 浏览量                                                       |
  | data.records[].authorId         | Long            | 作者 ID                                                      |
  | data.records[].author           | String          | 作者名                                                       |
  | data.records[].createTime       | String(ISO8601) | 创建时间                                                     |
  | data.records[].publishedAt      | String(ISO8601) | 发布时间                                                     |
  | data.records[].highlightTitle   | String\|null    | 高亮标题，匹配关键词用 `<em>` 标签包裹，无匹配时为 null      |
  | data.records[].highlightSummary | String\|null    | 高亮摘要，匹配关键词用 `<em>` 标签包裹，无匹配时为 null      |
  | data.offset                     | Integer         | 下一页偏移量（当前 offset + 索引扫描条数），翻页时作为 offset 参数回传 |
  | data.hasMore                    | Boolean         | 是否还有更多结果，false 表示已加载全部                         |

  **关键词为空时的响应**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "total": 0,
      "records": [],
      "offset": 0,
      "hasMore": false
    }
  }
  ```

  **排序方式说明**

  | sortBy 值    | 排序规则                    |
  | ------------ | --------------------------- |
  | `relevance`  | Meilisearch 默认相关性排序  |
  | `createTime` | 创建时间降序 + ID 降序      |
  | `views`      | 浏览量降序 + ID 降序        |
  | `likes`      | 点赞量降序 + ID 降序        |

  错误场景：
  500：Meilisearch 服务不可用或查询异常

##### [3.5.2] 用户搜索

- **接口描述**：搜索用户，支持按用户 ID 精准查询或按用户名模糊查询。搜索基于 MySQL `x_user_profiles` 表，使用 `offset/limit` 偏移分页。当 `searchType=id` 时执行**组合搜索**：先按 ID 精准匹配一条记录，再按用户名模糊匹配其余记录（自动排除精准匹配的 ID），ID 精准匹配结果始终排在首位；当 `searchType=username` 时（默认），仅对用户名进行模糊匹配（`LIKE '%keyword%'`）。

  - 涉及表结构：`x_user_profiles`（用户资料表）
  - 搜索引擎：MySQL（直接查表）
  - 前端自动识别：纯数字输入 → `searchType=id`，否则 → `searchType=username`
  - 前端展示：搜索结果以两列网格布局展示用户卡片（移动端回退为单列），卡片包含头像、用户名、用户 ID

- **请求 URL**：`/user`

- **请求方法**：GET

- **请求头**：无

- **是否需要认证**：否

- **需要的角色**：无

- **需要的权限**：无

- **UserSearchQueryDTO 类型**

  | 参数名     | 类型    | 是否必传 | 说明                                       | 示例值     |
  | ---------- | ------- | -------- | ------------------------------------------ | ---------- |
  | keyword    | String  | 是       | 搜索关键词（用户 ID 数字或用户名文本）     | `张三`     |
  | searchType | String  | 否       | 搜索类型：`id`（组合搜索）或 `username`（模糊），默认 `username` | `username` |
  | limit      | Integer | 否       | 每页条数，默认 10                          | `10`       |
  | offset     | Integer | 否       | 偏移量，默认 0                             | `0`        |

- **请求参数（Query Parameters）**

  | 参数名     | 类型    | 是否必传 | 说明               | 示例值     |
  | ---------- | ------- | -------- | ------------------ | ---------- |
  | keyword    | String  | 是       | 搜索关键词         | 张三       |
  | searchType | String  | 否       | id 或 username     | username   |
  | limit      | Integer | 否       | 每页数量，默认 10  | 10         |
  | offset     | Integer | 否       | 偏移量，默认 0     | 0          |

- **searchType 行为说明**

  | searchType 值 | 触发方式         | 匹配逻辑                                                                                                                                       |
  | ------------- | ---------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
  | `username`    | 关键词非纯数字   | `WHERE username LIKE '%keyword%'` 全表模糊，`ORDER BY user_id ASC`                                                                              |
  | `id`          | 关键词为纯数字   | **两步组合查询**：① `WHERE user_id = keyword` 精准匹配一条 → ② `WHERE user_id != keyword AND username LIKE '%keyword%'` 模糊匹配其余 → 合并去重，ID 精准匹配排首位 |

- **请求示例**：

  按用户名模糊搜索（首页）

  ```
  GET /api/search/v1/user?keyword=张三&searchType=username&limit=10&offset=0
  ```

  按用户 ID 组合搜索（首页，ID 精准 + username 模糊）

  ```
  GET /api/search/v1/user?keyword=233&searchType=id&limit=10&offset=0
  ```

  翻页（下一页）

  ```
  GET /api/search/v1/user?keyword=张三&searchType=username&limit=10&offset=10
  ```

- **成功响应**

  **纯文本搜索（searchType=username）**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "total": 26,
      "records": [
        {
          "userId": 233,
          "username": "张三",
          "avatarUrl": "https://example.com/avatar/233.jpg"
        },
        {
          "userId": 456,
          "username": "张三丰",
          "avatarUrl": null
        }
      ],
      "offset": 2,
      "hasMore": true
    }
  }
  ```

  **纯数字组合搜索（searchType=id）—— ID 精准匹配排首位**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "total": 5,
      "records": [
        {
          "userId": 233,
          "username": "小黑233",
          "avatarUrl": "https://example.com/avatar/233.jpg"
        },
        {
          "userId": 1233,
          "username": "前端233爱好者",
          "avatarUrl": null
        },
        {
          "userId": 2330,
          "username": "233Studio",
          "avatarUrl": "https://example.com/avatar/2330.jpg"
        }
      ],
      "offset": 3,
      "hasMore": true
    }
  }
  ```

  > **说明**：本次请求 `keyword=233&searchType=id`，服务端找到 ID=233 的精准匹配用户"小黑233"并排在首位，随后模糊匹配到 username 包含"233"的其他用户（1233、2330 等，已排除 ID=233）。

  **响应字段说明**

  | 字段名               | 类型        | 说明                          |
  | -------------------- | ----------- | ----------------------------- |
  | data.total           | Long        | 总命中数                      |
  | data.records         | Array       | 当前页用户列表                |
  | data.records[].userId   | Long        | 用户 ID                       |
  | data.records[].username | String      | 用户名                        |
  | data.records[].avatarUrl | String\|null | 头像 URL，未设置时为 null    |
  | data.offset          | Integer     | 下一页偏移量（current + count） |
  | data.hasMore         | Boolean     | 是否还有更多结果              |

  **关键词为空时的响应**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "total": 0,
      "records": [],
      "offset": 0,
      "hasMore": false
    }
  }
  ```

  错误场景：
  400：`searchType=id` 时 `keyword` 不是合法数字（如 `"abc"` 或空）
  500：数据库查询异常

#### 3.6标签相关接口

##### 统一Url前缀 -> `/api/tag/v1`

##### [3.6.1] 按标签过滤文章（游标分页）

- **接口描述**：按标签过滤文章并返回游标分页结果，当前支持两种排序：按创建时间降序、按点赞量降序。服务端会先将输入标签规范化为 slug（小写、空白转连字符）后匹配标签，再关联中间表筛选文章。当前只支持 `article` 目标类型，后续可扩展 `user`、`video`。  只能返回可见的标签

  - 涉及表结构：`x_tag`（标签主表）、`x_article_tag`（文章与标签关联表）、`x_article`（文章表）  
  - //TODO：补充 `targetType=user/video` 的查询实现

- **请求 URL**：`/filter`

- **请求方法**：GET

- **请求头**：无

- **是否需要认证**：否

- **需要的角色**：无

- **需要的权限**：无

- **TagFilterQueryDTO 类型**

  | 参数名         | 类型    | 是否必传 | 说明                                                  | 示例值          |
  | -------------- | ------- | -------- | ----------------------------------------------------- | --------------- |
  | targetType     | String  | 否       | 查询目标类型，默认 `article`，目前仅支持 `article`    | `article`       |
  | tag            | String  | 是       | 标签名称（前端输入值）                                | `Spring Boot`   |
  | sortBy         | String  | 否       | 排序方式：`createTime`（默认）/`likes`                | `createTime`    |
  | limit          | Integer | 否       | 每页条数，默认 10，最大 50                            | `10`            |
  | lastCreateTime | Long    | 否       | `createTime` 模式游标：上一页最后一条创建时间（毫秒） | `1736668800000` |
  | lastLikes      | Long    | 否       | `likes` 模式游标：上一页最后一条点赞数                | `128`           |
  | lastId         | Long    | 否       | 游标主键（与对应模式游标配套）                        | `1001`          |

- **请求参数（Query Parameters）**

  | 参数名         | 类型    | 是否必传 | 说明                  | 示例值        |
  | -------------- | ------- | -------- | --------------------- | ------------- |
  | targetType     | String  | 否       | 默认 `article`        | article       |
  | tag            | String  | 是       | 标签名                | Spring Boot   |
  | sortBy         | String  | 否       | createTime 或 likes   | createTime    |
  | limit          | Integer | 否       | 每页数量，默认 10     | 10            |
  | lastCreateTime | Long    | 否       | createTime 游标字段   | 1736668800000 |
  | lastLikes      | Long    | 否       | likes 游标字段        | 128           |
  | lastId         | Long    | 否       | 上一页最后一条文章 ID | 1001          |

- **请求示例**：

  按创建时间排序（首页）

  ```
  GET /api/tag/v1/filter?targetType=article&tag=Spring%20Boot&sortBy=createTime&limit=5
  ```

  按创建时间排序（翻页）

  ```
  GET /api/tag/v1/filter?targetType=article&tag=Spring%20Boot&sortBy=createTime&limit=5&lastCreateTime=1736668800000&lastId=1001
  ```

  按点赞量排序（翻页）

  ```
  GET /api/tag/v1/filter?targetType=article&tag=Spring%20Boot&sortBy=likes&limit=5&lastLikes=128&lastId=1001
  ```

- **成功响应**

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": {
      "createTime": 1736668800000,
      "likes": null,
      "id": 1001,
      "records": [
        {
          "id": 1003,
          "title": "Spring Boot 接口最佳实践",
          "summary": "分享接口设计与错误码规范...",
          "coverAssetId": 201,
          "coverAssetUrl": "https://example.com/cover-201.jpg",
          "likes": "156",
          "stars": "35",
          "views": "1200",
          "isShow": 1,
          "status": 1,
          "contentFormat": "blocks",
          "contentJson": null,
          "version": 1,
          "publishedAt": "2026-03-01T08:00:00Z",
          "remark": "",
          "adminCreateBy": null,
          "userCreateBy": "12",
          "createTime": "2026-03-01T08:00:00Z",
          "adminUpdateBy": null,
          "userUpdateBy": "12",
          "updateTime": "2026-03-01T08:30:00Z"
        },
        {
          "id": 1001,
          "title": "Spring Boot 进阶",
          "summary": "讲解事务、缓存与监控...",
          "coverAssetId": 188,
          "coverAssetUrl": "https://example.com/cover-188.jpg",
          "likes": "128",
          "stars": "24",
          "views": "980",
          "isShow": 1,
          "status": 1,
          "contentFormat": "blocks",
          "contentJson": null,
          "version": 1,
          "publishedAt": "2026-02-20T10:00:00Z",
          "remark": "",
          "adminCreateBy": null,
          "userCreateBy": "12",
          "createTime": "2026-02-20T10:00:00Z",
          "adminUpdateBy": null,
          "userUpdateBy": "12",
          "updateTime": "2026-02-20T10:15:00Z"
        }
      ]
    }
  }
  ```

  **响应字段说明**

  | 字段名          | 类型       | 说明                       |
  | --------------- | ---------- | -------------------------- |
  | data.createTime | Long\|null | 下一页游标（创建时间模式） |
  | data.likes      | Long\|null | 下一页游标（点赞模式）     |
  | data.id         | Long\|null | 下一页游标主键             |
  | data.records    | Array      | 当前页文章列表             |

  **游标规则说明**

  | sortBy 值  | 游标参数要求                                    | 排序规则                    |
  | ---------- | ----------------------------------------------- | --------------------------- |
  | createTime | `lastCreateTime` 和 `lastId` 要么都传要么都不传 | `create_time DESC, id DESC` |
  | likes      | `lastLikes` 和 `lastId` 要么都传要么都不传      | `likes DESC, id DESC`       |

  错误场景：
  400：请求参数为空
  400：标签为空或标签不合法
  400：不支持的 `sortBy`
  400：不支持的 `targetType`
  400：游标参数不完整（createTime/likes 模式参数未成对传递）

#### 3.7广告相关接口

##### 统一Url前缀 -> `/api/advertisement/v1`

##### [3.7.1] 获取广告列表

- **接口描述**：获取启用的广告列表，可按广告位置（location）筛选。只返回 `status=1`（启用状态）的广告，按 `sortOrder` 升序，同值按创建时间、ID 依次降序。管端列表采用相同规则，新增时省略排序值默认为 0，编辑时省略则保留原值。

  - 涉及表结构：`x_advertisement`（广告表）

- **请求 URL**：`/list`

- **请求方法**：GET

- **请求头**：无

- **是否需要认证**：否

- **需要的角色**：无

- **需要的权限**：无

- **请求参数（Query Parameters）**

  | 参数名   | 类型   | 是否必传 | 说明                                       | 示例值   |
  | -------- | ------ | -------- | ------------------------------------------ | -------- |
  | location | String | 否       | 广告位置，用于筛选特定位置的广告。不传则返回所有位置的启用广告 | `home_sidebar` |

- **响应示例**

  成功响应（有数据）：

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": [
      {
        "id": 1,
        "sortOrder": 0,
        "title": "Spring Boot 实战课程",
        "content": "从零开始学 Spring Boot，涵盖核心原理与项目实战，限时优惠中！",
        "imageUrl": "https://example.com/ad-spring-boot.jpg",
        "location": "home_sidebar",
        "linkUrl": "https://example.com/course/spring-boot",
        "linkText": "立即学习"
      },
      {
        "id": 2,
        "sortOrder": 1,
        "title": "云服务器特惠",
        "content": "2核4G云服务器低至99元/年，新用户专享。",
        "imageUrl": "https://example.com/ad-cloud-server.jpg",
        "location": "home_sidebar",
        "linkUrl": "https://example.com/promo/cloud",
        "linkText": "了解详情"
      }
    ]
  }
  ```

  成功响应（无数据）：

  ```json
  {
    "code": 200,
    "msg": "操作成功",
    "data": []
  }
  ```

  **响应字段说明**

  | 字段名          | 类型   | 说明                   |
  | --------------- | ------ | ---------------------- |
  | data[].sortOrder | Integer | 显示顺序，数值越小越靠前 |
  | data[].id       | Long   | 广告ID                 |
  | data[].title    | String | 广告标题               |
  | data[].content  | String | 广告内容               |
  | data[].imageUrl | String | 广告图片URL            |
  | data[].location | String | 广告位置               |
  | data[].linkUrl  | String | 广告链接URL            |
  | data[].linkText | String | 显示在广告上的按钮文字 |
