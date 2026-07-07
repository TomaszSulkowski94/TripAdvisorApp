package com.advisor.app.localization.controller;

import com.advisor.app.localization.service.LocalizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;


@RestController
@RequestMapping("/localization")
@Tag(name = "Localization", description = "Localization endpoints")
public class LocalizationController {

    private final LocalizationService localizationService;

    @Autowired
    public LocalizationController(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Localization controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/localization/ping
    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Localization controller is ready for use");
    }

    @Operation(
            summary = "Getting information about localization",
            description = "Getting information about localization based on city name, country"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "name": "Warszawa",
                                                "latitude": 52.22977,
                                                "longitude": 21.01178,
                                                "timezone": "Europe/Warsaw",
                                                "country": "Polska",
                                                "countryCode": "PL",
                                                "district": "Województwo mazowieckie"
                                            }
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Missing parameter cityName"
                            ))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found city with city name {MissingCity} and country {Polska}"
                            )))
    })
    //localhost:8080/localization/city?cityName=Warszawa&country=Polska&size=1
    @GetMapping("/city")
    public ResponseEntity<?> getCity(
            @Parameter(description = "Name of the city", example = "Warszawa", required = true) @RequestParam String cityName,
            @Parameter(description = "Country", example = "Polska") @RequestParam(required = false) String country
    ) {
        if (cityName == null || cityName.isBlank()) {
            return ResponseEntity.badRequest().body("Missing parameter cityName");
        }
        try {
            return ResponseEntity.ok(localizationService.getCity(cityName, country));
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found city with city name {%s} and country {%s}".formatted(cityName, country));
        }
    }

    @Operation(
            summary = "Getting information about localizations",
            description = "Getting information about localization based on city name, country and result size"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "name": "Katowice",
                                                    "latitude": 50.25841,
                                                    "longitude": 19.02754,
                                                    "timezone": "Europe/Warsaw",
                                                    "country": "Polska",
                                                    "countryCode": "PL",
                                                    "district": "Województwo śląskie"
                                                },
                                                {
                                                    "name": "Lotnisko Katowice-Muchowiec",
                                                    "latitude": 50.23831,
                                                    "longitude": 19.03411,
                                                    "timezone": "Europe/Warsaw",
                                                    "country": "Polska",
                                                    "countryCode": "PL",
                                                    "district": "Województwo śląskie"
                                                }
                                            ]
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Missing parameter cityName"
                            ))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found cities with cities name {MissingCity} and country {Polska}"
                            )))
    })
    //localhost:8080/localization/cities?cityName=Katowice&country=Polska&size=2
    @GetMapping(value = "/cities")
    public ResponseEntity<?> getCities(
            @Parameter(description = "Name of the city", example = "Katowice", required = true) @RequestParam String cityName,
            @Parameter(description = "Country", example = "Polska") @RequestParam(required = false) String country,
            @Parameter(description = "Size", example = "2") @RequestParam(required = false) Integer size
    ) {
        if (cityName == null || cityName.isBlank()) {
            return ResponseEntity.badRequest().body("Missing parameter cityName");
        }
        try {
            return ResponseEntity.ok(localizationService.getCities(cityName, country, size));
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found cities with cities name {%s} and country {%s}".formatted(cityName, country));
        }
    }

    @Operation(
            summary = "Getting information about current localization",
            description = "Getting information about current localization based on user IP address"
    )
    @GetMapping(value = "/current-location")
    public ResponseEntity<?> getCurrentLocalization(HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(localizationService.getCurrentLocalization(httpServletRequest));
    }
}