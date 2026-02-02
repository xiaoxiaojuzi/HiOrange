package com.hiorange.advice;

import com.hiorange.client.LangGraphClient;
import com.hiorange.events.EventDto;
import com.hiorange.weather.WeatherResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class AdviceEvaluateServiceTest {

    @Autowired
    private AdviceEvaluateService adviceEvaluateService;

    @MockBean
    private LangGraphClient langGraphClient;

    @Test
    void evaluate_whenLangGraphReturnsResult_returnsThatResult() {
        EvaluateInput input = new EvaluateInput(
                "2025-02-02T14:00:00Z",
                "北京",
                List.of(),
                new WeatherResult("5", "晴", "北", "≤3", "30", "2025-02-02 14:00:00"),
                "2025-02-02T17:30:00Z"
        );
        when(langGraphClient.evaluate(any(EvaluateInput.class)))
                .thenReturn(Optional.of(new AdviceResult(true, List.of("天气适宜，可出门"))));

        AdviceResult result = adviceEvaluateService.evaluate(input);

        assertThat(result.canGoOut()).isTrue();
        assertThat(result.reasons()).containsExactly("天气适宜，可出门");
    }

    @Test
    void evaluate_whenLangGraphUnavailable_returnsServiceUnavailable() {
        EvaluateInput input = new EvaluateInput(
                "2025-02-02T14:00:00Z",
                "北京",
                List.of(),
                null,
                null
        );
        when(langGraphClient.evaluate(any(EvaluateInput.class))).thenReturn(Optional.empty());

        AdviceResult result = adviceEvaluateService.evaluate(input);

        assertThat(result.canGoOut()).isFalse();
        assertThat(result.reasons()).containsExactly("服务暂时不可用");
    }
}
