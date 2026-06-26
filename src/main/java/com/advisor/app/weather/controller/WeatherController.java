package com.advisor.app.weather.controller;

import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.StringUtils.isBlank;

@RestController
@RequestMapping(value = "weather")
@AllArgsConstructor
@Tag(name = "Weather", description = "Weather endpoints")
public class WeatherController {

    private WeatherService weatherService;

    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Weather controller is ready for use");
    }

    @Operation(
            summary = "Getting information about weather for specified localization",
            description = "Getting information about weather for specified latitude and longitude"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "mainWeather": "Clouds",
                                                "weatherDescription": "broken clouds",
                                                "tempMax": 5.92,
                                                "tempMin": 3.7,
                                                "temp": 4.39,
                                                "station": "Warsaw",
                                                "humidity": 90.0,
                                                "windSpeed": 4.63,
                                                "sunrise": "2025-11-17T06:00:15",
                                                "sunset": "2025-11-17T14:41:47",
                                                "pressure": 1003.0
                                            }
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found any cities"
                            ))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found current weather for city {Missing City} and country {Polska}"
                            )))
    })
    //localhost:8080/weather/localization?lat=52.23&lon=21.02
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

    @Operation(
            summary = "Getting information about weather in specified localization",
            description = "Getting information about weather in specified city name and country"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "mainWeather": "Clouds",
                                                "weatherDescription": "overcast clouds",
                                                "tempMax": 2.36,
                                                "tempMin": 1.21,
                                                "temp": 1.96,
                                                "station": "Katowice",
                                                "humidity": 97.0,
                                                "windSpeed": 2.97,
                                                "sunrise": "2025-11-17T06:00:55",
                                                "sunset": "2025-11-17T14:57:05",
                                                "pressure": 1006.0
                                            }
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found any cities"
                            ))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found current weather for city {Missing City} and country {Polska}"
                            )))
    })
    //localhost:8080/weather/city?cityName=Katowice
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


    @GetMapping(value = "/cities")
    public ResponseEntity<?> getCurrentWeatherForCities(@RequestParam List<String> cities, @RequestParam String country) {
        if (isNull(cities) || cities.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Not provided any cities as parameter");
        }
        if (isBlank(country)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Not provided any country as parameter");
        }
        try {
            return ResponseEntity.ok(weatherService.getCurrentWeatherForCities(cities, country));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    //get forecast
//
//
//    //Forecast
//
//
//    //Past Weather

}
