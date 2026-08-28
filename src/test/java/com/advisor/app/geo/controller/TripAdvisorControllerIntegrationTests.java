package com.advisor.app.geo.controller;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;


@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripAdvisorControllerIntegrationTests {

    private static final String LOCALHOST = "http://localhost:";
    private static final String LOCALIZATION_PATH = "/advices";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @Tag("live")
    void getCustomAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/custom?size=2&categories=catering.restaurant&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getAdvicesShouldThrowNotFound() throws Exception {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/custom?size=2&categories=catering.restaurant&lat=0&lon=0&radius=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    @Tag("live")
    void getGoodWeatherAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/good-conditions?size=2&&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getGoodWeatherAdvicesShouldThrowNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/good-conditions?size=2&&lat=0&lon=0&radius=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    @Tag("live")
    void getBadWeatherAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/bad-conditions?size=2&&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getBadWeatherAdvicesShouldThrowNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/bad-conditions?size=2&&lat=0&lon=0&radius=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }
}
