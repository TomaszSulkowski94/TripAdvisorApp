package com.advisor.app.healthcheck;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class HealthControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private static final String LOCALHOST = "http://localhost:";
    private static final String HEALTH_PATH = "/health";

    @Test
    void healthCheckShouldReturnStatusUp() {
        //given
        String url = LOCALHOST + port + HEALTH_PATH;
        //when
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("UP", response.getBody().get("database"));
    }

    @Test
    void healthCheckShouldReturnBothStatusAndDatabaseKeys() {
        //given
        String url = LOCALHOST + port + HEALTH_PATH;
        //when
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
        //then
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("status"));
        assertTrue(response.getBody().containsKey("database"));
    }
}