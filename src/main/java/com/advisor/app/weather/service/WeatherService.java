package com.advisor.app.weather.service;

import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.ForecastWeather;

import java.util.List;
import java.util.Map;

public interface WeatherService {

    CurrentWeather getCurrentWeatherForLocalization(String lat, String lon);

    CurrentWeather getCurrentWeatherForCity(String cityName, String country);

    Map<String, CurrentWeather> getCurrentWeatherForCities(List<String> cities, String country);

    List<ForecastWeather> getForecastWeatherForCity(String cityName, String country);

    List<ForecastWeather> getForecastForLocalization(String lat, String lon);
}
