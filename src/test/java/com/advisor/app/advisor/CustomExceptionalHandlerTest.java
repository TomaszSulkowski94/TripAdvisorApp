package com.advisor.app.advisor;

import com.advisor.app.geo.exception.RoutingException;
import com.advisor.app.geo.exception.TripException;
import com.advisor.app.localization.exception.CityNotFoundException;
import com.advisor.app.localization.exception.LocalizationNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomExceptionalHandlerTest {

    private final CustomExceptionalHandler handler = new CustomExceptionalHandler();

    @Test
    void handleLocalizationExceptionShouldReturnNotFound() {
        //given
        LocalizationNotFoundException ex = new LocalizationNotFoundException("Location not found");
        //when
        ProblemDetail response = handler.handleLocalizationException(ex);
        //then
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
        assertEquals("Location not found", response.getDetail());
    }

    @Test
    void handleRoutingExceptionShouldReturnBadRequest() {
        //given
        RoutingException ex = new RoutingException("Error during parsing the object");
        //when
        ProblemDetail response = handler.handleRoutingException(ex);
        //then
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Error during parsing the object", response.getDetail());
    }

    @Test
    void handleTripExceptionShouldReturnBadRequest() {
        //given
        TripException ex = new TripException("Trip error occurred");
        //when
        ProblemDetail response = handler.handleTripException(ex);
        //then
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Trip error occurred", response.getDetail());
    }

    @Test
    void handleUserNotFoundExceptionShouldReturnNotFound() {
        //given
        UsernameNotFoundException ex = new UsernameNotFoundException("User not found");
        //when
        ProblemDetail response = handler.handleUserNotFoundException(ex);
        //then
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
        assertEquals("User not found", response.getDetail());
    }

    @Test
    void handleEntityNotFoundExceptionShouldReturnNotFound() {
        //given
        EntityNotFoundException ex = new EntityNotFoundException("Entity not found");
        //when
        ProblemDetail response = handler.handleEntityNotFoundException(ex);
        //then
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
        assertEquals("Entity not found", response.getDetail());
    }

    @Test
    void handleMissingParameterExceptionShouldReturnBadRequest() {
        //given
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("cityId", "Long");
        //when
        ProblemDetail response = handler.handleMissingParameterException(ex);
        //then
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(response.getDetail().contains("cityId"));
    }

    @Test
    void handleRestExceptionShouldReturnInternalServerError() {
        //given
        NullPointerException ex = new NullPointerException("Unexpected failure");
        //when
        ProblemDetail response = handler.handleRestException(ex);
        //then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatus());
        assertEquals("Unexpected failure", response.getDetail());
    }

    @Test
    void handleRuntimeExceptionShouldReturnInternalServerError() {
        //given
        RuntimeException ex = new RuntimeException("Unexpected failure");
        //when
        ProblemDetail response = handler.handleRuntimeException(ex);
        //then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatus());
        assertEquals("Unexpected failure", response.getDetail());
    }

    @Test
    void handleWebClientResponseExceptionShouldReturnBadRequest() {
        //given
        WebClientResponseException ex = WebClientResponseException.create(
                400, "Bad Request", HttpHeaders.EMPTY, null, null);
        //when
        ProblemDetail response = handler.handleWebClientResponseException(ex);
        //then
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("400 Bad Request", response.getDetail());
    }

    @Test
    void handleCityNotFoundExceptionShouldReturnNotFound() {
        //given
        CityNotFoundException ex = new CityNotFoundException(99L);
        //when
        ProblemDetail response = handler.handleCityNotFoundException(ex);
        //then
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
        assertEquals(ex.getMessage(), response.getDetail());
    }

    @Test
    void handleConstraintViolationExceptionShouldReturnBadRequest() {
        //given
        ConstraintViolationException ex = new ConstraintViolationException("Validation failed", Set.of());
        //when
        ProblemDetail response = handler.handleConstraintViolationException(ex);
        //then
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Validation failed", response.getDetail());
    }

    @Test
    void handleBadCredentialsExceptionShouldReturnUnauthorized() {
        //given
        BadCredentialsException ex = new BadCredentialsException("Bad credentials");
        //when
        ProblemDetail response = handler.handleBadCredentialsException(ex);
        //then
        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertEquals("Bad credentials", response.getDetail());
    }
}