package com.hiorange.controller;

import java.time.Instant;
import java.util.List;

/**
 * 统一 API 错误响应（符合 REST 最佳实践：code, message, details, timestamp, path）。
 * 校验失败使用 HTTP 422 Unprocessable Entity。
 */
public record ApiErrorResponse(
        ErrorBody error
) {
    public record ErrorBody(
            String code,
            String message,
            List<Detail> details,
            String timestamp,
            String path
    ) {}

    public record Detail(String field, String message, String value) {}

    public static ApiErrorResponse validation(String path, List<Detail> details) {
        return new ApiErrorResponse(new ErrorBody(
                "VALIDATION_ERROR",
                "Request validation failed",
                details,
                Instant.now().toString(),
                path
        ));
    }

    /** 将简单错误信息列表转为 details（field 为 "body"）。 */
    public static ApiErrorResponse validationFromMessages(String path, List<String> messages) {
        List<Detail> details = messages.stream()
                .map(m -> new Detail("body", m, null))
                .toList();
        return validation(path, details);
    }
}
