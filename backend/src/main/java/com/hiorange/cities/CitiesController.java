package com.hiorange.cities;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CitiesController {

    private final CitiesConfig citiesConfig;

    public CitiesController(CitiesConfig citiesConfig) {
        this.citiesConfig = citiesConfig;
    }

    @GetMapping("/api/cities")
    public ResponseEntity<Map<String, Object>> getCities() {
        return ResponseEntity.ok(Map.of(
                "cities", citiesConfig.getCities(),
                "defaultCity", citiesConfig.getDefaultCityName()
        ));
    }
}
