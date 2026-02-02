package com.hiorange.events;

import java.util.List;

/** Response body for validation errors (e.g. POST 400). */
public record ValidationErrorResponse(List<String> errors) {}
