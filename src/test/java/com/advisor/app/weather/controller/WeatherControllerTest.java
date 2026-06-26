package com.advisor.app.weather.controller;

import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
class WeatherControllerTest {

    private static final String URL = "/weather";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void getCurrentWeatherForCitiesShouldReturnBadRequestWithEmptyCityList() throws Exception {
        //given
        when(weatherService.getCurrentWeatherForCities(anyList(), anyString())).thenReturn(prepareCurrentWeatherForCities());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .queryParam("cities", "")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Not provided any cities as parameter"))
        ;
        //then
    }

    @Test
    void getCurrentWeatherForCitiesShouldReturnBadRequestWithBlankCountry() throws Exception {
        //given
        when(weatherService.getCurrentWeatherForCities(anyList(), anyString())).thenReturn(prepareCurrentWeatherForCities());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .queryParam("cities", "Warszawa")
                                .queryParam("country", "")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Not provided any country as parameter"))
        ;
        //then
    }

    @Test
    void getCurrentWeatherForCitiesShouldPass() throws Exception {
        //given
        when(weatherService.getCurrentWeatherForCities(anyList(), anyString())).thenReturn(prepareCurrentWeatherForCities());
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .queryParam("cities", "Warszawa,Krakow")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().isOk());
        //then
    }

    @Test
    void getCurrentWeatherForCitiesShouldPassWithExceptionInService() throws Exception {
        //given
        when(weatherService.getCurrentWeatherForCities(anyList(), anyString())).thenThrow(new NullPointerException("Issue occurred inside service"));
        //when
        mockMvc.perform(
                        get(URL + "/cities")
                                .queryParam("cities", "Warszawa,Krakow")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Issue occurred inside service"))
        ;
        //then

    }

    @Test
    void getCurrentWeatherForCityShouldPass() throws Exception {
        //given
        String expectedResult = "{\"mainWeather\":\"Słonecznie\",\"weatherDescription\":\"bezchmurnie\",\"tempMax\":9.81,\"tempMin\":6.48,\"temp\":7.97,\"station\":\"Warszawa\",\"humidity\":84.0,\"windSpeed\":4.12,\"sunrise\":\"2025-10-13T04:57:14\",\"sunset\":\"2025-10-13T15:46:44\",\"pressure\":1020.0}";
        when(weatherService.getCurrentWeatherForCity("Warszawa", "Polska")).thenReturn(prepareCurrentWeather("Warszawa"));
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "Warszawa")
                                .param("country", "Polska")
                ).andExpect(status().isOk())
                .andExpect(content().string(expectedResult));

        //then
    }

    @Test
    void getCurrentWeatherForCityWhichNotExists() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .param("cityName", "NotExist")
                                .param("country", "Polska")
                ).andExpect(status().isNotFound())
                .andExpect(content().string("Not found current weather for city {NotExist} and country {Polska}"));

        //then
    }

    @Test
    void getCurrentWeather() throws Exception {
        //given
        String expectedRest = "{\"mainWeather\":\"Słonecznie\",\"weatherDescription\":\"bezchmurnie\",\"tempMax\":9.81,\"tempMin\":6.48,\"temp\":7.97,\"station\":\"Warszawa\",\"humidity\":84.0,\"windSpeed\":4.12,\"sunrise\":\"2025-10-13T04:57:14\",\"sunset\":\"2025-10-13T15:46:44\",\"pressure\":1020.0}";
        //when
        when(weatherService.getCurrentWeatherForLocalization(anyString(), anyString())).thenReturn(prepareCurrentWeather("Warszawa"));
        mockMvc.perform(
                        get(URL + "/localization")
                                .param("lat", "52.23")
                                .param("lon", "21.02")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedRest));
        //then
    }


    @Test
    void getCurrentWeatherWithNullResultShouldFail() throws Exception {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(weatherService.getCurrentWeatherForLocalization(lat, lon)).thenReturn(null);
        mockMvc.perform(
                        get(URL + "/localization")
                                .param("lat", lat)
                                .param("lon", lon)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found weather for latitude {52.23} and longitude {21.02}"));

        //then
    }


    @Test
    void getCurrentWeatherWithExceptionShouldFail() throws Exception {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(weatherService.getCurrentWeatherForLocalization(lat, lon)).thenThrow(NullPointerException.class);
        mockMvc.perform(
                        get(URL + "/localization")
                                .param("lat", lat)
                                .param("lon", lon)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
        //then
    }

    @Test
    void getCurrentCityByCityNameShouldFailWithExceptionInsideWeatherService() throws Exception {
        //given
        when(weatherService.getCurrentWeatherForCity("Warszawa", "Polska")).thenThrow(new NullPointerException("Issue occurred during running request"));
        //when
        mockMvc.perform(
                        get(URL + "/city")
                                .queryParam("cityName", "Warszawa")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Issue occurred during running request"));
        //then
    }


    @Test
    void pingControllerShouldPass() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Weather controller is ready for use"));
        //then
    }

    private Map<String, CurrentWeather> prepareCurrentWeatherForCities() {
        return Map.of(
                "Warszawa", prepareCurrentWeather("Warszawa"),
                "Krakow", prepareCurrentWeather("Krakow")
        );
    }

    private CurrentWeather prepareCurrentWeather(String cityName) {
        return CurrentWeather.builder()
                .temp(7.97)
                .tempMin(6.48)
                .tempMax(9.81)
                .station(cityName)
                .pressure(1020.0)
                .windSpeed(4.12)
                .humidity(84.0)
                .mainWeather("Słonecznie")
                .weatherDescription("bezchmurnie")
                .sunrise(LocalDateTime.parse("2025-10-13T04:57:14"))
                .sunset(LocalDateTime.parse("2025-10-13T15:46:44"))
                .build();
    }
}