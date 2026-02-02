package com.hiorange.cities;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

/**
 * Cities list loaded from classpath cities.json. No external API.
 * Default city: 西安 (Xi'an).
 */
@Component
public class CitiesConfig {

    private static final String CITIES_RESOURCE = "cities.json";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String defaultCityName = "西安";
    private List<CityDto> cities = Collections.emptyList();

    @PostConstruct
    public void loadCities() throws IOException {
        try (InputStream in = new ClassPathResource(CITIES_RESOURCE).getInputStream()) {
            CitiesFile file = objectMapper.readValue(in, CitiesFile.class);
            this.defaultCityName = file.defaultCityName() != null ? file.defaultCityName() : "西安";
            this.cities = file.cities() != null ? List.copyOf(file.cities()) : Collections.emptyList();
        }
    }

    public List<CityDto> getCities() {
        return cities;
    }

    public String getDefaultCityName() {
        return defaultCityName;
    }

    public boolean isValidCityName(String name) {
        return name != null && cities.stream().anyMatch(c -> c.name().equals(name));
    }

    /** Returns Amap adcode for the city name, or null if not found. */
    public String getAdcodeByCityName(String name) {
        if (name == null) return null;
        return cities.stream()
                .filter(c -> name.equals(c.name()))
                .map(CityDto::adcode)
                .findFirst()
                .orElse(null);
    }
}
