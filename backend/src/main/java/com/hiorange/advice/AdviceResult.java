package com.hiorange.advice;

import java.util.List;

/**
 * 外出建议结果：是否可出门及原因列表。供 GET /api/advice 返回及内部 evaluate 服务使用。
 */
public record AdviceResult(
        boolean canGoOut,
        List<String> reasons
) {}
