# LangGraph 服务（外出建议 evaluate）

供 Spring Boot 调用的 HTTP 服务：接收聚合的 currentTime、defaultAddress、events、weather、sunsetAt，通过 **init_chat_model("deepseek:deepseek-chat")** 调用 DeepSeek 综合判断是否可出门，返回 `canGoOut` 与 `reasons`。

## 环境

- **Python 3.13**（见 `.python-version`）
- **包管理：uv**
- DeepSeek API Key 放在 **`.env`**：`DEEPSEEK_API_KEY=你的key`（由 `load_dotenv()` 加载）

```bash
cp .env.example .env
# 编辑 .env，填入 DEEPSEEK_API_KEY
```

## 安装与运行

```bash
cd langgraph-service
uv sync
uv run uvicorn main:app --host 0.0.0.0 --port 8000
```

## AI Agent

- **agent.py**：`load_dotenv()` 后使用 `init_chat_model("deepseek:deepseek-chat")` 初始化 LLM，供 graph 调用。
- **graph.py**：拼 prompt，通过 `agent.llm.invoke(messages)` 调用 DeepSeek，解析得到 canGoOut 与 reasons。

## 接口

- **POST /evaluate**：请求体见设计 2.5.1（currentTime、defaultAddress、events、weather、sunsetAt），响应 `{ "canGoOut": true|false, "reasons": ["..."] }`。
- **GET /health**：健康检查。

## 测试

无需配置 `DEEPSEEK_API_KEY`：conftest 会 mock `init_chat_model`，不调用真实 DeepSeek。

```bash
uv sync
uv run pytest test_main.py test_graph.py -v
```

- **test_main.py**：GET /health、POST /evaluate（mock `call_deepseek`）。
- **test_graph.py**：`_parse_model_output`、`_messages_to_langchain`、`call_deepseek`（mock `llm.invoke`）。

## 规则

喂养/护理与天气/环境规则见设计文档 3.1、3.2，写在 prompt 中由 DeepSeek 应用。
