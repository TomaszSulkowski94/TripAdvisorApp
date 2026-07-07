package com.advisor.app.trip.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.localization.model.City;
import com.advisor.app.trip.model.Trip;
import com.advisor.app.trip.service.TripService;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.WeatherDescriptions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static com.advisor.app.geo.model.Categories.COMMERCIAL;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TripController.class)
@AutoConfigureMockMvc(addFilters = false)
class TripControllerTest {

    private static final String URL = "/trip";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private TripService tripService;
    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    void pingShouldPass() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Trip controller is ready for use"));
        //then
    }

    @Test
    void getWeatherAndTripAdvicesForLocalization() throws Exception {
        //given
        //when
        Trip trip = new Trip(List.of(prepareSampleTripAdviceWithRestaurant()), prepareCurrentWeather(), prepareCity());
        when(tripService.getWeatherAndTripAdvicesForLocalization(anyString(), anyString(), anyInt(), anyInt())).thenReturn(trip);
        //then
        mockMvc.perform(
                        get(URL)
                                .param("cityName", "Warszawa")
                                .param("country", "Poland")
                                .param("radius", "1000")
                                .param("numberOfAdvices", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"tripAdvices\":[{\"name\":\"Mokotowska 69\",\"city\":\"Warsaw\",\"postCode\":\"00-530\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Mokotowska\",\"houseNumber\":\"69\",\"longitude\":21.022181283845583,\"latitude\":52.2272677,\"formattedAddress\":\"Mokotowska 69, 00-530 Warsaw, Poland\",\"phone\":\"+48 22 628 73 84;+48 22 627 20 33\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://mokotowska69.pl/\",\"coordinates\":[21.022181283845583,52.22726769910071]}],\"currentWeather\":{\"mainWeather\":\"Clear\",\"weatherDescription\":\"Bezchmurnie\",\"tempMax\":9.81,\"tempMin\":6.48,\"temp\":7.97,\"station\":\"Warszawa\",\"humidity\":84.0,\"windSpeed\":4.12,\"sunrise\":\"2025-10-13T04:57:14\",\"sunset\":\"2025-10-13T15:46:44\",\"pressure\":1020.0},\"city\":{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}}"));
    }


    @Test
    void getWeatherAndTripAdvicesForLocalizationWithCustomCategories() throws Exception {
        //given
        //when
        Trip trip = new Trip(List.of(prepareSampleTripAdviceWithHeritage()), prepareCurrentWeather(), prepareCity());
        when(tripService.getWeatherAndTripAdvicesForLocalizationWithCategories(anyString(), anyString(), anyString(), anyInt(), anyInt())).thenReturn(trip);
        //then
        mockMvc.perform(
                        get(URL + "/categories")
                                .param("categories", COMMERCIAL.getValue())
                                .param("cityName", "Warszawa")
                                .param("country", "Poland")
                                .param("radius", "1000")
                                .param("numberOfAdvices", "20"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"tripAdvices\":[{\"name\":\"Warszawski Ogród Zoologiczny\",\"city\":\"Warsaw\",\"postCode\":\"03-461\",\"suburb\":\"Praga-Północ\",\"cityBlock\":null,\"street\":\"Ratuszowa\",\"houseNumber\":\"1/3\",\"longitude\":21.021971782196573,\"latitude\":52.2585469,\"formattedAddress\":\"Warsaw Zoo, Ratuszowa 1/3, 03-461 Warsaw, Poland\",\"phone\":\"+48 22 619 40 41\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://zoo.waw.pl/\",\"coordinates\":[21.021971782196577,52.25854689909883]}],\"currentWeather\":{\"mainWeather\":\"Clear\",\"weatherDescription\":\"Bezchmurnie\",\"tempMax\":9.81,\"tempMin\":6.48,\"temp\":7.97,\"station\":\"Warszawa\",\"humidity\":84.0,\"windSpeed\":4.12,\"sunrise\":\"2025-10-13T04:57:14\",\"sunset\":\"2025-10-13T15:46:44\",\"pressure\":1020.0},\"city\":{\"name\":\"Warszawa\",\"latitude\":52.22977,\"longitude\":21.01178,\"timezone\":\"Europe/Warsaw\",\"country\":\"Polska\",\"countryCode\":\"PL\",\"district\":\"Województwo mazowieckie\"}}"));
    }

    private City prepareCity() {
        return new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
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
                .weatherDescription("Bezchmurnie")
                .mainWeather(WeatherDescriptions.CLEAR.getDescription())
                .sunrise(LocalDateTime.parse("2025-10-13T04:57:14"))
                .sunset(LocalDateTime.parse("2025-10-13T15:46:44"))
                .build();
    }

    private TripAdvice prepareSampleTripAdviceWithRestaurant() {
        return TripAdvice.builder()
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
    }

    private TripAdvice prepareSampleTripAdviceWithHeritage() {
        return TripAdvice.builder()
                .name("Warszawski Ogród Zoologiczny")
                .city("Warsaw")
                .postCode("03-461")
                .suburb("Praga-Północ")
                .cityBlock(null)
                .street("Ratuszowa")
                .houseNumber("1/3")
                .longitude(21.021971782196573)
                .latitude(52.2585469)
                .formattedAddress("Warsaw Zoo, Ratuszowa 1/3, 03-461 Warsaw, Poland")
                .phone("+48 22 619 40 41")
                .amenity(null)
                .cuisine(null)
                .website("https://zoo.waw.pl/")
                .coordinates(new double[]{21.021971782196577,
                        52.25854689909883})
                .build();
    }
}