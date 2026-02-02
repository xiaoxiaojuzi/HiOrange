# HiOrange 前端

React 单页应用：设置默认地址、喂养记录（母乳/配方奶/尿布/睡眠）、外出建议。请求带 Cookie（credentials: 'include'）与后端会话关联。

## 环境

- Node 18+
- 后端 API 地址：`.env` 中 `VITE_API_URL`（默认 `http://localhost:8080`）

```bash
cp .env.example .env
# 如需修改 API 地址，编辑 .env 中的 VITE_API_URL
```

## 安装与运行

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`（或 Vite 提示的地址）。

## 路由

- `/`、`/settings`：设置（默认城市）
- `/events`：喂养记录（母乳/配方奶/尿布/睡眠 分 Tab）
- `/advice`：外出建议（「现在能出门吗？」）

## 构建

```bash
npm run build
```

产物在 `dist/`，可部署到静态托管或由后端提供静态资源。
