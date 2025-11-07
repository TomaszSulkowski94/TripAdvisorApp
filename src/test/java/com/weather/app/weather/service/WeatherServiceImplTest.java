package com.weather.app.weather.service;

import com.weather.app.localization.model.City;
import com.weather.app.localization.service.LocalizationService;
import com.weather.app.weather.model.CurrentWeather;
import com.weather.app.weather.model.WeatherDescriptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;

import static com.weather.app.weather.model.WeatherDescriptions.CLEAR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

class WeatherServiceImplTest {

    private WeatherServiceImpl weatherService;
    private AutoCloseable mocks;

    @Mock
    private CurrentWeatherDeserializer currentWeatherDeserializer;
    @Mock
    private LocalizationService localizationService;

    @BeforeEach
    void setUp() {
        mocks = openMocks(this);
        weatherService = new WeatherServiceImpl(currentWeatherDeserializer, localizationService);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void getCurrentWeatherForLocalizationShouldPass() {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(currentWeatherDeserializer.deserializeWeather(anyString())).thenReturn(prepareCurrentWeather());
        ReflectionTestUtils.setField(weatherService, "apiKey", "cc43bd14f737f83d76e29c00a40a7a18");
        CurrentWeather currentWeather = weatherService.getCurrentWeatherForLocalization(lat, lon);
        //then
        assertEquals("bezchmurnie", currentWeather.getWeatherDescription());
        assertEquals(9.81, currentWeather.getTempMax());
        assertEquals(6.48, currentWeather.getTempMin());
        assertEquals(7.97, currentWeather.getTemp());
        assertEquals("Warszawa", currentWeather.getStation());
        assertEquals(84.0, currentWeather.getHumidity());
        assertEquals(4.12, currentWeather.getWindSpeed());
        assertEquals(LocalDateTime.parse("2025-10-13T04:57:14"), currentWeather.getSunrise());
        assertEquals(LocalDateTime.parse("2025-10-13T15:46:44"), currentWeather.getSunset());
        assertEquals(1020.0, currentWeather.getPressure());
    }

    @Test
    void getCurrentWeatherForCityShouldPass(){
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        ReflectionTestUtils.setField(weatherService, "apiKey", "cc43bd14f737f83d76e29c00a40a7a18");
        City city = new City("Warszawa", 56.22977, 23.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        when(localizationService.getCity(cityName,country,null)).thenReturn(city);
        when(weatherService.getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()),String.valueOf(city.getLongitude()))).thenReturn(prepareCurrentWeather());
        CurrentWeather currentWeather = weatherService.getCurrentWeatherForCity(cityName, country);
        //then
        assertEquals("bezchmurnie", currentWeather.getWeatherDescription());
        assertEquals(9.81, currentWeather.getTempMax());
        assertEquals(6.48, currentWeather.getTempMin());
        assertEquals(7.97, currentWeather.getTemp());
        assertEquals("Warszawa", currentWeather.getStation());
        assertEquals(84.0, currentWeather.getHumidity());
        assertEquals(4.12, currentWeather.getWindSpeed());
        assertEquals(LocalDateTime.parse("2025-10-13T04:57:14"), currentWeather.getSunrise());
        assertEquals(LocalDateTime.parse("2025-10-13T15:46:44"), currentWeather.getSunset());
        assertEquals(1020.0, currentWeather.getPressure());
    }

    @Test
    void getWeatherForIncorrectLocalizationShouldFail() {
        //given
        String lat = "52.23";
        String lon = "Incorrect";
        //when
        when(currentWeatherDeserializer.deserializeWeather(anyString())).thenReturn(prepareCurrentWeather());
        ReflectionTestUtils.setField(weatherService, "apiKey", "cc43bd14f737f83d76e29c00a40a7a18");
        //then
        assertThrows(WebClientResponseException.class, () -> weatherService.getCurrentWeatherForLocalization(lat, lon));
    }

    @Test
    void getWeatherWithoutApiKey() {
        //given
        //when
        //then
        assertThrows(NullPointerException.class, () -> weatherService.getCurrentWeatherForLocalization("", ""));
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
                .weatherDescription("bezchmurnie")
                .mainWeather(CLEAR.getDescription())
                .sunrise(LocalDateTime.parse("2025-10-13T04:57:14"))
                .sunset(LocalDateTime.parse("2025-10-13T15:46:44"))
                .build();
    }
}