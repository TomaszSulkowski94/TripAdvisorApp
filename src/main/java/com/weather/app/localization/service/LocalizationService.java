package com.weather.app.localization.service;

import com.weather.app.localization.model.City;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface LocalizationService {

    City getCity(String cityName, String country, Integer size);

    List<City> getCities(String cityName, String country, Integer size);

    String getCurrentLocalization(HttpServletRequest httpServletRequest);
}
