package com.hiorange.events;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private String getSessionId() throws Exception {
        String body = mockMvc.perform(get("/api/session-id")).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.sessionId");
    }

    @Test
    void postBreastfeeding_thenGetList_returnsSameEvent() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T10:00:00Z",
                "endTime", "2025-02-02T10:30:00Z",
                "durationLeft", 15,
                "durationRight", 15
        );
        ResultActions post = mockMvc.perform(post("/api/breastfeedings")
                .cookie(new Cookie("session_id", sessionId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
        post.andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.startTime").value("2025-02-02T10:00:00Z"))
                .andExpect(jsonPath("$.durationLeft").value(15))
                .andExpect(jsonPath("$.durationRight").value(15));

        String createdId = JsonPath.read(post.andReturn().getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/breastfeedings").cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].id").value(createdId))
                .andExpect(jsonPath("$.items[0].startTime").value("2025-02-02T10:00:00Z"));
    }

    @Test
    void getSleep_byId_returnsEvent() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T20:00:00Z",
                "endTime", "2025-02-02T22:00:00Z"
        );
        String createdBody = mockMvc.perform(post("/api/sleeps")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(createdBody, "$.id");

        mockMvc.perform(get("/api/sleeps/" + id).cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.startTime").value("2025-02-02T20:00:00Z"));
    }

    @Test
    void patchSleep_thenGet_returnsUpdated() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T20:00:00Z",
                "endTime", "2025-02-02T22:00:00Z"
        );
        String createdBody = mockMvc.perform(post("/api/sleeps")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(createdBody, "$.id");

        mockMvc.perform(patch("/api/sleeps/" + id)
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("endTime", "2025-02-02T23:00:00Z"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endTime").value("2025-02-02T23:00:00Z"));

        mockMvc.perform(get("/api/sleeps/" + id).cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endTime").value("2025-02-02T23:00:00Z"));
    }

    @Test
    void deleteFormula_thenGet_returns404() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T09:00:00Z",
                "endTime", "2025-02-02T09:15:00Z",
                "amount", 120
        );
        String createdBody = mockMvc.perform(post("/api/formulas")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(createdBody, "$.id");

        mockMvc.perform(delete("/api/formulas/" + id).cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/formulas/" + id).cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void postBreastfeeding_missingRequired_returns422() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of("startTime", "2025-02-02T10:00:00Z");
        mockMvc.perform(post("/api/breastfeedings")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details").isArray());
    }

    @Test
    void getSleep_otherSession_returns404() throws Exception {
        String session1 = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T20:00:00Z",
                "endTime", "2025-02-02T22:00:00Z"
        );
        String createdBody = mockMvc.perform(post("/api/sleeps")
                        .cookie(new Cookie("session_id", session1))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(createdBody, "$.id");

        String session2 = getSessionId();
        mockMvc.perform(get("/api/sleeps/" + id).cookie(new Cookie("session_id", session2)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getSleep_withBreastfeedingId_returns404() throws Exception {
        String sessionId = getSessionId();
        Map<String, Object> body = Map.of(
                "startTime", "2025-02-02T10:00:00Z",
                "endTime", "2025-02-02T10:30:00Z",
                "durationLeft", 15,
                "durationRight", 15
        );
        String createdBody = mockMvc.perform(post("/api/breastfeedings")
                        .cookie(new Cookie("session_id", sessionId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(createdBody, "$.id");

        mockMvc.perform(get("/api/sleeps/" + id).cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isNotFound());
    }
}
