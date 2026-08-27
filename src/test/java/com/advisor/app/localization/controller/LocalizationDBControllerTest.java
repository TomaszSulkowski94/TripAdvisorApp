package com.advisor.app.localization.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.service.LocalizationDbService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LocalizationDBController.class)
@AutoConfigureMockMvc(addFilters = false)
class LocalizationDBControllerTest {

    private static final String URL = "/localization-db";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LocalizationDbService localizationDbService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    void pingController() throws Exception {
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Localization db controller is ready for use"));
    }

    @Test
    void getCitiesFromDBShouldPass() throws Exception {
        //given
        when(localizationDbService.getAllCitiesFromDB()).thenReturn(prepareReturnList());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"id\":1,\"name\":\"Warsaw\",\"latitude\":52.2297,\"longitude\":21.0122,\"timezone\":\"Europe/Warsaw\",\"country\":\"Poland\",\"countryCode\":\"PL\",\"district\":\"Masovian\"},{\"id\":2,\"name\":\"Krakow\",\"latitude\":50.0647,\"longitude\":19.945,\"timezone\":\"Europe/Warsaw\",\"country\":\"Poland\",\"countryCode\":\"PL\",\"district\":\"Lesser Poland\"}]"));
        //then
    }

    @Test
    void getCityByIdShouldPass() throws Exception {
        //given
        when(localizationDbService.getCityFromDb(anyLong())).thenReturn(
                new CityEntity(
                        1L,
                        "Warsaw",
                        52.2297,
                        21.0122,
                        "Europe/Warsaw",
                        "Poland",
                        "PL",
                        "Masovian",
                        Collections.emptyList()
                )
        );
        //when
        mockMvc.perform(
                        get(URL + "/city/1")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"name\":\"Warsaw\",\"latitude\":52.2297,\"longitude\":21.0122,\"timezone\":\"Europe/Warsaw\",\"country\":\"Poland\",\"countryCode\":\"PL\",\"district\":\"Masovian\",\"users\":[]}"));
        //then
    }

    @Test
    void getCityFromDBShouldReturnNotFound() throws Exception {
        //given
        when(localizationDbService.getCityFromDb(anyLong())).thenThrow(new EntityNotFoundException("Not found city with id {1L}"));
        //when
        mockMvc.perform(
                        get(URL + "/city/1")
                )
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found city with id {1L}\",\"instance\":\"/localization-db/city/1\"}"));
        //then
    }

    @Test
    void saveCityToDBShouldReturnCreated() throws Exception {
        //given
        CityEntity savedEntity = new CityEntity(1L, "Warsaw", 52.2297, 21.0122, "Europe/Warsaw", "Poland", "PL", "Masovian", Collections.emptyList());

        when(localizationDbService.saveCityToDB(any(CityDto.class))).thenReturn(savedEntity);

        //when
        mockMvc.perform(
                        post(URL + "/city")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "Warsaw",
                                            "latitude": 52.2297,
                                            "longitude": 21.0122,
                                            "timezone": "Europe/Warsaw",
                                            "country": "Poland",
                                            "countryCode": "PL",
                                            "district": "Masovian"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/city/1"));
        //then
    }

    @Test
    void saveCityToDBShouldReturnInternalServerError() throws Exception {
        //given
        when(localizationDbService.saveCityToDB(any(CityDto.class))).thenThrow(new RuntimeException("Error while saving city"));

        //when
        mockMvc.perform(
                        post(URL + "/city")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "Warsaw",
                                            "latitude": 52.2297,
                                            "longitude": 21.0122,
                                            "timezone": "Europe/Warsaw",
                                            "country": "Poland",
                                            "countryCode": "PL",
                                            "district": "Masovian"
                                        }
                                        """)

                )
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Error while saving city\",\"instance\":\"/localization-db/city\"}"));
        //then
    }

    @Test
    void removeCityFromDBShouldReturnOk() throws Exception {
        //given
        doNothing().when(localizationDbService).removeCityFromDb(anyLong());

        //when
        mockMvc.perform(
                        delete(URL + "/1")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Successfully removed city with id {1} from DB"));
        //then
    }


    @Test
    void removeCityFromDBShouldReturnBadRequest() throws Exception {
        //given
        doThrow(new EntityNotFoundException("Not found city with id {1L}"))
                .when(localizationDbService).removeCityFromDb(anyLong());

        //when
        mockMvc.perform(
                        delete(URL + "/1")
                )
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"Not found city with id {1L}\",\"instance\":\"/localization-db/1\"}"));
        //then
    }

    private List<CityDto> prepareReturnList() {
        return List.of(
                new CityDto(
                        1L,
                        "Warsaw",
                        52.2297,
                        21.0122,
                        "Europe/Warsaw",
                        "Poland",
                        "PL",
                        "Masovian"
                ),
                new CityDto(
                        2L,
                        "Krakow",
                        50.0647,
                        19.945,
                        "Europe/Warsaw",
                        "Poland",
                        "PL",
                        "Lesser Poland")
        );
    }
}