package com.advisor.app.geo.controller;

import com.advisor.app.geo.service.RoutingService;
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
@RequestMapping("/routing")
@AllArgsConstructor
@Tag(name = "Routing controller", description = "Routing advisor endpoints")
public class RoutingController {

    private final RoutingService routingService;

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Routing controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Routing controller is ready for use",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/routing/ping
    @GetMapping("/ping")
    public ResponseEntity<String> pingController() {
        return ResponseEntity.ok("Routing controller is ready for use");
    }


    @Operation(
            summary = "Get tourist attractions along the route between two cities",
            description = "Calculates a route between the start and destination city (Geoapify Routing API), " +
                    "then returns a list of places/attractions (Geoapify Places API) located along the " +
                    "calculated route, matching the given categories."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "List of places/attractions along the route between the given cities",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Example response",
                                    value = """
                                            [
                                              {
                                                "name": "Pegaz",
                                                "city": "Świętochłowice",
                                                "postCode": "41-513",
                                                "suburb": null,
                                                "cityBlock": null,
                                                "street": "Konstytucji 1997 roku",
                                                "houseNumber": null,
                                                "longitude": 18.9306341,
                                                "latitude": 50.2855645,
                                                "formattedAddress": "Pegaz, Konstytucji 1997 roku, 41-513 Świętochłowice, Poland",
                                                "phone": null,
                                                "amenity": null,
                                                "cuisine": null,
                                                "website": null,
                                                "coordinates": [18.9306341, 50.2855645]
                                              },
                                              {
                                                "name": "Bebok Beldonek",
                                                "city": "Katowice",
                                                "postCode": "40-856",
                                                "suburb": "Załęże",
                                                "cityBlock": null,
                                                "street": "Gliwicka",
                                                "houseNumber": null,
                                                "longitude": 18.9970015,
                                                "latitude": 50.2654082,
                                                "formattedAddress": "Bebok Beldonek, Gliwicka, 40-856 Katowice, Poland",
                                                "phone": null,
                                                "amenity": null,
                                                "cuisine": null,
                                                "website": null,
                                                "coordinates": [18.9970015, 50.2654082]
                                              }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input (e.g. non-existent city or an error while calculating the route)",
                    content = @Content(
                            mediaType = "application/json"
                    )
            )
    })
    //localhost:8080/routing?startCity=Katowice&destinationCity=Gliwice&country=Polska&categories=tourism
    @GetMapping
    public ResponseEntity<?> getRoutingEndpointsWithAdvicesBasedCityNames(
            @Parameter(example = "Katowice", description = "Start city", required = true) @RequestParam String startCity,
            @Parameter(example = "Gliwice", description = "Destination city", required = true) @RequestParam String destinationCity,
            @Parameter(example = "Polska", description = "Country of cities", required = true) @RequestParam String country,
            @Parameter(example = "tourism", description = "Comma separated categories", required = true) @RequestParam String categories
    ) {
        try {
            return ResponseEntity.ok(routingService.getAdvicesForCities(startCity, destinationCity, country, categories));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
