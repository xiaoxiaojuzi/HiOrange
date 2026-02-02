package com.hiorange.advice;

import com.hiorange.client.LangGraphClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 外出建议评估服务：聚合输入后调用 LangGraph 服务（Python）的 POST /evaluate API，
 * 由 LangGraph（DeepSeek）综合判断是否可出门。不对外暴露 API，由 GET /api/advice 调用。
 * LangGraph 不可用时返回 canGoOut=false、reasons 含「服务暂时不可用」。
 */
@Service
public class AdviceEvaluateService {

    private static final AdviceResult UNAVAILABLE = new AdviceResult(false, List.of("服务暂时不可用"));

    private final LangGraphClient langGraphClient;

    public AdviceEvaluateService(LangGraphClient langGraphClient) {
        this.langGraphClient = langGraphClient;
    }

    /**
     * 根据输入调用 LangGraph /evaluate，返回是否可出门及原因。
     * LangGraph 超时或失败时返回 canGoOut=false、reasons=["服务暂时不可用"]。
     */
    public AdviceResult evaluate(EvaluateInput input) {
        return langGraphClient.evaluate(input).orElse(UNAVAILABLE);
    }
}
