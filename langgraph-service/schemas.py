"""
请求/响应模型，与 Spring Boot EvaluateInput、AdviceResult 对应。
"""
from typing import List, Optional

from pydantic import BaseModel, Field


class WeatherInput(BaseModel):
    """天气数据（与 Spring Boot WeatherResult 对应）"""
    temperature: Optional[str] = None
    weather: Optional[str] = None
    windDirection: Optional[str] = None
    windPower: Optional[str] = None
    humidity: Optional[str] = None
    reportTime: Optional[str] = None


class EventInput(BaseModel):
    """单条喂养/护理记录（与 Spring Boot EventDto 对应）"""
    id: Optional[str] = None
    type: Optional[str] = None
    startTime: Optional[str] = None
    endTime: Optional[str] = None
    durationLeft: Optional[int] = None
    durationRight: Optional[int] = None
    amount: Optional[int] = None
    changeTime: Optional[str] = None
    status: Optional[str] = None
    redBottom: Optional[bool] = None
    poopColor: Optional[str] = None
    poopShape: Optional[str] = None


class EvaluateRequest(BaseModel):
    """POST /evaluate 请求体（设计 2.5.1）"""
    currentTime: Optional[str] = None
    defaultAddress: Optional[str] = None
    events: List[EventInput] = Field(default_factory=list)
    weather: Optional[WeatherInput] = None
    sunsetAt: Optional[str] = None


class EvaluateResponse(BaseModel):
    """POST /evaluate 响应"""
    canGoOut: bool
    reasons: List[str]
