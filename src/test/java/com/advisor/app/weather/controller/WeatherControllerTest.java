package com.advisor.app.weather.controller;

import com.advisor.app.auth.config.SecurityConfig;
import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.localization.exception.LocalizationNotFoundException;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.ForecastWeather;
import com.advisor.app.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = WeatherController.class)
@AutoConfigureMockMvc(addFilters = false)
class WeatherControllerTest {

    private static final String URL = "/weather";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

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
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Issue occurred inside service\",\"instance\":\"/weather/cities\"}"))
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
                .andExpect(status().isInternalServerError());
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
                .andExpect(status().is5xxServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Issue occurred during running request\",\"instance\":\"/weather/city\"}"));
        //then
    }


    @Test
    void getForecastWeatherForLocalization() throws Exception {
        //given
        String expectedRest = "[{\"hour\":\"2026-06-30T15:00:00\",\"temp\":304.62,\"tempMax\":305.76,\"tempMin\":304.62,\"feelsLike\":304.85,\"pressure\":1020.0,\"humidity\":41.0,\"mainWeather\":\"Clouds\",\"weatherDescription\":\"few clouds\"},{\"hour\":\"2026-06-30T18:00:00\",\"temp\":306.2,\"tempMax\":307.28,\"tempMin\":306.2,\"feelsLike\":308.18,\"pressure\":1019.0,\"humidity\":45.0,\"mainWeather\":\"Clouds\",\"weatherDescription\":\"scattered clouds\"}]";
        //when
        when(weatherService.getForecastForLocalization(anyString(), anyString())).thenReturn(prepareForecastWarsaw());
        mockMvc.perform(
                        get(URL + "/forecast/localization")
                                .param("lat", "52.23")
                                .param("lon", "21.02")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedRest));
        //then
    }

    @Test
    void getForecastWeatherForLocalizationWithNullResultShouldFail() throws Exception {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(weatherService.getForecastForLocalization(lat, lon)).thenReturn(null);
        mockMvc.perform(
                        get(URL + "/forecast/localization")
                                .param("lat", lat)
                                .param("lon", lon)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found forecast weather for city with latitude {52.23} and longitude {21.02}"));
        //then
    }

    @Test
    void getForecastWeatherForLocalizationWithExceptionShouldFail() throws Exception {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(weatherService.getForecastForLocalization(lat, lon)).thenThrow(LocalizationNotFoundException.class);
        mockMvc.perform(
                        get(URL + "/forecast/localization")
                                .param("lat", lat)
                                .param("lon", lon)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
        //then
    }

    @Test
    void getForecastWeatherForLocalizationShouldFailWithMissingLatParam() throws Exception {
        //when
        mockMvc.perform(
                        get(URL + "/forecast/localization")
                                .param("lon", "21.01178")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
        //then
    }

    @Test
    void getForecastWeatherForLocalizationShouldFailWithMissingLonParam() throws Exception {
        //when
        mockMvc.perform(
                        get(URL + "/forecast/localization")
                                .param("lat", "52.22977")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
        //then
    }

    @Test
    void getForecastWeatherForCity() throws Exception {
        //given
        String expectedRest = "[{\"hour\":\"2026-06-30T15:00:00\",\"temp\":304.62,\"tempMax\":305.76,\"tempMin\":304.62,\"feelsLike\":304.85,\"pressure\":1020.0,\"humidity\":41.0,\"mainWeather\":\"Clouds\",\"weatherDescription\":\"few clouds\"},{\"hour\":\"2026-06-30T18:00:00\",\"temp\":306.2,\"tempMax\":307.28,\"tempMin\":306.2,\"feelsLike\":308.18,\"pressure\":1019.0,\"humidity\":45.0,\"mainWeather\":\"Clouds\",\"weatherDescription\":\"scattered clouds\"}]";
        //when
        when(weatherService.getForecastWeatherForCity("Warszawa", "Polska")).thenReturn(prepareForecastWarsaw());
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("cityName", "Warszawa")
                                .queryParam("country", "Polska")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedRest));
        //then
    }

    @Test
    void getForecastWeatherForCityShouldFailWithExceptionInsideWeatherService() throws Exception {
        //given
        when(weatherService.getForecastWeatherForCity("Warszawa", "Polska")).thenThrow(new NullPointerException("Issue occurred during running request"));
        //when
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("cityName", "Warszawa")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Issue occurred during running request\",\"instance\":\"/weather/forecast/city\"}"));
        //then
    }

    @Test
    void getForecastWeatherForCityShouldFailWithMissingCountryParam() throws Exception {
        //when
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("cityName", "Warszawa")
                )
                .andExpect(status().is4xxClientError());
        //then
    }

    @Test
    void getForecastWeatherForCityShouldFailWithMissingCityNameParam() throws Exception {
        //when
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("country", "Polska")
                )
                .andExpect(status().is4xxClientError());
        //then
    }

    @Test
    void getForecastWeatherForCityWithNullResultShouldFail() throws Exception {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        when(weatherService.getForecastWeatherForCity(cityName, country)).thenReturn(null);
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("cityName", cityName)
                                .queryParam("country", country)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found forecast weather for city {Warszawa} and country {Polska}"));
        //then
    }

    @Test
    void getForecastWeatherForCityWithEmptyResultShouldFail() throws Exception {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        when(weatherService.getForecastWeatherForCity(cityName, country)).thenReturn(List.of());
        mockMvc.perform(
                        get(URL + "/forecast/city")
                                .queryParam("cityName", cityName)
                                .queryParam("country", country)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found forecast weather for city {Warszawa} and country {Polska}"));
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

    private List<ForecastWeather> prepareForecastWarsaw() {
        return List.of(
                ForecastWeather.builder()
                        .hour(LocalDateTime.parse("2026-06-30T15:00:00"))
                        .temp(304.62)
                        .tempMax(305.76)
                        .tempMin(304.62)
                        .feelsLike(304.85)
                        .pressure(1020.0)
                        .humidity(41.0)
                        .mainWeather("Clouds")
                        .weatherDescription("few clouds")
                        .build(),
                ForecastWeather.builder()
                        .hour(LocalDateTime.parse("2026-06-30T18:00:00"))
                        .temp(306.2)
                        .tempMax(307.28)
                        .tempMin(306.2)
                        .feelsLike(308.18)
                        .pressure(1019.0)
                        .humidity(45.0)
                        .mainWeather("Clouds")
                        .weatherDescription("scattered clouds")
                        .build()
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