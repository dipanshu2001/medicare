package com.medicare.service.impl;

import com.medicare.dto.request.LoginRequest;
import com.medicare.dto.request.RegisterPatientRequest;
import com.medicare.dto.response.AuthResponse;
import com.medicare.entity.Patient;
import com.medicare.entity.User;
import com.medicare.enums.Role;
import com.medicare.repository.PatientRepository;
import com.medicare.repository.UserRepository;
import com.medicare.security.service.JwtService;
import com.medicare.service.AuthService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    public AuthServiceImpl(
            UserRepository userRepository,
            PatientRepository patientRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Creates a patient account, stores the password hash and generates a JWT.
    @Override
    @Transactional
    public AuthResponse registerPatient(RegisterPatientRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // Prevent registration with an email that already exists.
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists"
            );
        }

        // Create the user account with the PATIENT role.
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.PATIENT)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        // Create the patient profile linked to the user account.
        Patient patient = Patient.builder()
                .user(savedUser)
                .fullName(request.fullName().trim())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .phone(request.phone())
                .address(request.address().trim())
                .bloodGroup(request.bloodGroup())
                .build();

        patientRepository.save(patient);

        String token = jwtService.generateToken(
                savedUser.getEmail(),
                savedUser.getRole().name()
        );

        return buildAuthResponse(savedUser, token);
    }

    // Verifies login credentials and generates a JWT for the authenticated user.
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // Spring Security verifies the password using the configured BCrypt encoder.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user could not be found"
                ));

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return buildAuthResponse(user, token);
    }

    // Builds a consistent response for registration and login.
    private AuthResponse buildAuthResponse(User user, String token) {
        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                token,
                "Bearer",
                jwtExpiration
        );
    }
}