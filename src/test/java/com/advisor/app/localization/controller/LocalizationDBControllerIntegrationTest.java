package com.advisor.app.localization.controller;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LocalizationDBControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String LOCALIZATION_DB_PATH = "/localization-db";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CityRepository cityRepository;

    @AfterEach
    void cleanUp() {
        cityRepository.deleteAll();
    }

    @Test
    void saveCityToDBShouldReturnCreated() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city";
        CityDto cityDto = CityDto.builder()
                .name("Warsaw")
                .latitude(52.2297)
                .longitude(21.0122)
                .timezone("Europe/Warsaw")
                .country("Poland")
                .countryCode("PL")
                .district("Masovian")
                .build();
        //when
        ResponseEntity<String> response = restTemplate.postForEntity(url, cityDto, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void saveCityToDBShouldPersistInDatabase() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city";
        CityDto cityDto = CityDto.builder()
                .name("Warsaw")
                .latitude(52.2297)
                .longitude(21.0122)
                .timezone("Europe/Warsaw")
                .country("Poland")
                .countryCode("PL")
                .district("Masovian")
                .build();
        //when
        restTemplate.postForEntity(url, cityDto, String.class);
        //then
        assertEquals(1, cityRepository.findAll().size());
    }

    @Test
    void removeCityFromDBShouldReturnOk() {
        //given
        CityEntity saved = cityRepository.save(
                new CityEntity(null, "Warsaw", 52.2297, 21.0122, "Europe/Warsaw", "Poland", "PL", "Masovian", Collections.emptyList())
        );
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=" + saved.getId();
        //when
        restTemplate.delete(url);
        //then
        assertTrue(cityRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void removeCityFromDBShouldReturnBadRequestWhenCityNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=999";
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }
}


