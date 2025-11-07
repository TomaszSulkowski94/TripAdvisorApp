package com.weather.app.weather.controller;

import com.weather.app.weather.model.CurrentWeather;
import com.weather.app.weather.service.WeatherService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static java.util.Objects.isNull;

@RestController
@RequestMapping(value = "weather")
@AllArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping(value = "/localization")
    public ResponseEntity<?> getCurrentWeather(@RequestParam String lat, @RequestParam String lon) {
        try {
            CurrentWeather weatherForLocalization = weatherService.getCurrentWeatherForLocalization(lat, lon);
            if (isNull(weatherForLocalization)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found weather for latitude {%s} and longitude {%s}".formatted(lat, lon));
            }
            return ResponseEntity.ok(weatherForLocalization);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @GetMapping(value = "/city")
    public ResponseEntity<?> getCurrentWeatherByCityName(@RequestParam String cityName, @RequestParam(required = false) String country) {
        try {
            CurrentWeather weatherForLocalization = weatherService.getCurrentWeatherForCity(cityName, country);
            if (isNull(weatherForLocalization)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found current weather for city {%s} and country {%s}".formatted(cityName, country));
            }
            return ResponseEntity.ok(weatherForLocalization);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    //get forecast
//
//    //Current weather
//
//    //Forecast
//
//
//    //Past Weather

}
