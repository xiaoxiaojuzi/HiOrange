package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Request body for POST /api/breastfeeding */
public record BreastfeedingRequest(
        @JsonProperty("startTime") String startTime,
        @JsonProperty("endTime") String endTime,
        @JsonProperty("durationLeft") Integer durationLeft,
        @JsonProperty("durationRight") Integer durationRight
) {}
