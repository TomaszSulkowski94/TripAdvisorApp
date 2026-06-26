package com.advisor.app.trip.service;

import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.geo.service.TripAdvisorService;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.service.LocalizationService;
import com.advisor.app.trip.model.Trip;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.WeatherDescriptions;
import com.advisor.app.weather.service.WeatherService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

class TripServiceImplTest {

    private TripService tripService;
    private AutoCloseable mocks;

    @Mock
    private TripAdvisorService tripAdvisorService;
    @Mock
    private LocalizationService localizationService;
    @Mock
    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        mocks = openMocks(this);
        tripService = new TripServiceImpl(tripAdvisorService, localizationService, weatherService);
    }

    @AfterEach
    void tearDown() throws Exception {
        Mockito.validateMockitoUsage();
        mocks.close();
    }

    @Test
    void getWeatherAndTripAdvicesForLocalizationWithGoodConditions() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        int radius = 2000;
        int numberOfAdvices = 1;
        //when
        when(localizationService.getCity(cityName, country)).thenReturn(prepareSampleCity());
        when(weatherService.getCurrentWeatherForLocalization(anyString(), anyString())).thenReturn(prepareSampleWeather(WeatherDescriptions.CLEAR.getDescription(), "bezchmurnie"));
        when(tripAdvisorService.getGoodWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareSampleCustomTripAdvices());
        Trip weatherAndTripAdvicesForLocalization = tripService.getWeatherAndTripAdvicesForLocalization(cityName, country, radius, numberOfAdvices);
        //then
        assertEquals("Warszawa", weatherAndTripAdvicesForLocalization.getCity().getName());
        assertEquals("Polska", weatherAndTripAdvicesForLocalization.getCity().getCountry());
        assertEquals("bezchmurnie", weatherAndTripAdvicesForLocalization.getCurrentWeather().getWeatherDescription());
        assertEquals(WeatherDescriptions.CLEAR.getDescription(), weatherAndTripAdvicesForLocalization.getCurrentWeather().getMainWeather());
        assertEquals(1020.0, weatherAndTripAdvicesForLocalization.getCurrentWeather().getPressure());
        assertEquals(2, weatherAndTripAdvicesForLocalization.getTripAdvices().size());
    }

    @Test
    void getWeatherAndTripAdvicesForLocalizationWithBadConditions() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        int radius = 2000;
        int numberOfAdvices = 1;
        //when
        when(localizationService.getCity(cityName, country)).thenReturn(prepareSampleCity());
        when(weatherService.getCurrentWeatherForLocalization(anyString(), anyString())).thenReturn(prepareSampleWeather(WeatherDescriptions.RAIN.getDescription(), "deszczowo"));
        when(tripAdvisorService.getBadWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareSampleCustomTripAdvices());
        Trip weatherAndTripAdvicesForLocalization = tripService.getWeatherAndTripAdvicesForLocalization(cityName, country, radius, numberOfAdvices);
        //then
        assertEquals("Warszawa", weatherAndTripAdvicesForLocalization.getCity().getName());
        assertEquals("Polska", weatherAndTripAdvicesForLocalization.getCity().getCountry());
        assertEquals("deszczowo", weatherAndTripAdvicesForLocalization.getCurrentWeather().getWeatherDescription());
        assertEquals(WeatherDescriptions.RAIN.getDescription(), weatherAndTripAdvicesForLocalization.getCurrentWeather().getMainWeather());
        assertEquals(1020.0, weatherAndTripAdvicesForLocalization.getCurrentWeather().getPressure());
        assertEquals(2, weatherAndTripAdvicesForLocalization.getTripAdvices().size());
    }

    @Test
    void getWeatherAndTripAdvicesForLocalizationWithCategories() {
        //given
        String categories = "catering";
        String cityName = "Warszawa";
        String country = "Polska";
        int radius = 2000;
        int numberOfAdvices = 1;
        //when
        when(localizationService.getCity(cityName, country)).thenReturn(prepareSampleCity());
        when(weatherService.getCurrentWeatherForLocalization(anyString(), anyString())).thenReturn(prepareSampleWeather(WeatherDescriptions.CLEAR.getDescription(), "bezchmurnie"));
        when(tripAdvisorService.getCustomAdvices(anyString(), anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareSampleCustomTripAdvices());
        Trip weatherAndTripAdvicesForLocalization = tripService.getWeatherAndTripAdvicesForLocalizationWithCategories(categories, cityName, country, radius, numberOfAdvices);
        //then
        assertEquals("Warszawa", weatherAndTripAdvicesForLocalization.getCity().getName());
        assertEquals("Polska", weatherAndTripAdvicesForLocalization.getCity().getCountry());
        assertEquals("bezchmurnie", weatherAndTripAdvicesForLocalization.getCurrentWeather().getWeatherDescription());
        assertEquals(WeatherDescriptions.CLEAR.getDescription(), weatherAndTripAdvicesForLocalization.getCurrentWeather().getMainWeather());
        assertEquals(1020.0, weatherAndTripAdvicesForLocalization.getCurrentWeather().getPressure());
        assertEquals(2, weatherAndTripAdvicesForLocalization.getTripAdvices().size());
    }

    private City prepareSampleCity() {
        return new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
    }

    private List<TripAdvice> prepareSampleCustomTripAdvices() {
        TripAdvice advice1 = TripAdvice.builder()
                .name("Mokotowska 69")
                .city("Warsaw")
                .postCode("00-530")
                .suburb("Midtown")
                .cityBlock("Krucza")
                .street("Mokotowska")
                .houseNumber("69")
                .longitude(21.022181283845583)
                .latitude(52.2272677)
                .formattedAddress("Mokotowska 69, 00-530 Warsaw, Poland")
                .phone("+48 22 628 73 84;+48 22 627 20 33")
                .amenity(null)
                .cuisine(null)
                .website("https://mokotowska69.pl/")
                .coordinates(new double[]{21.022181283845583, 52.22726769910071})
                .build();


        TripAdvice advice2 = TripAdvice.builder()
                .name("Aioli")
                .city("Warsaw")
                .postCode("00-052")
                .suburb("Midtown")
                .cityBlock(null)
                .street("Świętokrzyska")
                .houseNumber("18")
                .longitude(21.011963)
                .latitude(52.2361657)
                .formattedAddress("Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland")
                .phone("+48 518 819 302")
                .amenity(null)
                .cuisine(null)
                .website("http://aioli.com.pl/")
                .coordinates(new double[]{21.011963, 52.23616569910017})
                .build();

        return List.of(advice1, advice2);
    }

    private CurrentWeather prepareSampleWeather(String mainWeather, String weatherDescription) {
        return CurrentWeather.builder()
                .temp(7.97)
                .tempMin(6.48)
                .tempMax(9.81)
                .station("Warszawa")
                .pressure(1020.0)
                .windSpeed(4.12)
                .humidity(84.0)
                .weatherDescription(weatherDescription)
                .mainWeather(mainWeather)
                .sunrise(LocalDateTime.parse("2025-10-13T04:57:14"))
                .sunset(LocalDateTime.parse("2025-10-13T15:46:44"))
                .build();
    }
}