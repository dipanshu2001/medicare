package com.medicare.dto.response;

import com.medicare.enums.Role;

public record AuthResponse(
        Long userId,
        String email,
        Role role,
        String token,
        String tokenType,
        long expiresIn
) {}