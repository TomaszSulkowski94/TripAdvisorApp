package com.advisor.app.geo.service;

import com.advisor.app.geo.model.TripAdvice;

import java.util.List;

public interface RoutingService {
    List<TripAdvice> getAdvicesForCities(String startCity, String destinationCity, String country, String categories);
}
