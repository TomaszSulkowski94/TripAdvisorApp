package com.weather.app.trip.model;


import com.weather.app.geo.model.TripAdvice;
import com.weather.app.localization.model.City;
import com.weather.app.weather.model.CurrentWeather;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;


@Getter
@AllArgsConstructor
public class Trip {

    private final List<TripAdvice> tripAdvices;
    private final CurrentWeather currentWeather;
    private final City city;

}
