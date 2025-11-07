package com.weather.app.weather.controller;

import com.weather.app.weather.model.CurrentWeather;
import com.weather.app.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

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
    void getCurrentWeatherForCityShouldPass() throws Exception {
        //given
        String expectedResult = "{\"mainWeather\":\"Słonecznie\",\"weatherDescription\":\"bezchmurnie\",\"tempMax\":9.81,\"tempMin\":6.48,\"temp\":7.97,\"station\":\"Warszawa\",\"humidity\":84.0,\"windSpeed\":4.12,\"sunrise\":\"2025-10-13T04:57:14\",\"sunset\":\"2025-10-13T15:46:44\",\"pressure\":1020.0}";
        when(weatherService.getCurrentWeatherForCity("Warszawa", "Polska")).thenReturn(prepareCurrentWeather());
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
        when(weatherService.getCurrentWeatherForLocalization(anyString(), anyString())).thenReturn(prepareCurrentWeather());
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

    private CurrentWeather prepareCurrentWeather() {
        return CurrentWeather.builder()
                .temp(7.97)
                .tempMin(6.48)
                .tempMax(9.81)
                .station("Warszawa")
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