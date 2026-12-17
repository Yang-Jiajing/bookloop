# BookLoop（看书来）· 校园二手书交易平台

<p align="center">
  <img src="frontend/public/img/banner-1.svg" alt="BookLoop 书本轮播插画" width="100%">
</p>

一个面向校园闲置书籍流转的全栈项目：**Vue 3 + TypeScript + Element Plus** 前端，**Spring Boot + MyBatis Plus + MySQL** 后端，包含书籍发布、检索、购物车、订单、评价、收藏、站内消息、课程与书籍关联、管理后台等模块。

> 这是毕业设计/教学示例项目的公开整理版，**不是生产级交易系统**。公开仓库不包含真实用户数据、上传图片或任何 API、邮箱、数据库、支付密钥。接入第三方服务前请阅读 [SECURITY.md](SECURITY.md) 与 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。

## 功能概览

| 模块 | 内容 |
| --- | --- |
| 用户与认证 | 用户名/密码登录、邮箱验证码注册/登录/重置密码、资料与密码修改、角色权限、单点登录 Token |
| 书籍 | 发布、编辑、上架/下架、库存补充、分页搜索、分类/价格/成色筛选、详情、我的发布 |
| 推荐 | 基于浏览记录与购买记录的个性化推荐 |
| 课程 | 课程创建与维护，课程与书籍多对多关联 |
| ISBN 辅助 | 图书信息查询、ISBN 提交与社区投票（聚合数据接口为可选示例接入） |
| 收藏与购物车 | 收藏、取消收藏、购物车增删改查 |
| 订单与支付 | 下单、购物车结算、支付宝沙箱支付、发货/收货/面交完成、取消、纠纷与退款流程 |
| 评价与消息 | 交易评价、站内消息/会话、未读数 |
| 地图与自提点 | 高德地图选点、地理编码/逆地理编码、路线与距离（需要自有 Key） |
| 管理后台 | 统计、用户管理、书籍管理、订单管理、纠纷处理 |
| 文件上传 | 图片上传与本地静态资源映射 |

## 技术栈

**前端**

- Vue 3、TypeScript、Vite 7
- Element Plus、Pinia、Vue Router
- Axios、html5-qrcode

**后端**

- Spring Boot 2.7.14、JDK 8
- MyBatis Plus 3.5.3.1
- MySQL 8.0+（原始结构来自 MySQL 9.3.0）
- Redis（代码保留 `TokenService`；当前认证链路使用数据库 `login_token`，Redis 非必需）
- JWT（jjwt 0.11.5）、Spring Security Crypto、Lombok、Hutool
- Springfox Swagger 3.0.0
- 可选：SMTP、高德地图、聚合数据、支付宝沙箱

## 架构

```mermaid
graph LR
    B[Browser] --> F["Vue 3 SPA<br/>Vite + Element Plus"]
    F -->|"/api/**"| A["Spring Boot<br/>context-path=/api"]
    A --> M[(MySQL 8.0+)]
    A -.-> R[(Redis · 可选扩展)]
    A -.-> S[SMTP]
    A -.-> AM[高德地图]
    A -.-> AL[支付宝沙箱]
    A -.-> JH[聚合数据]
```

后端按 `controller → service → mapper → MySQL` 分层；认证由 `AuthInterceptor` 解析 JWT，并从 `user.login_token` 校验单点登录状态。上传文件保存在 `upload.path` 对应的本地目录，通过 `/api/upload/**` 暴露。更细的模块说明见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 仓库结构

```text
.
├─ frontend/                 Vue 3 前端
│  ├─ src/
│  ├─ public/                原创占位图（无学校/个人信息）
│  ├─ .env.example
│  └─ package.json
├─ backend/                  Spring Boot 后端
│  ├─ src/main/java/
│  ├─ src/main/resources/
│  ├─ .env.example
│  └─ pom.xml
├─ database/
│  └─ schema.sql             仅表结构与视图，无测试/真实数据
├─ docs/
│  └─ ARCHITECTURE.md
├─ LICENSE                   GPL-3.0-only 官方全文
├─ SECURITY.md
├─ CONTRIBUTING.md
└─ THIRD-PARTY-NOTICES.md
```

## 快速开始

### 环境要求

- JDK 8
- Maven 3.6+
- Node.js 20.19+（推荐 22 LTS）与 npm
- MySQL 8.0+
- Redis（可选；当前认证使用数据库 `login_token`，Redis 相关代码保留作扩展）
- 可选第三方服务：SMTP 邮箱、高德地图、聚合数据、支付宝沙箱

### 1. 初始化数据库

