package com.advisor.app.localization.service;

import com.advisor.app.geo.service.HttpRequestService;
import com.advisor.app.localization.exception.LocalizationNotFoundException;
import com.advisor.app.localization.model.City;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalizationApiServiceImplTest {

    @Mock
    private HttpRequestService httpRequestService;
    private LocalizationApiService localizationApiService;


    @BeforeEach
    void setUp() {
        localizationApiService = new LocalizationApiServiceImpl(new Gson(), httpRequestService);
    }


    @Test
    void getCityShouldPass() {
        //given
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        City city = localizationApiService.getCity("Warszawa", "Polska");
        //then
        assertEquals("Warszawa", city.getName());
        assertEquals("PL", city.getCountryCode());
        assertEquals("Polska", city.getCountry());
        assertEquals("Województwo mazowieckie", city.getDistrict());
    }

    @Test
    void getCityWithNameCountrySizeShouldPass() {
        //given
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        City city = localizationApiService.getCity("Warszawa", "Polska");
        //then
        assertEquals("Warszawa", city.getName());
        assertEquals("PL", city.getCountryCode());
        assertEquals("Polska", city.getCountry());
        assertEquals("Województwo mazowieckie", city.getDistrict());
    }

    @Test
    void getCityWithNameCountryShouldPass() {
        //given
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        City city = localizationApiService.getCity("Warszawa", "Polska");
        //then
        assertEquals("Warszawa", city.getName());
        assertEquals("PL", city.getCountryCode());
        assertEquals("Polska", city.getCountry());
        assertEquals("Województwo mazowieckie", city.getDistrict());
    }

    @Test
    void getCityWithNameShouldPass() {
        //given
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        City city = localizationApiService.getCity("Warszawa", null);
        //then
        assertEquals("Warszawa", city.getName());
        assertEquals("PL", city.getCountryCode());
        assertEquals("Polska", city.getCountry());
        assertEquals("Województwo mazowieckie", city.getDistrict());
    }

    @Test
    void getCityWithIncorrectNameShouldFail() {
        //given
        //when
        //then
        assertThrows(NullPointerException.class, () -> localizationApiService.getCity("incorrectName", null));
    }

    @Test
    void getCities() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        },
                        {
                            "name": "Katowice",
                            "latitude": 50.26064,
                            "longitude": 19.02754,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo śląskie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        List<City> results = localizationApiService.getCities(cityName, country, 2);
        //then
        assertEquals(2, results.size());
        assertEquals("Warszawa", results.get(0).getName());
        assertEquals("Katowice", results.get(1).getName());
    }

    @Test
    void getCitiesWithoutLanguage() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        },
                        {
                              "name": "Katowice",
                              "latitude": 50.26064,
                              "longitude": 19.02754,
                              "timezone": "Europe/Warsaw",
                              "country": "Polska",
                              "country_code": "PL",
                              "admin1": "Województwo śląskie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        List<City> results = localizationApiService.getCities(cityName, country, 2);
        //then
        assertEquals(2, results.size());
    }

    @Test
    void getCitiesWithoutLanguageAndSizeShouldReturnOneRecord() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        List<City> results = localizationApiService.getCities(cityName, country, null);
        //then
        assertEquals(1, results.size());
    }


    @Test
    void getCitiesWithoutLanguageSizeAndCountry() {
        //given
        String cityName = "Warszawa";
        String sampleResponse = """
                {
                    "results": [
                        {
                            "name": "Warszawa",
                            "latitude": 52.22977,
                            "longitude": 21.01178,
                            "timezone": "Europe/Warsaw",
                            "country": "Polska",
                            "country_code": "PL",
                            "admin1": "Województwo mazowieckie"
                        }
                    ]
                }
                """;
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn(sampleResponse);
        List<City> results = localizationApiService.getCities(cityName, null, null);
        //then
        assertEquals(1, results.size());
        assertEquals(cityName, results.getFirst().getName());
        assertEquals("PL", results.getFirst().getCountryCode());
        assertEquals("Polska", results.getFirst().getCountry());
        assertEquals("Województwo mazowieckie", results.getFirst().getDistrict());
    }

    @Test
    void getCurrentLocalization() {
        //given
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRemoteAddr()).thenReturn("192.168.1.1");
        //when
        String currentLocalization = localizationApiService.getCurrentLocalization(request);
        //then
        assertEquals("192.168.1.1", currentLocalization);
    }

    @Test
    void getCitiesShouldReturnEmptyListWithNullPointerException() {
        //given
        Gson mockedJson = Mockito.mock(Gson.class);
        JsonObject jsonObject = new JsonObject();
        JsonArray resultsArray = new JsonArray();
        jsonObject.add("results", resultsArray);
        when(mockedJson.fromJson(anyString(), eq(JsonObject.class))).thenReturn(jsonObject);
        when(mockedJson.fromJson(resultsArray, new TypeToken<List<City>>() {
        }.getType())).thenReturn(emptyList());
        //when
        when(httpRequestService.sendRequest(anyString(), anyString(), any())).thenReturn("{\"results\":[]}");
        assertThrows(LocalizationNotFoundException.class, () -> new LocalizationApiServiceImpl(mockedJson, httpRequestService).getCities("Warszawa", "Polska}", null));
        //then
    }
}