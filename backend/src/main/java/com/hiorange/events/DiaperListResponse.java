package com.hiorange.events;

import java.util.List;

/** GET /api/diaper response body. */
public record DiaperListResponse(List<DiaperDto> events) {}
