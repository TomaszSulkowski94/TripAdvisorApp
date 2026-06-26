package com.advisor.app.weather.service;

import com.advisor.app.weather.model.CurrentWeather;

import java.util.List;
import java.util.Map;

public interface WeatherService {

    CurrentWeather getCurrentWeatherForLocalization(String lat, String lon);

    CurrentWeather getCurrentWeatherForCity(String cityName, String country);

    Map<String, CurrentWeather> getCurrentWeatherForCities(List<String> cities, String country);
}
