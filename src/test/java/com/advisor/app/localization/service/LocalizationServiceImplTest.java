package com.advisor.app.localization.service;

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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalizationServiceImplTest {

    @Mock
    private CityRepository cityRepository;
    private LocalizationService localizationService;


    @BeforeEach
    void setUp() {
        localizationService = new LocalizationServiceImpl(new Gson(), cityRepository);
    }


    @Test
    void getCityShouldPass() {
        //given
        //when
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
        //when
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
        //when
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
        //when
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
        //when
        List<City> results = localizationService.getCities(cityName, country, 2);
        //then
        assertEquals(2, results.size());
    }

    @Test
    void getCitiesWithoutLanguage() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        List<City> results = localizationService.getCities(cityName, country, 2);
        //then
        assertEquals(2, results.size());
    }

    @Test
    void getCitiesWithoutLanguageAndSizeShouldReturnOneRecord() {
        //given
        String cityName = "Warszawa";
        String country = "Polska";
        //when
        List<City> results = localizationService.getCities(cityName, country, null);
        //then
        assertEquals(1, results.size());
    }


    @Test
    void getCitiesWithoutLanguageSizeAndCountry() {
        //given
        String cityName = "Warszawa";
        //when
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
        assertThrows(NullPointerException.class, () -> new LocalizationServiceImpl(mockedJson, cityRepository).getCities("Warszawa", "Polska}", null));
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