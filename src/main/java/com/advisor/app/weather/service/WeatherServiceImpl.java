package com.advisor.app.weather.service;

import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationService;
import com.advisor.app.weather.model.CurrentWeather;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;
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
        City city = localizationService.getCity(cityName, country);
        return getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()));
    }

    @Override
    public Map<String, CurrentWeather> getCurrentWeatherForCities(List<String> cities, String country) {
        ConcurrentHashMap<String, CurrentWeather> results = new ConcurrentHashMap<>();
        ExecutorService executor = newFixedThreadPool(10);

        List<CompletableFuture<Void>> futures = cities.stream()
                .map(city -> CompletableFuture.supplyAsync(() -> {
                            log.debug("Thread {} - sending request for city: {}",
                                    Thread.currentThread().getName(), city);
                            return getCurrentWeatherForCity(city, country);
                        }, executor)
                        .thenAccept(response -> {
                            log.debug("Received response {} in thread {}", response, Thread.currentThread().getName());
                            results.put(city, response);
                        }))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return results;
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
            throw new NullPointerException("Api key is empty. Please provide correct weather api key");
        }
        return apiKey;
    }


}
