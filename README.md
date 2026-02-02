# HiOrange

面向带娃家庭的喂养记录与外出建议应用（MVP）。技术栈：React 前端、Spring Boot 后端、Python LangGraph 服务。设计见 [docs/plans/2025-02-02-hiorange-mvp-design.md](docs/plans/2025-02-02-hiorange-mvp-design.md)。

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
