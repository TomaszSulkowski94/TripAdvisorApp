package com.advisor.app.geo.utils;

import com.advisor.app.geo.model.Route;

import static org.apache.logging.log4j.util.Strings.isBlank;

public class GeoUtils {

    public static String validateApiKey(String apiKey) {
        if (isBlank(apiKey)) {
            throw new NullPointerException("Api key is empty. Please provide correct weather api key");
        }
        return apiKey;
    }

    /**
     * Haversine formula is used to calculate real distance between to points on map
     * <a href="https://en.wikipedia.org/wiki/Haversine_formula">...</a>
     *
     */
    public static double distanceInMetersHaversineAlgorithm(Route.Point a, Route.Point b) {
        double earthRadiusInMeters = 6371000;

        double latA = Math.toRadians(a.getLatitude());
        double lonA = Math.toRadians(a.getLongitude());

        double latB = Math.toRadians(b.getLatitude());
        double lonB = Math.toRadians(b.getLongitude());

        double dLat = latB - latA;
        double dLon = lonB - lonA;

        double centralAngleBetweenPoints = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(latA) * Math.cos(latB)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double midAngleBetweenPoints = 2 * Math.atan2(Math.sqrt(centralAngleBetweenPoints), Math.sqrt(1 - centralAngleBetweenPoints));

        return earthRadiusInMeters * midAngleBetweenPoints;
    }
}
