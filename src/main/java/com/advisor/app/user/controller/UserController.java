package com.advisor.app.user.controller;

import com.advisor.app.user.service.UserService;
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

    //    localhost:8080/user/users
    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        try {
            return ResponseEntity.ok(userService.getUsers());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //    localhost:8080/user?id=2
    @GetMapping
    public ResponseEntity<?> getUser(@RequestParam Long userId) {
        try {
            return ResponseEntity.ok(userService.getUserDtoById(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //    localhost:8080/user/remove-favourite-cities/2/1
    @PutMapping("/remove-favourite-cities/{userId}/{cityId}")
    public ResponseEntity<?> removeCitiesFromUser(@PathVariable Long userId, @PathVariable Long cityId) {
        try {
            return ResponseEntity.ok(userService.removeFavouritePlaceFromUser(userId, cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //    localhost:8080/user/remove-favourite-cities/2
    @PutMapping("/remove-favourite-cities/{userId}")
    public ResponseEntity<?> removeCitiesFromUser(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(userService.removeFavouritePlaces(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //        localhost:8080/user/cities/2
    @GetMapping("/cities")
    public ResponseEntity<?> getFavouritesCitiesForUser(@RequestParam Long userId) {
        try {
            return ResponseEntity.ok(userService.getFavouriteCities(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //    localhost:8080/user/add-city-to-favourite/2/2
    @PutMapping("/add-city-to-favourite/{userId}/{cityId}")
    public ResponseEntity<?> addNewCityToFavouritePlaces(@PathVariable Long userId, @PathVariable Long cityId) {
        try {
            return ResponseEntity.ok(userService.addNewCityToFavouritePlaces(userId, cityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
