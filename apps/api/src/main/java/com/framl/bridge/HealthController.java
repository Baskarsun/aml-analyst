package com.framl.bridge;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public Map<String, Object> getHealth() {
        return Map.of(
            "status", "UP",
            "message", "FRAML Bridge API is running",
            "timestamp", java.time.Instant.now().toString()
        );
    }
}
