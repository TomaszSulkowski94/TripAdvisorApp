package com.advisor.app.weather.service;

import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationApiService;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.ForecastWeather;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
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

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
@Tag("live")
class WeatherServiceImplTest {

    @Autowired
    private WeatherServiceImpl weatherService;

    @Value("${language}")
    private String language;
    @Value("${weather.unit}")
    private String units;
    @Value("${weather.api.key}")
    private String apiKey;

    @MockitoBean
    private CurrentWeatherDeserializer currentWeatherDeserializer;
    @MockitoBean
    private LocalizationApiService localizationApiService;
    @MockitoBean
    private ForecastWeatherDeserializer forecastWeatherDeserializer;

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
        when(localizationApiService.getCity("Warszawa", country)).thenReturn(warsaw);
        when(localizationApiService.getCity("Krakow", country)).thenReturn(krakow);
        when(currentWeatherDeserializer.deserialize(anyString())).thenReturn(prepareCurrentWeatherWarsaw());
        when(currentWeatherDeserializer.deserialize(anyString())).thenReturn(prepareCurrentWeatherCracow());
        Map<String, CurrentWeather> result = weatherService.getCurrentWeatherForCities(cities, country);
        //then
        assertFalse(result.isEmpty());
        assertTrue(result.containsKey("Warszawa"));
        assertTrue(result.containsKey("Krakow"));
        Mockito.verify(localizationApiService, times(2)).getCity(anyString(), anyString());
        Mockito.verify(localizationApiService, times(1)).getCity(eq("Warszawa"), anyString());
        Mockito.verify(localizationApiService, times(1)).getCity(eq("Krakow"), anyString());
    }


    @Test
    void getCurrentWeatherForLocalizationShouldPass() {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(currentWeatherDeserializer.deserialize(anyString())).thenReturn(prepareCurrentWeatherWarsaw());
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
        when(localizationApiService.getCity(cityName, country)).thenReturn(city);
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

    @Test
    void getForecastForLocalizationShouldPass() {
        //given
        String lat = "52.23";
        String lon = "21.02";
        //when
        when(forecastWeatherDeserializer.deserialize(anyString())).thenReturn(prepareForecastWarsaw());
        List<ForecastWeather> forecast = weatherService.getForecastForLocalization(lat, lon);
        //then
        assertEquals(2, forecast.size());

        ForecastWeather first = forecast.get(0);
        assertEquals(LocalDateTime.parse("2026-06-30T15:00:00"), first.getHour());
        assertEquals(304.62, first.getTemp());
        assertEquals(305.76, first.getTempMax());
        assertEquals(304.62, first.getTempMin());
        assertEquals(304.85, first.getFeelsLike());
        assertEquals(1020.0, first.getPressure());
        assertEquals(41.0, first.getHumidity());
        assertEquals("Clouds", first.getMainWeather());
        assertEquals("few clouds", first.getWeatherDescription());

        ForecastWeather second = forecast.get(1);
        assertEquals(LocalDateTime.parse("2026-06-30T18:00:00"), second.getHour());
        assertEquals(306.2, second.getTemp());
    }

    @Test
    void getForecastForCityShouldPass() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        City city = new City("Warszawa", 56.22977, 23.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        when(localizationApiService.getCity(cityName, country)).thenReturn(city);
        when(weatherService.getForecastForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()))).thenReturn(prepareForecastWarsaw());
        List<ForecastWeather> forecast = weatherService.getForecastWeatherForCity(cityName, country);
        //then
        assertEquals(2, forecast.size());
        assertEquals("Clouds", forecast.get(0).getMainWeather());
        assertEquals("few clouds", forecast.get(0).getWeatherDescription());
    }

    @Test
    void getForecastForIncorrectLocalizationShouldFail() {
        //given
        String lat = "52.23";
        String lon = "Incorrect";
        //when
        //then
        assertThrows(WebClientResponseException.class, () -> weatherService.getForecastForLocalization(lat, lon));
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