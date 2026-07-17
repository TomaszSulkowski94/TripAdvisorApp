package com.advisor.app.geo.controller;

import com.advisor.app.geo.model.TripAdvice;
import com.advisor.app.geo.service.TripAdvisorService;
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

@RestController
@RequestMapping("/advices")
@AllArgsConstructor
@Tag(name = "Trip Advisor", description = "Trip advisor endpoints")
public class TripAdvisorController {

    private final TripAdvisorService tripAdvisorService;

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Trip Advisor controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/advices/ping
    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Trip Advisor controller is ready for use");
    }

    @Operation(
            summary = "Getting custom trip advices",
            description = "Getting custom trip advices based on provided categories, latitude and longtitude. Optionally user can set radius in meter and result size"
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
                                                    "name": "Pałac Młodzieży",
                                                    "city": "Warsaw",
                                                    "postCode": "00-110",
                                                    "suburb": "Midtown",
                                                    "cityBlock": "Żelazna Brama",
                                                    "street": "Plac Defilad",
                                                    "houseNumber": "1",
                                                    "longitude": 21.005865,
                                                    "latitude": 52.2322993,
                                                    "formattedAddress": "Pałac Młodzieży, Plac Defilad 1, 00-110 Warsaw, Poland",
                                                    "phone": "+48 226203363",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.pm.waw.pl/",
                                                    "coordinates": [
                                                        21.005865,
                                                        52.23229929910042
                                                    ]
                                                },
                                                {
                                                    "name": "Rumuński Instytut Kultury",
                                                    "city": "Warsaw",
                                                    "postCode": "00-559",
                                                    "suburb": "Midtown",
                                                    "cityBlock": "Krucza",
                                                    "street": "Fryderyka Chopina",
                                                    "houseNumber": "10",
                                                    "longitude": 21.0217171,
                                                    "latitude": 52.2228935,
                                                    "formattedAddress": "Romanian Cultural Institute in Warsaw, Fryderyka Chopina 10, 00-559 Warsaw, Poland",
                                                    "phone": "+48 22 629 16 56",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.icr.ro/varsovia/",
                                                    "coordinates": [
                                                        21.021717099999996,
                                                        52.22289349910099
                                                    ]
                                                }
                                            ]""")
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found any trip advices for city with lat {21.0122} and lon {52.2297} in radius {1000}"
                            )))}
    )
    //localhost:8080/advices/custom?categories=activity&lon=21.0122&lat=52.2297&radius=1000&size=2
    @GetMapping("/custom")
    public ResponseEntity<?> getAdvices(
            @Parameter(example = "52.2297", description = "Latitude of location for which we looking for trip advice", required = true) @RequestParam double lat,
            @Parameter(example = "21.0122", description = "Longtitude of location for which we looking for trip advice", required = true) @RequestParam double lon,
            @Parameter(example = "activity", description = "Categories to filter advices", required = true) @RequestParam String categories,
            @Parameter(example = "1000", description = "Radius for search for longtitude and latitude") @RequestParam(required = false) int radius,
            @Parameter(example = "2", description = "Number of advices") @RequestParam(required = false) int size
    ) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getCustomAdvices(categories, lat, lon, radius, size);
            if (advices.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
            }
            return ResponseEntity.ok(advices);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @Operation(
            summary = "Getting trip advices for bad weather conditions ",
            description = "Getting trip advices for bad weather conditions based on provided latitude and longtitude. Optionally user can set radius in meter and result size"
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
                                                    "name": "Ministerstwo Finansów",
                                                    "city": "Warsaw",
                                                    "postCode": "00-916",
                                                    "suburb": "Midtown",
                                                    "cityBlock": null,
                                                    "street": "Świętokrzyska",
                                                    "houseNumber": "12",
                                                    "longitude": 21.016469889993374,
                                                    "latitude": 52.23780265,
                                                    "formattedAddress": "Ministry of Finance, Świętokrzyska 12, 00-916 Warsaw, Poland",
                                                    "phone": "+48 22 250 01 21",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.gov.pl/web/finanse",
                                                    "coordinates": [
                                                        21.016469889993378,
                                                        52.23780264910007
                                                    ]
                                                },
                                                {
                                                    "name": "Ambasada Szwajcarii",
                                                    "city": "Warsaw",
                                                    "postCode": "00-540",
                                                    "suburb": "Midtown",
                                                    "cityBlock": null,
                                                    "street": "Aleje Ujazdowskie",
                                                    "houseNumber": "27",
                                                    "longitude": 21.023420737017183,
                                                    "latitude": 52.224049699999995,
                                                    "formattedAddress": "Embassy of Switzerland, Aleje Ujazdowskie 27, 00-540 Warsaw, Poland",
                                                    "phone": "+48 22 628 04 81",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.eda.admin.ch/warsaw",
                                                    "coordinates": [
                                                        21.023420737017183,
                                                        52.22404969910092
                                                    ]
                                                }
                                            ]
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found any trip advices for city with lat {21.0122} and lon {52.2297} in radius {1000}"
                            )))
    })

//    http://localhost:8080/advices/bad-conditions?lat=52.2297&lon=21.0122&radius=1000&size=2
    @GetMapping("/bad-conditions")
    public ResponseEntity<?> getBadWeatherAdvices(
            @Parameter(example = "52.2297", description = "Latitude of location for which we looking for trip advice", required = true) @RequestParam double lat,
            @Parameter(example = "21.0122", description = "Longtitude of location for which we looking for trip advice", required = true) @RequestParam double lon,
            @Parameter(example = "1000", description = "Radius for search for longtitude and latitude") @RequestParam(required = false) int radius,
            @Parameter(example = "2", description = "Number of advices") @RequestParam(required = false) int size
    ) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getBadWeatherAdvices(lat, lon, radius, size);
            if (advices.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
            }
            return ResponseEntity.ok(advices);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @Operation(
            summary = "Getting trip advices for good weather conditions",
            description = "Getting trip advices for good weather conditions based on provided latitude and longtitude. Optionally user can set radius in meter and result size"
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
                                                    "name": "Ministerstwo Finansów",
                                                    "city": "Warsaw",
                                                    "postCode": "00-916",
                                                    "suburb": "Midtown",
                                                    "cityBlock": null,
                                                    "street": "Świętokrzyska",
                                                    "houseNumber": "12",
                                                    "longitude": 21.016469889993374,
                                                    "latitude": 52.23780265,
                                                    "formattedAddress": "Ministry of Finance, Świętokrzyska 12, 00-916 Warsaw, Poland",
                                                    "phone": "+48 22 250 01 21",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.gov.pl/web/finanse",
                                                    "coordinates": [
                                                        21.016469889993378,
                                                        52.23780264910007
                                                    ]
                                                },
                                                {
                                                    "name": "Ambasada Szwajcarii",
                                                    "city": "Warsaw",
                                                    "postCode": "00-540",
                                                    "suburb": "Midtown",
                                                    "cityBlock": null,
                                                    "street": "Aleje Ujazdowskie",
                                                    "houseNumber": "27",
                                                    "longitude": 21.023420737017183,
                                                    "latitude": 52.224049699999995,
                                                    "formattedAddress": "Embassy of Switzerland, Aleje Ujazdowskie 27, 00-540 Warsaw, Poland",
                                                    "phone": "+48 22 628 04 81",
                                                    "amenity": null,
                                                    "cuisine": null,
                                                    "website": "https://www.eda.admin.ch/warsaw",
                                                    "coordinates": [
                                                        21.023420737017183,
                                                        52.22404969910092
                                                    ]
                                                }
                                            ]
                                            """)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not Found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Not found any trip advices for city with lat {21.0122} and lon {52.2297} in radius {1000}"
                            )))
    })
    //http://localhost:8080/advices/good-conditions?lat=52.2297&lon=21.0122&radius=1000&size=2
    @GetMapping("/good-conditions")
    public ResponseEntity<?> getGoodWeatherAdvices(
            @Parameter(example = "52.2297", description = "Latitude of location for which we looking for trip advice", required = true) @RequestParam double lat,
            @Parameter(example = "21.0122", description = "Longtitude of location for which we looking for trip advice", required = true) @RequestParam double lon,
            @Parameter(example = "1000", description = "Radius for search for longtitude and latitude") @RequestParam(required = false) int radius,
            @Parameter(example = "2", description = "Number of advices") @RequestParam(required = false) int size
    ) {
        try {
            List<TripAdvice> advices = tripAdvisorService.getGoodWeatherAdvices(lat, lon, radius, size);
            if (advices.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
            }
            return ResponseEntity.ok(advices);
        } catch (NullPointerException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found any trip advices for city with lat {%s} and lon {%s} in radius {%s}".formatted(lat, lon, radius));
        }
    }
}
