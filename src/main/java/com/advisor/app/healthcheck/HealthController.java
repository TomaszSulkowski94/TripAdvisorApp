package com.advisor.app.healthcheck;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.util.Map;

@Slf4j
@RequestMapping("/health")
@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> checkHealth() {
        try {
            dataSource.getConnection().isValid(1);
            log.info("Healthcheck - status: UP, database: UP");
            return ResponseEntity.ok(Map.of(
                    "status", "UP",
                    "database", "UP"
            ));
        } catch (Exception e) {
            log.error("Healthcheck - status: DOWN, database: DOWN, error: {}", e.getMessage());
            return ResponseEntity.status(503).body(Map.of(
                    "status", "DOWN",
                    "database", "DOWN"
            ));
        }
    }
}
