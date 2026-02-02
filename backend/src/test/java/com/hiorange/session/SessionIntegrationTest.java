package com.hiorange.session;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import jakarta.servlet.http.Cookie;

import static org.hamcrest.Matchers.matchesRegex;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SessionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void firstRequestWithoutCookie_returnsSetCookieAndSessionIdInBody() throws Exception {
        mockMvc.perform(get("/api/session-id"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(cookie().exists("session_id"))
                .andExpect(jsonPath("$.sessionId").value(matchesRegex("^[0-9a-f-]{36}$")));
    }

    @Test
    void requestWithCookie_returnsSameSessionIdInBody() throws Exception {
        String body = mockMvc.perform(get("/api/session-id"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String sessionId = JsonPath.read(body, "$.sessionId");

        mockMvc.perform(get("/api/session-id").cookie(new Cookie("session_id", sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId));
    }
}
