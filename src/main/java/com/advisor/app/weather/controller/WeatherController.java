package com.advisor.app.weather.controller;

import com.advisor.app.weather.model.CurrentWeather;
import com.advisor.app.weather.model.ForecastWeather;
import com.advisor.app.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Weather controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/weather/ping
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
    public ResponseEntity<?> getCurrentWeather(
            @Parameter(description = "Latitude of localization", example = "52.22977", required = true) @RequestParam String lat,
            @Parameter(description = "Longitude of localization", example = "21.01178", required = true) @RequestParam String lon
    ) {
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
    public ResponseEntity<?> getCurrentWeatherByCityName(
            @Parameter(description = "Name of the city", example = "Warszawa", required = true) @RequestParam String cityName,
            @Parameter(description = "Country of city", example = "Polska", required = true) @RequestParam String country

    ) {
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

    @Operation(
            summary = "Get current weather for cities",
            description = "Retrieves current weather information for a list of cities in a given country."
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
                                                "Warszawa": {
                                                    "mainWeather": "Clouds",
                                                    "weatherDescription": "broken clouds",
                                                    "tempMax": 36.62,
                                                    "tempMin": 34.8,
                                                    "temp": 35.87,
                                                    "station": "Warsaw",
                                                    "humidity": 36.0,
                                                    "windSpeed": 0.45,
                                                    "sunrise": "2026-06-29T02:17:29",
                                                    "sunset": "2026-06-29T19:01:00",
                                                    "pressure": 1017.0
                                                },
                                                "Krakow": {
                                                    "mainWeather": "Clear",
                                                    "weatherDescription": "clear sky",
                                                    "tempMax": 36.88,
                                                    "tempMin": 35.53,
                                                    "temp": 35.53,
                                                    "station": "Śródmieście",
                                                    "humidity": 11.0,
                                                    "windSpeed": 0.95,
                                                    "sunrise": "2026-06-29T02:33:32",
                                                    "sunset": "2026-06-29T18:53:34",
                                                    "pressure": 1017.0
                                                },
                                                "Katowice": {
                                                    "mainWeather": "Clouds",
                                                    "weatherDescription": "few clouds",
                                                    "tempMax": 37.58,
                                                    "tempMin": 36.21,
                                                    "temp": 36.97,
                                                    "station": "Katowice",
                                                    "humidity": 43.0,
                                                    "windSpeed": 3.64,
                                                    "sunrise": "2026-06-29T02:36:11",
                                                    "sunset": "2026-06-29T18:58:14",
                                                    "pressure": 1017.0
                                                }
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request - missing cities parameter",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "Not provided any cities as parameter")
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request - missing country parameter",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "Not provided any country as parameter")
                    ))
    })

