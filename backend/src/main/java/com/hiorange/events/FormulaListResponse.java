package com.hiorange.events;

import java.util.List;

/** GET /api/formula response body. */
public record FormulaListResponse(List<FormulaDto> events) {}
