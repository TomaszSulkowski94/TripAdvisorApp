package com.weather.app.geo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Getter
@Builder
public class TripAdvice {
    private final String name;
    private final String city;
    private final String postCode;
    private final String suburb;
    private final String cityBlock;
    private final String street;
    private final String houseNumber;
    private final double longitude;
    private final double latitude;
    private final String formattedAddress;
    private final String phone;
    private final String amenity;
    private final String cuisine;
    private final String website;
    private final double[] coordinates;
}
