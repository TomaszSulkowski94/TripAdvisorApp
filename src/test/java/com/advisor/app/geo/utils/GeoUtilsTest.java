package com.advisor.app.geo.utils;

import com.advisor.app.geo.model.Route;
import org.junit.jupiter.api.Test;

import static com.advisor.app.geo.utils.GeoUtils.distanceInMetersHaversineAlgorithm;
import static com.advisor.app.geo.utils.GeoUtils.validateApiKey;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeoUtilsTest {

    private static final double TOLERANCE_IN_METER = 1.0;


    @Test
    void shouldCalculateDistanceBetweenWarsawAndKatowice() {
        //given
        Route.Point warsaw = new Route.Point(52.1347, 21.0043);
        Route.Point katowice = new Route.Point(50.1554, 19.0126);
        //when
        double distance = distanceInMetersHaversineAlgorithm(warsaw, katowice);
        //then
        assertEquals(303000, distance, TOLERANCE_IN_METER);
    }


    @Test
    void shouldReturnZeroForSamePoint() {
        //given
        Route.Point point = new Route.Point(52.2297, 21.0122);
        //when
        double distance = distanceInMetersHaversineAlgorithm(point, point);
        //then
        assertEquals(0.0, distance, TOLERANCE_IN_METER);
    }

    @Test
    void shouldCalculateHalfCircumferenceBetweenPoles() {
        //given
        Route.Point northPole = new Route.Point(90.0, 0.0);
        Route.Point southPole = new Route.Point(-90.0, 0.0);
        //when
        double distance = distanceInMetersHaversineAlgorithm(northPole, southPole);
        //then
        assertEquals(20015086, distance, TOLERANCE_IN_METER);
    }

    @Test
    void shouldHandleAntimeridianCrossing() {
        //given
        Route.Point a = new Route.Point(0.0, 179.0);
        Route.Point b = new Route.Point(0.0, -179.0);
        //when
        double distance = distanceInMetersHaversineAlgorithm(a, b);
        //then
        assertEquals(222389, distance, TOLERANCE_IN_METER);
    }

    @Test
    void validateApiKeyShouldPass() {
        //given
        String apiKey = "sampleApiKey";
        //when
        String res = validateApiKey(apiKey);
        //then
        assertEquals(res, apiKey);
    }

    @Test
    void validateApiKeyShouldFailWithEmptyKey() {
        //given
        String apiKey = "";
        //when
        //then
        assertThrows(NullPointerException.class, () -> validateApiKey(apiKey));
    }

    @Test
    void validateApiKeyShouldFailWithNullKey() {
        //given
        String apiKey = null;
        //when
        //then
        assertThrows(NullPointerException.class, () -> validateApiKey(apiKey));
    }

}