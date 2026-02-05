package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 列表响应：items + 分页字段（与 REST 约定一致：items, total, page, page_size, pages）。
 */
public record PaginatedListResponse<T>(
        List<T> items,
        int total,
        int page,
        @JsonProperty("page_size") int pageSize,
        int pages
) {
    public static <T> PaginatedListResponse<T> of(List<T> items, int page, int pageSize) {
        int total = items.size();
        int pages = pageSize <= 0 ? 1 : (total + pageSize - 1) / pageSize;
        return new PaginatedListResponse<>(items, total, page, pageSize, Math.max(1, pages));
    }

    /** 当前不分页时：单页返回全部，page=1, page_size=total, pages=1。 */
    public static <T> PaginatedListResponse<T> singlePage(List<T> items) {
        int total = items.size();
        return new PaginatedListResponse<>(items, total, 1, total, 1);
    }
}
