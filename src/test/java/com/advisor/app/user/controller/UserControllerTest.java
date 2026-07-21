package com.advisor.app.user.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.localization.exception.CityNotFoundException;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.user.model.UserDto;
import com.advisor.app.user.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    private static final String URL = "/user";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    private UserService userService;

    private UserDto prepareUserDto() {
        return UserDto.builder()
                .id(1L)
                .username("jankowalski")
                .favouritePlaces(List.of(prepareCityDto()))
                .build();
    }

    private CityDto prepareCityDto() {
        return CityDto.builder()
                .id(1L)
                .name("Warszawa")
                .build();
    }

    //TODO: POPRAWIC TESTY

    @Test
    void pingShouldPass() throws Exception {
        mockMvc.perform(get(URL + "/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("User controller is ready for use"));
    }

    @Test
    void getUsersShouldReturnOkWithUserList() throws Exception {
        when(userService.getUsers()).thenReturn(List.of(prepareUserDto()));

        mockMvc.perform(get(URL + "/users"))
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"id\":1,\"username\":\"jankowalski\",\"roles\":null,\"favouritePlaces\":[{\"id\":1,\"name\":\"Warszawa\",\"latitude\":0.0,\"longitude\":0.0,\"timezone\":null,\"country\":null,\"countryCode\":null,\"district\":null}]}]"));
    }

    @Test
    void getUsersShouldReturnOkWithEmptyList() throws Exception {
        when(userService.getUsers()).thenReturn(List.of());

        mockMvc.perform(get(URL + "/users"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getUsersShouldReturnBadRequestWhenServiceThrows() throws Exception {
        when(userService.getUsers()).thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get(URL + "/users"))
                .andExpect(status().is5xxServerError())
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Database error\",\"instance\":\"/user/users\"}"));
    }

    @Test
    void getUserShouldReturnOkWithUserDto() throws Exception {
        when(userService.getUserDtoById(1L)).thenReturn(prepareUserDto());

        mockMvc.perform(get(URL).queryParam("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"username\":\"jankowalski\",\"roles\":null,\"favouritePlaces\":[{\"id\":1,\"name\":\"Warszawa\",\"latitude\":0.0,\"longitude\":0.0,\"timezone\":null,\"country\":null,\"countryCode\":null,\"district\":null}]}")
                );
    }

    @Test
    void getUserShouldReturnBadRequestWhenUserNotFound() throws Exception {
        when(userService.getUserDtoById(99L))
                .thenThrow(new EntityNotFoundException("Not found user with id {99}"));

        mockMvc.perform(get(URL).queryParam("userId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with id {99}\",\"instance\":\"/user\"}"));
    }

    @Test
    void getUserShouldReturnBadRequestWhenUserIdMissing() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeCityFromUserShouldReturnOkWithUpdatedUser() throws Exception {
        when(userService.removeFavouritePlaceFromUser(1L, 1L)).thenReturn(prepareUserDto());

        mockMvc.perform(put(URL + "/remove-favourite-cities/1/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"username\":\"jankowalski\",\"roles\":null,\"favouritePlaces\":[{\"id\":1,\"name\":\"Warszawa\",\"latitude\":0.0,\"longitude\":0.0,\"timezone\":null,\"country\":null,\"countryCode\":null,\"district\":null}]}"))
        ;
    }

    @Test
    void removeCityFromUserShouldReturnBadRequestWhenCityNotAssociated() throws Exception {
        when(userService.removeFavouritePlaceFromUser(1L, 99L))
                .thenThrow(new EntityNotFoundException("Not found city with id {99} associated to user {1}"));

        mockMvc.perform(put(URL + "/remove-favourite-cities/1/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found city with id {99} associated to user {1}\",\"instance\":\"/user/remove-favourite-cities/1/99\"}"));
    }

    @Test
    void removeCityFromUserShouldReturnBadRequestWhenUserNotFound() throws Exception {
        when(userService.removeFavouritePlaceFromUser(99L, 1L))
                .thenThrow(new EntityNotFoundException("Not found user with id {99}"));

        mockMvc.perform(put(URL + "/remove-favourite-cities/99/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with id {99}\",\"instance\":\"/user/remove-favourite-cities/99/1\"}"));
    }

    @Test
    void removeAllCitiesFromUserShouldReturnOkWithUpdatedUser() throws Exception {
        UserDto clearedUser = UserDto.builder()
                .id(1L)
                .username("jankowalski")
                .favouritePlaces(List.of())
                .build();
        when(userService.removeFavouritePlaces(1L)).thenReturn(clearedUser);

        mockMvc.perform(put(URL + "/remove-favourite-cities/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"username\":\"jankowalski\",\"roles\":null,\"favouritePlaces\":[]}"));
    }

    @Test
    void removeAllCitiesFromUserShouldReturnBadRequestWhenUserNotFound() throws Exception {
        when(userService.removeFavouritePlaces(99L))
                .thenThrow(new EntityNotFoundException("Not found user with id {99}"));

        mockMvc.perform(put(URL + "/remove-favourite-cities/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with id {99}\",\"instance\":\"/user/remove-favourite-cities/99\"}"));
    }

    @Test
    void getFavouriteCitiesShouldReturnOkWithCityList() throws Exception {
        when(userService.getFavouriteCities(1L)).thenReturn(List.of(prepareCityDto()));

        mockMvc.perform(get(URL + "/cities").queryParam("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"id\":1,\"name\":\"Warszawa\",\"latitude\":0.0,\"longitude\":0.0,\"timezone\":null,\"country\":null,\"countryCode\":null,\"district\":null}]"));
    }

    @Test
    void getFavouriteCitiesShouldReturnEmptyListWhenNoFavourites() throws Exception {
        when(userService.getFavouriteCities(1L)).thenReturn(List.of());

        mockMvc.perform(get(URL + "/cities").queryParam("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getFavouriteCitiesShouldReturnBadRequestWhenUserNotFound() throws Exception {
        when(userService.getFavouriteCities(99L))
                .thenThrow(new EntityNotFoundException("Not found user with id {99}"));

        mockMvc.perform(get(URL + "/cities").queryParam("userId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with id {99}\",\"instance\":\"/user/cities\"}"));
    }

    @Test
    void addCityToFavouritesShouldReturnOkWithUpdatedUser() throws Exception {
        when(userService.addNewCityToFavouritePlaces(1L, 2L)).thenReturn(prepareUserDto());

        mockMvc.perform(put(URL + "/add-city-to-favourite/1/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"username\":\"jankowalski\",\"roles\":null,\"favouritePlaces\":[{\"id\":1,\"name\":\"Warszawa\",\"latitude\":0.0,\"longitude\":0.0,\"timezone\":null,\"country\":null,\"countryCode\":null,\"district\":null}]}"));
    }

    @Test
    void addCityToFavouritesShouldReturnBadRequestWhenUserNotFound() throws Exception {
        when(userService.addNewCityToFavouritePlaces(99L, 1L))
                .thenThrow(new EntityNotFoundException("Not found user with id {99}"));

        mockMvc.perform(put(URL + "/add-city-to-favourite/99/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found user with id {99}\",\"instance\":\"/user/add-city-to-favourite/99/1\"}"));
    }

    @Test
    void addCityToFavouritesShouldReturnBadRequestWhenCityNotFound() throws Exception {
        when(userService.addNewCityToFavouritePlaces(1L, 99L))
                .thenThrow(new CityNotFoundException(99L));

        mockMvc.perform(put(URL + "/add-city-to-favourite/1/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"City not found with id: 99\",\"instance\":\"/user/add-city-to-favourite/1/99\"}"));
    }
}