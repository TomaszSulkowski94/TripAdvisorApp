package com.advisor.app.auth.controller;

import com.advisor.app.auth.model.AuthRequest;
import com.advisor.app.auth.model.User;
import com.advisor.app.auth.service.JwtService;
import com.advisor.app.auth.service.UserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authorization endpoints")
@Slf4j
public class AuthController {

    private JwtService jwtService;
    private UserInfoService userInfoService;
    private AuthenticationManager authenticationManager;

    @Autowired
    public AuthController(JwtService jwtService, UserInfoService userInfoService, AuthenticationManager authenticationManager) {
        this.jwtService = jwtService;
        this.userInfoService = userInfoService;
        this.authenticationManager = authenticationManager;
    }

    @Operation(
            summary = "Ping controller",
            description = "Checks the availability of the Authentication controller. Returns a message confirming the service is ready."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Controller is up and running",
                    content = @Content(mediaType = "text/plain")
            )
    })
    //localhost:8080/auth/ping
    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        return ResponseEntity.ok("Auth controller is ready for use");
    }


    @Operation(
            summary = "Creating user",
            description = "Creates user and save it to database"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User added successfully!"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Missing parameter"
                            )))
    })
    // localhost:8080/auth/user
    @PostMapping("/user")
    public ResponseEntity<?> addNewUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Creates user and save it to database",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "username": "sample",
                                                "password": "123",
                                                "email": "sample@sample.com",
                                                "roles": "ROLE_USER"
                                            }
                                            """
                            )
                    )
            )
            @RequestBody User user
    ) {
        try {
            userInfoService.addUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @Operation(
            summary = "Generating token",
            description = "Generates Bearer token for authentication"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = ""
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Bad credentials"
                            )))
    })
    // localhost:8080/auth/token -- TO GENERATE TOKEN USERNAME IS EMAIL!
    @PostMapping("/token")
    public ResponseEntity<?> authenticateAndGetToken(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Generates Bearer token for authentication",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                            "username": "sample@sample.com",
                                            "password": "123"
                                            }
                                            """
                            )
                    )
            )
            @RequestBody AuthRequest authRequest
    ) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword());
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            if (authentication.isAuthenticated()) {
                return ResponseEntity.ok(jwtService.generateToken(authRequest.getUsername()));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



    @Operation(
            summary = "Generating token",
            description = "Generates Bearer token for authentication"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = ""
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "Bad credentials"
                            )))
    })
    // localhost:8080/auth/user?username=johndoe@example.com
    @DeleteMapping("/user")
    public ResponseEntity<?> removeUser(
            @RequestParam String username
    ) {
        try {
            return ResponseEntity.ok(userInfoService.removeUserByName(username));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
