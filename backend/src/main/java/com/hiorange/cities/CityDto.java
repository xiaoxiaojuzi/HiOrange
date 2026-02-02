package com.hiorange.cities;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * City with name, coordinates and Amap adcode (for weather API). Used in hardcoded cities list.
 */
public record CityDto(
        String name,
        double longitude,
        double latitude,
        @JsonProperty("default") boolean defaultCity,
        /** Amap adcode for weather API, e.g. 110000 for 北京. */
        String adcode
) {}
