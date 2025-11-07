package com.weather.app.trip.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        assertEquals("{\"tripAdvices\":[{\"name\":\"Ministerstwo Finansów\",\"city\":\"Warsaw\",\"postCode\":\"00-916\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"12\",\"longitude\":21.016469889993374,\"latitude\":52.23780265,\"formattedAddress\":\"Ministry of Finance, Świętokrzyska 12, 00-916 Warsaw, Poland\",\"phone\":\"+48 22 250 01 21\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://www.gov.pl/web/finanse\",\"coordinates\":[21.016469889993378,52.23780264910007]}],\"currentWeather\":{\"mainWeather\":\"Mist\",\"weatherDescription\":\"mist\",\"tempMax\":7.17,\"tempMin\":4.42,\"temp\":5.62,\"station\":\"Warsaw\",\"humidity\":95.0,\"windSpeed\":3.6,\"sunrise\":\"2025-11-07T05:42:19\",\"sunset\":\"2025-11-07T14:56:58\",\"pressure\":1019.0},\"city\":{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}}", response.getBody());
    }

    @Test
    void getWeatherAndTripAdvicesForLocalizationWithCategoriesShouldPass() {
        //given
        String url = LOCALHOST + port + TRIP_PATH + "/categories?categories=commercial&cityName=Warszawa&country=Polska&radius=1000&numberOfAdvices=1";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("{\"tripAdvices\":[{\"name\":\"Vean Tattoo\",\"city\":\"Warsaw\",\"postCode\":\"00-496\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Nowy Świat\",\"houseNumber\":\"5\",\"longitude\":21.0215557,\"latitude\":52.2303381,\"formattedAddress\":\"Vean Tattoo, Nowy Świat 5, 00-496 Warsaw, Poland\",\"phone\":\"+48604556566\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://vean-tattoo.pl\",\"coordinates\":[21.021555699999997,52.230338099100514]}],\"currentWeather\":{\"mainWeather\":\"Mist\",\"weatherDescription\":\"mist\",\"tempMax\":7.17,\"tempMin\":4.42,\"temp\":5.62,\"station\":\"Warsaw\",\"humidity\":95.0,\"windSpeed\":3.6,\"sunrise\":\"2025-11-07T05:42:19\",\"sunset\":\"2025-11-07T14:56:58\",\"pressure\":1019.0},\"city\":{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}}", response.getBody());
    }
}