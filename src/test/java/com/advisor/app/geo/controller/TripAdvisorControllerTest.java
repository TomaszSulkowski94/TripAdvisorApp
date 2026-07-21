package com.advisor.app.geo.controller;

import com.advisor.app.auth.filter.JwtAuthFilter;
import com.advisor.app.geo.exception.TripException;
import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.geo.service.TripAdvisorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static java.util.Collections.emptyList;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TripAdvisorController.class)
@AutoConfigureMockMvc(addFilters = false)
class TripAdvisorControllerTest {

    private static final String URL = "/advices";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private TripAdvisorService tripAdvisorService;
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
                .andExpect(content().string("Trip Advisor controller is ready for use"));
        //then
    }

    @Test
    void getAdvicesShouldPass() throws Exception {
        //given
        //when
        when(tripAdvisorService.getCustomAdvices(anyString(), anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareCustomExpectedResults());
        mockMvc.perform(
                        get(URL + "/custom")
                                .param("categories", "catering.restaurant")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"name\":\"Mokotowska 69\",\"city\":\"Warsaw\",\"postCode\":\"00-530\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Mokotowska\",\"houseNumber\":\"69\",\"longitude\":21.022181283845583,\"latitude\":52.2272677,\"formattedAddress\":\"Mokotowska 69, 00-530 Warsaw, Poland\",\"phone\":\"+48 22 628 73 84;+48 22 627 20 33\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://mokotowska69.pl/\",\"coordinates\":[21.022181283845583,52.22726769910071]},{\"name\":\"Aioli\",\"city\":\"Warsaw\",\"postCode\":\"00-052\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"18\",\"longitude\":21.011963,\"latitude\":52.2361657,\"formattedAddress\":\"Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland\",\"phone\":\"+48 518 819 302\",\"amenity\":null,\"cuisine\":null,\"website\":\"http://aioli.com.pl/\",\"coordinates\":[21.011963,52.23616569910017]}]"));
    }

    @Test
    void getAdvicesShouldThrowNotFound() throws Exception {
        //given
        //when
        when(tripAdvisorService.getCustomAdvices(anyString(), anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(emptyList());
        mockMvc.perform(
                        get(URL + "/custom")
                                .param("categories", "catering.restaurant")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found any trip advices for city with lat {21.0122} and lon {52.2297} in radius {1000}"));
    }

    @Test
    void getBadWeatherAdvicesShouldPass() throws Exception {
        //given
        //when
        when(tripAdvisorService.getBadWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareCustomExpectedResults());
        mockMvc.perform(
                        get(URL + "/bad-conditions")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"name\":\"Mokotowska 69\",\"city\":\"Warsaw\",\"postCode\":\"00-530\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Mokotowska\",\"houseNumber\":\"69\",\"longitude\":21.022181283845583,\"latitude\":52.2272677,\"formattedAddress\":\"Mokotowska 69, 00-530 Warsaw, Poland\",\"phone\":\"+48 22 628 73 84;+48 22 627 20 33\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://mokotowska69.pl/\",\"coordinates\":[21.022181283845583,52.22726769910071]},{\"name\":\"Aioli\",\"city\":\"Warsaw\",\"postCode\":\"00-052\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"18\",\"longitude\":21.011963,\"latitude\":52.2361657,\"formattedAddress\":\"Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland\",\"phone\":\"+48 518 819 302\",\"amenity\":null,\"cuisine\":null,\"website\":\"http://aioli.com.pl/\",\"coordinates\":[21.011963,52.23616569910017]}]"));
        //then;
    }

    @Test
    void getBadWeatherAdvicesShouldReturn500WhenException() throws Exception {
        //given
        //when
        when(tripAdvisorService.getBadWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenThrow(new RuntimeException("Issue occurred"));
        mockMvc.perform(
                        get(URL + "/bad-conditions")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Issue occurred\",\"instance\":\"/advices/bad-conditions\"}"));
        //then;
    }

    @Test
    void getBadWeatherAdvicesShouldThrowException() throws Exception {
        //given
        //when
        when(tripAdvisorService.getBadWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(emptyList());
        mockMvc.perform(
                        get(URL + "/bad-conditions")
                                .param("lat", "0")
                                .param("lon", "0")
                                .param("radius", "1")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found any trip advices for city with lat {0.0} and lon {0.0} in radius {1}"));
        //then;
    }

    @Test
    void getBadWeatherAdvicesShouldReturn400WhenCodeThrowException() throws Exception {
        //given
        //when
        when(tripAdvisorService.getBadWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenThrow(new RuntimeException("Issue occurred"));
        mockMvc.perform(
                        get(URL + "/bad-conditions")
                                .param("lat", "0")
                                .param("lon", "0")
                                .param("radius", "1")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"type\":\"about:blank\",\"title\":\"Internal Server Error\",\"status\":500,\"detail\":\"Issue occurred\",\"instance\":\"/advices/bad-conditions\"}"));
        //then;
    }

    @Test
    void getGoodWeatherAdvicesShouldPass() throws Exception {
        //given
        //when
        when(tripAdvisorService.getGoodWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(prepareCustomExpectedResults());
        mockMvc.perform(
                        get(URL + "/good-conditions")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("[{\"name\":\"Mokotowska 69\",\"city\":\"Warsaw\",\"postCode\":\"00-530\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Mokotowska\",\"houseNumber\":\"69\",\"longitude\":21.022181283845583,\"latitude\":52.2272677,\"formattedAddress\":\"Mokotowska 69, 00-530 Warsaw, Poland\",\"phone\":\"+48 22 628 73 84;+48 22 627 20 33\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://mokotowska69.pl/\",\"coordinates\":[21.022181283845583,52.22726769910071]},{\"name\":\"Aioli\",\"city\":\"Warsaw\",\"postCode\":\"00-052\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"18\",\"longitude\":21.011963,\"latitude\":52.2361657,\"formattedAddress\":\"Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland\",\"phone\":\"+48 518 819 302\",\"amenity\":null,\"cuisine\":null,\"website\":\"http://aioli.com.pl/\",\"coordinates\":[21.011963,52.23616569910017]}]"));
        //then
    }

    @Test
    void getGoodWeatherAdvicesShouldThrowNotFound() throws Exception {
        //given
        //when
        when(tripAdvisorService.getGoodWeatherAdvices(anyDouble(), anyDouble(), anyInt(), anyInt())).thenReturn(emptyList());
        mockMvc.perform(
                        get(URL + "/good-conditions")
                                .param("lat", "21.0122")
                                .param("lon", "52.2297")
                                .param("radius", "1000")
                                .param("size", "1")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found any trip advices for city with lat {21.0122} and lon {52.2297} in radius {1000}"));
        //then
    }

    private List<TripAdvice> prepareCustomExpectedResults() {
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
}