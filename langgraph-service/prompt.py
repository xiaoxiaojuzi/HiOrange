"""
外出建议规则（设计 3.1、3.2）与 prompt 拼装，供 DeepSeek 综合判断是否可出门。
"""
from typing import Optional

from schemas import EvaluateRequest, EventInput, WeatherInput

RULES_SYSTEM = """你是一个带娃家庭的「能否出门」建议助手。根据以下规则，综合「喂养/护理记录」与「天气/环境」判断当前是否适合带宝宝出门，并给出 1～3 条简短原因（中文）。

## 喂养/护理记录规则（3.1）
- 母乳/配方奶：以记录的 endTime 为「吃完」时间，吃完后 30 分钟内不建议出门。
- 换尿布：以 changeTime 为「换完」时间，换完 10 分钟内不建议出门（可选）。
- 睡眠：以 endTime 为「睡醒」时间，刚睡醒 15 分钟内不建议出门（可选）。
- 多条同时命中时，以最晚可出门时间为准。

## 天气/环境规则（3.2）
- 温度：低于 0°C 或高于 35°C 不宜出门。
- 降水：当前或短时有雨/雪不宜出门。
- 风力：过大不宜出门。
- 空气质量：AQI 超过 150 不宜出门。
- 日落：太阳下山前 30 分钟不宜出门（若当前时间在「日落时间 − 30 分钟」到「日落时间」之间则不宜出门）。

请仅根据给定输入和上述规则回答，不要编造数据。若无喂养记录，可仅根据天气判断并在原因中说明。
"""


def _events_text(req: EvaluateRequest) -> str:
    if not req.events:
        return "（暂无喂养/护理记录）"
    lines = []
    for i, e in enumerate(req.events, 1):
        parts = [f"  {i}. type={e.type}"]
        if e.startTime:
            parts.append(f"startTime={e.startTime}")
        if e.endTime:
            parts.append(f"endTime={e.endTime}")
        if e.durationLeft is not None:
            parts.append(f"durationLeft={e.durationLeft}min")
        if e.durationRight is not None:
            parts.append(f"durationRight={e.durationRight}min")
        if e.amount is not None:
            parts.append(f"amount={e.amount}ml")
        if e.changeTime:
            parts.append(f"changeTime={e.changeTime}")
        if e.status:
            parts.append(f"status={e.status}")
        if e.redBottom is not None:
            parts.append(f"redBottom={e.redBottom}")
        lines.append(", ".join(parts))
    return "\n".join(lines) if lines else "（暂无）"


def _weather_text(w: Optional[WeatherInput]) -> str:
    if not w:
        return "（暂无天气数据）"
    parts = []
    if w.temperature is not None:
        parts.append(f"温度 {w.temperature}°C")
    if w.weather:
        parts.append(f"天气 {w.weather}")
    if w.windDirection or w.windPower:
        parts.append(f"风 {w.windDirection or ''} {w.windPower or ''}".strip())
    if w.humidity is not None:
        parts.append(f"湿度 {w.humidity}%")
    if w.reportTime:
        parts.append(f"发布时间 {w.reportTime}")
    return ", ".join(parts) if parts else "（暂无）"


def build_user_prompt(req: EvaluateRequest) -> str:
    """将请求拼成给 DeepSeek 的用户 prompt。"""
    sections = [
        f"当前时间：{req.currentTime or '未提供'}",
        f"默认地址（城市）：{req.defaultAddress or '未提供'}",
        f"日落时间：{req.sunsetAt or '未提供'}",
        "",
        "## 喂养/护理记录（events）",
        _events_text(req),
        "",
        "## 天气数据",
        _weather_text(req.weather),
    ]
    return "\n".join(sections)


def build_messages(req: EvaluateRequest) -> list[dict[str, str]]:
    """供 DeepSeek chat 使用的 messages：system + user。"""
    return [
        {"role": "system", "content": RULES_SYSTEM},
        {
            "role": "user",
            "content": "请根据上述规则和以下输入，判断当前是否适合带宝宝出门。\n\n"
            + build_user_prompt(req)
            + "\n\n请严格按以下 JSON 格式回复，不要包含其他文字：\n"
            '{"canGoOut": true或false, "reasons": ["原因1", "原因2"]}',
        },
    ]
