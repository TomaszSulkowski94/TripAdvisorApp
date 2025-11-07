package com.weather.app.geo.controller;

import com.weather.app.geo.model.TripAdvice;
import com.weather.app.geo.service.TripAdvisorService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/advices")
@AllArgsConstructor
public class TripAdvisorController {

    private final TripAdvisorService tripAdvisorService;

    @GetMapping("/custom")
    public ResponseEntity<?> getAdvices(@RequestParam String categories, @RequestParam double lat, @RequestParam double lon, @RequestParam(required = false) int radius, @RequestParam(required = false) int size) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getCustomAdvices(categories, lat, lon, radius, size);
            return ResponseEntity.ok(advices);
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
        }
    }

    @GetMapping("/bad-conditions")
    public ResponseEntity<?> getBadWeatherAdvices(@RequestParam double lat, @RequestParam double lon, @RequestParam(required = false) int radius, @RequestParam(required = false) int size) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getBadWeatherAdvices(lat, lon, radius, size);
            return ResponseEntity.ok(advices);
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
        }
    }

    @GetMapping("/good-conditions")
    public ResponseEntity<?> getGoodWeatherAdvices(@RequestParam double lat, @RequestParam double lon, @RequestParam(required = false) int radius, @RequestParam(required = false) int size) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getGoodWeatherAdvices(lat, lon, radius, size);
            return ResponseEntity.ok(advices);
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
        }
    }
}
