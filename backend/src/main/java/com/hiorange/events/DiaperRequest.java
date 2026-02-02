package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Request body for POST /api/diaper */
public record DiaperRequest(
        @JsonProperty("changeTime") String changeTime,
        @JsonProperty("status") String status,
        @JsonProperty("redBottom") Boolean redBottom,
        @JsonProperty("poopColor") String poopColor,
        @JsonProperty("poopShape") String poopShape
) {}
