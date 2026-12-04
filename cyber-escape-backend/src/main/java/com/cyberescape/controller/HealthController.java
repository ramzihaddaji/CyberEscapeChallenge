package com.cyberescape.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Health", description = "État de santé de l'API et de la base de données")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @Operation(summary = "Vérifie que l'API et PostgreSQL répondent")
    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        try {
            Integer ok = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            boolean dbUp = ok != null && ok == 1;
            HttpStatus status = dbUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
            return ResponseEntity.status(status).body(Map.of(
                    "status", dbUp ? "UP" : "DOWN",
                    "database", dbUp ? "UP" : "DOWN",
                    "timestamp", Instant.now().toString()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "status", "DOWN",
                    "database", "DOWN",
                    "timestamp", Instant.now().toString()));
        }
    }
}
