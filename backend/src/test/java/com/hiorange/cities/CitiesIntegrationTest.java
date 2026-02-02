package com.hiorange.cities;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CitiesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getCities_returns200AndListWithXiAnAndCoordinates() throws Exception {
        mockMvc.perform(get("/api/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cities").isArray())
                .andExpect(jsonPath("$.cities[0].name").value("西安"))
                .andExpect(jsonPath("$.cities[0].longitude").value(108.9398))
                .andExpect(jsonPath("$.cities[0].latitude").value(34.3416))
                .andExpect(jsonPath("$.cities[0].default").value(true))
                .andExpect(jsonPath("$.defaultCity").value("西安"));
    }
}
