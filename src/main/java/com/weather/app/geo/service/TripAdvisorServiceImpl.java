package com.weather.app.geo.service;

import com.weather.app.geo.model.TripAdvice;
import com.weather.app.localization.model.City;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.weather.app.geo.model.Categories.*;
import static io.micrometer.common.util.StringUtils.isBlank;

@Service
@Slf4j
public class TripAdvisorServiceImpl implements TripAdvisorService {

    @Value("${geoapify.api.key}")
    private String apiKey;

    public static final String GEO_API = "https://api.geoapify.com";
    private static final Integer DEFAULT_LIMIT = 30;

    private final TripAdvisorDeserializer tripAdvisorDeserializer;

    @Autowired
    public TripAdvisorServiceImpl(TripAdvisorDeserializer tripAdvisorDeserializer) {
        this.tripAdvisorDeserializer = tripAdvisorDeserializer;
    }

    @Override
    public List<TripAdvice> getCustomAdvices(String categories, double lat, double lon, int radius, int size) {
        log.debug("Creating web client");
        WebClient webClient = WebClient.create(GEO_API);

        log.debug("Sending request");
        String responseJson = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v2/places").queryParams(prepareQueryParams(categories, lat, lon, radius, size)).build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return tripAdvisorDeserializer.parseResponse(responseJson);
    }

    @Override
    public List<TripAdvice> getBadWeatherAdvices(double lat, double lon, int radius, int size) {
        StringBuilder categoriesBuilder = new StringBuilder();
        categoriesBuilder.append(CATERING.getValue())
                .append(",")
                .append(ENTERTAINMENT.getValue())
                .append(",")
                .append(HERITAGE.getValue())
                .append(",")
                .append(TOURISM.getValue());

        return getCustomAdvices(categoriesBuilder.toString(), lat, lon, radius, size);
    }

    @Override
    public List<TripAdvice> getGoodWeatherAdvices(double lat, double lon, int radius, int size) {
        StringBuilder categoriesBuilder = new StringBuilder();
        categoriesBuilder.append(ACTIVITY.getValue()).append(",")
                .append(HERITAGE.getValue()).append(",")
                .append(LEISURE.getValue()).append(",")
                .append(MAN_MADE.getValue()).append(",")
                .append(NATURAL.getValue()).append(",")
                .append(NATIONAL_PARK.getValue()).append(",")
                .append(TOURISM.getValue()).append(",")
                .append(RELIGION.getValue()).append(",")
                .append(BEACH.getValue());

        return getCustomAdvices(categoriesBuilder.toString(), lat, lon, radius, size);
    }

    private MultiValueMap<String, String> prepareQueryParams(String categories, double lat, double lon, int radius, int size) {
        if (isBlank(categories)) {
            throw new NullPointerException("Categories should not be blank");
        }

        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("categories", categories);
        queryParams.put("filter", prepareFilter(lat, lon, radius));
        queryParams.put("limit", size == 0 ? String.valueOf(DEFAULT_LIMIT) : String.valueOf(size));
        queryParams.put("apiKey", apiKey);
        return MultiValueMap.fromSingleValue(queryParams);
    }

    private String prepareFilter(double lat, double lon, int radius) {
        if (radius == 0) {
            log.info("Provided radius is 0 setting default 2000m");
            radius = 2000;
        }
        return "circle:%s,%s,%s".formatted(lon, lat, radius);
    }
}
