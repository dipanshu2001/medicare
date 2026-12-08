
package com.medicare.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMedicineRequest(

        @NotBlank(message = "Medicine name is required")
        @Size(max = 150, message = "Medicine name cannot exceed 150 characters")
        String name,

        @NotBlank(message = "Medicine strength is required")
        @Size(max = 50, message = "Strength cannot exceed 50 characters")
        String strength,

        @NotBlank(message = "Dosage form is required")
        @Size(max = 50, message = "Dosage form cannot exceed 50 characters")
        String dosageForm,

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Unit price must be greater than zero")
        BigDecimal unitPrice,

        @NotNull(message = "Stock quantity is required")
        @PositiveOrZero(message = "Stock quantity cannot be negative")
        Integer stockQuantity,

        LocalDate expiryDate

) {
}
