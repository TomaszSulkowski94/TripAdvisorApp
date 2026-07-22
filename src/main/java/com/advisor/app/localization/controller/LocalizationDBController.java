package com.advisor.app.localization.controller;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.service.LocalizationDbService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    private final LocalizationDbService localizationDbService;

    @Autowired
    public LocalizationDBController(LocalizationDbService localizationDbService) {
        this.localizationDbService = localizationDbService;
    }

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Localization db controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/localization-db/ping
    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Localization db controller is ready for use");
    }

    @Operation(
            summary = "Get all cities",
            description = "Retrieves a list of all cities stored in the database."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "name": "Warsaw",
                                                    "latitude": 52.2297,
                                                    "longitude": 21.0122,
                                                    "timezone": "Europe/Warsaw",
                                                    "country": "Poland",
                                                    "countryCode": "PL",
                                                    "district": "Masovian"
                                                },
                                                {
                                                    "id": 2,
                                                    "name": "Krakow",
                                                    "latitude": 50.0647,
                                                    "longitude": 19.9450,
                                                    "timezone": "Europe/Warsaw",
                                                    "country": "Poland",
                                                    "countryCode": "PL",
                                                    "district": "Lesser Poland"
                                                },
                                                {
                                                    "id": 3,
                                                    "name": "Paris",
                                                    "latitude": 48.8566,
                                                    "longitude": 2.3522,
                                                    "timezone": "Europe/Paris",
                                                    "country": "France",
                                                    "countryCode": "FR",
                                                    "district": "Ile-de-France"
                                                }
                                            ]
                                            """
                            )
                    ))
    })
// localhost:8080/localization-db/cities
    @GetMapping("/cities")
    public ResponseEntity<?> getCitiesFromDB() {
        return ResponseEntity.ok(localizationDbService.getAllCitiesFromDB());
    }

    @Operation(
            summary = "Get city by ID",
            description = "Retrieves a single city from the database by its ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": 5,
                                                "name": "London",
                                                "latitude": 51.5074,
                                                "longitude": -0.1278,
                                                "timezone": "Europe/London",
                                                "country": "United Kingdom",
                                                "countryCode": "GB",
                                                "district": "Greater London"
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "City with id {5} not found"
                            )))
    })
// localhost:8080/localization-db/city?cityId=1
    @GetMapping("/city")
    public ResponseEntity<?> getCityById(
            @Parameter(description = "ID of the city", example = "5", required = true) @RequestParam Long cityId
    ) {
        try {
            return ResponseEntity.ok(localizationDbService.getCityFromDb(cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Save city",
            description = "Saves a new city to the database."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Invalid city data provided"
                            )))
    })
    // localhost:8080/localization-db/city
    @PostMapping(value = "/city", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveCityToDB(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "City data to save",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "name": "Tokyo",
                                                "latitude": 35.6762,
                                                "longitude": 139.6503,
                                                "timezone": "Asia/Tokyo",
                                                "country": "Japan",
                                                "countryCode": "JP",
                                                "district": "Kanto"
                                            }
                                            """
                            )
                    )
            )
            @RequestBody CityDto cityDto
    ) {
        try {
            CityEntity cityEntity = localizationDbService.saveCityToDB(cityDto);
            return ResponseEntity.created(URI.create("/city/" + cityEntity.getId())).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Delete city",
            description = "Removes a city from the database by its ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Successfully removed city with id {13} from DB"
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "City with id {13} not found")))
    })

    // localhost:8080/localization-db?cityId=1
    @DeleteMapping
    public ResponseEntity<?> removeCityFromDB(
            @Parameter(description = "ID of the city to delete", example = "13", required = true) @RequestParam Long cityId
    ) {
        try {
            localizationDbService.removeCityFromDb(cityId);
            return ResponseEntity.ok("Successfully removed city with id {%d} from DB".formatted(cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
