
package com.medicare.dto.response;

import com.medicare.enums.Role;

public record PharmacistResponse(
        Long userId,
        String email,
        Role role,
        Boolean active
) {}
