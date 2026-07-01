package com.advisor.app.weather.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder(access = AccessLevel.PUBLIC)
public class ForecastWeather {

    private LocalDateTime hour;
    private double temp;
    private double tempMax;
    private double tempMin;
    private double feelsLike;
    private double pressure;
    private double humidity;
    private String mainWeather;
    private String weatherDescription;

}
