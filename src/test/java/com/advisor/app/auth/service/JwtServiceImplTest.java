package com.advisor.app.auth.service;

import com.advisor.app.auth.model.User;
import com.advisor.app.auth.model.UserInfoDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import java.util.Date;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;

@WebMvcTest(JwtServiceImpl.class)
class JwtServiceImplTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void generateTokenShouldCreateNewToken() {
        //given
        String email = "sample@email.com";
        //when
        String token = jwtService.generateToken(email);
        //then
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertFalse(token.isEmpty());
    }

    @Test
    void validateTokenShouldReturnTrueWhenMatch() {
        //given
        User user = new User(1L, "sample", "sample@email.com", "testPass", emptyList(), ROLE_USER.getROLE());
        UserInfoDetails sampleUserDetails = new UserInfoDetails(user);
        String sampleToken = jwtService.generateToken(sampleUserDetails.getUsername());
        //when
        Boolean result = jwtService.validateToken(sampleToken, sampleUserDetails);
        //then
        assertTrue(result);
    }

    @Test
    void validateTokenShouldReturnFalseWIthDIfferentUserName() {
        //given
        User user = new User(1L, "sample", "sample@email.com", "testPass", emptyList(), ROLE_USER.getROLE());
        UserInfoDetails sampleUserDetails = new UserInfoDetails(user);
        String sampleToken = jwtService.generateToken("otherUser@email.com");
        //when
        Boolean result = jwtService.validateToken(sampleToken, sampleUserDetails);
        //then
        assertFalse(result);
    }

    @Test
    void extractUserName() {
        //given
        String email = "sampleUser@email.com";
        String sampleToken = jwtService.generateToken(email);
        //when
        String res = jwtService.extractUserName(sampleToken);
        //then
        assertEquals(email, res);
    }

    @Test
    void extractExpiration() {
        //given
        String email = "sampleUser@email.com";
        String sampleToken = jwtService.generateToken(email);
        //when
        Date date = jwtService.extractExpiration(sampleToken);
        //then
        assertNotNull(date);
    }
}