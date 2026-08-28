package com.advisor.app.geo.service;

import com.advisor.app.geo.exception.RoutingException;
import com.advisor.app.geo.model.Route;
import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationApiService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@Slf4j
@SpringBootTest
@ActiveProfiles("test")
@Tag("live")
@ExtendWith(MockitoExtension.class)
class RoutingServiceImplTest {

    @Autowired
    private RoutingServiceImpl routingService;

    @Value("${geoapify.api.key}")
    private String apiKey;

    @MockitoBean
    private LocalizationApiService localizationApiService;
    @MockitoBean
    private TripAdvisorService tripAdvisorService;
    @MockitoBean
    private HttpRequestService httpRequestService;

    @Test
    void getAdvicesForCities() {
    }


    private List<TripAdvice> getAdvices(List<Route.Point> filteredPoints, String categories) {
        List<TripAdvice> tripAdvices = Collections.synchronizedList(new ArrayList<>());
        try (ExecutorService executor = newFixedThreadPool(10)) {
            List<CompletableFuture<Void>> futures = filteredPoints.stream()
                    .map(point -> CompletableFuture.supplyAsync(() -> {
                                log.debug("Thread {} - sending request for advice: longitude {} and latitude {}",
                                        Thread.currentThread().getName(), point.getLongitude(), point.getLatitude());
                                return tripAdvisorService.getCustomAdvices(categories, point.getLatitude(), point.getLongitude(), 1000, 10);
                            }, executor)
                            .thenAccept(response -> {
                                log.debug("Received response {} in thread {}", response, Thread.currentThread().getName());
                                tripAdvices.addAll(response);
                            }))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RoutingException(e.getMessage());
        }
        return tripAdvices.stream().distinct().toList();
    }

    @Test
    void getCustomAdviceShouldReturnShouldThrowException() {
        //given
        String country = "Poland";
        String categories = "tourism";
        City katowice = new City("Katowice", 50.26064, 19.02754, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");
        City gliwice = new City("Gliwice", 50.29761, 18.67788, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");
        String responseJson = """
                {
                    "results": [
                        {
                            "geometry": [
                                [
                                    { "lon": 19.02754, "lat": 50.26064 },
                                    { "lon": 18.67788, "lat": 50.29761 }
                                ]
                            ],
                            "time": 542.3,
                            "units": "meters",
                            "distance": 3218.7
                        }
                    ]
                }
                """;
        //when
        when(localizationApiService.getCity(eq("Katowice"), anyString())).thenReturn(katowice);
        when(localizationApiService.getCity(eq("Gliwice"), anyString())).thenReturn(gliwice);
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(responseJson);
        when(tripAdvisorService.getCustomAdvices(anyString(), anyDouble(), anyDouble(), anyInt(), anyInt())).thenThrow(new NullPointerException("Not found advices"));
        //then
        assertThrows(RoutingException.class, () -> routingService.getAdvicesForCities(katowice.getName(), gliwice.getName(), country, categories));
    }


    @Test
    void getCustomAdviceShouldThrownExceptionWithEmptyListOfStartAndEndpoint() {
        //given
        String country = "Poland";
        String categories = "tourism";
        City katowice = new City("Katowice", 50.26064, 19.02754, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");
        City gliwice = new City("Gliwice", 50.29761, 18.67788, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");

        //when
        when(localizationApiService.getCity(eq("Katowice"), anyString())).thenReturn(katowice);
        when(localizationApiService.getCity(eq("Gliwice"), anyString())).thenReturn(gliwice);
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn("{\"results\": []}");
        //then
        assertThrows(RoutingException.class, () -> routingService.getAdvicesForCities(katowice.getName(), gliwice.getName(), country, categories));
    }


    @Test
    void getAdvicesForCitiesShouldFailWithCityNotFound() {
        //given
        //when
        when(localizationApiService.getCity(anyString(), anyString())).thenThrow(new NullPointerException("Not found city"));
        assertThrows(NullPointerException.class, () -> routingService.getAdvicesForCities("CityA", "CityB", "Poland", "Heritage"));
        //then
    }

    @Test
    void getAdvicesForCitiesShouldFailWhenGeoListIsLowerThanTwoPoints() {
        //given
        City sampleCity = new City("Warszawa", 52.22977, 21.01178, "Europe/Warsaw", "Polska", "PL", "Województwo mazowieckie");
        //when
        when(localizationApiService.getCity(eq("Warszawa"), anyString())).thenReturn(sampleCity);
        when(localizationApiService.getCity(eq("CityB"), anyString())).thenReturn(null);
        //then
        assertThrows(RuntimeException.class, () -> routingService.getAdvicesForCities("Warszawa", "CityB", "Poland", "Heritage"));
    }

    @Test
    void getAdvicesShouldPass() {
        //given
        City katowice = new City("Katowice", 50.26064, 19.02754, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");
        City gliwice = new City("Gliwice", 50.29761, 18.67788, "Europe/Warsaw", "Polska", "PL", "Województwo śląskie");

        String routingResponseJson = """
                {
                    "results": [
                        {
                            "mode": "road_bike",
                            "waypoints": [
                                { "location": [21.0122, 52.2297], "original_index": 0 },
                                { "location": [19.945, 50.0647], "original_index": 1 }
                            ],
                            "distance": 312311,
                            "time": 48392.222,
                            "legs": [
                                {
                                    "distance": 312311,
                                    "time": 48392.222,
                                    "steps": []
                                }
                            ],
                            "geometry": [
                                [
                                    { "lon": 21.012258, "lat": 52.229694 },
                                    { "lon": 20.5, "lat": 51.2 },
                                    { "lon": 19.945, "lat": 50.0647 }
                                ]
                            ]
                        }
                    ]
                }
                """;

        //when
        when(localizationApiService.getCity(eq("Katowice"), anyString())).thenReturn(katowice);
        when(localizationApiService.getCity(eq("Gliwice"), anyString())).thenReturn(gliwice);
        when(httpRequestService.sendRequest(anyString(), anyString(), any()))
                .thenReturn(routingResponseJson);
        when(tripAdvisorService.getCustomAdvices(anyString(), anyDouble(), anyDouble(), anyInt(), anyInt()))
                .thenReturn(prepareTripAdvices());
        List<TripAdvice> advicesForCities = routingService.getAdvicesForCities(
                katowice.getName(), gliwice.getName(), katowice.getCountry(), "tourism");

        //then
        assertEquals(4, advicesForCities.size());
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