package com.advisor.app.localization.controller;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.service.LocalizationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/localization-db")
@Tag(name = "Localization DB", description = "Localization endpoints responsible for saving to DB")
public class LocalizationDBController {

    private final LocalizationService localizationService;

    @Autowired
    public LocalizationDBController(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Localization db controller is ready for use");
    }

    @GetMapping("/cities")
    public ResponseEntity<?> getCitiesFromDB() {
        return ResponseEntity.ok(localizationService.getAllCitiesFromDB());
    }

    @GetMapping("/city")
    public ResponseEntity<?> getCityById(Long cityId) {
        try{
            return ResponseEntity.ok(localizationService.getCityFromDb(cityId));
        } catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/city", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveCityToDB(@RequestBody CityDto cityDto) {
        try {
            CityEntity cityEntity = localizationService.saveCityToDB(cityDto);
            return ResponseEntity.created(URI.create("/city/" + cityEntity.getId())).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping
    public ResponseEntity<?> removeCityFromDB(@RequestParam Long cityId) {
        try {
            localizationService.removeCityFromDb(cityId);
            return ResponseEntity.ok("Successfully removed city with id {%d} from DB".formatted(cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
