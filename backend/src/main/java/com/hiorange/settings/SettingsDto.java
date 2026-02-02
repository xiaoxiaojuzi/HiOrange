package com.hiorange.settings;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request/response body for default address (city name).
 */
public record SettingsDto(
        @JsonProperty("defaultAddress") String defaultAddress
) {}
