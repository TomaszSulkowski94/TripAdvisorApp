package com.weather.app.weather.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WeatherControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String WEATHER_PATH = "/weather";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getWeatherForLocalizationShouldPass() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/localization?lon=21.02&lat=52.23";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getWeatherForLocalizationShouldFailWithIncorrectLat() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/localization?lon=21.02&lat=Incorrect";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getWeatherForLocalizationShouldFailWithMissingParam() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/localization?lon=21.02";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }
}