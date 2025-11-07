package com.weather.app.geo.service;

import com.weather.app.geo.model.TripAdvice;

import java.util.List;

public interface TripAdvisorService {


    List<TripAdvice> getCustomAdvices(String categories, double lat, double lon, int radius, int size);

    List<TripAdvice> getBadWeatherAdvices(double lat, double lon, int radius, int size);

    List<TripAdvice> getGoodWeatherAdvices(double lat, double lon, int radius, int size);
}
