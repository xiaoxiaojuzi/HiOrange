"""
LangGraph 编排：根据请求拼 prompt，通过 agent.llm（init_chat_model）调用 DeepSeek，解析出 canGoOut 与 reasons。
"""
import json
from typing import List

from langchain_core.messages import HumanMessage, SystemMessage
from langgraph.graph import StateGraph, END

from agent import llm
from prompt import build_messages
from schemas import EvaluateRequest, EvaluateResponse


def _messages_to_langchain(messages: List[dict]) -> list:
    """将 [{"role":"system","content":...}, {"role":"user","content":...}] 转为 LangChain 消息。"""
    out = []
    for m in messages:
        role, content = m.get("role", "user"), (m.get("content") or "").strip()
        if role == "system":
            out.append(SystemMessage(content=content))
        else:
            out.append(HumanMessage(content=content))
    return out


def _parse_model_output(content: str) -> EvaluateResponse:
    """从模型回复中解析 JSON：canGoOut, reasons。"""
    content = (content or "").strip()
    # 先尝试整段解析
    candidates = [content]
    if "{" in content:
        candidates.append(content[content.find("{"):])
    for raw in candidates:
        try:
            data = json.loads(raw)
            if isinstance(data, dict) and "canGoOut" in data:
                can_go_out = bool(data.get("canGoOut", False))
                reasons = data.get("reasons")
                if not isinstance(reasons, list):
                    reasons = [str(reasons)] if reasons else ["无法解析建议原因"]
                reasons = [str(r).strip() for r in reasons if r]
                if not reasons:
                    reasons = ["暂无原因说明"]
                return EvaluateResponse(canGoOut=can_go_out, reasons=reasons)
        except (json.JSONDecodeError, TypeError):
            continue
    return EvaluateResponse(
        canGoOut=False,
        reasons=[f"模型输出解析失败: {content[:200]}"],
    )


def call_deepseek(req: EvaluateRequest) -> EvaluateResponse:
    """
    拼 prompt，通过 agent.llm（init_chat_model）调用 DeepSeek，解析得到 canGoOut 与 reasons。
    """
    messages = build_messages(req)
    lc_messages = _messages_to_langchain(messages)
    response = llm.invoke(lc_messages)
    content = (response.content or "").strip()
    return _parse_model_output(content)


# LangGraph 版本：单节点图，节点内调用 DeepSeek
def _evaluate_node(state: dict) -> dict:
    req = state["request"]
    result = call_deepseek(req)
    return {"response": result}


def build_evaluate_graph():
    """构建 LangGraph：输入 request -> evaluate 节点 -> 输出 response。"""
    workflow = StateGraph(dict)

    workflow.add_node("evaluate", _evaluate_node)
    workflow.set_entry_point("evaluate")
    workflow.add_edge("evaluate", END)

    return workflow.compile()


def evaluate_with_graph(req: EvaluateRequest) -> EvaluateResponse:
    """通过 LangGraph 编排执行 evaluate（当前图仅单节点调用 DeepSeek）。"""
    graph = build_evaluate_graph()
    result = graph.invoke({"request": req})
    return result["response"]
