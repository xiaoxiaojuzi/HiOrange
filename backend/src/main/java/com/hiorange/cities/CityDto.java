package com.hiorange.cities;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * City with name and coordinates (longitude, latitude). Used in hardcoded cities list.
 */
public record CityDto(
        String name,
        double longitude,
        double latitude,
        @JsonProperty("default") boolean defaultCity
) {}
