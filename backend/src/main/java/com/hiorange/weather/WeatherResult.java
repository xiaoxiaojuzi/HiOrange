package com.hiorange.weather;

/**
 * Result of weather query for internal use (e.g. advice service). Not exposed as API.
 */
public record WeatherResult(
        String temperature,
        String weather,
        String windDirection,
        String windPower,
        String humidity,
        String reportTime
) {}
