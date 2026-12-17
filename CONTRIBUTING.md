# 贡献指南

欢迎提交 Issue 和 Pull Request。

## 开发流程

1. Fork 本仓库并创建分支：`git checkout -b feature/your-change`。
2. 安装依赖并遵循现有目录结构，不提交 `node_modules/`、构建产物、上传文件或真实数据。
3. 不要在代码、测试、截图或提交信息中包含密钥、Token、个人邮箱、手机号、学号或学校内部信息。
4. 修改后端 API 时同步更新前端调用或文档；修改数据库表结构时更新 `database/schema.sql`。
5. 提交前检查 diff，并尽可能运行相关构建/测试：

   ```powershell
   # 前端
   cd frontend
   npm run build

   # 后端
   cd backend
   mvn test
   ```

6. 在 Pull Request 中说明：改动内容、影响范围、验证方式与未验证项；涉及界面的改动请附脱敏后的截图。

## 提交信息

推荐 Conventional Commits 风格：

- `feat: ...`
- `fix: ...`
- `docs: ...`
- `refactor: ...`
- `test: ...`
- `chore: ...`

## 许可证

提交代码即表示你同意以 **GPL-3.0-only** 许可证发布你的贡献，并确认你有权提交相关内容。若引入第三方代码、图片、字体、音频或数据集，请同时提供来源与许可证信息，并更新 `THIRD-PARTY-NOTICES.md`。

## 行为约定

请保持讨论聚焦、尊重他人；不要公开张贴安全漏洞细节、私钥、个人数据或未经授权的项目材料。
