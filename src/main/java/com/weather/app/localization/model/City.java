package com.weather.app.localization.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class City {

    private final String name;
    private final double latitude;
    private final double longitude;
    private final String timezone;
    private final String country;
    @SerializedName("country_code")
    private final String countryCode;
    @SerializedName("admin1")
    private final String district;

}
