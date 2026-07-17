package com.advisor.app.geo.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class Route {

    @SerializedName("results")
    private final List<Results> resultsList;

    @AllArgsConstructor
    @Getter
    public static class Results {
        @SerializedName("geometry")
        private final List<List<Point>> geometryList;
        private final double time;
        private final String units;
        private final double distance;
    }

    @AllArgsConstructor
    @Getter
    public static class Point {
        @SerializedName("lon")
        private final double longitude;
        @SerializedName("lat")
        private final double latitude;
    }
}
