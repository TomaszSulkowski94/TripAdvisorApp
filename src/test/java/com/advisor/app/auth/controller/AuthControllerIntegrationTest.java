package com.advisor.app.auth.controller;

import com.advisor.app.auth.model.AuthRequest;
import com.advisor.app.auth.model.User;
import com.advisor.app.user.model.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthControllerIntegrationTest {

    private static final String LOCALHOST = "http://localhost:";
    private static final String AUTH_PATH = "/auth";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    public void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void pingShouldPass() {
        //given
        String url = LOCALHOST + port + AUTH_PATH + "/ping";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void addNewUserShouldPass() throws Exception {
        //given
        String url = LOCALHOST + port + AUTH_PATH + "/user";
        User user = User.builder()
                .email("sample@sample.com")
                .username("sample")
                .password("123")
                .roles("ROLE_USER")
                .build();
        HttpEntity<User> requestPostEntity = new HttpEntity<>(user);
        //when
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.POST, requestPostEntity, String.class);
        //then
        assertTrue(exchange.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(201)));
    }

    @Test
    void addNewUserShouldReturnBadRequestWhenEmailIsMissing() throws Exception {
        //given
        String url = LOCALHOST + port + AUTH_PATH + "/user";
        User user = User.builder()
                .username("sample")
                .password("123")
                .roles("ROLE_USER")
                .build();
        HttpEntity<User> requestPostEntity = new HttpEntity<>(user);
        //when
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.POST, requestPostEntity, String.class);
        //then
        assertTrue(exchange.getStatusCode().is4xxClientError());
    }

    @Test
    void getTokenShouldReturnTokenWhenCredentialsValid() throws Exception {
        //given
        User user = User.builder()
                .email("sample@sample.com")
                .username("sample")
                .password(new BCryptPasswordEncoder().encode("123"))
                .roles("ROLE_USER")
                .build();
        userRepository.save(user);
        String url = LOCALHOST + port + AUTH_PATH + "/token";
        //when
        HttpEntity<AuthRequest> requestPostEntity = new HttpEntity<>(new AuthRequest("sample@sample.com", "123"));
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.POST, requestPostEntity, String.class);
        //then
        assertTrue(exchange.getStatusCode().is2xxSuccessful());
        assertFalse(exchange.getBody().isEmpty());
        assertFalse(exchange.getBody().isBlank());
    }

    @Test
    void getTokenShouldFailWhenNotAuthenticated() throws Exception {
        //given
        User user = User.builder()
                .email("sample@sample.com")
                .username("sample")
                .password(new BCryptPasswordEncoder().encode("123"))
                .roles("ROLE_USER")
                .build();
        userRepository.save(user);
        String url = LOCALHOST + port + AUTH_PATH + "/token";
        //when
        HttpEntity<AuthRequest> requestPostEntity = new HttpEntity<>(new AuthRequest("notExistUser", "123"));
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestPostEntity, String.class);
        //then
        System.out.println(response.getStatusCode());
        assertTrue(response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(401)));
        assertEquals("{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Bad credentials\",\"instance\":\"/auth/token\"}", response.getBody());
    }

    @Test
    void removeUserShouldPass() throws Exception {
        //given
        User user = User.builder()
                .email("sample@sample.com")
                .username("sample")
                .password(new BCryptPasswordEncoder().encode("123"))
                .roles("ROLE_USER")
                .build();
        userRepository.save(user);
        String url = LOCALHOST + port + AUTH_PATH + "/user?username=" + user.getEmail();
        //when
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(generateToken());
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, String.class);
        //then
        assertTrue(exchange.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200)));
        assertEquals("User {sample@sample.com} removed successfully", exchange.getBody());
    }

    private String generateToken() {
        String url = LOCALHOST + port + AUTH_PATH + "/token";
        HttpEntity<AuthRequest> requestPostEntity = new HttpEntity<>(new AuthRequest("sample@sample.com", "123"));
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.POST, requestPostEntity, String.class);
        return exchange.getBody();
    }

    @Test
    void removeUserShouldFailWithUserWhichIsNotAuthenticated() throws Exception {
        String url = LOCALHOST + port + AUTH_PATH + "/user?username=" + "notExist@sample.com";
        //when
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(generateToken());
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, String.class);
        //then
        assertTrue(exchange.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(403)));
    }
}
