"""
pytest 配置：在加载 agent/graph 前 mock init_chat_model，避免测试依赖真实 DEEPSEEK_API_KEY。
"""
import pytest
from unittest.mock import MagicMock, patch

# 在 conftest 加载时立即 patch，确保 import main / graph 时 agent 得到 mock（不依赖 DEEPSEEK_API_KEY）
_mock_llm = MagicMock()
_patch_init = patch("langchain.chat_models.init_chat_model", return_value=_mock_llm)
_patch_init.start()


def pytest_sessionfinish(session, exitstatus):
    _patch_init.stop()
