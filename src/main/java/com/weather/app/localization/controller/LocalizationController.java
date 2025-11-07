package com.weather.app.localization.controller;

import com.weather.app.localization.service.LocalizationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/localization")
public class LocalizationController {

    private final LocalizationService localizationService;

    @Autowired
    public LocalizationController(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @GetMapping("/city")
    public ResponseEntity<?> getCity(@RequestParam String cityName, @RequestParam(required = false) String country, @RequestParam(required = false) Integer size) {
        if (cityName == null || cityName.isBlank()) {
            return ResponseEntity.badRequest().body("Missing parameter cityName");
        }
        try {
            return ResponseEntity.ok(localizationService.getCity(cityName, country, size));
        } catch (NullPointerException ex){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found city with city name {%s} and country {%s}".formatted(cityName,country));
        }
    }

    @GetMapping(value = "/cities")
    public ResponseEntity<?> getCities(@RequestParam String cityName, @RequestParam(required = false) String country, @RequestParam(required = false) Integer size) {
        if (cityName == null || cityName.isBlank()) {
            return ResponseEntity.badRequest().body("Missing parameter cityName");
        }
        try {
            return ResponseEntity.ok(localizationService.getCities(cityName, country, size));
        } catch (NullPointerException ex){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found cities with cities name {%s} and country {%s}".formatted(cityName,country));
        }
    }

    @GetMapping(value="/current-location")
    public ResponseEntity<?> getCurrentLocalization(HttpServletRequest httpServletRequest){
        return ResponseEntity.ok(localizationService.getCurrentLocalization(httpServletRequest));
    }
}
