package com.hiorange.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class HealthController {

    @Value("${app.version:0.0.1-SNAPSHOT}")
    private String version;

    /** 根路径健康检查（负载均衡/监控友好）。 */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "version", version,
                "timestamp", Instant.now().toString()
        ));
    }

    /** 保留兼容：与 /health 一致。 */
    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> apiHealth() {
        return health();
    }
}