```sql
CREATE DATABASE yjjtradeos CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

导入 `database/schema.sql`。该文件只有结构，没有内置账号或演示数据，因此首次启动后需要自行注册用户；如需管理员，请先注册普通账号，再执行：

```sql
UPDATE `user` SET role = 'ADMIN' WHERE username = '你的用户名';
```

> 前端注册流程需要邮箱验证码。本地暂未配置 SMTP 时，可先用 Swagger/接口工具调用 `POST /api/user/register` 创建本地测试账号（请求体字段：`studentId`、`username`、`password`、`nickname`、`phone`、`email`），再执行上面的角色更新 SQL。

### 2. 配置并启动后端

后端配置已改为读取环境变量，真实值不要写入仓库。变量清单见 [backend/.env.example](backend/.env.example)。在 PowerShell 中示例：

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的本机数据库密码"
$env:MAIL_USERNAME = ""        # 不需要邮件功能时可留空
$env:MAIL_PASSWORD = ""        # 授权码同样通过环境变量提供
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080/api`。Swagger 文档：<http://localhost:8080/api/swagger-ui.html>。

### 3. 配置并启动前端

```powershell
cd frontend
Copy-Item .env.example .env.local
npm ci
npm run dev
```

访问 <http://localhost:5000>。开发环境下 Vite 会把 `/api` 代理到 `http://localhost:8080`。需要地图功能时，在 `.env.local` 中填写 `VITE_AMAP_JS_KEY` 与 `VITE_AMAP_SECURITY_CODE`。

生产构建：

```powershell
npm run build
```

## 环境变量

| 文件 | 变量 | 说明 |
| --- | --- | --- |
| `backend/.env.example` | `DB_*` | MySQL 连接；必须自行设置 |
| `backend/.env.example` | `REDIS_*` | Redis 连接；默认本机 |
| `backend/.env.example` | `MAIL_*` | 验证码邮件；未配置时邮件接口不可用 |
| `backend/.env.example` | `UPLOAD_PATH` | 上传文件保存目录 |
| `backend/.env.example` | `JUHE_*` | 图书查询（可选） |
| `backend/.env.example` | `AMAP_WEB_API_KEY` | 后端地图服务（可选） |
| `backend/.env.example` | `ALIPAY_*` | 支付宝沙箱/正式环境参数（可选） |
| `frontend/.env.example` | `VITE_API_BASE_URL` | 生产环境后端地址 |
| `frontend/.env.example` | `VITE_AMAP_JS_KEY`、`VITE_AMAP_SECURITY_CODE` | 前端地图（可选） |

> 后端不会自动加载 `.env` 文件；请把变量设置为操作系统/IDE/部署平台的环境变量。

## 开发与验证

- 前端：`npm run dev`、`npm run build`
- 后端：`mvn spring-boot:run`、`mvn test`（`contextLoads` 需要可用的本地 MySQL/Redis 等配置）
- 数据库结构：`database/schema.sql`
- 本仓库未运行真实用户数据集的回放或压测；测试结果和性能数据需按你的本机/目标环境重新验证。

本次公开整理在本地做过以下验证（不构成后续版本的保证）：

- 前端生产构建：`npm run build` 通过（Node 22、Vite 7.3.1；仅有大 chunk 警告）。
- 后端主代码编译：JDK 8 下 `mvn -o -DskipTests compile` 通过。
- 后端集成测试未运行：`YjjtradeOsApplicationTests` 依赖本地 MySQL/Redis 等外部条件；本次没有启动数据库做端到端回放。

## 已知限制

- 当前密码存储与比较仍使用明文逻辑，部署到任何真实环境前应改为 BCrypt/Argon2 等强哈希（项目已引入 `spring-security-crypto`）。
- `JwtUtil` 在启动时随机生成签名密钥，重启后旧 Token 失效；如需固定密钥，应改为读取环境变量并做好密钥管理。
- CORS 当前允许任意来源且允许携带凭据，生产环境应配置明确白名单。
- `TokenService` 与 Redis 依赖尚未接入当前认证链路；当前登录状态由数据库 `user.login_token` 校验。
- 支付为支付宝沙箱示例，正式收款前需完成密钥管理、签名校验、回调验签、对账与风控。
- ISBN/聚合数据、高德地图、SMTP 均依赖外部服务与自有凭据；未配置时相应页面/接口不可用，不应视为完整功能。
- 上传文件存储在本地磁盘，生产环境建议接入对象存储并校验文件类型/大小。
- 前端没有自动化测试；后端只有 Spring 上下文加载测试。请根据交付需要自行补充测试。

## 许可证

本项目采用 **GNU General Public License v3.0 only（GPL-3.0-only）**，完整条款见 [LICENSE](LICENSE)。第三方依赖、字体、图片与服务仍受各自许可证/服务条款约束，详见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。

## 致谢

感谢 Spring Boot、Vue、Element Plus、MyBatis Plus 及其他开源项目；也感谢所有为校园二手书流转提供灵感的人。
