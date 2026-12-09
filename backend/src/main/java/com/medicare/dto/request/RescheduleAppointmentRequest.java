package com.medicare.dto.request;

import jakarta.validation.constraints.NotNull;

public record RescheduleAppointmentRequest(

        @NotNull(message = "New appointment slot ID is required")
        Long slotId

) {
}