package com.advisor.app.weather.service;

import com.advisor.app.geo.service.HttpRequestService;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationApiService;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.ForecastWeather;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

import static com.advisor.app.geo.utils.GeoUtils.validateApiKey;
import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.apache.logging.log4j.util.Strings.isBlank;

@Slf4j
@Service
public class WeatherServiceImpl implements WeatherService {


    private static final String WEATHER_API = "https://api.openweathermap.org";
    private static final String CURRENT_WEATHER_PATH = "/data/2.5/weather";
    private static final String FORECAST_WEATHER_PATH = "/data/2.5/forecast";
    @Value("${language}")
    private String language;
    @Value("${weather.unit}")
    private String units;
    @Value("${weather.api.key}")
    private String apiKey;

    private final CurrentWeatherDeserializer currentWeatherDeserializer;
    private final LocalizationApiService localizationApiService;
    private final ForecastWeatherDeserializer forecastWeatherDeserializer;
    private final HttpRequestService httpRequestService;

    @Autowired
    public WeatherServiceImpl(CurrentWeatherDeserializer currentWeatherDeserializer, LocalizationApiService localizationApiService, ForecastWeatherDeserializer forecastWeatherDeserializer, HttpRequestService httpRequestService) {
        this.currentWeatherDeserializer = currentWeatherDeserializer;
        this.localizationApiService = localizationApiService;
        this.forecastWeatherDeserializer = forecastWeatherDeserializer;
        this.httpRequestService = httpRequestService;
    }

    @Override
    public CurrentWeather getCurrentWeatherForLocalization(String lat, String lon) {
        log.info("Getting weather for location with latitude {} and longitude {}", lat, lon);
        String responseJson = httpRequestService.sendRequest(WEATHER_API, CURRENT_WEATHER_PATH, prepareQueryParamsForCurrentWeather(lat, lon));
        return currentWeatherDeserializer.deserialize(responseJson);
    }

    @Override
    public CurrentWeather getCurrentWeatherForCity(String cityName, String country) {
        City city = localizationApiService.getCity(cityName, country);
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

    @Override
    public List<ForecastWeather> getForecastWeatherForCity(String cityName, String country) {
        City city = localizationApiService.getCity(cityName, country);
        return getForecastForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()));
    }


    @Override
    public List<ForecastWeather> getForecastForLocalization(String lat, String lon) {
        log.info("Getting forecast weather for location with latitude {} and longitude {}", lat, lon);
        String responseJson = httpRequestService.sendRequest(WEATHER_API, FORECAST_WEATHER_PATH, prepareQueryParamsForForecast(lat, lon));
        return forecastWeatherDeserializer.deserialize(responseJson);
    }

    private MultiValueMap<String, String> prepareQueryParamsForForecast(String lat, String lon) {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("lat", lat);
        queryParams.put("lon", lon);
        queryParams.put("appid", validateApiKey(apiKey));
        return MultiValueMap.fromSingleValue(queryParams);
    }

    private MultiValueMap<String, String> prepareQueryParamsForCurrentWeather(String lat, String lon) {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("lat", lat);
        queryParams.put("lon", lon);
        queryParams.put("units", isBlank(units) ? "metric" : units);
        queryParams.put("language", isBlank(language) ? "pl" : language);
        queryParams.put("appid", validateApiKey(apiKey));
        return MultiValueMap.fromSingleValue(queryParams);
    }
}
