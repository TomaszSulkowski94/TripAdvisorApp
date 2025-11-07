package com.weather.app.localization.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.weather.app.localization.model.City;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.isNull;
import static org.apache.logging.log4j.util.Strings.isBlank;

@Slf4j
@Service
public class LocalizationServiceImpl implements LocalizationService {

    private final static String LOCALIZATION_API = "https://geocoding-api.open-meteo.com";
    private final static String DEFAULT_LANGUAGE = "pl";
    private final static int DEFAULT_LIMIT = 1;

    @Value("${language}")
    private String language;

    private final Gson gson;

    @Autowired
    public LocalizationServiceImpl(Gson gson) {
        this.gson = gson;
    }

    @Override
    public City getCity(String cityName, String country, Integer size) {
        log.info("Getting city localization based on name {}, country {}", cityName, country);
        return getCities(cityName, country, size).getFirst();
    }

    @Override
    public List<City> getCities(String cityName, String country, Integer size) {
        log.debug("Creating web client");
        WebClient webClient = WebClient.create(LOCALIZATION_API);

        log.debug("Sending request");
        String responseJson = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/search").queryParams(prepareQueryParams(cityName, country, size, language)).build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.debug("Parsing response");
        return parseResponse(responseJson);
    }

    @Override
    public String getCurrentLocalization(HttpServletRequest httpServletRequest) {
        //returns IP adres if run on localhost returns "0:0:0:0:0:0:0:1"
        return httpServletRequest.getRemoteAddr();
    }

    private List<City> parseResponse(String responseJson) {
        JsonObject jsonObject = gson.fromJson(responseJson, JsonObject.class);
        JsonArray resultsArray = jsonObject.getAsJsonArray("results");
        List<City> results = gson.fromJson(resultsArray, new TypeToken<List<City>>() {
        }.getType());
        if (results.isEmpty()) {
            throw new NullPointerException("Not found any cities");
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
