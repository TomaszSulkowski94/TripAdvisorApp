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
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Objects.isNull;
import static org.apache.logging.log4j.util.Strings.isBlank;

@Slf4j
@Service
public class LocalizationServiceImpl implements LocalizationService {

    private final static String LOCALIZATION_API = "https://geocoding-api.open-meteo.com";
    private final static String LOCALIZATION_PATH = "/v1/search";
    private final static String DEFAULT_LANGUAGE = "pl";
    private final static int DEFAULT_LIMIT = 1;

    @Value("${language}")
    private String language;

    private final Gson gson;
    private final CityRepository cityRepository;
    private final HttpRequestService httpRequestService;

    @Autowired
    public LocalizationServiceImpl(Gson gson, CityRepository cityRepository, HttpRequestService httpRequestService) {
        this.gson = gson;
        this.cityRepository = cityRepository;
        this.httpRequestService = httpRequestService;
    }

    @Override
    public City getCity(String cityName, String country) {
        log.info("Getting city localization based on name {}, country {}", cityName, country);
        return getCities(cityName, country, 1).getFirst();
    }

    @Override
    public List<City> getCities(String cityName, String country, Integer size) {
        String responseJson = httpRequestService.sendRequest(LOCALIZATION_API, LOCALIZATION_PATH, prepareQueryParams(cityName, country, size, language));
        return parseResponse(responseJson);
    }

    @Override
    public String getCurrentLocalization(HttpServletRequest httpServletRequest) {
        //returns IP adres if run on localhost returns "0:0:0:0:0:0:0:1"
        return httpServletRequest.getRemoteAddr();
    }

    @Override
    public CityEntity saveCityToDB(CityDto cityDto) {
        log.info("Saving city to Database");
        return cityRepository.save(cityDto.mapToEntity());
    }

    @Override
    public void removeCityFromDb(Long cityId) {
        log.info("Removing city from DB");
        cityRepository.delete(getCityFromDb(cityId));
    }

    @Override
    public CityEntity getCityFromDb(Long cityId) {
        Optional<CityEntity> city = cityRepository.findById(cityId);
        if (city.isEmpty()) {
            throw new EntityNotFoundException("Not found city with id {%d}".formatted(cityId));
        }
        return city.get();
    }

    @Override
    public List<CityDto> getAllCitiesFromDB() {
        return cityRepository.findAll().stream().map(CityEntity::mapToCityDTO).toList();
    }

    private List<City> parseResponse(String responseJson) {
        log.debug("Parsing response");
        JsonObject jsonObject = gson.fromJson(responseJson, JsonObject.class);
        JsonArray resultsArray = jsonObject.getAsJsonArray("results");
        List<City> results = gson.fromJson(resultsArray, new TypeToken<List<City>>() {
        }.getType());
        if (results == null || results.isEmpty()) {
            log.error("Not found any cities");
            throw new LocalizationException("Not found any cities");
        }
        return results;
    }

    private MultiValueMap<String, String> prepareQueryParams(String cityName, String country, Integer size, String language) {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("name", cityName);
        queryParams.put("count", isNull(size) ? String.valueOf(DEFAULT_LIMIT) : String.valueOf(size));
        queryParams.put("country", country);
        queryParams.put("language", isBlank(language) ? DEFAULT_LANGUAGE : language);
        return MultiValueMap.fromSingleValue(queryParams);
    }
}
