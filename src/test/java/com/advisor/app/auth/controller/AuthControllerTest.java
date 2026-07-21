package com.advisor.app.auth.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.auth.model.User;
import com.advisor.app.auth.service.JwtService;
import com.advisor.app.auth.service.UserInfoService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    private final String URL = "/auth";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AuthenticationManager authenticationManager;
    @MockitoBean
    private UserInfoService userInfoService;
    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    Authentication authentication;

    @Test
    void pingShouldPass() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Auth controller is ready for use"));
        //then
    }

    @Test
    void addNewUserShouldPass() throws Exception {
        //given
        String sampleBody = """
                {
                "username": "sample",
                "password": "123",
                "email": "sample@sample.com",
                "roles": "ROLE_USER"
                }
                """;
        //when
        mockMvc.perform(
                post(URL + "/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sampleBody)
        ).andExpect(status().isCreated());
        //then
    }

    @Test
    void addNewUserShouldReturnBadRequestWhenEmailIsMissing() throws Exception {
        //given
        String invalidBody = """
                {
                "username": "sample",
                "password": "123",
                "roles": "ROLE_USER"
                }
                """;
        //when
        when(userInfoService.addUser(any(User.class))).thenThrow(new NullPointerException());
        //then
        mockMvc.perform(
                post(URL + "/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void authenticateAndGetTokenShouldReturnTokenWhenCredentialsValid() throws Exception {
        //given
        String userName = "johndoe@example.com";
        String password = "password123";
        String authRequestAsString = "{\"username\":\"" + userName + "\",\"password\":\"" + password + "\"}";
        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(jwtService.generateToken("johndoe@example.com")).thenReturn("sampletoken");

        //when
        mockMvc.perform(post("/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authRequestAsString))
                .andExpect(status().isOk())
                .andExpect(content().string("sampletoken"));
        ;

        verify(jwtService, times(1)).generateToken("johndoe@example.com");
        //then
    }

    @Test
    void getTokenShouldFailWhenNotAuthenticated() throws Exception {
        //given
        String userName = "johndoe@example.com";
        String password = "password123";
        String authRequestAsString = "{\"username\":\"" + userName + "\",\"password\":\"" + password + "\"}";
        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        //when
        mockMvc.perform(post("/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authRequestAsString))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
        verify(authentication, times(1)).isAuthenticated();
        //then
    }

    @Test
    void getTokenShouldFailDuringAuthenticationAndReturnBadRequest() throws Exception {
        //given
        String userName = "johndoe@example.com";
        String password = "password123";
        String authRequestAsString = "{\"username\":\"" + userName + "\",\"password\":\"" + password + "\"}";
        when(authenticationManager.authenticate(any()))
                .thenThrow(new NullPointerException("Not provided correct credentials"));
        //when
        mockMvc.perform(post("/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authRequestAsString)
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,\"detail\":\"Not provided correct credentials\",\"instance\":\"/auth/token\"}"));
        //then
    }


    @Test
    void removeUserShouldPass() throws Exception {
        //given
        String username = "johndoe@example.com";
        when(userInfoService.removeUserByName(username)).thenReturn("User {%s} removed successfully".formatted(username));
        //when
        mockMvc.perform(
                        delete(URL+"/user")
                                .queryParam("username", username)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("User {johndoe@example.com} removed successfully"));
        //then
    }

    @Test
    void removeUserShouldFail() throws Exception {
        //given
        String username = "johndoe@example.com";
        when(userInfoService.removeUserByName(username)).thenThrow(new EntityNotFoundException("Not found user with username {%s}".formatted(username)));
        //when
        mockMvc.perform(
                        delete(URL+"/user")
                                .queryParam("username", username)
                )
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with username {johndoe@example.com}\",\"instance\":\"/auth/user\"}"));
        //then
    }
}