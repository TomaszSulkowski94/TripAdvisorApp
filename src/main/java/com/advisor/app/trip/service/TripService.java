package com.advisor.app.trip.service;

import com.advisor.app.trip.model.Trip;

public interface TripService {

    Trip getWeatherAndTripAdvicesForLocalization(String cityName, String country, int radius, int numberOfAdvices);

    Trip getWeatherAndTripAdvicesForLocalizationWithCategories(String categories, String cityName, String country, int radius, int numberOfAdvices);
}
