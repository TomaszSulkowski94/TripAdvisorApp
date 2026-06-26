package com.advisor.app.weather.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum WeatherDescriptions {

    CLOUDS("Clouds"),
    CLEAR("Clear"),
    SNOW("Snow"),
    RAIN("Rain"),
    DRIZZLE("Drizzle"),
    THUNDERSTORM("Thunderstorm"),
    MIST("Mist"),
    SMOKE("Smoke"),
    HAZE("Haze"),
    DUST_WHIRLS("Dust"),
    FOG("Fog"),
    SAND("Sand"),
    DUST("Dust"),
    ASH("Ash"),
    SQUALL("Squall"),
    TORNADO("Tornado");

    private final String description;


}
