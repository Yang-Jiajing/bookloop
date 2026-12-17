# 架构说明

本文基于公开整理后的代码描述当前实现，不把规划中的能力写成已完成能力。

## 1. 总体结构

```mermaid
graph TB
    SPA["Vue 3 + TypeScript<br/>Element Plus / Pinia / Vue Router"]
    API["Spring Boot 2.7<br/>context-path: /api"]
    DB[(MySQL 8.0+)]
    Redis[(Redis · 可选扩展)]
    SMTP[SMTP 邮件]
    AMap[高德地图]
    Alipay[支付宝沙箱]
    JuHe[聚合数据]

    SPA -->|Axios / JWT| API
    API -->|MyBatis Plus| DB
    API -.->|TokenService 当前未接入认证| Redis
    API -.-> SMTP
    API -.-> AMap
    API -.-> Alipay
    API -.-> JuHe
```

- 前端为单页应用，开发环境由 Vite 将 `/api` 代理到 `http://localhost:8080`。
- 后端按 `controller → service → mapper → entity` 分层，统一返回 `Result<T>`。
- 数据库为 MySQL；`database/schema.sql` 包含表结构和 `v_book_detail` 视图。
- 邮件、地图、聚合数据、支付宝均通过配置读取凭据；公开仓库只保留环境变量占位符。

## 2. 后端模块

| 层 | 主要文件/目录 | 职责 |
| --- | --- | --- |
| 认证 | `interceptor/AuthInterceptor`、`interceptor/RoleInterceptor`、`filter/AdminFilter` | 解析 JWT、校验用户状态与 `login_token`、按角色拦截 |
| 用户 | `UserController`、`UserServiceImpl` | 注册、登录、邮箱验证码、资料/密码/邮箱修改、位置设置 |
| 书籍 | `BookController`、`BookServiceImpl` | 发布、编辑、上下架、补货、分页搜索、详情、推荐 |
| 书籍信息/ISBN | `BookInfoController`、`BookIsbnServiceImpl`、`IsbnVerificationServiceImpl` | ISBN 查询、提交、投票、异常内容检测与置信度 |
| 购物车 | `CartController`、`CartServiceImpl` | 购物车增删改查与清空 |
| 订单 | `OrderController`、`OrderServiceImpl`、`AlipayServiceImpl` | 下单、支付、发货、收货、面交、取消、纠纷、退款 |
| 评价 | `ReviewController`、`ReviewServiceImpl` | 订单评价与书籍评价查询 |
| 消息 | `MessageController`、`MessageServiceImpl` | 站内消息/会话、未读数、已读状态 |
| 收藏 | `FavoriteController`、`FavoriteServiceImpl` | 收藏、取消、查询、检查状态 |
| 课程 | `CourseController`、`CourseService`、`BookCourseRelationService` | 课程管理与书籍关联 |
| 管理 | `AdminController` | 统计、用户、书籍、订单、纠纷管理 |
| 地图 | `MapController`、`AMapServiceImpl` | 路线、地理编码、逆地理编码、距离、POI 搜索 |
| 上传/邮件 | `UploadController`、`EmailController`、`EmailServiceImpl` | 本地文件上传、验证码邮件发送 |

## 3. 认证与权限

1. 用户通过用户名/密码或邮箱验证码登录。
2. `UserServiceImpl` 生成 JWT，并把该 token 写入 `user.login_token`。
3. `AuthInterceptor` 在除登录/注册/邮件验证码/静态资源/Swagger 之外的请求中读取 `Authorization: Bearer ...`。
4. 拦截器解析 JWT 并查询用户，要求 token 与 `user.login_token` 一致，从而实现“后登录使旧 token 失效”的单点登录。
5. `RoleInterceptor` 读取控制器/方法上的 `@RequireRole`；`AdminFilter` 对 `/admin/**` 再做一次角色检查。
6. `AuthInterceptor` 把 `currentUser` 和 `userId` 写入 request，供控制器使用。

**注意：** 当前认证与 `TokenServiceImpl`（Redis）未连接；Redis 相关类保留但并非认证必需。JWT 签名密钥在 `JwtUtil` 启动时随机生成，重启后旧 token 会失效。

