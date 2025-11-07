package com.weather.app.weather.service;

import com.weather.app.localization.model.City;
import com.weather.app.localization.service.LocalizationService;
import com.weather.app.weather.model.CurrentWeather;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

import static org.apache.logging.log4j.util.Strings.isBlank;

@Slf4j
@Service
public class WeatherServiceImpl implements WeatherService {


    private static final String WEATHER_API = "https://api.openweathermap.org";
    @Value("${language}")
    private String language;
    @Value("${weather.unit}")
    private String units;
    @Value("${weather.api.key}")
    private String apiKey;

    private final CurrentWeatherDeserializer deserializer;
    private final LocalizationService localizationService;

    @Autowired
    public WeatherServiceImpl(CurrentWeatherDeserializer deserializer, LocalizationService localizationService) {
        this.deserializer = deserializer;
        this.localizationService = localizationService;
    }

    @Override
    public CurrentWeather getCurrentWeatherForLocalization(String lat, String lon) {
        log.info("Getting weather for location with latitude {} and longitude {}", lat, lon);
        log.debug("Creating web client");
        WebClient webClient = WebClient.create(WEATHER_API);

        log.debug("Sending request");
        String responseJson = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/data/2.5/weather").queryParams(prepareQueryParams(lat, lon)).build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.debug("Parsing response");
        return deserializer.deserializeWeather(responseJson);
    }

    @Override
    public CurrentWeather getCurrentWeatherForCity(String cityName, String country) {
        City city = localizationService.getCity(cityName, country, null);
        return getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()));
    }

    private MultiValueMap<String, String> prepareQueryParams(String lat, String lon) {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("lat", lat);
        queryParams.put("lon", lon);
        queryParams.put("units", isBlank(units) ? "metric" : units);
        queryParams.put("language", isBlank(language) ? "pl" : language);
        queryParams.put("appid", validateApiKey(apiKey));
        return MultiValueMap.fromSingleValue(queryParams);
    }

    private String validateApiKey(String apiKey) {
        if (isBlank(apiKey)) {
            throw new NullPointerException("Api key is empty. Please fill it");
        }
        return apiKey;
    }


}
