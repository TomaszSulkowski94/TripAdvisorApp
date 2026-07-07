package com.advisor.app.localization.controller;

import com.advisor.app.auth.model.AuthRequest;
import com.advisor.app.auth.model.User;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
import com.advisor.app.user.model.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LocalizationDBControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String LOCALIZATION_DB_PATH = "/localization-db";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CityRepository cityRepository;

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private User savedUser;
    private CityEntity savedCity;
    private String token;

    @BeforeEach
    void prepare() {
        userRepository.deleteAll();
        cityRepository.deleteAll();

        String password = "test123";
        String userName = "test";

        savedCity = cityRepository.save(CityEntity.builder()
                .name("Warszawa")
                .country("Polska")
                .countryCode("PL")
                .district("Województwo mazowieckie")
                .latitude(52.22977)
                .longitude(21.01178)
                .timezone("Europe/Warsaw")
                .build());

        savedUser = userRepository.save(User.builder()
                .username(userName)
                .email(userName)
                .roles(ROLE_USER.getROLE())
                .password(new BCryptPasswordEncoder().encode(password))
                .favouritePlaces(new ArrayList<>(List.of(savedCity)))
                .build());

        token = createJwtToken(userName, password);
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
        cityRepository.deleteAll();
    }

    @Test
    void pingShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/ping";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(HttpStatus.OK, response.getStatusCode());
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

        HttpEntity<CityDto> req = new HttpEntity<>(cityDto, prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.postForEntity(url, req, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void saveCityToDBShouldPersistInDatabase() {
        //given
        String postUrl = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city";
        CityDto cityDto = CityDto.builder()
                .name("Katowice")
                .latitude(50.1536)
                .longitude(19.0124)
                .timezone("Europe/Warsaw")
                .country("Poland")
                .countryCode("PL")
                .district("Silesia")
                .build();
        //when
        HttpEntity<CityDto> requestPostEntity = new HttpEntity<>(cityDto, prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(postUrl, HttpMethod.POST, requestPostEntity, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(2, cityRepository.findAll().size());
    }

    @Test
    void removeCityFromDBShouldReturnOk() {
        //given
        CityEntity saved = cityRepository.save(
                new CityEntity(null, "Warsaw", 52.2297, 21.0122, "Europe/Warsaw", "Poland", "PL", "Masovian", Collections.emptyList())
        );
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=" + saved.getId();
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );

        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertTrue(cityRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void removeCityFromDBShouldReturnBadRequestWhenCityNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=999";
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );
        //
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void saveCityToDBShouldReturnForbiddenWhenNoToken() {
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

        HttpEntity<CityDto> req = new HttpEntity<>(cityDto);
        //when
        ResponseEntity<String> response = restTemplate.postForEntity(url, req, String.class);
        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void saveCityToDBShouldNotPersistInDatabaseWhenNoToken() {
        //given
        String postUrl = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city";
        CityDto cityDto = CityDto.builder()
                .name("Katowice")
                .latitude(50.1536)
                .longitude(19.0124)
                .timezone("Europe/Warsaw")
                .country("Poland")
                .countryCode("PL")
                .district("Silesia")
                .build();
        //when
        HttpEntity<CityDto> requestPostEntity = new HttpEntity<>(cityDto);
        ResponseEntity<String> response = restTemplate.exchange(postUrl, HttpMethod.POST, requestPostEntity, String.class);
        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void removeCityFromDBShouldReturnForbiddenWhenNoToken() {
        //given
        CityEntity saved = cityRepository.save(
                new CityEntity(null, "Warsaw", 52.2297, 21.0122, "Europe/Warsaw", "Poland", "PL", "Masovian", Collections.emptyList())
        );
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=" + saved.getId();
        HttpEntity<Void> requestEntity = new HttpEntity<>(new HttpHeaders());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );

        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(cityRepository.findById(saved.getId()).isPresent()); // miasto NIE zostało usunięte
    }


    @Test
    void removeCityFromDBShouldReturnForbiddenWhenNoTokenAndCityNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "?cityId=999";
        HttpEntity<Void> requestEntity = new HttpEntity<>(new HttpHeaders());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void getCityByIdShouldReturnOkWhenCityExists() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city?cityId=" + savedCity.getId();
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Warszawa"));
    }

    @Test
    void getCityByIdShouldReturnBadRequestWhenCityNotFound() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city?cityId=999";
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void getCityByIdShouldReturnForbiddenWhenNoToken() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city?cityId=" + savedCity.getId();
        HttpEntity<Void> requestEntity = new HttpEntity<>(new HttpHeaders());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void getCityByIdShouldReturnUnauthorizedWhenInvalidToken() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_DB_PATH + "/city?cityId=" + savedCity.getId();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("invalid.jwt.token");
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private String createJwtToken(String userName, String password) {
        AuthRequest authRequest = new AuthRequest(userName, password);
        ResponseEntity<String> response = restTemplate.postForEntity(
                LOCALHOST + port + "/auth/token",
                authRequest,
                String.class
        );
        return response.getBody();
    }

    private HttpHeaders prepareHeadersWithToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}


