package com.hiorange.events;

import java.util.List;

/** GET /api/sleep response body. */
public record SleepListResponse(List<SleepDto> events) {}
