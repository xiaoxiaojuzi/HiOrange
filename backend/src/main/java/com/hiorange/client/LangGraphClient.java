package com.hiorange.client;

import com.hiorange.advice.AdviceResult;
import com.hiorange.advice.EvaluateInput;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * 调用 LangGraph 服务（Python）的 POST /evaluate 接口。
 * 请求体为 currentTime、defaultAddress、events、weather、sunsetAt（设计 2.5.1），
 * 响应为 canGoOut、reasons。LangGraph 不可用时返回 empty。
 */
@Component
public class LangGraphClient {

    private static final String EVALUATE_PATH = "/evaluate";

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public LangGraphClient(RestTemplate restTemplate,
                           @Value("${langgraph.service.base-url:http://localhost:8000}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /**
     * POST 到 LangGraph 的 /evaluate，返回是否可出门及原因。
     * 超时或 5xx 时返回 empty，由调用方处理「服务暂时不可用」。
     */
    public Optional<AdviceResult> evaluate(EvaluateInput input) {
        String url = baseUrl + EVALUATE_PATH;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<EvaluateInput> entity = new HttpEntity<>(input, headers);
        try {
            AdviceResult result = restTemplate.postForObject(url, entity, AdviceResult.class);
            return Optional.ofNullable(result);
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }
}
