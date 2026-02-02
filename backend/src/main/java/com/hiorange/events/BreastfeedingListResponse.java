package com.hiorange.events;

import java.util.List;

/** GET /api/breastfeeding response body. */
public record BreastfeedingListResponse(List<BreastfeedingDto> events) {}
