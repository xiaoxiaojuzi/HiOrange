package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Request body for POST /api/formula */
public record FormulaRequest(
        @JsonProperty("startTime") String startTime,
        @JsonProperty("endTime") String endTime,
        @JsonProperty("amount") Integer amount
) {}
