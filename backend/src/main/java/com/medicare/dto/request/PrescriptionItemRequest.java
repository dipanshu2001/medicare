package com.medicare.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionItemRequest(

        @NotNull(message = "Medicine ID is required")
        Long medicineId,

        @NotBlank(message = "Dosage is required")
        @Size(max = 50, message = "Dosage cannot exceed 50 characters")
        String dosage,

        @NotBlank(message = "Frequency is required")
        @Size(max = 100, message = "Frequency cannot exceed 100 characters")
        String frequency,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least one day")
        Integer durationDays,

        @Size(max = 500, message = "Instructions cannot exceed 500 characters")
        String instructions

) {}
