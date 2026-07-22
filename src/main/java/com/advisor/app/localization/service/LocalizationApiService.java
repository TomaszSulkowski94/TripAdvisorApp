package com.advisor.app.localization.service;

import com.advisor.app.localization.model.City;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface LocalizationApiService {

    City getCity(String cityName, String country);

    List<City> getCities(String cityName, String country, Integer size);

    String getCurrentLocalization(HttpServletRequest httpServletRequest);
}
