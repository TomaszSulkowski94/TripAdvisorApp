package com.advisor.app.localization.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.localization.exception.CityNotFoundException;
import com.advisor.app.localization.exception.LocalizationNotFoundException;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationApiService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LocalizationController.class)
@AutoConfigureMockMvc(addFilters = false)
class LocalizationControllerTest {

    private static final String URL = "/localization";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LocalizationApiService localizationApiService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    void pingControllerShouldPass() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Localization controller is ready for use"));
        //then
    }


    @Test
    void getCityWithCityNameShouldPass() throws Exception {
        //given
        City sampleCity = new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        String expectedResult = "{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}";
        when(localizationApiService.getCity(anyString(), any())).thenReturn(sampleCity);
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "Warszawa")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCityWithCityNameAndCountryShouldPass() throws Exception {
        //given
        City sampleCity = new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        String expectedResult = "{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}";
        when(localizationApiService.getCity(anyString(), anyString())).thenReturn(sampleCity);
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "Warszawa")
                                .param("country", "Polska")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCityWithCityNameAndCountryAndSizeShouldPass() throws Exception {
        //given
        City sampleCity = new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        String expectedResult = "{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}";
        when(localizationApiService.getCity(anyString(), anyString())).thenReturn(sampleCity);
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "Warszawa")
                                .param("country", "Polska")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCityWithCityNameAndCountryAndSizeAndLanguageShouldPass() throws Exception {
        //given
        City sampleCity = new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        String expectedResult = "{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}";
        when(localizationApiService.getCity(anyString(), anyString())).thenReturn(sampleCity);
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "Warszawa")
                                .param("country", "Polska")
                                .param("size", "1")
                                .param("language", "pl")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCityWithMissingParameterShouldFail() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/city").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCityWithMissingIncorrectParameterShouldFail() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/city").param("cityName", "").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing parameter cityName"));
    }

    @Test
    void getCityWithIncorrectCityNameShouldFail() throws Exception {
        //given
        when(localizationApiService.getCity(anyString(), any())).thenThrow(CityNotFoundException.class);
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "INCORRECT_NAME")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"instance\":\"/localization/city\"}"));
    }


    @Test
    void getCitiesShouldPass() throws Exception {
        //given
        String expectedResult = "[{\"name\":\"SampleCity\",\"latitude\":56.22977,\"longitude\":23.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"},{\"name\":\"SampleCity2\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}]";
        when(localizationApiService.getCities(anyString(), any(), any())).thenReturn(prepareSampleCitiesList());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "SampleCity")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCitiesShouldPassWithCityNameAndCountry() throws Exception {
        //given
        String expectedResult = "[{\"name\":\"SampleCity\",\"latitude\":56.22977,\"longitude\":23.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"},{\"name\":\"SampleCity2\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}]";
        when(localizationApiService.getCities(anyString(), anyString(), any())).thenReturn(prepareSampleCitiesList());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "SampleCity")
                                .param("country", "Polska")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCitiesShouldPassWithCityNameAndCountryAndSize() throws Exception {
        //given
        String expectedResult = "[{\"name\":\"SampleCity\",\"latitude\":56.22977,\"longitude\":23.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"},{\"name\":\"SampleCity2\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}]";
        when(localizationApiService.getCities(anyString(), anyString(), anyInt())).thenReturn(prepareSampleCitiesList());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "SampleCity")
                                .param("country", "Polska")
                                .param("size", "2")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCitiesShouldPassWithCityNameAndCountryAndSizeAndLanguage() throws Exception {
        //given
        String expectedResult = "[{\"name\":\"SampleCity\",\"latitude\":56.22977,\"longitude\":23.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"},{\"name\":\"SampleCity2\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}]";
        when(localizationApiService.getCities(anyString(), anyString(), anyInt())).thenReturn(prepareSampleCitiesList());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "SampleCity")
                                .param("country", "Polska")
                                .param("size", "2")
                                .param("language", "PL")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResult));
    }

    @Test
    void getCitiesWithMissingCityNameShouldFail() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/cities").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCitiesWithBlankCityNameShouldFail() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCitiesWithIncorrectCityNameShouldFail() throws Exception {
        //given
        when(localizationApiService.getCities(anyString(), any(), any())).thenThrow(LocalizationNotFoundException.class);
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .param("cityName", "INCORRECT NAME")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"instance\":\"/localization/cities\"}"));
    }

    @Test
    void getCurrentLocalization() throws Exception {
        //given
        HttpServletRequest httpServletRequest = Mockito.mock(HttpServletRequest.class);
        when(localizationApiService.getCurrentLocalization(any())).thenReturn("192.168.1.1");
        //when
        mockMvc.perform(get(URL + "/current-location"))
                .andExpect(status().isOk())
                .andExpect(content().string("192.168.1.1"));
    }

    private List<City> prepareSampleCitiesList() {
        return List.of(
                new City("SampleCity", 56.22977, 23.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie"),
                new City("SampleCity2", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie")
        );
    }
}