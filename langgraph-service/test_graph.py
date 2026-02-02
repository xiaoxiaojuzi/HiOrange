"""
graph 模块测试：_parse_model_output 解析逻辑、call_deepseek 使用 mock llm。
"""
import pytest
from unittest.mock import MagicMock, patch

from schemas import EvaluateRequest, EvaluateResponse, EventInput, WeatherInput

# 测试 _parse_model_output 时直接引用（不触发 agent 加载）
import graph as graph_module


def test_parse_model_output_valid_json():
    """解析标准 JSON 得到 canGoOut 与 reasons。"""
    content = '{"canGoOut": false, "reasons": ["刚吃完奶，建议 30 分钟后再出门"]}'
    result = graph_module._parse_model_output(content)
    assert result.canGoOut is False
    assert result.reasons == ["刚吃完奶，建议 30 分钟后再出门"]


def test_parse_model_output_with_prefix_text():
    """解析带前缀文字的回复（仅取 JSON 部分）。"""
    content = '根据规则判断如下：\n{"canGoOut": true, "reasons": ["天气适宜"]}'
    result = graph_module._parse_model_output(content)
    assert result.canGoOut is True
    assert "天气适宜" in result.reasons


def test_parse_model_output_invalid_returns_fallback():
    """无效内容返回 canGoOut=False 与解析失败原因。"""
    result = graph_module._parse_model_output("不是 JSON")
    assert result.canGoOut is False
    assert len(result.reasons) >= 1
    assert "解析" in result.reasons[0] or "失败" in result.reasons[0]


def test_parse_model_output_empty_reasons_defaults():
    """reasons 为空时使用默认说明。"""
    content = '{"canGoOut": true, "reasons": []}'
    result = graph_module._parse_model_output(content)
    assert result.canGoOut is True
    assert result.reasons == ["暂无原因说明"]


def test_messages_to_langchain():
    """dict 消息转为 LangChain SystemMessage/HumanMessage。"""
    messages = [
        {"role": "system", "content": "你是助手"},
        {"role": "user", "content": "你好"},
    ]
    out = graph_module._messages_to_langchain(messages)
    assert len(out) == 2
    assert out[0].content == "你是助手"
    assert out[1].content == "你好"


@pytest.fixture
def sample_request():
    """最小合法 EvaluateRequest。"""
    return EvaluateRequest(
        currentTime="2025-02-02T14:00:00Z",
        defaultAddress="北京",
        events=[],
        weather=WeatherInput(temperature="5", weather="晴"),
        sunsetAt="2025-02-02T17:30:00Z",
    )


def test_call_deepseek_with_mocked_llm(sample_request):
    """call_deepseek 使用 mock llm.invoke 时返回解析结果。"""
    mock_response = MagicMock()
    mock_response.content = '{"canGoOut": false, "reasons": ["刚吃完奶"]}'
    with patch.object(graph_module.llm, "invoke", return_value=mock_response):
        result = graph_module.call_deepseek(sample_request)
    assert result.canGoOut is False
    assert "刚吃完奶" in result.reasons
