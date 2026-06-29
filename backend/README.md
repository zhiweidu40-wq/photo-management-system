# 照片管理系统

一个基于 Vue3 和 Spring Boot 的前后端分离照片管理系统，支持管理员登录、用户登录、照片上传、照片审核、照片展示、用户管理、管理员信息维护以及 DeepSeek 智能问答功能。

## 技术栈

### 前端

- Vue3
- Vue Router
- Pinia
- Axios
- Element Plus
- Vite

### 后端

- Spring Boot
- Spring Security
- MyBatis
- MySQL
- MinIO
- DeepSeek API

## 功能介绍

### 登录与权限

- 管理员登录
- 用户登录
- 基于 Spring Security 的接口权限控制
- 管理员和用户访问不同系统界面
- 退出登录并清理登录状态

### 管理员端

- 查看管理员个人信息
- 修改管理员用户名和邮箱
- 查询所有用户信息
- 新增用户
- 删除用户
- 删除管理员
- 查看待审核照片
- 通过照片审核
- 拒绝照片审核
- 删除照片

### 用户端

- 查看用户个人信息
- 修改用户名和邮箱
- 上传照片
- 查看审核通过后的照片
- 删除自己的照片
- 使用 DeepSeek 智能问答

### 照片管理

- 用户上传照片后默认进入待审核状态
- 管理员审核通过后，照片才会展示在用户系统中
- 照片文件存储在 MinIO 中
- MySQL 只保存照片信息和照片访问地址

## 项目结构

### 前端项目

```text
phote-vue3
├── src
│   ├── components
│   │   ├── Login.vue
│   │   ├── UserHome.vue
│   │   └── admin.vue
│   ├── router
│   │   └── index.js
│   ├── stores
│   │   └── auth.js
│   ├── utils
│   │   └── request.js
│   ├── App.vue
│   └── main.js
├── vite.config.js
└── package.json
```

### 后端项目

```text
photo
├── src/main/java/com/dzw/ai/photo
│   ├── config
│   │   ├── MinioConfig.java
│   │   ├── SecurityConfig.java
│   │   └── WebConfig.java
│   ├── controller
│   │   ├── AdminLoginController.java
│   │   ├── ApiChatController.java
│   │   ├── UserController.java
│   │   └── photoController.java
│   ├── mapper
│   ├── pojo
│   ├── security
│   │   ├── LoginUser.java
│   │   └── SecurityLoginHelper.java
│   └── service
├── src/main/resources
│   ├── mapper
│   └── application.yaml
└── pom.xml
```

## 核心流程

### 用户上传照片流程

```text
用户选择图片
↓
前端通过 Axios 上传到 /photo/upload
↓
后端接收 MultipartFile
↓
图片上传到 MinIO
↓
MySQL 保存照片信息和 MinIO 访问地址
↓
照片状态为待审核
↓
管理员审核通过后，用户界面展示照片
```

### 登录权限流程

```text
前端提交账号密码
↓
后端查询数据库验证账号密码
↓
验证成功后写入 Session
↓
同时写入 Spring Security 登录上下文
↓
后续接口根据角色判断访问权限
```

### 智能问答流程

```text
用户输入问题
↓
前端请求 /chat/ask
↓
后端调用 DeepSeek API
↓
解析 AI 返回内容
↓
前端展示回答
```

## 主要接口

### 登录接口

| 功能 | 请求方式 | 接口 |
| --- | --- | --- |
| 管理员登录 | POST | `/api/adminLogin` |
| 用户登录 | POST | `/user/login` |
| 退出登录 | POST | `/logout` |

### 用户接口

| 功能 | 请求方式 | 接口 |
| --- | --- | --- |
| 查询用户个人信息 | GET | `/user/toUserMain` |
| 修改用户信息 | PUT | `/user/updateById` |
| 查询我的照片 | GET | `/photo/my` |
| 上传照片 | POST | `/photo/upload` |
| 删除我的照片 | DELETE | `/photo/user/delete` |
| 智能问答 | POST | `/chat/ask` |

### 管理员接口

| 功能 | 请求方式 | 接口 |
| --- | --- | --- |
| 查询管理员信息 | GET | `/api/toAdminMain` |
| 修改管理员信息 | PUT | `/api/updateById` |
| 查询所有用户 | GET | `/api/adminLogin/all` |
| 新增用户 | POST | `/api/adminLogin/insert` |
| 删除用户 | DELETE | `/api/adminLogin/delete` |
| 新增管理员 | POST | `/api/insert` |
| 删除管理员 | DELETE | `/api/delete` |
| 查询待审核照片 | GET | `/photo/admin/pending` |
| 通过照片审核 | PUT | `/photo/admin/approve` |
| 拒绝照片审核 | PUT | `/photo/admin/reject` |
| 删除照片 | DELETE | `/photo/admin/delete` |

## 环境准备

### 后端环境

- JDK 17
- Maven
- MySQL
- MinIO

### 前端环境

- Node.js
- npm

## 配置说明

后端配置文件位置：

```text
photo/src/main/resources/application.yaml
```

主要配置包括：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/photo?useSSL=false&serverTimezone=UTC
    username: root
    password: 123456

minio:
  endpoint: "http://localhost:9000"
  public-endpoint: "http://localhost:9000"
  access-key: "minioadmin"
  secret-key: "minioadmin"
  bucket-name: "photo"

deepseek:
  api:
    url: "https://api.deepseek.com/chat/completions"
    model: "deepseek-v4-flash"
```

`deepseek.api.key` 需要配置为自己的 DeepSeek API Key。

## 运行项目

### 启动 MinIO

如果使用 Docker：

```powershell
docker run -d --name minio `
  -p 9000:9000 `
  -p 9001:9001 `
  -e "MINIO_ROOT_USER=minioadmin" `
  -e "MINIO_ROOT_PASSWORD=minioadmin" `
  -v C:\ai-agent\minio-data:/data `
  quay.io/minio/minio server /data --console-address ":9001"
```

MinIO 控制台地址：

```text
http://localhost:9001
```

默认账号密码：

```text
minioadmin / minioadmin
```

### 启动后端

进入后端项目目录：

```powershell
cd C:\ai-agent\photo
.\mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

### 启动前端

进入前端项目目录：

```powershell
cd C:\ai-agent\phote-vue3
npm install
npm run dev
```

前端默认地址：

```text
http://127.0.0.1:5173
```

## 数据库说明

项目主要包含三类数据：

- 管理员信息
- 用户信息
- 照片信息

照片表中建议保存：

```text
id
user_id
photo_name
photo_url
photo_type
photo_size
status
review_admin_id
review_time
reject_reason
create_time
update_time
```

其中 `status` 可用于表示审核状态：

```text
0：待审核
1：审核通过
2：审核拒绝
```

## 项目特点

- 前后端分离开发
- 使用 Pinia 管理登录状态
- 使用 Axios 统一请求后端接口
- 使用 Spring Security 控制用户和管理员权限
- 使用 MinIO 存储照片文件
- 使用 MyBatis 操作 MySQL 数据库
- 接入 DeepSeek API 实现智能问答
- 管理员审核通过后用户才能看到照片

## 后续可优化方向

- 使用 BCrypt 加密密码
- 使用 JWT 替代 Session
- 增加分页查询
- 增加照片分类和搜索
- 增加用户注册功能
- 增加管理员列表查询
- 增加日志记录和异常统一处理
- 将 MinIO 和 MySQL 使用 Docker Compose 统一部署
