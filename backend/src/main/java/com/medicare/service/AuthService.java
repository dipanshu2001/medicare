package com.medicare.service;

import com.medicare.dto.request.LoginRequest;
import com.medicare.dto.request.RegisterPatientRequest;
import com.medicare.dto.response.AuthResponse;

public interface AuthService {

    // Registers a new patient account and generates an authentication token.
    AuthResponse registerPatient(RegisterPatientRequest request);

    // Authenticates an existing user and generates an authentication token.
    AuthResponse login(LoginRequest request);
}