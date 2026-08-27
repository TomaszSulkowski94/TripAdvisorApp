package com.advisor.app.geo.controller;

import com.advisor.app.auth.service.JwtService;
import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.geo.service.RoutingService;
import com.advisor.app.localization.exception.LocalizationNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutingController.class)
@AutoConfigureMockMvc(addFilters = false)
class RoutingControllerTest {

    private static final String URL = "/routing";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private RoutingService routingService;

    @Test
    void pingShouldPass() throws Exception {
        //given
        //when
        mockMvc.perform(
                        get(URL + "/ping")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Routing controller is ready for use"));
        //then
    }

    @Test
    void getAdvicesForCitiesShouldReturnAdvicesWhenCitiesAreValid() throws Exception {
        //given
        when(routingService.getAdvicesForCities("Katowice", "Gliwice", "Polska", "Tourism")).thenReturn(prepareTripAdvices());
        //when
        mockMvc.perform(get(URL)
                        .param("startCity", "Katowice")
                        .param("destinationCity", "Gliwice")
                        .param("country", "Poland")
                        .param("categories", "tourism"))
                .andExpect(status().isOk());
        //then
    }

    @Test
    void getAdvicesForCitiesShouldReturnNotFoundWhenCityIsMissing() throws Exception {
        //given
        when(routingService.getAdvicesForCities("CityA", "CityB", "Poland", "Heritage"))
                .thenThrow(new LocalizationNotFoundException("Not found city"));

        //when
        mockMvc.perform(get(URL)
                        .param("startCity", "CityA")
                        .param("destinationCity", "CityB")
                        .param("country", "Poland")
                        .param("categories", "Heritage"))
                .andExpect(status().isNotFound());
        //then
    }


    private List<TripAdvice> prepareTripAdvices() {
        List<TripAdvice> tripAdvices = List.of(
                TripAdvice.builder()
                        .name(null)
                        .city("Świętochłowice")
                        .postCode("41-600")
                        .suburb(null)
                        .cityBlock(null)
                        .street("Katowicka")
                        .houseNumber("32")
                        .longitude(18.9230826)
                        .latitude(50.2888551)
                        .formattedAddress("Katowicka 32, 41-600 Świętochłowice, Poland")
                        .phone(null)
                        .amenity(null)
                        .cuisine(null)
                        .website(null)
                        .coordinates(new double[]{18.9230826, 50.2888551})
                        .build(),

                TripAdvice.builder()
                        .name(null)
                        .city("Świętochłowice")
                        .postCode("41-600")
                        .suburb(null)
                        .cityBlock(null)
                        .street("Bytomska")
                        .houseNumber("7")
                        .longitude(18.9159031)
                        .latitude(50.2909898)
                        .formattedAddress("Bytomska 7, 41-600 Świętochłowice, Poland")
                        .phone(null)
                        .amenity(null)
                        .cuisine(null)
                        .website(null)
                        .coordinates(new double[]{18.9159031, 50.2909898})
                        .build(),

                TripAdvice.builder()
                        .name(null)
                        .city("Świętochłowice")
                        .postCode("41-600")
                        .suburb(null)
                        .cityBlock(null)
                        .street("Katowicka")
                        .houseNumber(null)
                        .longitude(18.9162708)
                        .latitude(50.2911394)
                        .formattedAddress("Katowicka, 41-600 Świętochłowice, Poland")
                        .phone(null)
                        .amenity(null)
                        .cuisine(null)
                        .website(null)
                        .coordinates(new double[]{18.9162708, 50.2911394})
                        .build(),

                TripAdvice.builder()
                        .name(null)
                        .city("Świętochłowice")
                        .postCode("41-600")
                        .suburb(null)
                        .cityBlock(null)
                        .street("Katowicka")
                        .houseNumber("3a")
                        .longitude(18.9168847)
                        .latitude(50.2911569)
                        .formattedAddress("Katowicka 3a, 41-600 Świętochłowice, Poland")
                        .phone(null)
                        .amenity(null)
                        .cuisine(null)
                        .website(null)
                        .coordinates(new double[]{18.9168847, 50.2911569})
                        .build()
        );
        return tripAdvices;
    }

}