## 4. 书籍与推荐

- `Book` 实体的数据库列名为 `title`、`cover_image`、`images`、`stock`、`view_count` 等；代码使用 `bookName`、`coverImage`、`detailImages` 等属性并通过 `@TableField`/`@JsonProperty` 映射。
- 分页搜索支持关键词、分类、价格区间、成色和排序；具体条件在 `BookServiceImpl.pageBooks` 中组装。
- 浏览行为写入 `book_view` 的 `(user_id, book_id)` 唯一记录；下单会复购计数。
- `RecommendationServiceImpl` 的推荐分数：
  - 浏览权重 `1.0`，购买权重 `5.0`；
  - 从兴趣最高的若干书籍关联课程，找同课程其他书籍（权重 `0.7`）；
  - 再扩展到同学院其他课程的书籍（权重 `0.7`）；
  - 无行为/无结果时降级为按 `view_count` 排序的在售热门书籍。
- 当前实现是规则/启发式推荐，不是机器学习模型；代码中的梯队命名与注释存在历史演进痕迹，理解时应以实际调用逻辑为准。

## 5. 订单、支付与纠纷

- 订单状态：`PENDING → PAID → SHIPPED → COMPLETED`；另有 `CANCELLED`、`REFUNDED`。
- 下单时校验书籍为 `AVAILABLE`、计算总额、保存订单并移除对应用户的购物车记录。
- 支付动作扣减库存，库存为 0 时将书籍置为 `SOLD`；发货支持邮寄单号校验；买家确认收货后面交/邮寄订单完成。
- 支付宝相关流程包含创建支付链接、异步通知、同步回跳、查询和分账接口，使用 RSA2 签名。正式使用前必须审查回调验签、幂等、订单状态竞态与资金安全。
- 纠纷状态：`NO_DISPUTE / IN_DISPUTE / RESOLVED`；处理结果包括退款买家、拒绝退款；管理员可查询和处理。

## 6. ISBN 与课程

- `book_isbn`、`book_isbn_submission`、`book_isbn_vote` 记录社区提交、投票与置信度；`BookIsbnServiceImpl` 对书名长度、测试数据、非法字符、未来出版日期做异常检测，并根据提交次数与完整度计算分数。
- `isbn_verification`、`isbn_vote` 是另一套按书籍 ID 的验证投票记录。
- `course` 通过 `isbn_list`（冗余字段）与 `book_course_relation`（多对多关系）关联书籍。
- 聚合数据的图书接口被实现为可选示例；代码注释已说明该 API 的 ISBN 匹配能力有限，接入前需要换用可靠数据源并核对数据授权。

## 7. 数据模型

主要表：

- 用户：`user`
- 书籍：`book`、`book_view`、`cart`、`favorite`、`review`
- 交易：`order`（及纠纷、退款相关字段）
- 互动：`message`
- 课程：`course`、`book_course_relation`
- ISBN：`book_isbn`、`book_isbn_submission`、`book_isbn_vote`、`isbn_verification`、`isbn_vote`
- 验证码：`email_verification_codes`
- 视图：`v_book_detail`

所有表结构见 `database/schema.sql`。**该文件不含任何真实用户、订单、消息或测试数据。**

## 8. 工程取舍与已知限制

1. **采用经典分层与 MyBatis Plus**：开发速度快、便于理解，适合课程/毕业设计；代价是部分业务逻辑集中在 Service，注释和重复代码较多。
2. **规则推荐**：可解释、无需训练数据；权重是经验值，未做离线评估或 A/B 实验，不应宣称有“模型效果”。
3. **认证实现**：DB 单点登录 token 简单直观，但会产生同步写和 token 活跃度问题；Redis 方案尚未接入。
4. **密码安全**：当前仍以明文比较，必须先改成强哈希再面向真实用户。
5. **第三方集成**：地图、支付、邮件、ISBN 由外部服务提供；评测/演示需要自备沙箱与密钥。
6. **测试**：后端仅保留 Spring 上下文测试，且依赖本地数据库；前端自动化测试已从公开整理版中移除，因为原测试依赖与用例不匹配。
