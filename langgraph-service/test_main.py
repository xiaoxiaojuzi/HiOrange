"""
API 测试：/health、/evaluate。call_deepseek 使用 mock，不调用真实 DeepSeek。
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import patch

from main import app
from schemas import EvaluateResponse


@pytest.fixture
def client():
    return TestClient(app)


def test_health_returns_ok(client):
    """GET /health 返回 200 与 status ok。"""
    resp = client.get("/health")
    assert resp.status_code == 200
    assert resp.json() == {"status": "ok"}


def test_evaluate_returns_can_go_out_and_reasons(client):
    """POST /evaluate 返回 canGoOut 与 reasons（mock call_deepseek）。"""
    stub = EvaluateResponse(canGoOut=True, reasons=["天气适宜，可出门"])
    with patch("main.call_deepseek", return_value=stub):
        resp = client.post(
            "/evaluate",
            json={
                "currentTime": "2025-02-02T14:00:00Z",
                "defaultAddress": "北京",
                "events": [],
                "weather": {"temperature": "5", "weather": "晴"},
                "sunsetAt": "2025-02-02T17:30:00Z",
            },
        )
    assert resp.status_code == 200
    data = resp.json()
    assert data["canGoOut"] is True
    assert "reasons" in data
    assert len(data["reasons"]) >= 1


def test_evaluate_accepts_minimal_body(client):
    """POST /evaluate 接受空/最简请求体。"""
    stub = EvaluateResponse(canGoOut=False, reasons=["暂无喂养记录，仅根据天气判断"])
    with patch("main.call_deepseek", return_value=stub):
        resp = client.post("/evaluate", json={})
    assert resp.status_code == 200
    assert "canGoOut" in resp.json()
    assert "reasons" in resp.json()
