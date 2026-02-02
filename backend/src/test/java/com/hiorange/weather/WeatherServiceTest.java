package com.hiorange.weather;

import com.hiorange.cities.CitiesConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private AmapConfig amapConfig;
    @Mock
    private CitiesConfig citiesConfig;
    @Mock
    private RestTemplate restTemplate;

    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(amapConfig, citiesConfig, restTemplate, new ObjectMapper());
    }

    @Test
    void getWeatherByCityName_whenCityNotInList_returnsEmpty() {
        when(citiesConfig.getAdcodeByCityName("未知城市")).thenReturn(null);
        assertThat(weatherService.getWeatherByCityName("未知城市")).isEmpty();
    }

    @Test
    void getWeatherByCityName_whenApiKeyMissing_returnsEmpty() {
        when(citiesConfig.getAdcodeByCityName("北京")).thenReturn("110000");
        when(amapConfig.getApiKey()).thenReturn(Optional.empty());
        assertThat(weatherService.getWeatherByCityName("北京")).isEmpty();
    }

    @Test
    void getWeatherByCityName_whenAmapReturnsSuccess_returnsWeatherResult() {
        when(citiesConfig.getAdcodeByCityName("北京")).thenReturn("110000");
        when(amapConfig.getApiKey()).thenReturn(Optional.of("test-key"));
        String amapJson = """
                {"status":"1","lives":[{"temperature":"5","weather":"晴","winddirection":"北","windpower":"≤3","humidity":"30","reporttime":"2025-02-02 14:00:00"}]}
                """;
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(amapJson);

        Optional<WeatherResult> result = weatherService.getWeatherByCityName("北京");

        assertThat(result).isPresent();
        assertThat(result.get().temperature()).isEqualTo("5");
        assertThat(result.get().weather()).isEqualTo("晴");
        assertThat(result.get().windDirection()).isEqualTo("北");
        assertThat(result.get().humidity()).isEqualTo("30");
    }

    @Test
    void getWeatherByCityName_whenCityNameBlank_returnsEmpty() {
        assertThat(weatherService.getWeatherByCityName(null)).isEmpty();
        assertThat(weatherService.getWeatherByCityName("")).isEmpty();
        assertThat(weatherService.getWeatherByCityName("   ")).isEmpty();
    }
}
