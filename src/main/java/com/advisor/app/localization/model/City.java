package com.advisor.app.localization.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;


/**
 *
 * This class is used to map objects which arrive as response from API https://geocoding-api.open-meteo.com this object
 * can not exist in DB as record
 *
 *
 */
@AllArgsConstructor
@Builder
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
