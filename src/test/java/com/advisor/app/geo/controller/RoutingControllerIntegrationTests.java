package com.advisor.app.geo.controller;

import com.advisor.app.auth.model.AuthRequest;
import com.advisor.app.auth.model.User;
import com.advisor.app.user.model.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RoutingControllerIntegrationTests {

    private static final String LOCALHOST = "http://localhost:";
    private static final String ROUTING_PATH = "/routing";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    private String token;

    @BeforeEach
    void prepare() {
        userRepository.deleteAll();

        String password = "test123";
        String userName = "test";

        userRepository.save(User.builder()
                .username(userName)
                .email(userName)
                .roles(ROLE_USER.getROLE())
                .password(new BCryptPasswordEncoder().encode(password))
                .favouritePlaces(new ArrayList<>())
                .build());

        token = createJwtToken(userName, password);
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void pingShouldPass() {
        //given
        String url = LOCALHOST + port + ROUTING_PATH + "/ping";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getRoutingPointsShouldFailWithIncorrectToken() {
        //given
        String url = LOCALHOST + port + ROUTING_PATH + "?startCity=Katowice&destinationCity=Gliwice&country=Polska&categories=tourism";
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

    @Test
    @Tag("live")
    void getAdvicesForCitiesShouldReturnOkWhenCitiesAreValid() {
        //given
        String url = LOCALHOST + port + ROUTING_PATH
                + "?startCity=Katowice&destinationCity=Gliwice&country=Poland&categories=tourism";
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
        assertNotNull(response.getBody());
    }

    @Test
    void getAdvicesForCitiesShouldReturnNotFoundWhenCityIsMissing() {
        //given
        String url = LOCALHOST + port + ROUTING_PATH
                + "?startCity=NotExistCIty&destinationCity=Gliwice&country=Poland&categories=tourism";
        HttpEntity<Void> requestEntity = new HttpEntity<>(prepareHeadersWithToken());
        //when
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        //then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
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
