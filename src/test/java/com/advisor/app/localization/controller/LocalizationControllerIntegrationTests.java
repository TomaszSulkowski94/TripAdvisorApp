package com.advisor.app.localization.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LocalizationControllerIntegrationTests {

    private static final String LOCALHOST = "http://localhost:";
    private static final String LOCALIZATION_PATH = "/localization";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getCityShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/city?cityName=Warszawa&country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}", response.getBody());
    }

    @Test
    void getCityShouldFailWithIncorrectCityName() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/city?cityName=incorrectName";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getCityShouldFailWithMissingCityName() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/city";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getCitiesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/cities?cityName=Warszawa&country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("[{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}]", response.getBody());
    }

    @Test
    void getCitiesShouldFailWithIncorrectCityName() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/cities?cityName=incorrectName";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        System.out.println(response.getStatusCode());
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getCitiesShouldFailWithMissingCityName() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/cities";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getCurrentLocalization() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/current-location";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //them
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
