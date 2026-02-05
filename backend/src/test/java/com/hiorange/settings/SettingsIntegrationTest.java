package com.hiorange.settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import jakarta.servlet.http.Cookie;
import java.util.Map;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SettingsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getSettings_whenNotSet_returns200WithNullDefaultAddress() throws Exception {
        ResultActions first = mockMvc.perform(get("/api/session-id"));
        String body = first.andReturn().getResponse().getContentAsString();
        String sessionId = JsonPath.read(body, "$.sessionId");
        mockMvc.perform(get("/api/settings").cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultAddress").value(nullValue()));
    }

    @Test
    void putSettings_thenGetSettings_returnsSameValue() throws Exception {
        ResultActions first = mockMvc.perform(get("/api/session-id"));
        String sessionId = JsonPath.read(first.andReturn().getResponse().getContentAsString(), "$.sessionId");
        String cookieValue = sessionId;
        mockMvc.perform(put("/api/settings")
                        .cookie(new Cookie("session_id", cookieValue))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("defaultAddress", "西安"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultAddress").value("西安"));
        mockMvc.perform(get("/api/settings").cookie(new Cookie("session_id", cookieValue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultAddress").value("西安"));
    }

    @Test
    void putSettings_withInvalidCity_returns422() throws Exception {
        ResultActions first = mockMvc.perform(get("/api/session-id"));
        String sessionId = JsonPath.read(first.andReturn().getResponse().getContentAsString(), "$.sessionId");
        mockMvc.perform(put("/api/settings")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("defaultAddress", "无效城市"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }
}
