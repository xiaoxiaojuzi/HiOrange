"""
AI Agent：从 .env 加载 DEEPSEEK_API_KEY，使用 init_chat_model 初始化 DeepSeek 模型。
"""
from dotenv import load_dotenv
from langchain.chat_models import init_chat_model

# 先加载 .env，再初始化 LLM（init_chat_model 会读 DEEPSEEK_API_KEY）
load_dotenv()

llm = init_chat_model("deepseek:deepseek-chat")
