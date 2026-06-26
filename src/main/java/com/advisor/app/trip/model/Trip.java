package com.advisor.app.trip.model;


import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.localization.model.City;
import com.advisor.app.weather.model.CurrentWeather;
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
