package com.hiorange.advice;

import com.hiorange.events.EventDto;
import com.hiorange.events.EventsService;
import com.hiorange.session.SessionFilter;
import com.hiorange.session.SessionService;
import com.hiorange.session.SessionData;
import com.hiorange.weather.WeatherResult;
import com.hiorange.weather.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 外出建议：GET /api/advice 聚合当前时间、默认地址、每种类型最新一条喂养记录、天气，
 * 调用 LangGraph 评估是否可出门，返回 canGoOut 与 reasons。
 */
@RestController
public class AdviceController {

    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final WeatherResult NO_WEATHER = new WeatherResult(null, null, null, null, null, null);

    private final SessionService sessionService;
    private final EventsService eventsService;
    private final WeatherService weatherService;
    private final AdviceEvaluateService adviceEvaluateService;

    public AdviceController(SessionService sessionService,
                            EventsService eventsService,
                            WeatherService weatherService,
                            AdviceEvaluateService adviceEvaluateService) {
        this.sessionService = sessionService;
        this.eventsService = eventsService;
        this.weatherService = weatherService;
        this.adviceEvaluateService = adviceEvaluateService;
    }

    @GetMapping("/api/advice")
    public ResponseEntity<AdviceResult> getAdvice(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) {
            return ResponseEntity.badRequest().build();
        }

        SessionData session = sessionService.getOrCreate(sessionId);
        String defaultAddress = session.getDefaultAddress();

        String currentTime = ZonedDateTime.now(ZoneId.systemDefault()).format(ISO_FORMAT);
        List<EventDto> latestEvents = eventsService.getLatestEventPerType(sessionId);
        WeatherResult weather = defaultAddress != null && !defaultAddress.isBlank()
                ? weatherService.getWeatherByCityName(defaultAddress).orElse(NO_WEATHER)
                : NO_WEATHER;
        String sunsetAt = null;

        EvaluateInput input = new EvaluateInput(currentTime, defaultAddress, latestEvents, weather, sunsetAt);
        AdviceResult result = adviceEvaluateService.evaluate(input);
        return ResponseEntity.ok(result);
    }
}
