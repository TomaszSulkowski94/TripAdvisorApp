package com.advisor.app.auth.filter;

import com.advisor.app.auth.model.User;
import com.advisor.app.auth.model.UserInfoDetails;
import com.advisor.app.auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSetAuthenticationWhenTokenIsValid() throws ServletException, IOException {
        //given
        UserDetails userDetails = new UserInfoDetails(new User(1L, "john", "johndoe@example.com", "pass", emptyList(), "ROLE_USER"));
        when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
        when(jwtService.extractUserName(anyString())).thenReturn("johndoe@example.com");
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(userDetails);
        when(jwtService.validateToken(anyString(), any())).thenReturn(true);
        //when
        jwtAuthFilter.doFilterInternal(request, response, filterChain);
        //then
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals(userDetails, authentication.getPrincipal());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenNoAuthorizationHeader() throws ServletException, IOException {
        //given
        when(request.getHeader("Authorization")).thenReturn(null);
        //when
        jwtAuthFilter.doFilterInternal(request, response, filterChain);
        //then
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtService, never()).extractUserName(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenHeaderDoesNotStartWithBearer() throws ServletException, IOException {
        //given
        when(request.getHeader("Authorization")).thenReturn("Basic somecredentials");
        //when
        jwtAuthFilter.doFilterInternal(request, response, filterChain);
        //then
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtService, never()).extractUserName(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenTokenIsInvalid() throws ServletException, IOException {
        //given
        UserDetails userDetails = new UserInfoDetails(new User(1L, "john", "johndoe@example.com", "pass", emptyList(), "ROLE_USER"));
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid.jwt.token");
        when(jwtService.extractUserName(anyString())).thenReturn("johndoe@example.com");
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(userDetails);
        when(jwtService.validateToken(anyString(), any())).thenReturn(false);
        //when
        jwtAuthFilter.doFilterInternal(request, response, filterChain);
        //then
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotOverrideExistingAuthentication() throws ServletException, IOException {
        //given
        Authentication existingAuth = new UsernamePasswordAuthenticationToken("existingUser", null, emptyList());
        SecurityContextHolder.getContext().setAuthentication(existingAuth);
        when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
        when(jwtService.extractUserName(anyString())).thenReturn("johndoe@example.com");
        //when
        jwtAuthFilter.doFilterInternal(request, response, filterChain);
        //then
        assertEquals(existingAuth, SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(filterChain).doFilter(request, response);
    }
}