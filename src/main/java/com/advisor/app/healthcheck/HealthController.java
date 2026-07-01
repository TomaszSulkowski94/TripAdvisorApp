package com.advisor.app.healthcheck;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Map;

@Slf4j
@RequestMapping("/health")
@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Operation(
            summary = "Health check",
            description = "Checks the health status of the application and database connection."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Application and database are available",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": "UP",
                                              "database": "UP"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Application or database is unavailable",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": "DOWN",
                                              "database": "DOWN"
                                            }
                                            """
                            )
                    )
            )
    })
    //localhost:8080/health
    @GetMapping
    public ResponseEntity<Map<String, String>> checkHealth() {
        try (Connection connection = dataSource.getConnection()) {
            connection.isValid(1);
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
