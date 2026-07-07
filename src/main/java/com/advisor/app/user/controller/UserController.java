package com.advisor.app.user.controller;

import com.advisor.app.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "User", description = "User endpoints")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the User controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User controller is ready for use",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/user/ping
    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        return ResponseEntity.ok("User controller is ready for use");
    }

    @Operation(
            summary = "Get all users",
            description = "Retrieves a list of all users."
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
                                                    "username": "john_doe",
                                                    "email": "john@example.com"
                                                },
                                                {
                                                    "id": 2,
                                                    "username": "jane_doe",
                                                    "email": "jane@example.com"
                                                }
                                            ]
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "Error retrieving users")
                    ))
    })
    //    localhost:8080/user/users
    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        try {
            return ResponseEntity.ok(userService.getUsers());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a single user by their ID."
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
                                                "id": 2,
                                                "username": "jane_doe",
                                                "email": "jane@example.com"
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "User with id {2} not found")
                    ))
    })
// localhost:8080/user?userId=2
    @GetMapping
    public ResponseEntity<?> getUser(
            @Parameter(description = "ID of the user", example = "2", required = true) @RequestParam Long userId

    ) {
        try {
            return ResponseEntity.ok(userService.getUserDtoById(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Remove favourite city from user",
            description = "Removes a specific city from the user's favourite cities list."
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
                                                "id": 2,
                                                "username": "jane_doe",
                                                "favouriteCities": []
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "City with id {1} not found for user {2}")
                    ))
    })
    //    localhost:8080/user/remove-favourite-cities/2/1
    @PutMapping("/remove-favourite-cities/{userId}/{cityId}")
    public ResponseEntity<?> removeCitiesFromUser(
            @Parameter(description = "ID of the user", example = "2", required = true) @PathVariable Long userId,
            @Parameter(description = "ID of the city to remove", example = "1", required = true) @PathVariable Long cityId
    ) {
        try {
            return ResponseEntity.ok(userService.removeFavouritePlaceFromUser(userId, cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Remove all favourite cities from user",
            description = "Removes all favourite cities from the user's list."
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
                                                "id": 2,
                                                "username": "jane_doe",
                                                "favouriteCities": []
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "User with id {2} not found")
                    ))
    })
// localhost:8080/user/remove-favourite-cities/2
    @PutMapping("/remove-favourite-cities/{userId}")
    public ResponseEntity<?> removeCitiesFromUser(
            @Parameter(description = "ID of the user", example = "2", required = true) @PathVariable Long userId
    ) {
        try {
            return ResponseEntity.ok(userService.removeFavouritePlaces(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Get favourite cities for user",
            description = "Retrieves a list of favourite cities for a specific user."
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
                                                    "id": 5,
                                                    "name": "London",
                                                    "latitude": 51.5074,
                                                    "longitude": -0.1278,
                                                    "timezone": "Europe/London",
                                                    "country": "United Kingdom",
                                                    "countryCode": "GB",
                                                    "district": "Greater London"
                                                },
                                                {
                                                    "id": 13,
                                                    "name": "Tokyo",
                                                    "latitude": 35.6762,
                                                    "longitude": 139.6503,
                                                    "timezone": "Asia/Tokyo",
                                                    "country": "Japan",
                                                    "countryCode": "JP",
                                                    "district": "Kanto"
                                                }
                                            ]
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "User with id {2} not found")
                    ))
    })
    //        localhost:8080/user/cities/2
    @GetMapping("/cities")
    public ResponseEntity<?> getFavouritesCitiesForUser(
            @Parameter(description = "ID of the user", example = "2", required = true) @RequestParam Long userId
    ) {
        try {
            return ResponseEntity.ok(userService.getFavouriteCities(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Add city to favourite places",
            description = "Adds a specific city to the user's favourite cities list."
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
                                                "id": 2,
                                                "username": "jane_doe",
                                                "favouriteCities": [
                                                    {
                                                        "id": 2,
                                                        "name": "Krakow",
                                                        "latitude": 50.0647,
                                                        "longitude": 19.9450,
                                                        "timezone": "Europe/Warsaw",
                                                        "country": "Poland",
                                                        "countryCode": "PL",
                                                        "district": "Lesser Poland"
                                                    }
                                                ]
                                            }
                                            """
                            )
                    )),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "City with id {2} not found")
                    ))
    })
    //    localhost:8080/user/add-city-to-favourite/2/2
    @PutMapping("/add-city-to-favourite/{userId}/{cityId}")
    public ResponseEntity<?> addNewCityToFavouritePlaces(
            @Parameter(description = "ID of the user", example = "2", required = true) @PathVariable Long userId,
            @Parameter(description = "ID of the city to add", example = "2", required = true) @PathVariable Long cityId
    ) {
        try {
            return ResponseEntity.ok(userService.addNewCityToFavouritePlaces(userId, cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
