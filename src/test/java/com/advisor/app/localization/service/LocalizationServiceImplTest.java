package com.advisor.app.localization.service;

import com.advisor.app.geo.service.HttpRequestService;
import com.advisor.app.localization.exception.LocalizationException;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalizationServiceImplTest {

    @Mock
    private CityRepository cityRepository;
    @Mock
    private HttpRequestService httpRequestService;
    private LocalizationService localizationService;


    @BeforeEach
    void setUp() {
        localizationService = new LocalizationServiceImpl(new Gson(), cityRepository, httpRequestService);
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
        City city = localizationService.getCity("Warszawa", "Polska");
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
        City city = localizationService.getCity("Warszawa", "Polska");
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
        City city = localizationService.getCity("Warszawa", "Polska");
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
        City city = localizationService.getCity("Warszawa", null);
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
        assertThrows(NullPointerException.class, () -> localizationService.getCity("incorrectName", null));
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
        List<City> results = localizationService.getCities(cityName, country, 2);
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
        List<City> results = localizationService.getCities(cityName, country, 2);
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
        List<City> results = localizationService.getCities(cityName, country, null);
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
        List<City> results = localizationService.getCities(cityName, null, null);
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
        String currentLocalization = localizationService.getCurrentLocalization(request);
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
        assertThrows(LocalizationException.class, () -> new LocalizationServiceImpl(mockedJson, cityRepository, httpRequestService).getCities("Warszawa", "Polska}", null));
        //then
    }

    @Test
    void getCitiesFromDbShouldPass() {
        //given
        List<CityEntity> vals = List.of(
                new CityEntity(1L, "Warszawa",
                        52.22977,
                        21.01178,
                        "Europe/Warsaw",
                        "Polska",
                        "PL",
                        "Województwo mazowieckie", emptyList())
        );
        when(cityRepository.findAll()).thenReturn(vals);
        //when
        List<CityDto> allCitiesFromDB = localizationService.getAllCitiesFromDB();
        //then
        assertFalse(allCitiesFromDB.isEmpty());
        assertEquals(allCitiesFromDB.getFirst().getId(), vals.getFirst().getId());
        assertEquals(allCitiesFromDB.getFirst().getLongitude(), vals.getFirst().getLongitude());
        assertEquals(allCitiesFromDB.getFirst().getLatitude(), vals.getFirst().getLatitude());
        assertEquals(allCitiesFromDB.getFirst().getTimezone(), vals.getFirst().getTimezone());
        assertEquals(allCitiesFromDB.getFirst().getName(), vals.getFirst().getName());
        assertEquals(allCitiesFromDB.getFirst().getCountry(), vals.getFirst().getCountry());
        assertEquals(allCitiesFromDB.getFirst().getCountryCode(), vals.getFirst().getCountryCode());
    }

}