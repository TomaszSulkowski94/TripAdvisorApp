package com.weather.app.trip.service;

import com.weather.app.trip.model.Trip;

public interface TripService {
    Trip getWeatherAndTripAdvicesForLocalization(String cityName, String country, int radius, int numberOfAdvices);

    Trip getWeatherAndTripAdvicesForLocalizationWithCategories(String categories, String cityName, String country, int radius, int numberOfAdvices);
}
