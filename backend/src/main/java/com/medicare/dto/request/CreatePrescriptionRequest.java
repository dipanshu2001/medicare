package com.medicare.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreatePrescriptionRequest(

        @NotBlank(message = "Diagnosis is required")
        @Size(max = 500, message = "Diagnosis cannot exceed 500 characters")
        String diagnosis,

        String advice,

        LocalDate followUpDate,

        @NotEmpty(message = "At least one medicine is required")
        List<@Valid PrescriptionItemRequest> items

) {}
