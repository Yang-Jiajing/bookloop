# 第三方组件说明

本项目的原始代码与原创文档/插图按 **GPL-3.0-only** 许可证发布。下列第三方组件仍归其各自版权方所有，并按各自许可证提供；本文件只是便于查阅的说明，不替代上游许可证文本，也不是法律意见。

## 后端（Maven 直接依赖）

| 组件 | 版本 | 许可证（以项目 POM/上游为准） |
| --- | --- | --- |
| Spring Boot Starter（Web、Validation、Mail、Data Redis、Test） | 2.7.14 | Apache-2.0 |
| MyBatis Plus Boot Starter | 3.5.3.1 | Apache-2.0 |
| MySQL Connector/J | 由 Spring Boot 管理 | GPL-2.0（带 FOSS Exception，使用前请核对版本条款） |
| Lombok | 1.18.30 | MIT |
| JJWT（api / impl / jackson） | 0.11.5 | Apache-2.0 |
| Spring Security Crypto | 由 Spring Boot 管理 | Apache-2.0 |
| Hutool All | 5.8.20 | Mulan PSL v2 |
| FastJSON | 1.2.83 | Apache-2.0 |
| Springfox Boot Starter | 3.0.0 | Apache-2.0 |

## 前端（npm 直接依赖）

| 组件 | 许可证 |
| --- | --- |
| Vue、Vue Router、Pinia、pinia-plugin-persistedstate | MIT |
| Element Plus 与 `@element-plus/icons-vue` | MIT |
| Axios | MIT |
| html5-qrcode | MIT |
| Vite、`@vitejs/plugin-vue` | MIT |
| TypeScript | Apache-2.0 |

完整传递依赖与许可证可在 `frontend/package-lock.json` 以及构建时解析的 Maven 依赖中查看；发布二进制/容器镜像时请按各许可证保留必要的版权与许可声明。

## 外部服务

- 高德地图 API、支付宝、聚合数据、SMTP 服务由对应服务方提供，使用前需遵守其服务条款、配额与数据合规要求。
- 本项目不包含第三方图片、字体或音乐素材；前端轮播图、默认书籍封面和图标为仓库内原创 SVG。

## 公开整理说明

公开整理时移除了原项目中的真实凭据、用户/订单/消息数据、上传图片以及可能包含学校名称或个人信息的照片。若你重新引入任何第三方素材或数据，请自行确认授权并在本文件中补充记录。
