package com.weather.app.weather.service;

import com.weather.app.weather.model.CurrentWeather;

public interface WeatherService {

    CurrentWeather getCurrentWeatherForLocalization(String lat, String lon);

    CurrentWeather getCurrentWeatherForCity(String cityName, String country);
}
