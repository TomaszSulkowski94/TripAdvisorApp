package com.weather.app.trip.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String TRIP_PATH = "/trip";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getWeatherAndTripAdvicesForLocalizationShouldPass() {
        //given
        String url = LOCALHOST + port + TRIP_PATH + "?cityName=Warszawa&country=Polska&radius=1000&numberOfAdvices=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getWeatherAndTripAdvicesForLocalizationWithCategoriesShouldPass() {
        //given
        String url = LOCALHOST + port + TRIP_PATH + "/categories?categories=commercial&cityName=Warszawa&country=Polska&radius=1000&numberOfAdvices=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}