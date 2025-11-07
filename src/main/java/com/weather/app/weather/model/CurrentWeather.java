package com.weather.app.weather.model;


import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder(access = AccessLevel.PUBLIC)
public class CurrentWeather {

    private String mainWeather;
    private String weatherDescription;
    private double tempMax;
    private double tempMin;
    private double temp;
    private String station;
    private double humidity;
    private double windSpeed;
    private LocalDateTime sunrise;
    private LocalDateTime sunset;
    private double pressure;

}