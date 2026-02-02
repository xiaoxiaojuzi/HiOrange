package com.hiorange.cities;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Root type for deserializing cities.json.
 */
public record CitiesFile(
        @JsonProperty("defaultCity") String defaultCityName,
        @JsonProperty("cities") List<CityDto> cities
) {}
