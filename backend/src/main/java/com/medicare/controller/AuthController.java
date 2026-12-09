package com.medicare.controller;

import com.medicare.dto.request.LoginRequest;
import com.medicare.dto.request.RegisterPatientRequest;
import com.medicare.dto.response.AuthResponse;
import com.medicare.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Registers a new patient and returns an authentication token.
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerPatient(
            @Valid @RequestBody RegisterPatientRequest request
    ) {
        return authService.registerPatient(request);
    }

    // Authenticates a user and returns an authentication token.
    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}