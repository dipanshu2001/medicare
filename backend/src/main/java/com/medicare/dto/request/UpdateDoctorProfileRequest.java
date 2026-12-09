
package com.medicare.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateDoctorProfileRequest(

        @NotBlank(message = "Doctor name is required")
        @Size(max = 100)
        String fullName,

        @NotBlank(message = "Specialization is required")
        @Size(max = 100)
        String specialization,

        @NotBlank(message = "Qualification is required")
        @Size(max = 150)
        String qualification,

        @NotNull(message = "Experience is required")
        @Min(value = 0, message = "Experience cannot be negative")
        Integer experienceYears,

        @NotNull(message = "Consultation fee is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Consultation fee must be greater than zero")
        BigDecimal consultationFee,

        @Size(max = 5000, message = "Bio cannot exceed 5000 characters")
        String bio,

        @NotNull(message = "Appointment availability is required")
        Boolean acceptingAppointments

) {
}
