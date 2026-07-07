package com.advisor.app.user.controller;

import com.advisor.app.auth.model.AuthRequest;
import com.advisor.app.auth.model.User;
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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String USER_PATH = "/user";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CityRepository cityRepository;

    private User savedUser;
    private CityEntity savedCity;
    private String token;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        cityRepository.deleteAll();

        String userName = "testUser";
        String password = "test123";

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
    void tearDown() {
        userRepository.deleteAll();
        cityRepository.deleteAll();
    }


    @Test
    void pingShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/ping";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getUsersShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/users";
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getUsersShouldFailWithoutAuthentication() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/users";
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }


    @Test
    void getUserShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "?userId=" + savedUser.getId();
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getUserShouldFailWithoutAuth() {
        //given
        String url = LOCALHOST + port + USER_PATH + "?userId=" + savedUser.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void getUserShouldReturnBadRequestWhenUserNotFound() {
        //given
        String url = LOCALHOST + port + USER_PATH + "?userId=99999";
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getUserShouldReturnBadRequestWhenUserIdMissing() {
        //given
        String url = LOCALHOST + port + USER_PATH;
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getFavouriteCitiesShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/cities?userId=" + savedUser.getId();
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getFavouriteCitiesFailWithoutAuth() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/cities?userId=" + savedUser.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void getFavouriteCitiesShouldReturnBadRequestWhenUserNotFound() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/cities?userId=99999";
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void removeAllFavouriteCitiesShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/" + savedUser.getId();
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void removeAllFavouriteCitiesShouldPFailWithoutAuth() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/" + savedUser.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void removeAllFavouriteCitiesShouldReturnBadRequestWhenUserNotFound() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/99999";
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void removeFavouriteCityFromUserShouldPass() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/" + savedUser.getId() + "/" + savedCity.getId();
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void removeFavouriteCityFromUserShouldFailWithoutAuth() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/" + savedUser.getId() + "/" + savedCity.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void removeFavouriteCityFromUserShouldReturnBadRequestWhenCityNotAssociated() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/remove-favourite-cities/" + savedUser.getId() + "/99999";
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void addCityToFavouritesShouldPass() {
        //given
        CityEntity newCity = cityRepository.save(
                cityRepository.save(CityEntity.builder()
                        .name("Krakow")
                        .country("Poland")
                        .countryCode("PL")
                        .district("Województwo mazowieckie")
                        .latitude(50.0647)
                        .longitude(19.9450)
                        .timezone("Europe/Warsaw")
                        .build())
        );
        String url = LOCALHOST + port + USER_PATH + "/add-city-to-favourite/" + savedUser.getId() + "/" + newCity.getId();
        //when
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void addCityToFavouritesShouldFailWithoutAuth() {
        //given
        CityEntity newCity = cityRepository.save(
                cityRepository.save(CityEntity.builder()
                        .name("Krakow")
                        .country("Poland")
                        .countryCode("PL")
                        .district("Województwo mazowieckie")
                        .latitude(50.0647)
                        .longitude(19.9450)
                        .timezone("Europe/Warsaw")
                        .build())
        );
        String url = LOCALHOST + port + USER_PATH + "/add-city-to-favourite/" + savedUser.getId() + "/" + newCity.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void addCityToFavouritesShouldReturnBadRequestWhenUserNotFound() {
        //given
        String url = LOCALHOST + port + USER_PATH + "/add-city-to-favourite/99999/" + savedCity.getId();
        //when
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
        //then
        assertTrue(response.getStatusCode().is4xxClientError());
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
