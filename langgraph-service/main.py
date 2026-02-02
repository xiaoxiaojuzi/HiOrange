"""
LangGraph 服务入口：POST /evaluate，接收 Spring Boot 聚合的 currentTime、defaultAddress、events、weather、sunsetAt，
调用 DeepSeek 综合判断是否可出门，返回 canGoOut 与 reasons。DeepSeek API Key 从 .env 的 DEEPSEEK_API_KEY 读取。
"""
from dotenv import load_dotenv

# 先加载 .env（含 DEEPSEEK_API_KEY），再导入使用 agent 的模块
load_dotenv()

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

from graph import call_deepseek
from schemas import EvaluateRequest, EvaluateResponse

app = FastAPI(title="HiOrange LangGraph", description="外出建议 evaluate，调用 DeepSeek")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.post("/evaluate", response_model=EvaluateResponse)
def evaluate(req: EvaluateRequest) -> EvaluateResponse:
    """
    根据喂养记录、天气、日落等综合判断是否可出门。
    请求体与设计 2.5.1 一致；DeepSeek API Key 从 .env 的 DEEPSEEK_API_KEY 读取。
    """
    try:
        return call_deepseek(req)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/health")
def health():
    return {"status": "ok"}
