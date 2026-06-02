
# 用户模块 API 文档

## 基础信息
- **模块名称**: 用户管理
- **基础路径**: `/api/user`
- **版本**: v1.0

---

## 接口列表

### 1. 用户注册

**接口地址**: `POST /api/user/register`

**功能描述**: 新用户注册

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 是 | 用户名（3-50字符） |
| password | String | 是 | 密码（6-20字符） |
| email | String | 否 | 邮箱地址 |
| phone | String | 否 | 手机号码 |

**请求示例**:
```bash
POST /api/user/register
Content-Type: application/x-www-form-urlencoded

username=test&password=123456&email=test@example.com&phone=13800138000
```

**成功响应** (200):
```json
{
    "code": 200,
    "message": "注册成功",
    "data": {
        "id": 1,
        "username": "test",
        "password": "$2a$10$...",
        "email": "test@example.com",
        "phone": "13800138000",
        "createTime": "2024-01-01T10:00:00",
        "updateTime": "2024-01-01T10:00:00"
    }
}
```

**失败响应** (200):
```json
{
    "code": 500,
    "message": "用户名已存在",
    "data": null
}
```

---

### 2. 用户登录

**接口地址**: `POST /api/user/login`

**功能描述**: 用户登录验证

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**请求示例**:
```bash
POST /api/user/login
Content-Type: application/x-www-form-urlencoded

username=test&password=123456
```

**成功响应** (200):
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "id": 1,
        "username": "test",
        "password": "$2a$10$...",
        "email": "test@example.com",
        "phone": "13800138000",
        "createTime": "2024-01-01T10:00:00",
        "updateTime": "2024-01-01T10:00:00"
    }
}
```

**失败响应** (200):
```json
{
    "code": 500,
    "message": "用户名或密码错误",
    "data": null
}
```

---

### 3. 修改密码

**接口地址**: `PUT /api/user/password`

**功能描述**: 修改用户密码

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| userId | Long | 是 | 用户ID |
| oldPassword | String | 是 | 原密码 |
| newPassword | String | 是 | 新密码（6-20字符） |

**请求示例**:
```bash
PUT /api/user/password
Content-Type: application/x-www-form-urlencoded

userId=1&oldPassword=123456&newPassword=654321
```

**成功响应** (200):
```json
{
    "code": 200,
    "message": "密码修改成功",
    "data": true
}
```

**失败响应** (200):
```json
{
    "code": 500,
    "message": "原密码错误",
    "data": null
}
```

---

### 4. 查询用户信息

**接口地址**: `GET /api/user/{id}`

**功能描述**: 根据ID查询用户信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 用户ID |

**请求示例**:
```bash
GET /api/user/1
```

**成功响应** (200):
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "id": 1,
        "username": "test",
        "password": "$2a$10$...",
        "email": "test@example.com",
        "phone": "13800138000",
        "createTime": "2024-01-01T10:00:00",
        "updateTime": "2024-01-01T10:00:00"
    }
}
```

**失败响应** (200):
```json
{
    "code": 500,
    "message": "用户不存在",
    "data": null
}
```

---

## 通用响应格式

### 成功响应
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {}
}
```

### 失败响应
```json
{
    "code": 500,
    "message": "错误信息",
    "data": null
}
```

### 响应码说明

| 响应码 | 说明 |
| :--- | :--- |
| 200 | 成功 |
| 500 | 失败/业务异常 |

---

## 数据模型

### User (用户实体)

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| id | Long | 用户ID（主键） |
| username | String | 用户名 |
| password | String | 密码（BCrypt加密） |
| email | String | 邮箱 |
| phone | String | 手机号 |
| createTime | DateTime | 创建时间 |
| updateTime | DateTime | 更新时间 |
