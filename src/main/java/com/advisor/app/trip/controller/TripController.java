package com.advisor.app.trip.controller;

import com.advisor.app.trip.model.Trip;
import com.advisor.app.trip.service.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/trip")
@AllArgsConstructor
@Tag(name = "Trip", description = "Trip endpoints")
public class TripController {

    private TripService tripService;

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Trip controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/trip/ping
    @GetMapping("/ping")
    public ResponseEntity<String> pingController(){
        return ResponseEntity.ok("Trip controller is ready for use");
    }

    @Operation(
            summary = "Getting weather and trip advices",
            description = "Getting information about weather and trip advices for specified localization"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                                {
                                                 "tripAdvices": [
                                                     {
                                                         "name": "Ministerstwo Finansów",
                                                         "cityDTO": "Warsaw",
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
                                                         "name": "Kasa Rolniczego Ubezpieczenia Społecznego",
                                                         "cityDTO": "Warsaw",
                                                         "postCode": "00-608",
                                                         "suburb": "Midtown",
                                                         "cityBlock": "Oleandrów",
                                                         "street": "Aleja Niepodległości",
                                                         "houseNumber": "190",
                                                         "longitude": 21.007710591057055,
                                                         "latitude": 52.211660699999996,
                                                         "formattedAddress": "Kasa Rolniczego Ubezpieczenia Społecznego, Aleja Niepodległości 190, 00-608 Warsaw, Poland",
                                                         "phone": "+48 22 592 65 90",
                                                         "amenity": null,
                                                         "cuisine": null,
                                                         "website": "https://www.gov.pl/web/krus",
                                                         "coordinates": [
                                                             21.00771059105705,
                                                             52.211660699101685
                                                         ]
                                                     },
                                                     {
                                                         "name": "Warszawski Ogród Zoologiczny",
                                                         "cityDTO": "Warsaw",
                                                         "postCode": "03-461",
                                                         "suburb": "Praga-Północ",
                                                         "cityBlock": null,
                                                         "street": "Ratuszowa",
                                                         "houseNumber": "1/3",
                                                         "longitude": 21.021971782196573,
                                                         "latitude": 52.2585469,
                                                         "formattedAddress": "Warsaw Zoo, Ratuszowa 1/3, 03-461 Warsaw, Poland",
                                                         "phone": "+48 22 619 40 41",
                                                         "amenity": null,
                                                         "cuisine": null,
                                                         "website": "https://zoo.waw.pl/",
                                                         "coordinates": [
                                                             21.021971782196577,
                                                             52.25854689909883
                                                         ]
                                                     }
                                                 ],
                                                 "currentWeather": {
                                                     "mainWeather": "Clouds",
                                                     "weatherDescription": "scattered clouds",
                                                     "tempMax": 5.31,
                                                     "tempMin": 3.69,
                                                     "temp": 4.05,
                                                     "station": "Warsaw",
                                                     "humidity": 89.0,
                                                     "windSpeed": 4.63,
                                                     "sunrise": "2025-11-17T06:00:17",
                                                     "sunset": "2025-11-17T14:41:49",
                                                     "pressure": 1002.0
                                                 },
                                                 "cityDTO": {
                                                     "name": "Warszawa",
                                                     "latitude": 52.22977,
                                                     "longitude": 21.01178,
                                                     "timezone": "Europe/Warsaw",
                                                     "country": "Polska",
                                                     "countryCode": "PL",
                                                     "district": "Województwo mazowieckie"
                                                 }
                                             }
                                            """
                            ))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Categories should not be blank"
                            )))
    })
    //localhost:8080/trip?numberOfAdvices=3&cityName=Warszawa&radius=3000&country=Polska
    @GetMapping
    public ResponseEntity<?> getWeatherAndTripAdvicesForLocalization(
            @Parameter(description = "City name", example = "Warszawa", required = true) @RequestParam String cityName,
            @Parameter(description = "Country", example = "Polska", required = true) @RequestParam String country,
            @Parameter(description = "Radius", example = "1000", required = true) @RequestParam int radius,
            @Parameter(description = "Number of advices", example = "2") @RequestParam(required = false) int numberOfAdvices
    ) {
        try {
            Trip weatherAndTripAdvicesForLocalization = tripService.getWeatherAndTripAdvicesForLocalization(cityName, country, radius, numberOfAdvices);
            return ResponseEntity.ok().body(weatherAndTripAdvicesForLocalization);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @Operation(
            summary = "Getting weather and trip advices with custom categories",
            description = "Getting information about weather and trip advices for specified localization and categories"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "OK",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "tripAdvices": [
                                                    {
                                                        "name": "Warszawski Ogród Zoologiczny",
                                                        "cityDTO": "Warsaw",
                                                        "postCode": "03-461",
                                                        "suburb": "Praga-Północ",
                                                        "cityBlock": null,
                                                        "street": "Ratuszowa",
                                                        "houseNumber": "1/3",
                                                        "longitude": 21.021971782196573,
                                                        "latitude": 52.2585469,
                                                        "formattedAddress": "Warsaw Zoo, Ratuszowa 1/3, 03-461 Warsaw, Poland",
                                                        "phone": "+48 22 619 40 41",
                                                        "amenity": null,
                                                        "cuisine": null,
                                                        "website": "https://zoo.waw.pl/",
                                                        "coordinates": [
                                                            21.021971782196577,
                                                            52.25854689909883
                                                        ]
                                                    },
                                                    {
                                                        "name": "Zamek Królewski",
                                                        "cityDTO": "Warsaw",
                                                        "postCode": "00-277",
                                                        "suburb": "Midtown",
                                                        "cityBlock": "Staromiejskie",
                                                        "street": "Plac Zamkowy",
                                                        "houseNumber": "4",
                                                        "longitude": 21.01528019760977,
                                                        "latitude": 52.24790025,
                                                        "formattedAddress": "Royal Castle, Plac Zamkowy 4, 00-277 Warsaw, Poland",
                                                        "phone": "+48 22 35 55 170",
                                                        "amenity": null,
                                                        "cuisine": null,
                                                        "website": "https://www.zamek-krolewski.pl/",
                                                        "coordinates": [
                                                            21.01528019760977,
                                                            52.247900249099466
                                                        ]
                                                    },
                                                    {
                                                        "name": "Kościół pw. Świętej Anny",
                                                        "cityDTO": "Warsaw",
                                                        "postCode": "00-322",
                                                        "suburb": "Midtown",
                                                        "cityBlock": "Staromiejskie",
                                                        "street": "Krakowskie Przedmieście",
                                                        "houseNumber": "68",
                                                        "longitude": 21.014359493533785,
                                                        "latitude": 52.246212299999996,
                                                        "formattedAddress": "St. Anne's Church, Krakowskie Przedmieście 68, 00-322 Warsaw, Poland",
                                                        "phone": "+48 572 551 254",
                                                        "amenity": null,
                                                        "cuisine": null,
                                                        "website": "https://swanna.waw.pl/",
                                                        "coordinates": [
                                                            21.014359493533785,
                                                            52.24621229909957
                                                        ]
                                                    }
                                                ],
                                                "currentWeather": {
                                                    "mainWeather": "Clouds",
                                                    "weatherDescription": "broken clouds",
                                                    "tempMax": 5.91,
                                                    "tempMin": 3.69,
                                                    "temp": 4.41,
                                                    "station": "Warsaw",
                                                    "humidity": 89.0,
                                                    "windSpeed": 4.63,
                                                    "sunrise": "2025-11-17T06:00:17",
                                                    "sunset": "2025-11-17T14:41:49",
                                                    "pressure": 1001.0
                                                },
                                                "cityDTO": {
                                                    "name": "Warszawa",
                                                    "latitude": 52.22977,
                                                    "longitude": 21.01178,
                                                    "timezone": "Europe/Warsaw",
                                                    "country": "Polska",
                                                    "countryCode": "PL",
                                                    "district": "Województwo mazowieckie"
                                                }
                                            }"""
                            ))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Categories should not be blank"
                            )))
    })
    //localhost:8080/trip/categories?numberOfAdvices=3&categories=heritage&cityName=Warszawa&radius=3000&country=Polska
    @GetMapping(value = "/categories")
    public ResponseEntity<?> getWeatherAndTripAdvicesForLocalizationWithCustomCategories(
            @Parameter(description = "Categories", example = "heritage", required = true) @RequestParam String categories,
            @Parameter(description = "City name", example = "Warszawa", required = true) @RequestParam String cityName,
            @Parameter(description = "Country", example = "Polska", required = true) @RequestParam String country,
            @Parameter(description = "Radius", example = "1000", required = true) @RequestParam int radius,
            @Parameter(description = "Number of advices", example = "2") @RequestParam(required = false) int numberOfAdvices
    ) {
        try {
            return ResponseEntity.ok().body(tripService.getWeatherAndTripAdvicesForLocalizationWithCategories(categories, cityName, country, radius, numberOfAdvices));
        } catch (NullPointerException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
