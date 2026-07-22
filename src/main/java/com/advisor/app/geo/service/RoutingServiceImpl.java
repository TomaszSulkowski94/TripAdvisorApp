package com.advisor.app.geo.service;

import com.advisor.app.geo.exception.RoutingException;
import com.advisor.app.geo.model.Route;
import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.service.LocalizationApiService;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import static com.advisor.app.geo.utils.GeoUtils.distanceInMetersHaversineAlgorithm;
import static com.advisor.app.geo.utils.GeoUtils.validateApiKey;
import static java.util.Objects.isNull;
import static java.util.concurrent.Executors.newFixedThreadPool;

@Service
@Slf4j
public class RoutingServiceImpl implements RoutingService {

    private final static String GEO_API = "https://api.geoapify.com";
    private final static String ROUTING_PATH = "/v1/routing";

    private final String apiKey;

    private final LocalizationApiService localizationApiService;
    private final TripAdvisorService tripAdvisorService;
    private final HttpRequestService httpRequestService;

    @Autowired
    public RoutingServiceImpl(@Value("${geoapify.api.key}") String apiKey, LocalizationApiService localizationApiService, TripAdvisorService tripAdvisorService, HttpRequestService httpRequestService) {
        this.apiKey = apiKey;
        this.localizationApiService = localizationApiService;
        this.tripAdvisorService = tripAdvisorService;
        this.httpRequestService = httpRequestService;
    }

    @Override
    public List<TripAdvice> getAdvicesForCities(String startCity, String destinationCity, String country, String categories) {
        List<City> wayPoints = getWayPoints(startCity, destinationCity, country);
        List<Route.Point> geoPoints = getGeoPoints(wayPoints);
        List<Route.Point> filteredPoints = filterPoints(geoPoints);
        return getAdvices(filteredPoints, categories);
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

    private List<Route.Point> filterPoints(List<Route.Point> geoPoints) {
        log.info("Filtering points in distance 1 kilometer");
        if (geoPoints.size() == 2) {
            return geoPoints;
        }
        List<Route.Point> filteredPoints = new LinkedList<>();
        for (Route.Point point : geoPoints) {
            if (geoPoints.getFirst().equals(point) || geoPoints.getLast().equals(point)) {
                filteredPoints.add(point);
                continue;
            }
            if (distanceInMetersHaversineAlgorithm(filteredPoints.getLast(), point) >= 1000) {
                filteredPoints.add(point);
            }
        }
        return filteredPoints;
    }

    private List<Route.Point> getGeoPoints(List<City> wayPoints) {
        if (wayPoints.size() < 2) {
            throw new RoutingException("Waypoint list must have two points");
        }
        log.info("Getting geo points between start city {} and destination city {}", wayPoints.get(0), wayPoints.get(1));
        String response = httpRequestService.sendRequest(GEO_API, ROUTING_PATH, prepareQueryParams(wayPoints));
        log.debug("Response {}", response);
        return parseResponse(response);
    }

    private List<Route.Point> parseResponse(String responseJson) {
        log.info("Parsing response");
        Route route = new Gson().fromJson(responseJson, Route.class);
        if (isNull(route) || route.getResultsList().isEmpty() || isNull(route.getResultsList().getFirst()) || route.getResultsList().getFirst().getGeometryList().isEmpty() || isNull(route.getResultsList().getFirst().getGeometryList().getFirst())) {
            throw new RoutingException("Error during parsing the object");
        }
        return route.getResultsList().getFirst().getGeometryList().getFirst();
    }

    private MultiValueMap<String, String> prepareQueryParams(List<City> wayPoints) {
        log.debug("Preparing query params");
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("waypoints", prepareWaypointsParam(wayPoints));
        queryParams.put("mode", "road_bike");
        queryParams.put("format", "json");
        queryParams.put("apiKey", validateApiKey(apiKey));
        return MultiValueMap.fromSingleValue(queryParams);
    }

    private String prepareWaypointsParam(List<City> wayPoints) {
        return new StringBuilder()
                .append(wayPoints.getFirst().getLatitude())
                .append(",")
                .append(wayPoints.getFirst().getLongitude())
                .append("|")
                .append(wayPoints.getLast().getLatitude())
                .append(",")
                .append(wayPoints.getLast().getLongitude())
                .toString();
    }

    private List<City> getWayPoints(String startCity, String endCity, String country) {
        log.info("Getting localizations");
        City startPoint = localizationApiService.getCity(startCity, country);
        City endPoint = localizationApiService.getCity(endCity, country);
        return List.of(startPoint, endPoint);
    }

}
