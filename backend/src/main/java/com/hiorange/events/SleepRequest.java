package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Request body for POST /api/sleep */
public record SleepRequest(
        @JsonProperty("startTime") String startTime,
        @JsonProperty("endTime") String endTime
) {}
