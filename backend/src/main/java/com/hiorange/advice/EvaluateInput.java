package com.hiorange.advice;

import com.hiorange.events.EventDto;
import com.hiorange.weather.WeatherResult;

import java.util.List;

/**
 * 外出建议评估的输入：当前时间、默认地址、喂养记录、天气、日落时间。
 * 供 AdviceEvaluateService 使用，与设计 2.5.1 的 evaluate 请求体对应。
 */
public record EvaluateInput(
        String currentTime,
        String defaultAddress,
        List<EventDto> events,
        WeatherResult weather,
        String sunsetAt
) {}
