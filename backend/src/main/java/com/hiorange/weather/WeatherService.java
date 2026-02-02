package com.hiorange.weather;

import com.hiorange.cities.CitiesConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Internal service: fetches weather from Amap by city name. Not exposed as REST API.
 * API key is read from file (see AmapConfig, amap.api-key-file).
 */
@Service
public class WeatherService {

    private static final String AMAP_WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo";

    private final AmapConfig amapConfig;
    private final CitiesConfig citiesConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WeatherService(AmapConfig amapConfig, CitiesConfig citiesConfig,
                          RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.amapConfig = amapConfig;
        this.citiesConfig = citiesConfig;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Gets current weather for the given city name (e.g. 北京, 西安).
     * Returns empty if city is not in our list, API key is missing, or Amap request fails.
     */
    public Optional<WeatherResult> getWeatherByCityName(String cityName) {
        if (cityName == null || cityName.isBlank()) return Optional.empty();
        String adcode = citiesConfig.getAdcodeByCityName(cityName.trim());
        if (adcode == null) return Optional.empty();
        String key = amapConfig.getApiKey().orElse(null);
        if (key == null) return Optional.empty();

        String url = AMAP_WEATHER_URL + "?city=" + adcode + "&key=" + key + "&extensions=base";
        try {
            String json = restTemplate.getForObject(url, String.class);
            if (json == null) return Optional.empty();
            AmapWeatherResponse resp = objectMapper.readValue(json, AmapWeatherResponse.class);
            if (!"1".equals(resp.getStatus()) || resp.getLives() == null || resp.getLives().isEmpty()) {
                return Optional.empty();
            }
            AmapWeatherResponse.Live live = resp.getLives().get(0);
            return Optional.of(new WeatherResult(
                    live.getTemperature(),
                    live.getWeather(),
                    live.getWinddirection(),
                    live.getWindpower(),
                    live.getHumidity(),
                    live.getReporttime()
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
