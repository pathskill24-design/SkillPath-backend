package com.skillpath.app.controller;

import com.skillpath.app.dto.AuthenticationRequest;
import com.skillpath.app.dto.AuthenticationResponse;
import com.skillpath.app.dto.RegisterRequest;
import com.skillpath.app.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user authentication.
 * Handles user registration and login.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Operations related to user authentication")
public class AuthenticationController {

    private final AuthenticationService service;

    /**
     * Registers a new user.
     *
     * @param request The registration request containing user details.
     * @return The authentication response containing the JWT token.
     */
    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new user.")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.register(request));
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param request The authentication request containing email and password.
     * @return The authentication response containing the JWT token.
     */
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and return JWT.")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }

}
