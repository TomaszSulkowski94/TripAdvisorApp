package com.advisor.app.trip.service;

import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.geo.service.TripAdvisorService;
import com.advisor.app.localization.model.City;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.service.LocalizationService;
import com.advisor.app.trip.model.Trip;
import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.WeatherDescriptions;
import com.advisor.app.weather.service.WeatherService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripAdvisorService tripAdvisorService;
    private final LocalizationService localizationService;
    private final WeatherService weatherService;

    @Override
    public Trip getWeatherAndTripAdvicesForLocalization(String cityName, String country, int radius, int numberOfAdvices) {
        City city = localizationService.getCity(cityName, country);
        CurrentWeather currentWeather = weatherService.getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()));
        List<TripAdvice> tripAdvices;
        if (WeatherDescriptions.CLEAR.getDescription().equalsIgnoreCase(currentWeather.getMainWeather()) || WeatherDescriptions.CLOUDS.getDescription().equalsIgnoreCase(currentWeather.getMainWeather())) {
            tripAdvices = tripAdvisorService.getGoodWeatherAdvices(city.getLatitude(), city.getLongitude(), radius, numberOfAdvices);
        } else {
            tripAdvices = tripAdvisorService.getBadWeatherAdvices(city.getLatitude(), city.getLongitude(), radius, numberOfAdvices);
        }
        return new Trip(tripAdvices, currentWeather, city);
    }

    @Override
    public Trip getWeatherAndTripAdvicesForLocalizationWithCategories(String categories, String cityName, String country, int radius, int numberOfAdvices) {
        City city = localizationService.getCity(cityName, country);
        CurrentWeather currentWeather = weatherService.getCurrentWeatherForLocalization(String.valueOf(city.getLatitude()), String.valueOf(city.getLongitude()));
        List<TripAdvice> tripAdvices = tripAdvisorService.getCustomAdvices(categories, city.getLatitude(), city.getLongitude(), radius, numberOfAdvices);
        return new Trip(tripAdvices, currentWeather, city);
    }


}
