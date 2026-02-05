# HiOrange

面向带娃家庭的喂养记录与外出建议应用（MVP）。技术栈：React 前端、Spring Boot 后端、Python LangGraph 服务。设计见 [docs/plans/2025-02-02-hiorange-mvp-design.md](docs/plans/2025-02-02-hiorange-mvp-design.md)。

## Docker 一键启动

在项目根目录执行：

```bash
# 在.env，填写 AMAP_KEY、DEEPSEEK_API_KEY 后天气与外出建议才可用

DEEPSEEK_API_KEY=xxxx AMAP_KEY=xxxx  docker-compose up -d
docker-compose up -d --build backend
```

- 前端：http://localhost:3000  
- 后端 API：http://localhost:8080  
- LangGraph：http://localhost:8000  

停止：`docker compose down`。

若未创建 `.env` 就执行 `docker compose up`，Docker 可能创建名为 `.env` 的目录，后端无法读取 key；建议先执行 `touch .env` 或 `cp .env.example .env`。

## 后端（Spring Boot）

### 运行

```bash
cd backend
mvn spring-boot:run
```

默认端口：`8080`。启动后可访问：`http://localhost:8080/api/health`。

### 运行测试

```bash
cd backend
mvn test
```

运行全部单元测试与集成测试。

## Git pre-commit 钩子

提交前会自动执行：`backend` 下 `mvn clean test`（编译 + 测试），失败则中止提交。

**安装（首次克隆或未安装时）：**

```bash
cp scripts/git-hooks/pre-commit .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

钩子脚本位于 `scripts/git-hooks/pre-commit`，可随仓库一起版本管理。

## Git pre-push 钩子（gitleaks）

Push 前会使用 **gitleaks** 扫描仓库，若检测到疑似秘钥或敏感信息则中止 push，避免泄露。

**前置：安装 gitleaks**

- macOS: `brew install gitleaks`
- 其他方式见：https://github.com/gitleaks/gitleaks#installation

**安装 hook（首次或未安装时）：**

```bash
cp scripts/git-hooks/pre-push .git/hooks/pre-push
chmod +x .git/hooks/pre-push
```

之后每次 `git push` 都会先执行 `gitleaks detect`；若发现敏感信息，push 会被拒绝并提示移除。
