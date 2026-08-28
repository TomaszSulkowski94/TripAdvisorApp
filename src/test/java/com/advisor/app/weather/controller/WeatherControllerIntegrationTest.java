package com.advisor.app.weather.controller;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WeatherControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String WEATHER_PATH = "/weather";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getCurrentWeatherForCitiesShouldReturnBadRequestWithEmptyCityList() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/cities?cities=&country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Not provided any cities as parameter", response.getBody());
    }

    @Test
    void getCurrentWeatherForCitiesShouldReturnBadRequestWithBlankCountry() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/cities?cities=Warszawa&country=";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Not provided any country as parameter", response.getBody());
    }

    @Test
    @Tag("live")
    void getCurrentWeatherForCitiesShouldPass() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/cities?cities=Warszawa,Krakow&country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }


    @Test
    @Tag("live")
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

    @Test
    @Tag("live")
    void getForecastWeatherForCityShouldPass() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/localization?lat=52.22977&lon=21.01178";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getForecastForCityShouldFailWithMissingCountryParam() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/localization?lon=21.01178";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getForecastForCityShouldFailWithMissingCityNameParam() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/localization?lat=52.22977";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    @Tag("live")
    void getForecastWeatherForLocalizationShouldPass() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/city?cityName=Warszawa&country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getForecastForLocalizationShouldFailWithMissingCountryParam() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/city?cityName=Warszawa";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getForecastForLocalizationShouldFailWithMissingCityNameParam() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/forecast/city?country=Polska";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void pingShouldPass() {
        //given
        String url = LOCALHOST + port + WEATHER_PATH + "/ping";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}