//    localhost:8080/weather/cities?cities=Katowice,Krakow,Warszawa&country=Polska
    @GetMapping(value = "/cities")
    public ResponseEntity<?> getCurrentWeatherForCities(
            @Parameter(description = "List of city names", example = "Warsaw", required = true) @RequestParam List<String> cities,
            @Parameter(description = "Country name", example = "Poland", required = true) @RequestParam String country
    ) {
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


    @Operation(
            summary = "Get 5 day forecast for city",
            description = "Getting five day forecast for specified city based on latitude and longtitude of localization"
    )
    @ApiResponses
            ({
                    @ApiResponse(
                            responseCode = "200",
                            description = "OK",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    [
                                                        {
                                                            "hour": "2026-06-30T15:00:00",
                                                            "temp": 305.06,
                                                            "tempMax": 305.74,
                                                            "tempMin": 305.06,
                                                            "feelsLike": 305.48,
                                                            "pressure": 1020.0,
                                                            "humidity": 41.0,
                                                            "mainWeather": "Clouds",
                                                            "weatherDescription": "few clouds"
                                                        },
                                                        {
                                                            "hour": "2026-06-30T18:00:00",
                                                            "temp": 306.24,
                                                            "tempMax": 307.0,
                                                            "tempMin": 306.24,
                                                            "feelsLike": 308.01,
                                                            "pressure": 1019.0,
                                                            "humidity": 44.0,
                                                            "mainWeather": "Clouds",
                                                            "weatherDescription": "few clouds"
                                                        },
                                                        {
                                                            "hour": "2026-06-30T21:00:00",
                                                            "temp": 299.59,
                                                            "tempMax": 299.59,
                                                            "tempMin": 299.59,
                                                            "feelsLike": 299.59,
                                                            "pressure": 1019.0,
                                                            "humidity": 61.0,
                                                            "mainWeather": "Clear",
                                                            "weatherDescription": "clear sky"
                                                        }
                                                    ]
                                                    """
                                    )
                            )),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad Request - missing city parameter",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(value = "Not provided any city as parameter")
                            )),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Unauthorized - invalid or missing API key",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "cod": 401,
                                                        "message": "Invalid API key. Please see https://openweathermap.org/faq#error401 for more info."
                                                    }
                                                    """
                                    )
                            ))
            })
    // localhost:8080/weather/forecast/localization?lat=52.22977&lon=21.01178
    @GetMapping(value = "/forecast/localization")
    public ResponseEntity<?> getForecast(
            @Parameter(description = "Latitude of localization", example = "52.22977", required = true) @RequestParam String lat,
            @Parameter(description = "Longitude of localization", example = "21.01178", required = true) @RequestParam String lon
    ) {
        try {
            List<ForecastWeather> forecastWeatherForCity = weatherService.getForecastForLocalization(lat, lon);
            if (isNull(forecastWeatherForCity) || forecastWeatherForCity.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found forecast weather for city with latitude {%s} and longitude {%s}".formatted(lat, lon));
            }
            return ResponseEntity.ok(weatherService.getForecastForLocalization(lat, lon));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }


    @Operation(
            summary = "Get 5 day forecast for city",
            description = "Getting five day forecast for specified city based on city name and country of localization"
    )
    @ApiResponses
            ({
                    @ApiResponse(
                            responseCode = "200",
                            description = "OK",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    [
                                                        {
                                                            "hour": "2026-06-30T15:00:00",
                                                            "temp": 305.06,
                                                            "tempMax": 305.74,
                                                            "tempMin": 305.06,
                                                            "feelsLike": 305.48,
                                                            "pressure": 1020.0,
                                                            "humidity": 41.0,
                                                            "mainWeather": "Clouds",
                                                            "weatherDescription": "few clouds"
                                                        },
                                                        {
                                                            "hour": "2026-06-30T18:00:00",
                                                            "temp": 306.24,
                                                            "tempMax": 307.0,
                                                            "tempMin": 306.24,
                                                            "feelsLike": 308.01,
                                                            "pressure": 1019.0,
                                                            "humidity": 44.0,
                                                            "mainWeather": "Clouds",
                                                            "weatherDescription": "few clouds"
                                                        },
                                                        {
                                                            "hour": "2026-06-30T21:00:00",
                                                            "temp": 299.59,
                                                            "tempMax": 299.59,
                                                            "tempMin": 299.59,
                                                            "feelsLike": 299.59,
                                                            "pressure": 1019.0,
                                                            "humidity": 61.0,
                                                            "mainWeather": "Clear",
                                                            "weatherDescription": "clear sky"
                                                        }
                                                    ]
                                                    """
                                    )
                            )),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad Request - missing city name parameter",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(value = "Not provided any city name as parameter")
                            )),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Unauthorized - invalid or missing API key",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "cod": 401,
                                                        "message": "Invalid API key. Please see https://openweathermap.org/faq#error401 for more info."
                                                    }
                                                    """
                                    )
                            ))
            })
    // localhost:8080/weather/forecast/city?cityName=Warszawa&country=Polska
    @GetMapping(value = "/forecast/city")
    public ResponseEntity<?> getForecastWeatherForCity(
            @Parameter(description = "Name of the city", example = "Warszawa", required = true) @RequestParam String cityName,
            @Parameter(description = "Country of city", example = "Polska", required = true) @RequestParam String country
    ) {
        try {
            List<ForecastWeather> forecastWeatherForCity = weatherService.getForecastWeatherForCity(cityName, country);
            if (isNull(forecastWeatherForCity) || forecastWeatherForCity.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found forecast weather for city {%s} and country {%s}".formatted(cityName, country));
            }
            return ResponseEntity.ok(forecastWeatherForCity);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
}
