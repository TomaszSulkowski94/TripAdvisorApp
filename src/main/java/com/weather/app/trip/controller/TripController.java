package com.weather.app.trip.controller;

import com.weather.app.trip.service.TripService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/trip")
@AllArgsConstructor
public class TripController {

    private TripService tripService;

    @GetMapping
    public ResponseEntity<?> getWeatherAndTripAdvicesForLocalization(
            @RequestParam String cityName,
            @RequestParam String country,
            @RequestParam int radius,
            @RequestParam(required = false) int numberOfAdvices
    ) {
        try {
            return ResponseEntity.ok().body(tripService.getWeatherAndTripAdvicesForLocalization(cityName, country, radius, numberOfAdvices));
        } catch (NullPointerException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping(value = "/categories")
    public ResponseEntity<?> getWeatherAndTripAdvicesForLocalizationWithCustomCategories(
            @RequestParam String categories,
            @RequestParam String cityName,
            @RequestParam String country,
            @RequestParam int radius,
            @RequestParam(required = false) int numberOfAdvices
    ) {
        try {
            return ResponseEntity.ok().body(tripService.getWeatherAndTripAdvicesForLocalizationWithCategories(categories, cityName, country, radius, numberOfAdvices));
        } catch (NullPointerException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
