package com.advisor.app.weather.service;

import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationService;
import com.advisor.app.weather.model.CurrentWeather;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.advisor.app.weather.model.WeatherDescriptions.CLEAR;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

@SpringBootTest
@ActiveProfiles("test")
class WeatherServiceImplTest {

    @Autowired
    private WeatherServiceImpl weatherService;
    private AutoCloseable mocks;

    @Value("${language}")
    private String language;
    @Value("${weather.unit}")
    private String units;
    @Value("${weather.api.key}")
    private String apiKey;

    @MockitoBean
    private CurrentWeatherDeserializer currentWeatherDeserializer;
    @MockitoBean
    private LocalizationService localizationService;

    @BeforeEach
    void setUp() {
        mocks = openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void getCurrentWeatherForCitiesShouldPass() {
        //given
        List<String> cities = List.of("Warszawa", "Krakow");
        String country = "Polska";
        City warsaw = City.builder()
                .name("Warszawa")
                .latitude(52.22977)
                .longitude(21.01178)
                .timezone("Europe/Warsaw")
                .country("Polska")
                .countryCode("PL")
                .district("Województwo mazowieckie")
                .build();

        City krakow = City.builder()
                .name("Kraków")
                .latitude(50.06143)
                .longitude(19.93658)
                .timezone("Europe/Warsaw")
                .country("Polska")
                .countryCode("PL")
                .district("Województwo małopolskie")
                .build();

        //when
        when(localizationService.getCity("Warszawa", country)).thenReturn(warsaw);
        when(localizationService.getCity("Krakow", country)).thenReturn(krakow);
        when(currentWeatherDeserializer.deserializeWeather(anyString())).thenReturn(prepareCurrentWeatherWarsaw());
        when(currentWeatherDeserializer.deserializeWeather(anyString())).thenReturn(prepareCurrentWeatherCracow());
        Map<String, CurrentWeather> result = weatherService.getCurrentWeatherForCities(cities, country);
        //then
        assertFalse(result.isEmpty());
        assertTrue(result.containsKey("Warszawa"));
        assertTrue(result.containsKey("Krakow"));
        Mockito.verify(localizationService, times(2)).getCity(anyString(), anyString());
        Mockito.verify(localizationService, times(1)).getCity(eq("Warszawa"), anyString());
        Mockito.verify(localizationService, times(1)).getCity(eq("Krakow"), anyString());
    }


    @Test
    void getCurrentWeatherForLocalizationShouldPass() {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(currentWeatherDeserializer.deserializeWeather(anyString())).thenReturn(prepareCurrentWeatherWarsaw());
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
    void getCurrentWeatherForCityShouldPass() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        City city = new City("Warszawa", 56.22977, 23.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        when(localizationService.getCity(cityName, country)).thenReturn(city);
        when(weatherService.getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()))).thenReturn(prepareCurrentWeatherWarsaw());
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
        //then
        assertThrows(WebClientResponseException.class, () -> weatherService.getCurrentWeatherForLocalization(lat, lon));
    }

    private CurrentWeather prepareCurrentWeatherWarsaw() {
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

    private CurrentWeather prepareCurrentWeatherCracow() {
        return CurrentWeather.builder()
                .temp(10.0)
                .tempMin(6.48)
                .tempMax(14.12)
                .station("Krakow")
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