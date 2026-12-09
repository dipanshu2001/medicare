
package com.medicare.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateDoctorRequest(

        @NotBlank(message = "Doctor name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 100)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must contain 8 to 72 characters")
        String password,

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

        String bio

) {
}
