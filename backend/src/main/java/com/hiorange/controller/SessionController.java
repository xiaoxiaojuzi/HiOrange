package com.hiorange.controller;

import com.hiorange.session.SessionFilter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
public class SessionController {

    @GetMapping("/api/session-id")
    public ResponseEntity<Map<String, String>> sessionId(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        return ResponseEntity.ok(Map.of("sessionId", sessionId != null ? sessionId : ""));
    }
}
