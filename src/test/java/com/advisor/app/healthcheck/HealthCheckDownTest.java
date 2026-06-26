package com.advisor.app.healthcheck;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HealthCheckDownTest {

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Mock
    private DataSource dataSource;

    @InjectMocks
    private HealthController healthController;

    @Test
    void shouldReturnStatusUpWhenDatabaseIsAvailable() throws Exception {
        // given
        Connection connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(1)).thenReturn(true);

        // when
        ResponseEntity<Map<String, String>> response = healthController.checkHealth();

        // then
        assertEquals(200, response.getStatusCode().value());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("UP", response.getBody().get("database"));
    }

    @Test
    void shouldReturnStatusDownWhenDatabaseIsUnavailable() throws Exception {
        // given
        when(dataSource.getConnection()).thenThrow(new RuntimeException("Connection refused"));

        // when
        ResponseEntity<Map<String, String>> response = healthController.checkHealth();

        // then
        assertEquals(503, response.getStatusCode().value());
        assertEquals("DOWN", response.getBody().get("status"));
        assertEquals("DOWN", response.getBody().get("database"));
    }
}
