# Python 3.13，uv 安装依赖，uvicorn 运行
FROM python:3.13-slim

WORKDIR /app

# 安装 uv
COPY --from=ghcr.io/astral-sh/uv:latest /uv /usr/local/bin/uv

COPY pyproject.toml uv.lock* README.md ./
COPY agent.py graph.py main.py prompt.py schemas.py ./

# 只装依赖，不安装项目（hatchling 仍需 README.md 做元数据校验）
RUN uv sync --no-install-project --no-dev

EXPOSE 8000
ENV PYTHONUNBUFFERED=1
CMD ["uv", "run", "uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
